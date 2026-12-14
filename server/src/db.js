// الاتصال بقاعدة البيانات + تشغيل السكيما
const path = require('path');
const fs = require('fs');
const Database = require('better-sqlite3');

const DATA_DIR = process.env.MALABI_DATA || path.join(__dirname, '..', 'data');
fs.mkdirSync(DATA_DIR, { recursive: true });

const DB_PATH = path.join(DATA_DIR, 'malabi.db');
const db = new Database(DB_PATH);
db.pragma('journal_mode = WAL');
db.pragma('foreign_keys = ON');

function addColumnIfMissing(table, column, definition) {
  const cols = db.prepare('PRAGMA table_info(' + table + ')').all();
  if (!cols.some((c) => c.name === column)) {
    db.exec('ALTER TABLE ' + table + ' ADD COLUMN ' + column + ' ' + definition);
  }
}

function migrate() {
  const sql = fs.readFileSync(path.join(__dirname, 'schema.sql'), 'utf8');
  db.exec(sql);
  // ترقيات للداتابيز الموجودة (تقييمات، إحداثيات، دفع)
  addColumnIfMissing('pitches', 'rating', 'REAL NOT NULL DEFAULT 0');
  addColumnIfMissing('pitches', 'rating_count', 'INTEGER NOT NULL DEFAULT 0');
  addColumnIfMissing('pitches', 'lat', 'REAL');
  addColumnIfMissing('pitches', 'lng', 'REAL');
  addColumnIfMissing('bookings', 'payment_method', "TEXT NOT NULL DEFAULT 'cash'");
  addColumnIfMissing('bookings', 'service_fee', 'INTEGER NOT NULL DEFAULT 0');
}

module.exports = { db, DB_PATH, DATA_DIR, migrate };
