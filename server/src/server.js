// ملعبي - سيرفر الحجز
const express = require('express');
const cors = require('cors');
const { migrate, DB_PATH, db } = require('./db');
const { ensureSeed } = require('./seedData');
const { httpError } = require('./util');

migrate();

// لو الداتابيز فاضية بنجهز ملاعب ومواعيد افتراضية عشان التطبيق ميفتحش فاضي
const seeded = ensureSeed();
if (seeded.pitches > 0) {
  console.log('اتجهزت بيانات افتراضية: ' + JSON.stringify(seeded));
}

const app = express();
app.use(cors());
app.use(express.json({ limit: '1mb' }));

// فحص سريع إن السيرفر شغال (زرار "اختبار الاتصال" في التطبيق بيستخدمه)
app.get('/health', (req, res) => {
  res.json({ ok: true, app: 'ملعبي', version: '1.0.0', time: new Date().toISOString() });
});

app.use('/api/auth', require('./routes/auth'));
app.use('/api/pitches', require('./routes/pitches'));
app.use('/api/bookings', require('./routes/bookings'));
app.use('/api/favorites', require('./routes/favorites'));
app.use('/api/owner', require('./routes/owner'));
app.use('/api/admin', require('./routes/admin'));

app.use((req, res, next) => next(httpError(404, 'المسار مش موجود')));

// أي خطأ بيرجع رسالة عربي مفهومة للتطبيق
app.use((err, req, res, next) => {
  const status = err.status || 500;
  if (status >= 500) console.error(err);
  res.status(status).json({ error: err.message || 'حصل خطأ في السيرفر' });
});

const PORT = Number(process.env.PORT || 4000);
app.listen(PORT, '0.0.0.0', () => {
  console.log('ملعبي شغال على المنفذ ' + PORT);
  console.log('قاعدة البيانات: ' + DB_PATH);
  console.log('ملاعب: ' + db.prepare('SELECT COUNT(*) AS n FROM pitches').get().n + ' - مواعيد: ' + db.prepare('SELECT COUNT(*) AS n FROM slots').get().n);
  console.log('افتح في المتصفح: http://localhost:' + PORT + '/health');
});
