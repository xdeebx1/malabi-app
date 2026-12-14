// /api/bookings  (اللاعب)
const express = require('express');
const { db } = require('../db');
const { httpError, todayStr, nowHM } = require('../util');
const { requireAuth, requireRole } = require('../auth');

const router = express.Router();
router.use(requireAuth);

// رسوم الخدمة الثابتة
const SERVICE_FEE = 10;

function bookingRow(r) {
  return {
    id: r.id,
    slotId: r.slot_id,
    pitchId: r.pitch_id,
    pitchName: r.pitch_name,
    area: r.area,
    address: r.address,
    day: r.day,
    time: r.time,
    duration: r.duration,
    price: r.price,
    serviceFee: r.service_fee || 0,
    total: (r.price || 0) + (r.service_fee || 0),
    paymentMethod: r.payment_method || 'cash',
    status: r.status,
    note: r.note || '',
    createdAt: r.created_at,
  };
}

const SELECT_BOOKING = `
  SELECT b.*, s.day, s.time, s.duration, p.name AS pitch_name, p.area, p.address
  FROM bookings b
  JOIN slots s ON s.id = b.slot_id
  JOIN pitches p ON p.id = b.pitch_id`;

// الحجز نفسه. كل اللي تحت في ترانزاكشن واحدة، والقفل في الداتابيز.
const bookSlot = db.transaction((slotId, playerId, note, paymentMethod) => {
  const slot = db.prepare('SELECT * FROM slots WHERE id = ?').get(slotId);
  if (!slot) throw httpError(404, 'الموعد مش موجود');
  if (slot.status !== 'open') throw httpError(409, 'الموعد ده اتحجز خلاص، اختار موعد تاني');

  const when = `${slot.day} ${slot.time}`;
  const now = `${todayStr()} ${nowHM()}`;
  if (when <= now) throw httpError(409, 'الموعد ده عدّى');

  // القفل الحقيقي: التحديث ده بينجح لطلب واحد بس
  const upd = db.prepare(
    "UPDATE slots SET status = 'booked' WHERE id = ? AND status = 'open'"
  ).run(slotId);
  if (upd.changes !== 1) throw httpError(409, 'الموعد ده اتحجز خلاص، اختار موعد تاني');

  const ins = db.prepare(
    "INSERT INTO bookings (slot_id, pitch_id, player_id, price, service_fee, payment_method, status, note) VALUES (?,?,?,?,?,?, 'confirmed', ?)"
  ).run(slotId, slot.pitch_id, playerId, slot.price, SERVICE_FEE, paymentMethod, note || null);

  return ins.lastInsertRowid;
});

router.post('/', requireRole('player', 'owner', 'admin'), (req, res, next) => {
  try {
    const slotId = Number(req.body.slotId);
    if (!slotId) throw httpError(400, 'اختار موعد الأول');
    const paymentMethod = req.body.paymentMethod === 'vodafone' ? 'vodafone' : 'cash';
    const id = bookSlot(slotId, req.user.id, String(req.body.note || '').trim(), paymentMethod);
    const row = db.prepare(`${SELECT_BOOKING} WHERE b.id = ?`).get(id);
    res.status(201).json({ booking: bookingRow(row) });
  } catch (e) { next(e); }
});

router.get('/my', (req, res) => {
  const rows = db.prepare(`${SELECT_BOOKING} WHERE b.player_id = ? ORDER BY s.day DESC, s.time DESC`)
    .all(req.user.id);
  res.json({ bookings: rows.map(bookingRow) });
});

router.post('/:id/cancel', (req, res, next) => {
  try {
    const b = db.prepare(`${SELECT_BOOKING} WHERE b.id = ?`).get(req.params.id);
    if (!b) throw httpError(404, 'الحجز مش موجود');
    if (b.player_id !== req.user.id && req.user.role !== 'admin') throw httpError(403, 'الحجز ده مش بتاعك');
    if (b.status !== 'confirmed') throw httpError(409, 'الحجز ده مقفول خلاص');
    if (`${b.day} ${b.time}` <= `${todayStr()} ${nowHM()}`) throw httpError(409, 'الموعد عدّى، مش ينفع تلغي');

    const cancel = db.transaction(() => {
      db.prepare("UPDATE bookings SET status = 'cancelled', closed_at = datetime('now') WHERE id = ?").run(b.id);
      db.prepare("UPDATE slots SET status = 'open' WHERE id = ?").run(b.slot_id);
    });
    cancel();

    res.json({ ok: true });
  } catch (e) { next(e); }
});

module.exports = router;
