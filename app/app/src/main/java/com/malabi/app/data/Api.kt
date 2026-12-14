package com.malabi.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** خطأ جاي من السيرفر أو من الشبكة، والرسالة جاهزة تتعرض للمستخدم */
class ApiException(message: String, val status: Int = 0) : Exception(message)

object Api {

    var baseUrl: String = Session.DEFAULT_URL

    private fun enc(v: String): String = URLEncoder.encode(v, "UTF-8")

    private suspend fun call(
        method: String,
        path: String,
        body: JSONObject? = null,
        auth: Boolean = true
    ): JSONObject = withContext(Dispatchers.IO) {
        val url = URL(baseUrl.trim().trimEnd('/') + path)
        val conn = url.openConnection() as HttpURLConnection
        try {
            conn.requestMethod = method
            conn.connectTimeout = 15000
            conn.readTimeout = 20000
            conn.setRequestProperty("Accept", "application/json")
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            if (auth) {
                val token = Session.token
                if (!token.isNullOrBlank()) conn.setRequestProperty("Authorization", "Bearer $token")
            }
            if (body != null) {
                conn.doOutput = true
                conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use(BufferedReader::readText).orEmpty()
            if (code !in 200..299) {
                val msg = try {
                    JSONObject(text).optString("error")
                } catch (e: Exception) {
                    ""
                }
                throw ApiException(
                    if (msg.isBlank()) "حصل خطأ من السيرفر ($code)" else msg,
                    code
                )
            }
            if (text.isBlank()) JSONObject() else JSONObject(text)
        } catch (e: ApiException) {
            throw e
        } catch (e: Exception) {
            throw ApiException("مش قادر أوصل للسيرفر. اتأكد من اللينك إن السيرفر شغال.", 0)
        } finally {
            conn.disconnect()
        }
    }

    /** اختبار الاتصال بالسيرفر قبل الحفظ */
    suspend fun ping(base: String): String = withContext(Dispatchers.IO) {
        val clean = base.trim().trimEnd('/')
        val conn = URL("$clean/health").openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            val code = conn.responseCode
            val text = (if (code in 200..299) conn.inputStream else conn.errorStream)
                ?.bufferedReader()?.use(BufferedReader::readText).orEmpty()
            if (code !in 200..299) throw ApiException("السيرفر رد بكود $code", code)
            val json = JSONObject(text)
            "تم الاتصال بـ ${json.optString("app", "السيرفر")} ${json.optString("version", "")}".trim()
        } catch (e: ApiException) {
            throw e
        } catch (e: Exception) {
            throw ApiException("مش قادر أوصل للينك ده. اتأكد إن السيرفر شغال واللينك صح.", 0)
        } finally {
            conn.disconnect()
        }
    }

    // ===== الحساب =====
    suspend fun login(email: String, password: String): Pair<String, User> {
        val body = JSONObject().put("email", email).put("password", password)
        val res = call("POST", "/api/auth/login", body, auth = false)
        return res.getString("token") to User.from(res.getJSONObject("user"))
    }

    suspend fun register(
        name: String,
        email: String,
        phone: String,
        password: String,
        role: String
    ): Pair<String, User> {
        val body = JSONObject()
            .put("name", name)
            .put("email", email)
            .put("phone", phone)
            .put("password", password)
            .put("role", role)
        val res = call("POST", "/api/auth/register", body, auth = false)
        return res.getString("token") to User.from(res.getJSONObject("user"))
    }

    // ===== الملاعب =====
    suspend fun pitches(q: String, area: String, lat: Double?, lng: Double?): List<Pitch> {
        var path = "/api/pitches?"
        if (q.isNotBlank()) path += "q=${enc(q)}&"
        if (area.isNotBlank()) path += "area=${enc(area)}&"
        if (lat != null && lng != null) path += "lat=$lat&lng=$lng&"
        val res = call("GET", path, auth = false)
        return res.getJSONArray("pitches").mapObjects { Pitch.from(it) }
    }

    suspend fun areas(): List<Area> {
        val res = call("GET", "/api/pitches/areas", auth = false)
        return res.getJSONArray("areas").mapObjects { Area.from(it) }
    }

    suspend fun pitchDetails(id: Int, day: String?, lat: Double?, lng: Double?): PitchDetails {
        var path = "/api/pitches/$id?"
        if (!day.isNullOrBlank()) path += "day=$day&"
        if (lat != null && lng != null) path += "lat=$lat&lng=$lng&"
        val res = call("GET", path, auth = false)
        return PitchDetails(
            pitch = Pitch.from(res.getJSONObject("pitch")),
            day = res.optString("day"),
            slots = res.getJSONArray("slots").mapObjects { Slot.from(it) },
            serviceFee = res.optInt("serviceFee", 10)
        )
    }

