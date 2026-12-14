-- ملعبي: سكيما قاعدة البيانات
-- الفكرة الأساسية: الموعد نفسه (نفس الملعب + نفس اليوم + نفس الساعة) ميتكررش،
-- والقفل ده موجود في الداتابيز نفسها (UNIQUE) مش في الكود بس.

PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS users (
  id            INTEGER PRIMARY KEY AUTOINCREMENT,
  name          TEXT    NOT NULL,
  email         TEXT    NOT NULL UNIQUE,
  phone         TEXT,
  password_hash TEXT    NOT NULL,
  role          TEXT    NOT NULL CHECK (role IN ('player','owner','admin')),
  is_active     INTEGER NOT NULL DEFAULT 1,
  created_at    TEXT    NOT NULL DEFAULT (datetime('now'))
);

CREATE TABLE IF NOT EXISTS pitches (
  id             INTEGER PRIMARY KEY AUTOINCREMENT,
  owner_id       INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  name           TEXT    NOT NULL,
  area           TEXT    NOT NULL,
  address        TEXT,
  surface        TEXT    NOT NULL DEFAULT 'نجيل صناعي',
  size           TEXT    NOT NULL DEFAULT 'خماسي',
  price_per_hour INTEGER NOT NULL CHECK (price_per_hour >= 0),
  open_time      TEXT    NOT NULL DEFAULT '10:00',
  close_time     TEXT    NOT NULL DEFAULT '02:00',
  phone          TEXT,
  description    TEXT,
  is_active      INTEGER NOT NULL DEFAULT 1,
  created_at     TEXT    NOT NULL DEFAULT (datetime('now'))
);

-- كل موعد = صف واحد. القيد UNIQUE(pitch_id, day, time) هو اللي بيمنع
-- إن نفس الملعب يتنشر فيه موعدين في نفس اليوم ونفس الساعة.
CREATE TABLE IF NOT EXISTS slots (
  id         INTEGER PRIMARY KEY AUTOINCREMENT,
  pitch_id   INTEGER NOT NULL REFERENCES pitches(id) ON DELETE CASCADE,
  day        TEXT    NOT NULL,              -- YYYY-MM-DD
  time       TEXT    NOT NULL,              -- HH:MM (24h)
  duration   INTEGER NOT NULL DEFAULT 60,   -- بالدقايق
  price      INTEGER NOT NULL DEFAULT 0,
  status     TEXT    NOT NULL DEFAULT 'open' CHECK (status IN ('open','booked','played','cancelled')),
  created_at TEXT    NOT NULL DEFAULT (datetime('now')),
  UNIQUE (pitch_id, day, time)
);

CREATE INDEX IF NOT EXISTS idx_slots_pitch_day ON slots(pitch_id, day);

-- القفل التاني: slot_id UNIQUE يعني مستحيل يبقى لنفس الموعد حجزين.
CREATE TABLE IF NOT EXISTS bookings (
  id         INTEGER PRIMARY KEY AUTOINCREMENT,
  slot_id    INTEGER NOT NULL UNIQUE REFERENCES slots(id) ON DELETE CASCADE,
  pitch_id   INTEGER NOT NULL REFERENCES pitches(id) ON DELETE CASCADE,
  player_id  INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  price      INTEGER NOT NULL DEFAULT 0,
  status     TEXT    NOT NULL DEFAULT 'confirmed' CHECK (status IN ('confirmed','played','cancelled')),
  note       TEXT,
  created_at TEXT    NOT NULL DEFAULT (datetime('now')),
  closed_at  TEXT
);

CREATE INDEX IF NOT EXISTS idx_bookings_player ON bookings(player_id);
CREATE INDEX IF NOT EXISTS idx_bookings_pitch  ON bookings(pitch_id);

-- المفضلة: كل مستخدم بيحفظ ملاعبه
CREATE TABLE IF NOT EXISTS favorites (
  id         INTEGER PRIMARY KEY AUTOINCREMENT,
  user_id    INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  pitch_id   INTEGER NOT NULL REFERENCES pitches(id) ON DELETE CASCADE,
  created_at TEXT    NOT NULL DEFAULT (datetime('now')),
  UNIQUE (user_id, pitch_id)
);
