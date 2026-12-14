// /api/owner  (صاحب الملعب)
const express = require('express');
const { db } = require('../db');
const { httpError, todayStr, isDate, isTime, addDays } = require('../util');
const { requireAuth, requireRole } = require('../auth');

const router = express.Router();
router.use(requireAuth, requireRole('owner', 'admin'));

function ownPitch(id, user) {
  const p = db.prepare('SELECT * FROM pitches WHERE id = ?').get(id);
  if (!p) throw httpError(404, 'الملعب مش موجود');
  if (user.role !== 'admin' && p.owner_id !== user.id) throw httpError(403, 'الملعب ده مش بتاعك');
  return p;
}

router.get('/pitches', (req, res) => {
  const rows = db.prepare(
    `SELECT p.*,
       (SELECT COUNT(*) FROM slots s WHERE s.pitch_id = p.id AND s.status = 'open') AS open_slots,
       (SELECT COUNT(*) FROM slots s WHERE s.pitch_id = p.id AND s.status = 'booked') AS booked_slots
     FROM pitches p WHERE p.owner_id = ? ORDER BY p.id DESC`
  ).all(req.user.id);
  res.json({ pitches: rows.map((p) => ({
    id: p.id, name: p.name, area: p.area, address: p.address, surface: p.surface, size: p.size,
    pricePerHour: p.price_per_hour, openTime: p.open_time, closeTime: p.close_time,
    phone: p.phone, description: p.description, isActive: !!p.is_active,
    openSlots: p.open_slots, bookedSlots: p.booked_slots,
  })) });
});

router.post('/pitches', (req, res, next) => {
  try {
    const name = String(req.body.name || '').trim();
    const area = String(req.body.area || '').trim();
    const price = Number(req.body.pricePerHour);
    if (name.length < 3) throw httpError(400, 'اكتب اسم الملعب');
    if (!area) throw httpError(400, 'اكتب المنطقة');
    if (!Number.isFinite(price) || price < 0) throw httpError(400, 'سعر الساعة مش صح');

    const info = db.prepare(
      `INSERT INTO pitches (owner_id, name, area, address, surface, size, price_per_hour, open_time, close_time, phone, description)
       VALUES (?,?,?,?,?,?,?,?,?,?,?)`
    ).run(
      req.user.id, name, area, String(req.body.address || '').trim(),
      String(req.body.surface || 'نجيل صناعي').trim(),
      String(req.body.size || 'خماسي').trim(),
      Math.round(price),
      isTime(req.body.openTime) ? req.body.openTime : '10:00',
      isTime(req.body.closeTime) ? req.body.closeTime : '02:00',
      String(req.body.phone || '').trim(),
      String(req.body.description || '').trim()
    );
    res.status(201).json({ id: Number(info.lastInsertRowid) });
  } catch (e) { next(e); }
});

router.patch('/pitches/:id', (req, res, next) => {
  try {
    const p = ownPitch(req.params.id, req.user);
    const name = req.body.name !== undefined ? String(req.body.name).trim() : p.name;
    const area = req.body.area !== undefined ? String(req.body.area).trim() : p.area;
    const price = req.body.pricePerHour !== undefined ? Math.round(Number(req.body.pricePerHour)) : p.price_per_hour;
    const isActive = req.body.isActive !== undefined ? (req.body.isActive ? 1 : 0) : p.is_active;
    db.prepare(
      'UPDATE pitches SET name = ?, area = ?, price_per_hour = ?, is_active = ? WHERE id = ?'
    ).run(name, area, price, isActive, p.id);
    res.json({ ok: true });
  } catch (e) { next(e); }
});

// توليد مواعيد ليوم كامل من ساعة لساعة
router.post('/pitches/:id/slots', (req, res, next) => {
  try {
    const p = ownPitch(req.params.id, req.user);
    const day = String(req.body.day || '');
    const from = String(req.body.from || p.open_time);
    const to = String(req.body.to || p.close_time);
    const duration = Number(req.body.duration || 60);

    if (!isDate(day)) throw httpError(400, 'التاريخ مش صح');
    if (!isTime(from) || !isTime(to)) throw httpError(400, 'الوقت مش صح');
    if (day < todayStr()) throw httpError(400, 'مش ينفع تضيف مواعيد في يوم فات');
    if (duration < 30 || duration > 240) throw httpError(400, 'مدة الموعد بين ٣٠ و٢٤٠ دقيقة');

    const toMin = (t) => Number(t.slice(0, 2)) * 60 + Number(t.slice(3));
    let start = toMin(from);
    let end = toMin(to);
    if (end <= start) end += 24 * 60; // ملعب شغال بعد نص الليل

    const insert = db.prepare(
      'INSERT OR IGNORE INTO slots (pitch_id, day, time, duration, price) VALUES (?,?,?,?,?)'
    );
    let created = 0;
    const run = db.transaction(() => {
      for (let m = start; m + duration <= end; m += duration) {
        const hh = String(Math.floor((m % (24 * 60)) / 60)).padStart(2, '0');
        const mm = String(m % 60).padStart(2, '0');
        const info = insert.run(p.id, day, `${hh}:${mm}`, duration, p.price_per_hour);
        if (info.changes === 1) created += 1;
      }
    });
    run();
    res.status(201).json({ created, day });
  } catch (e) { next(e); }
});