    // ===== المفضلة =====
    suspend fun favorites(): List<Int> {
        val res = call("GET", "/api/favorites")
        val arr = res.getJSONArray("pitchIds")
        return (0 until arr.length()).map { arr.getInt(it) }
    }

    suspend fun toggleFavorite(pitchId: Int): Boolean {
        return call("POST", "/api/favorites/$pitchId", JSONObject()).optBoolean("favorite")
    }

    // ===== الحجوزات =====
    suspend fun book(slotId: Int, note: String, paymentMethod: String): Booking {
        val body = JSONObject()
            .put("slotId", slotId)
            .put("note", note)
            .put("paymentMethod", paymentMethod)
        val res = call("POST", "/api/bookings", body)
        return Booking.from(res.getJSONObject("booking"))
    }

    suspend fun myBookings(): List<Booking> {
        val res = call("GET", "/api/bookings/my")
        return res.getJSONArray("bookings").mapObjects { Booking.from(it) }
    }

    suspend fun cancelBooking(id: Int) {
        call("POST", "/api/bookings/$id/cancel", JSONObject())
    }

    // ===== صاحب الملعب =====
    suspend fun ownerPitches(): List<OwnerPitch> {
        val res = call("GET", "/api/owner/pitches")
        return res.getJSONArray("pitches").mapObjects { OwnerPitch.from(it) }
    }

    suspend fun ownerSummary(): OwnerSummary {
        val res = call("GET", "/api/owner/summary")
        return OwnerSummary(
            pitches = res.optInt("pitches"),
            todayBookings = res.optInt("todayBookings"),
            income = res.optInt("income")
        )
    }

    suspend fun addPitch(
        name: String,
        area: String,
        address: String,
        pricePerHour: Int,
        surface: String,
        size: String,
        phone: String,
        openTime: String,
        closeTime: String,
        description: String
    ): Int {
        val body = JSONObject()
            .put("name", name)
            .put("area", area)
            .put("address", address)
            .put("pricePerHour", pricePerHour)
            .put("surface", surface)
            .put("size", size)
            .put("phone", phone)
            .put("openTime", openTime)
            .put("closeTime", closeTime)
            .put("description", description)
        return call("POST", "/api/owner/pitches", body).optInt("id")
    }

    suspend fun generateSlots(pitchId: Int, day: String, from: String, to: String, duration: Int): Int {
        val body = JSONObject()
            .put("day", day)
            .put("from", from)
            .put("to", to)
            .put("duration", duration)
        return call("POST", "/api/owner/pitches/$pitchId/slots", body).optInt("created")
    }

    suspend fun deleteSlot(slotId: Int) {
        call("DELETE", "/api/owner/slots/$slotId")
    }

    suspend fun ownerBookings(day: String?): List<OwnerBooking> {
        val path = if (day.isNullOrBlank()) "/api/owner/bookings" else "/api/owner/bookings?day=$day"
        val res = call("GET", path)
        return res.getJSONArray("bookings").mapObjects { OwnerBooking.from(it) }
    }

    suspend fun setBookingStatus(bookingId: Int, status: String) {
        call("POST", "/api/owner/bookings/$bookingId/status", JSONObject().put("status", status))
    }

    // ===== الأدمن =====
    suspend fun adminOverview(): AdminOverview {
        val res = call("GET", "/api/admin/overview")
        return AdminOverview(
            users = res.optInt("users"),
            players = res.optInt("players"),
            owners = res.optInt("owners"),
            pitches = res.optInt("pitches"),
            bookings = res.optInt("bookings"),
            todayBookings = res.optInt("todayBookings"),
            revenue = res.optInt("revenue")
        )
    }

    suspend fun adminUsers(): List<AdminUser> {
        val res = call("GET", "/api/admin/users")
        return res.getJSONArray("users").mapObjects { AdminUser.from(it) }
    }

    suspend fun adminToggleUser(id: Int) {
        call("POST", "/api/admin/users/$id/toggle", JSONObject())
    }

    suspend fun adminPitches(): List<AdminPitch> {
        val res = call("GET", "/api/admin/pitches")
        return res.getJSONArray("pitches").mapObjects { AdminPitch.from(it) }
    }

    suspend fun adminTogglePitch(id: Int) {
        call("POST", "/api/admin/pitches/$id/toggle", JSONObject())
    }
}

/** مساعدة صغيرة لتحويل JSONArray لقايمة */
inline fun <T> JSONArray.mapObjects(transform: (JSONObject) -> T): List<T> {
    val list = ArrayList<T>(length())
    for (i in 0 until length()) {
        list.add(transform(getJSONObject(i)))
    }
    return list
}
