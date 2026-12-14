// تجهيز بيانات تجريبية بأمر يدوي (السيرفر بيعملها لوحده برضه لو الداتابيز فاضية)
const { db, migrate } = require('./db');
const { ensureSeed, DEMO_PASSWORD } = require('./seedData');

migrate();

if (process.argv.includes('--reset')) {
  db.exec('DELETE FROM bookings; DELETE FROM slots; DELETE FROM pitches; DELETE FROM users;');
  console.log('اتمسحت الداتا القديمة');
}

const created = ensureSeed();
const count = (sql) => db.prepare(sql).get().n;
console.log('تم تجهيز البيانات:');
console.log('  مستخدمين: ' + count('SELECT COUNT(*) AS n FROM users')
  + ' - ملاعب: ' + count('SELECT COUNT(*) AS n FROM pitches')
  + ' - مواعيد: ' + count('SELECT COUNT(*) AS n FROM slots')
  + ' - حجوزات: ' + count('SELECT COUNT(*) AS n FROM bookings'));
console.log('  الجديد: ' + JSON.stringify(created));
console.log('  أدمن    : admin@malabi.app / ' + DEMO_PASSWORD);
console.log('  صاحب ملعب: owner@malabi.app / ' + DEMO_PASSWORD);
console.log('  لاعب    : player@malabi.app / ' + DEMO_PASSWORD);
