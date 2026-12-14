// /api/auth
const express = require('express');
const { db } = require('../db');
const { httpError } = require('../util');
const { hashPassword, verifyPassword, signToken, requireAuth, publicUser } = require('../auth');

const router = express.Router();

function normalizeEmail(v) {
  return String(v || '').trim().toLowerCase();
}

router.post('/register', (req, res, next) => {
  try {
    const name = String(req.body.name || '').trim();
    const email = normalizeEmail(req.body.email);
    const phone = String(req.body.phone || '').trim();
    const password = String(req.body.password || '');
    const role = req.body.role === 'owner' ? 'owner' : 'player';

    if (name.length < 3) throw httpError(400, 'اكتب اسمك كامل');
    if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(email)) throw httpError(400, 'الإيميل مش صح');
    if (password.length < 6) throw httpError(400, 'الباسورد لازم ٦ حروف على الأقل');
    if (db.prepare('SELECT id FROM users WHERE email = ?').get(email)) {
      throw httpError(409, 'الإيميل ده مسجل قبل كده');
    }

    const info = db.prepare(
      'INSERT INTO users (name, email, phone, password_hash, role) VALUES (?,?,?,?,?)'
    ).run(name, email, phone, hashPassword(password), role);

    const user = db.prepare('SELECT * FROM users WHERE id = ?').get(info.lastInsertRowid);
    res.status(201).json({ token: signToken(user), user: publicUser(user) });
  } catch (e) { next(e); }
});

router.post('/login', (req, res, next) => {
  try {
    const email = normalizeEmail(req.body.email);
    const password = String(req.body.password || '');
    const user = db.prepare('SELECT * FROM users WHERE email = ?').get(email);
    if (!user || !verifyPassword(password, user.password_hash)) {
      throw httpError(401, 'الإيميل أو الباسورد غلط');
    }
    if (!user.is_active) throw httpError(403, 'الحساب موقوف، كلم الأدمن');
    res.json({ token: signToken(user), user: publicUser(user) });
  } catch (e) { next(e); }
});

router.get('/me', requireAuth, (req, res) => {
  res.json({ user: publicUser(req.user) });
});

router.patch('/me', requireAuth, (req, res, next) => {
  try {
    const name = String(req.body.name === undefined ? req.user.name : req.body.name).trim();
    const phone = String(req.body.phone === undefined ? (req.user.phone || '') : req.body.phone).trim();
    if (name.length < 3) throw httpError(400, 'اكتب اسمك (٣ حروف على الأقل)');
    db.prepare('UPDATE users SET name = ?, phone = ? WHERE id = ?').run(name, phone, req.user.id);
    const user = db.prepare('SELECT * FROM users WHERE id = ?').get(req.user.id);
    res.json({ user: publicUser(user) });
  } catch (e) { next(e); }
});

module.exports = router;

