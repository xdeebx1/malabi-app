// البيانات الافتراضية: بتتحط تلقائيًا أول ما السيرفر يشتغل على داتابيز فاضية،
// فالتطبيق ميفتحش على شاشة فاضية أبدًا.
const { db } = require('./db');
const { hashPassword } = require('./auth');
const { todayStr, addDays } = require('./util');

const DEMO_PASSWORD = '123456';

const DEMO_USERS = [
  { name: 'أدمن ملعبي', email: 'admin@malabi.app', phone: '01000000000', role: 'admin' },
  { name: 'كابتن محمد سامي', email: 'owner@malabi.app', phone: '01011111111', role: 'owner' },
  { name: 'كابتن أحمد فتحي', email: 'owner2@malabi.app', phone: '01022222222', role: 'owner' },
  { name: 'كابتن كريم الشاذلي', email: 'owner3@malabi.app', phone: '01044444444', role: 'owner' },
  { name: 'كابتن طارق منصور', email: 'owner4@malabi.app', phone: '01055555555', role: 'owner' },
  { name: 'كابتن هشام عبد العال', email: 'owner5@malabi.app', phone: '01066666666', role: 'owner' },
  { name: 'كابتن مصطفى رجب', email: 'owner6@malabi.app', phone: '01077777777', role: 'owner' },
  { name: 'كابتن عمرو سليمان', email: 'owner7@malabi.app', phone: '01088888888', role: 'owner' },
  { name: 'كابتن سيد الجندي', email: 'owner8@malabi.app', phone: '01099999999', role: 'owner' },
  { name: 'أحمد ديب', email: 'player@malabi.app', phone: '01283865399', role: 'player' },
  { name: 'محمود عبد الله', email: 'player2@malabi.app', phone: '01033333333', role: 'player' }
];

// [owner index, name, area, address, surface, size, price, open, close, phone, description]
const DEMO_PITCHES = [
  [0, 'ملعب النجوم', 'المعادي', 'شارع ٩، المعادي الجديدة', 'نجيل صناعي', 'خماسي', 180, '10:00', '02:00', '01011111111', 'نجيل صناعي جديد وإضاءة ليلية كاملة، غرف تغيير مكيفة وكافيتريا.'],
  [0, 'ملعب الأكاديمية', 'مدينة نصر', 'عباس العقاد، أمام مسجد النور', 'نجيل صناعي', 'سباعي', 260, '09:00', '01:00', '01011111111', 'ملعب سباعي بمواصفات دولية ومدرجات صغيرة.'],
  [0, 'ملعب الرحاب', 'مصر الجديدة', 'شارع الحجاز، مصر الجديدة', 'نجيل صناعي', 'خماسي', 170, '10:00', '02:00', '01011111111', 'قريب من المترو ومواقف سيارات، نجيل صناعي ممتاز.'],
  [0, 'ملعب النخبة', 'الزمالك', 'شارع البرازيل، الزمالك', 'باركيه', 'ثلاثي', 150, '14:00', '01:00', '01011111111', 'ملعب ثلاثي مغطى مناسب للمباريات السريعة والتدريب.'],
  [0, 'ملعب الأهلي الصغير', 'المهندسين', 'شارع جامعة الدول العربية', 'نجيل صناعي', 'خماسي', 200, '10:00', '02:00', '01011111111', 'ملعب خماسي مضاء بالكامل مع غرف تغيير.'],
  [0, 'ملعب الدقي سبورت', 'الدقي', 'شارع التحرير، الدقي', 'أسفلت', 'خماسي', 130, '12:00', '23:00', '01011111111', 'أسفلت ممتاز للتدريب، سعر مناسب ومواقف متاحة.'],
  [0, 'ملعب المقطم', 'المقطم', 'الهضبة الوسطى، المقطم', 'نجيل صناعي', 'خماسي', 140, '11:00', '01:00', '01011111111', 'نجيل صناعي جديد وإضاءة قوية.'],
  [0, 'ملعب الهرم', 'الهرم', 'شارع فيصل، الهرم', 'نجيل صناعي', 'خماسي', 120, '12:00', '02:00', '01011111111', 'ملعب شعبي بحالة كويسة وسعر في المتناول.'],
  [1, 'ملعب الصالحية', 'الزيتون', 'ميدان الصالحية، الزيتون', 'أسفلت', 'خماسي', 110, '12:00', '02:00', '01022222222', 'أسفلت ممتاز للتدريب، سعر مناسب.'],
  [1, 'ملعب المستقبل', '6 أكتوبر', 'الحي المتميز، 6 أكتوبر', 'نجيل صناعي', 'سباعي', 240, '10:00', '02:00', '01022222222', 'ملعب سباعي مع مدرجات وبار.'],
  [1, 'ملعب التجمع', 'التجمع الخامس', 'الحي الأول، التجمع الخامس', 'نجيل صناعي', 'سباعي', 300, '10:00', '01:00', '01022222222', 'أحدث ملعب في المنطقة، نجيل صناعي درجة أولى.'],
  [1, 'ملعب الشيخ زايد', 'الشيخ زايد', 'الحي الأول، الشيخ زايد', 'نجيل صناعي', 'خماسي', 220, '10:00', '02:00', '01022222222', 'خماسي نظيف جدًا وإضاءة ممتازة.'],
  [1, 'ملعب حلوان', 'حلوان', 'شارع منصور، حلوان', 'أسفلت', 'خماسي', 90, '13:00', '23:00', '01022222222', 'أرخص ملعب في المنطقة، مناسب للتدريب اليومي.'],
  [1, 'ملعب شبرا الرياضي', 'شبرا الخيمة', 'شارع ١٥ مايو، شبرا', 'أسفلت', 'خماسي', 100, '12:00', '01:00', '01022222222', 'ملعب شبرا، مساحة كويسة ومواقف.'],
  [1, 'ملعب الإسماعيلية', 'الإسماعيلية', 'شارع الثلاثيني، الإسماعيلية', 'نجيل صناعي', 'خماسي', 130, '11:00', '01:00', '01022222222', 'نجيل صناعي وإضاءة ليلية، قريب من الكورنيش.'],
  [1, 'ملعب التل الكبير', 'التل الكبير', 'شارع المحطة، التل الكبير', 'نجيل صناعي', 'خماسي', 80, '14:00', '23:00', '01022222222', 'ملعب البلد، نجيل صناعي بسيط وسعر رمزي.']
];


