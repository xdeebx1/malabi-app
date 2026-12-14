// /api/favorites  (المفضلة لكل حساب)
const express = require('express');
const { db } = require('../db');
const { httpError } = require('../util');
const { requireAuth } = require('../auth');

const router = express.Router();
router.use(requireAuth);

router.get('/', (req, res) => {
  const rows = db.prepare('SELECT pitch_id FROM favorites WHERE user_id = ?').all(req.user.id);
  res.json({ pitchIds: rows.map((r) => r.pitch_id) });
});

router.post('/:pitchId', (req, res, next) => {
  try {
    const pitchId = Number(req.params.pitchId);
    const pitch = db.prepare('SELECT id FROM pitches WHERE id = ?').get(pitchId);
    if (!pitch) throw httpError(404, 'الملعب مش موجود');

    const found = db.prepare(
      'SELECT id FROM favorites WHERE user_id = ? AND pitch_id = ?'
    ).get(req.user.id, pitchId);

    if (found) {
      db.prepare('DELETE FROM favorites WHERE id = ?').run(found.id);
      res.json({ favorite: false });
    } else {
      db.prepare('INSERT INTO favorites (user_id, pitch_id) VALUES (?,?)').run(req.user.id, pitchId);
      res.json({ favorite: true });
    }
  } catch (e) { next(e); }
});

module.exports = router;
