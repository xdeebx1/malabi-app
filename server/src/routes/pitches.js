// /api/pitches  (مفتوح للكل، من غير تسجيل دخول)
const express = require('express');
const { db } = require('../db');
const { httpError, todayStr, nowHM } = require('../util');
const { AREA_COORDS, haversineKm } = require('../seedData');

const router = express.Router();

// رسوم الخدمة الثابتة على كل حجز
const SERVICE_FEE = 10;

// تطبيع عربي للبحث: أ إ آ → ا، ى → ي، ة → ه، وشيل التشكيل
function normalize(value) {
  return String(value || '')
    .replace(/[\u064B-\u0652\u0670\u0640]/g, '')
    .replace(/[أإآٱ]/g, 'ا')
    .replace(/ى/g, 'ي')
    .replace(/ة/g, 'ه')
    .replace(/ؤ/g, 'و')
    .replace(/ئ/g, 'ي')
    .replace(/\s+/g, ' ')
    .trim()
    .toLowerCase();
}

function userPoint(req) {
  const lat = Number(req.query.lat);
  const lng = Number(req.query.lng);
  if (Number.isFinite(lat) && Number.isFinite(lng)) return [lat, lng];
  return null;
}

function distanceOf(p, point) {
  if (!point || p.lat == null || p.lng == null) return null;
  return Math.round(haversineKm(point, [p.lat, p.lng]) * 10) / 10;
}

function slotShape(s) {
  return { id: s.id, day: s.day, time: s.time, duration: s.duration, price: s.price, status: s.status };
}

function nextOpenSlots() {
  const now = todayStr() + ' ' + nowHM();
  const rows = db.prepare(
    "SELECT pitch_id, MIN(day || ' ' || time) AS next FROM slots WHERE status = 'open' AND (day || ' ' || time) > ? GROUP BY pitch_id"
  ).all(now);
  const map = {};
  for (const r of rows) {
    if (!r.next) continue;
    map[r.pitch_id] = { day: r.next.slice(0, 10), time: r.next.slice(11, 16) };
  }
  return map;
}

router.get('/', (req, res) => {
  const q = normalize(req.query.q);
  const point = userPoint(req);
  const area = String(req.query.area || '').trim();

  const rows = db.prepare(
    'SELECT p.*, u.name AS owner_name, ' +
    "(SELECT COUNT(*) FROM slots s WHERE s.pitch_id = p.id AND s.status = 'open') AS open_slots " +
    'FROM pitches p JOIN users u ON u.id = p.owner_id WHERE p.is_active = 1 ORDER BY p.id'
  ).all();

  const nexts = nextOpenSlots();

  let pitches = rows.map((p) => ({
    id: p.id,
    name: p.name,
    area: p.area,
    address: p.address,
    surface: p.surface,
    size: p.size,
    pricePerHour: p.price_per_hour,
    openTime: p.open_time,
    closeTime: p.close_time,
    phone: p.phone,
    description: p.description,
    ownerName: p.owner_name,
    openSlots: p.open_slots,
    nextDay: nexts[p.id] ? nexts[p.id].day : '',
    nextTime: nexts[p.id] ? nexts[p.id].time : '',
    // صور الملاعب متجمعة جوه التطبيق، والسيرفر بيبعت اسم الصورة بس
    photo: 'pitch_' + (((p.id - 1) % 4) + 1),
    rating: p.rating || 0,
    ratingCount: p.rating_count || 0,
    distanceKm: distanceOf(p, point)
  }));

  if (area) {
    const wanted = normalize(area);
    pitches = pitches.filter((p) => normalize(p.area) === wanted);
  }
  if (q) {
    pitches = pitches.filter((p) =>
      normalize(p.name).includes(q) ||
      normalize(p.area).includes(q) ||
      normalize(p.address).includes(q) ||
      normalize(p.description).includes(q)
    );
  }

  pitches.sort((a, b) => {
    if (a.distanceKm != null && b.distanceKm != null && a.distanceKm !== b.distanceKm) {
      return a.distanceKm - b.distanceKm;
    }
    if (a.distanceKm != null && b.distanceKm == null) return -1;
    if (b.distanceKm != null && a.distanceKm == null) return 1;
    return a.name.localeCompare(b.name, 'ar');
  });

  res.json({ pitches, total: pitches.length, serviceFee: SERVICE_FEE });
});

router.get('/areas', (req, res) => {
  const rows = db.prepare(
    'SELECT area, COUNT(*) AS n FROM pitches WHERE is_active = 1 GROUP BY area ORDER BY n DESC, area'
  ).all();
  res.json({
    areas: rows.map((r) => ({
      area: r.area,
      count: r.n,
      lat: AREA_COORDS[r.area] ? AREA_COORDS[r.area][0] : null,
      lng: AREA_COORDS[r.area] ? AREA_COORDS[r.area][1] : null
    }))
  });
});

router.get('/:id', (req, res, next) => {
  try {
    const p = db.prepare(
      'SELECT p.*, u.name AS owner_name FROM pitches p JOIN users u ON u.id = p.owner_id WHERE p.id = ?'
    ).get(req.params.id);
    if (!p || !p.is_active) throw httpError(404, 'الملعب مش موجود');

    const day = String(req.query.day || todayStr());
    const point = userPoint(req);
    const now = todayStr() + ' ' + nowHM();
    const slots = db.prepare(
      "SELECT * FROM slots WHERE pitch_id = ? AND day = ? AND status != 'cancelled' ORDER BY time"
    ).all(p.id, day).map((row) => {
      const shape = slotShape(row);
      // الموعد اللي وقته عدّى يبقى مش متاح
      if (shape.status === 'open' && (shape.day + ' ' + shape.time) <= now) shape.status = 'past';
      return shape;
    });

    const nextDay = db.prepare(
      "SELECT day FROM slots WHERE pitch_id = ? AND status = 'open' AND (day || ' ' || time) > ? ORDER BY day, time LIMIT 1"
    ).get(p.id, todayStr() + ' ' + nowHM());

    res.json({
      pitch: {
        id: p.id, name: p.name, area: p.area, address: p.address, surface: p.surface,
        size: p.size, pricePerHour: p.price_per_hour, openTime: p.open_time,
        closeTime: p.close_time, phone: p.phone, description: p.description, ownerName: p.owner_name,
        photo: 'pitch_' + (((p.id - 1) % 4) + 1),
        rating: p.rating || 0,
        ratingCount: p.rating_count || 0,
        distanceKm: distanceOf(p, point),
        openNow: (function () {
          const toMin = (t) => Number(t.slice(0, 2)) * 60 + Number(t.slice(3, 5));
          const now = toMin(nowHM());
          const open = toMin(p.open_time);
          let close = toMin(p.close_time);
          if (close <= open) close += 24 * 60;
          const n = now < open ? now + 24 * 60 : now;
          return n >= open && n <= close;
        })()
      },
      day,
      slots,
      serviceFee: SERVICE_FEE,
      nextAvailableDay: nextDay ? nextDay.day : ''
    });
  } catch (e) { next(e); }
});

module.exports = router;
