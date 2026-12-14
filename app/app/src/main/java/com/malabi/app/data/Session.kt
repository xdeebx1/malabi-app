package com.malabi.app.data

import android.content.Context
import android.content.SharedPreferences

/**
 * تخزين محلي: لينك السيرفر + التوكن + بيانات المستخدم.
 * اللينك بيتحفظ هنا عشان التطبيق يفتح على طول على نفس السيرفر.
 */
object Session {
    private const val PREFS = "malabi_prefs"
    const val DEFAULT_URL = "http://10.0.2.2:4000"

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = p
        Api.baseUrl = p.getString("server_url", DEFAULT_URL) ?: DEFAULT_URL
    }

    var serverUrl: String
        get() = prefs?.getString("server_url", DEFAULT_URL) ?: DEFAULT_URL
        set(value) {
            val clean = value.trim().trimEnd('/')
            prefs?.edit()?.putString("server_url", clean)?.apply()
            Api.baseUrl = clean
        }

    var token: String?
        get() = prefs?.getString("token", null)
        set(value) {
            prefs?.edit()?.putString("token", value)?.apply()
        }

    var userId: Int
        get() = prefs?.getInt("user_id", 0) ?: 0
        set(value) { prefs?.edit()?.putInt("user_id", value)?.apply() }

    var userName: String
        get() = prefs?.getString("user_name", "") ?: ""
        set(value) { prefs?.edit()?.putString("user_name", value)?.apply() }

    var userEmail: String
        get() = prefs?.getString("user_email", "") ?: ""
        set(value) { prefs?.edit()?.putString("user_email", value)?.apply() }

    var userPhone: String
        get() = prefs?.getString("user_phone", "") ?: ""
        set(value) { prefs?.edit()?.putString("user_phone", value)?.apply() }

    var userRole: String
        get() = prefs?.getString("user_role", "player") ?: "player"
        set(value) { prefs?.edit()?.putString("user_role", value)?.apply() }

    // مكان المستخدم (افتراضيًا وسط القاهرة، وبيتغير لما يختار منطقة)
    var userLat: Double
        get() = prefs?.getString("user_lat", "30.0444")?.toDoubleOrNull() ?: 30.0444
        set(value) { prefs?.edit()?.putString("user_lat", value.toString())?.apply() }

    var userLng: Double
        get() = prefs?.getString("user_lng", "31.2357")?.toDoubleOrNull() ?: 31.2357
        set(value) { prefs?.edit()?.putString("user_lng", value.toString())?.apply() }

    var userArea: String
        get() = prefs?.getString("user_area", "القاهرة") ?: "القاهرة"
        set(value) { prefs?.edit()?.putString("user_area", value)?.apply() }

    val isLoggedIn: Boolean get() = !token.isNullOrBlank()

    fun currentUser(): User = User(userId, userName, userEmail, userPhone, userRole)

    fun save(authToken: String, user: User) {
        token = authToken
        userId = user.id
        userName = user.name
        userEmail = user.email
        userPhone = user.phone
        userRole = user.role
    }

    fun clear() {
        token = null
        userId = 0
        userName = ""
        userEmail = ""
        userPhone = ""
        userRole = "player"
    }
}