// إحداثيات المناطق (لحساب المسافة الحقيقية من مكان المستخدم)
const AREA_COORDS = {
  'المعادي': [29.9602, 31.2569],
  'مدينة نصر': [30.0511, 31.3656],
  'مصر الجديدة': [30.0911, 31.3396],
  'الزمالك': [30.0606, 31.2197],
  'المهندسين': [30.0561, 31.2001],
  'الدقي': [30.0380, 31.2115],
  'المقطم': [30.0130, 31.2930],
  'الهرم': [29.9910, 31.1650],
  'الزيتون': [30.1000, 31.3000],
  '6 أكتوبر': [29.9285, 30.9188],
  'التجمع الخامس': [30.0080, 31.4913],
  'الشيخ زايد': [30.0120, 30.9720],
  'حلوان': [29.8410, 31.3000],
  'شبرا الخيمة': [30.1286, 31.2422],
  'الإسماعيلية': [30.5965, 32.2715],
  'التل الكبير': [30.5450, 31.7890]
};

// [rating, rating_count, lat, lng] لكل ملعب بالترتيب
const PITCH_EXTRA = [
  [4.8, 126, 29.9611, 31.2580],
  [4.6, 88, 30.0520, 31.3661],
  [4.5, 64, 30.0620, 31.2900],
  [4.7, 41, 30.0470, 31.2290],
  [4.4, 73, 30.0557, 31.2008],
  [4.2, 35, 30.0430, 31.2300],
  [4.3, 52, 30.0135, 31.2936],
  [4.1, 29, 29.9905, 31.1655],
  [4.5, 47, 30.1006, 31.3006],
  [4.9, 158, 29.9290, 30.9195],
  [4.8, 112, 30.0086, 31.4920],
  [4.6, 69, 30.0125, 30.9726],
  [4.0, 22, 29.8415, 31.3006],
  [4.2, 31, 30.1291, 31.2428],
  [4.7, 58, 30.5970, 32.2720],
  [4.4, 26, 30.5455, 31.7896]
];

function haversineKm(a, b) {
  const R = 6371;
  const dLat = (b[0] - a[0]) * Math.PI / 180;
  const dLng = (b[1] - a[1]) * Math.PI / 180;
  const la1 = a[0] * Math.PI / 180;
  const la2 = b[0] * Math.PI / 180;
  const h = Math.sin(dLat / 2) ** 2 + Math.cos(la1) * Math.cos(la2) * Math.sin(dLng / 2) ** 2;
  return 2 * R * Math.asin(Math.sqrt(h));
}

module.exports.AREA_COORDS = AREA_COORDS;
module.exports.haversineKm = haversineKm;

function minutesOf(time) {
  return Number(time.slice(0, 2)) * 60 + Number(time.slice(3, 5));
}

