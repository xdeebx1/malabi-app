// /api/admin  (الأدمن)
const express = require('express');
const { db } = require('../db');
const { httpError, todayStr } = require('../util');
const { requireAuth, requireRole } = require('../auth');

const router = express.Router();
router.use(requireAuth, requireRole('admin'));

router.get('/overview', (req, res) => {
  const one = (sql, ...p) => db.prepare(sql).get(...p).n;
  res.json({
    users: one('SELECT COUNT(*) AS n FROM users'),
    players: one("SELECT COUNT(*) AS n FROM users WHERE role = 'player'"),
    owners: one("SELECT COUNT(*) AS n FROM users WHERE role = 'owner'"),
    pitches: one('SELECT COUNT(*) AS n FROM pitches'),
    activePitches: one('SELECT COUNT(*) AS n FROM pitches WHERE is_active = 1'),
    bookings: one('SELECT COUNT(*) AS n FROM bookings'),
    todayBookings: one(
      "SELECT COUNT(*) AS n FROM bookings b JOIN slots s ON s.id = b.slot_id WHERE s.day = ? AND b.status = 'confirmed'",
      todayStr()
    ),
    revenue: db.prepare(
      "SELECT COALESCE(SUM(price),0) AS n FROM bookings WHERE status IN ('confirmed','played')"
    ).get().n,
  });
});

router.get('/users', (req, res) => {
  const rows = db.prepare(
    'SELECT id, name, email, phone, role, is_active, created_at FROM users ORDER BY id DESC'
  ).all();
  res.json({ users: rows.map((u) => ({
    id: u.id, name: u.name, email: u.email, phone: u.phone, role: u.role,
    isActive: !!u.is_active, createdAt: u.created_at,
  })) });
});

router.post('/users/:id/toggle', (req, res, next) => {
  try {
    const u = db.prepare('SELECT * FROM users WHERE id = ?').get(req.params.id);
    if (!u) throw httpError(404, 'المستخدم مش موجود');
    if (u.role === 'admin') throw httpError(409, 'مش ينفع توقف حساب أدمن');
    db.prepare('UPDATE users SET is_active = ? WHERE id = ?').run(u.is_active ? 0 : 1, u.id);
    res.json({ ok: true, isActive: !u.is_active });
  } catch (e) { next(e); }
});

router.get('/pitches', (req, res) => {
  const rows = db.prepare(
    `SELECT p.*, u.name AS owner_name,
      (SELECT COUNT(*) FROM bookings b WHERE b.pitch_id = p.id) AS bookings
     FROM pitches p JOIN users u ON u.id = p.owner_id ORDER BY p.id DESC`
  ).all();
  res.json({ pitches: rows.map((p) => ({
    id: p.id, name: p.name, area: p.area, ownerName: p.owner_name, pricePerHour: p.price_per_hour,
    isActive: !!p.is_active, bookings: p.bookings,
  })) });
});

router.post('/pitches/:id/toggle', (req, res, next) => {
  try {
    const p = db.prepare('SELECT * FROM pitches WHERE id = ?').get(req.params.id);
    if (!p) throw httpError(404, 'الملعب مش موجود');
    db.prepare('UPDATE pitches SET is_active = ? WHERE id = ?').run(p.is_active ? 0 : 1, p.id);
    res.json({ ok: true, isActive: !p.is_active });
  } catch (e) { next(e); }
});

router.get('/bookings', (req, res) => {
  const rows = db.prepare(
    `SELECT b.id, b.status, b.price, b.created_at, s.day, s.time, p.name AS pitch_name,
       pl.name AS player_name, ow.name AS owner_name
     FROM bookings b
     JOIN slots s ON s.id = b.slot_id
     JOIN pitches p ON p.id = b.pitch_id
     JOIN users pl ON pl.id = b.player_id
     JOIN users ow ON ow.id = p.owner_id
     ORDER BY b.id DESC LIMIT 100`
  ).all();
  res.json({ bookings: rows.map((r) => ({
    id: r.id, status: r.status, price: r.price, day: r.day, time: r.time,
    pitchName: r.pitch_name, playerName: r.player_name, ownerName: r.owner_name, createdAt: r.created_at,
  })) });
});

module.exports = router;