router.delete('/slots/:id', (req, res, next) => {
  try {
    const s = db.prepare('SELECT * FROM slots WHERE id = ?').get(req.params.id);
    if (!s) throw httpError(404, 'الموعد مش موجود');
    ownPitch(s.pitch_id, req.user);
    if (s.status === 'booked') throw httpError(409, 'الموعد ده محجوز، مش ينفع تمسحه');
    db.prepare('DELETE FROM slots WHERE id = ?').run(s.id);
    res.json({ ok: true });
  } catch (e) { next(e); }
});

// حجوزات كل ملاعبه، ليوم معيّن أو كله
router.get('/bookings', (req, res) => {
  const day = isDate(req.query.day) ? req.query.day : null;
  let sql = `
    SELECT b.*, s.day, s.time, s.duration, p.name AS pitch_name, p.area, u.name AS player_name, u.phone AS player_phone
    FROM bookings b
    JOIN slots s ON s.id = b.slot_id
    JOIN pitches p ON p.id = b.pitch_id
    JOIN users u ON u.id = b.player_id
    WHERE p.owner_id = ?`;
  const params = [req.user.id];
  if (day) { sql += ' AND s.day = ?'; params.push(day); }
  sql += ' ORDER BY s.day DESC, s.time DESC';

  const rows = db.prepare(sql).all(...params);
  res.json({ bookings: rows.map((r) => ({
    id: r.id, slotId: r.slot_id, pitchId: r.pitch_id, pitchName: r.pitch_name, area: r.area,
    day: r.day, time: r.time, duration: r.duration, price: r.price, status: r.status,
    playerName: r.player_name, playerPhone: r.player_phone, note: r.note || '',
  })) });
});

// تغيير حالة الحجز: اتلعب أو اتلغى
router.post('/bookings/:id/status', (req, res, next) => {
  try {
    const status = String(req.body.status || '');
    if (!['played', 'cancelled'].includes(status)) throw httpError(400, 'حالة مش معروفة');
    const b = db.prepare(
      `SELECT b.*, s.day, s.time, p.owner_id FROM bookings b
       JOIN slots s ON s.id = b.slot_id JOIN pitches p ON p.id = b.pitch_id WHERE b.id = ?`
    ).get(req.params.id);
    if (!b) throw httpError(404, 'الحجز مش موجود');
    if (req.user.role !== 'admin' && b.owner_id !== req.user.id) throw httpError(403, 'الحجز ده مش بتاعك');
    if (b.status !== 'confirmed') throw httpError(409, 'الحجز ده مقفول خلاص');

    const apply = db.transaction(() => {
      db.prepare("UPDATE bookings SET status = ?, closed_at = datetime('now') WHERE id = ?").run(status, b.id);
      db.prepare('UPDATE slots SET status = ? WHERE id = ?')
        .run(status === 'played' ? 'played' : 'open', b.slot_id);
    });
    apply();
    res.json({ ok: true });
  } catch (e) { next(e); }
});

// لوحة صاحب الملعب: أرقام سريعة
router.get('/summary', (req, res) => {
  const pitches = db.prepare('SELECT COUNT(*) AS n FROM pitches WHERE owner_id = ?').get(req.user.id).n;
  const today = db.prepare(
    `SELECT COUNT(*) AS n FROM bookings b JOIN slots s ON s.id = b.slot_id
     JOIN pitches p ON p.id = b.pitch_id WHERE p.owner_id = ? AND s.day = ? AND b.status = 'confirmed'`
  ).get(req.user.id, todayStr()).n;
  const income = db.prepare(
    `SELECT COALESCE(SUM(b.price),0) AS total FROM bookings b JOIN pitches p ON p.id = b.pitch_id
     WHERE p.owner_id = ? AND b.status IN ('confirmed','played')`
  ).get(req.user.id).total;
  res.json({ pitches, todayBookings: today, income });
});

module.exports = router;