function ensureSeed(options) {
  const opts = options || {};
  const created = { users: 0, pitches: 0, slots: 0, bookings: 0 };

  const insertUser = db.prepare(
    'INSERT INTO users (name, email, phone, password_hash, role) VALUES (?,?,?,?,?)'
  );
  const hash = hashPassword(DEMO_PASSWORD);
  const ownerIds = [];

  const run = db.transaction(() => {
    // 1) الحسابات التجريبية: بتتضاف اللي مش موجود بس، ومش بتلمس حسابات المستخدم
    for (const u of DEMO_USERS) {
      const found = db.prepare('SELECT id FROM users WHERE email = ?').get(u.email);
      if (found) {
        if (u.role === 'owner') ownerIds.push(found.id);
      } else {
        const info = insertUser.run(u.name, u.email, u.phone, hash, u.role);
        if (u.role === 'owner') ownerIds.push(Number(info.lastInsertRowid));
        created.users += 1;
      }
    }

    // 2) الملاعب: لو مفيش أي ملعب في الداتابيز
    const pitchCount = db.prepare('SELECT COUNT(*) AS n FROM pitches').get().n;
    if (pitchCount === 0 || opts.force) {
      const insertPitch = db.prepare(
        'INSERT INTO pitches (owner_id, name, area, address, surface, size, price_per_hour, open_time, close_time, phone, description, rating, rating_count, lat, lng) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)'
      );
      const ownerPhones = DEMO_USERS.filter((u) => u.role === 'owner').map((u) => u.phone);
      DEMO_PITCHES.forEach((p, i) => {
        const x = PITCH_EXTRA[i] || [0, 0, null, null];
        const ownerIdx = i % ownerIds.length;
        insertPitch.run(
          ownerIds[ownerIdx], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], ownerPhones[ownerIdx], p[10],
          x[0], x[1], x[2], x[3]
        );
        created.pitches += 1;
      });
    }

    // 3) مواعيد الأسبوع الجاي لكل ملعب
    const insertSlot = db.prepare(
      'INSERT OR IGNORE INTO slots (pitch_id, day, time, duration, price) VALUES (?,?,?,?,?)'
    );
    const pitches = db.prepare('SELECT id, price_per_hour, open_time, close_time FROM pitches').all();
    for (const p of pitches) {
      for (let d = 0; d < 7; d += 1) {
        const day = addDays(todayStr(), d);
        const start = Math.max(minutesOf(p.open_time), 16 * 60);
        let end = minutesOf(p.close_time);
        if (end <= start) end = 24 * 60;
        if (end > 24 * 60) end = 24 * 60;
        for (let m = start; m + 60 <= end; m += 60) {
          const hh = String(Math.floor((m % (24 * 60)) / 60)).padStart(2, '0');
          const info = insertSlot.run(p.id, day, hh + ':00', 60, p.price_per_hour);
          if (info.changes === 1) created.slots += 1;
        }
      }
    }

    // 4) حجوزات تجريبية: من 2 لـ12 حجز لكل ملعب على مدار الأسبوع
    const bookingCount = db.prepare('SELECT COUNT(*) AS n FROM bookings').get().n;
    if (bookingCount === 0) {
      const players = db.prepare("SELECT id FROM users WHERE role = 'player' ORDER BY id").all();
      const allPitches = db.prepare('SELECT id, price_per_hour FROM pitches ORDER BY id').all();
      const slotStmt = db.prepare(
        "SELECT id, pitch_id, price, day, time FROM slots WHERE pitch_id = ? AND status = 'open' ORDER BY day, time"
      );
      const addBooking = db.prepare(
        "INSERT INTO bookings (slot_id, pitch_id, player_id, price, status) VALUES (?,?,?,?, 'confirmed')"
      );
      const markBooked = db.prepare("UPDATE slots SET status = 'booked' WHERE id = ?");
      let k = 0;
      allPitches.forEach((p, pi) => {
        if (players.length === 0) return;
        const wanted = 2 + (pi % 11);
        const slots = slotStmt.all(p.id);
        const step = Math.max(1, Math.floor(slots.length / wanted));
        for (let n = 0; n < wanted && n * step < slots.length; n += 1) {
          const slot = slots[n * step];
          try {
            addBooking.run(slot.id, p.id, players[k % players.length].id, slot.price);
            markBooked.run(slot.id);
            created.bookings += 1;
            k += 1;
          } catch (e) {
            // الموعد محجوز بالفعل
          }
        }
      });
    }
  });

  run();
  return created;
}

module.exports.ensureSeed = ensureSeed;
module.exports.DEMO_PASSWORD = DEMO_PASSWORD;
module.exports.DEMO_PITCHES = DEMO_PITCHES;
module.exports.DEMO_USERS = DEMO_USERS;
