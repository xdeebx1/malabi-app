package com.malabi.app.data

import org.json.JSONObject

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String,
    val role: String
) {
    val roleLabel: String
        get() = when (role) {
            "owner" -> "صاحب ملعب"
            "admin" -> "أدمن"
            else -> "لاعب"
        }

    companion object {
        fun from(j: JSONObject) = User(
            id = j.optInt("id"),
            name = j.optString("name"),
            email = j.optString("email"),
            phone = j.optString("phone"),
            role = j.optString("role", "player")
        )
    }
}

data class Pitch(
    val id: Int,
    val name: String,
    val area: String,
    val address: String,
    val surface: String,
    val size: String,
    val pricePerHour: Int,
    val openTime: String,
    val closeTime: String,
    val phone: String,
    val description: String,
    val ownerName: String,
    val openSlots: Int,
    val photo: String,
    val nextDay: String,
    val nextTime: String,
    val rating: Double,
    val ratingCount: Int,
    val distanceKm: Double?,
    val openNow: Boolean
) {
    companion object {
        fun from(j: JSONObject) = Pitch(
            id = j.optInt("id"),
            name = j.optString("name"),
            area = j.optString("area"),
            address = j.optString("address"),
            surface = j.optString("surface"),
            size = j.optString("size"),
            pricePerHour = j.optInt("pricePerHour"),
            openTime = j.optString("openTime"),
            closeTime = j.optString("closeTime"),
            phone = j.optString("phone"),
            description = j.optString("description"),
            ownerName = j.optString("ownerName"),
            openSlots = j.optInt("openSlots"),
            photo = j.optString("photo"),
            nextDay = j.optString("nextDay"),
            nextTime = j.optString("nextTime"),
            rating = j.optDouble("rating", 0.0),
            ratingCount = j.optInt("ratingCount"),
            distanceKm = if (j.isNull("distanceKm")) null else j.optDouble("distanceKm"),
            openNow = j.optBoolean("openNow", false)
        )
    }
}

data class Slot(
    val id: Int,
    val day: String,
    val time: String,
    val duration: Int,
    val price: Int,
    val status: String
) {
    val isOpen: Boolean get() = status == "open"

    companion object {
        fun from(j: JSONObject) = Slot(
            id = j.optInt("id"),
            day = j.optString("day"),
            time = j.optString("time"),
            duration = j.optInt("duration", 60),
            price = j.optInt("price"),
            status = j.optString("status", "open")
        )
    }
}

data class Area(val name: String, val lat: Double?, val lng: Double?) {
    companion object {
        fun from(j: JSONObject) = Area(
            name = j.optString("area"),
            lat = if (j.isNull("lat")) null else j.optDouble("lat"),
            lng = if (j.isNull("lng")) null else j.optDouble("lng")
        )
    }
}

data class PitchDetails(
    val pitch: Pitch,
    val day: String,
    val slots: List<Slot>,
    val serviceFee: Int
)

data class Booking(
    val id: Int,
    val slotId: Int,
    val pitchName: String,
    val area: String,
    val address: String,
    val day: String,
    val time: String,
    val duration: Int,
    val price: Int,
    val serviceFee: Int,
    val total: Int,
    val paymentMethod: String,
    val status: String,
    val note: String
) {
    companion object {
        fun from(j: JSONObject) = Booking(
            id = j.optInt("id"),
            slotId = j.optInt("slotId"),
            pitchName = j.optString("pitchName"),
            area = j.optString("area"),
            address = j.optString("address"),
            day = j.optString("day"),
            time = j.optString("time"),
            duration = j.optInt("duration", 60),
            price = j.optInt("price"),
            serviceFee = j.optInt("serviceFee"),
            total = j.optInt("total", j.optInt("price")),
            paymentMethod = j.optString("paymentMethod", "cash"),
            status = j.optString("status"),
            note = j.optString("note")
        )
    }
}

data class OwnerPitch(
    val id: Int,
    val name: String,
    val area: String,
    val pricePerHour: Int,
    val openSlots: Int,
    val bookedSlots: Int,
    val isActive: Boolean
) {
    companion object {
        fun from(j: JSONObject) = OwnerPitch(
            id = j.optInt("id"),
            name = j.optString("name"),
            area = j.optString("area"),
            pricePerHour = j.optInt("pricePerHour"),
            openSlots = j.optInt("openSlots"),
            bookedSlots = j.optInt("bookedSlots"),
            isActive = j.optBoolean("isActive", true)
        )
    }
}

data class OwnerBooking(
    val id: Int,
    val pitchName: String,
    val day: String,
    val time: String,
    val price: Int,
    val status: String,
    val playerName: String,
    val playerPhone: String,
    val note: String
) {
    companion object {
        fun from(j: JSONObject) = OwnerBooking(
            id = j.optInt("id"),
            pitchName = j.optString("pitchName"),
            day = j.optString("day"),
            time = j.optString("time"),
            price = j.optInt("price"),
            status = j.optString("status"),
            playerName = j.optString("playerName"),
            playerPhone = j.optString("playerPhone"),
            note = j.optString("note")
        )
    }
}

data class OwnerSummary(val pitches: Int, val todayBookings: Int, val income: Int)

data class AdminOverview(
    val users: Int,
    val players: Int,
    val owners: Int,
    val pitches: Int,
    val bookings: Int,
    val todayBookings: Int,
    val revenue: Int
)

data class AdminUser(
    val id: Int,
    val name: String,
    val email: String,
    val role: String,
    val isActive: Boolean
) {
    companion object {
        fun from(j: JSONObject) = AdminUser(
            id = j.optInt("id"),
            name = j.optString("name"),
            email = j.optString("email"),
            role = j.optString("role"),
            isActive = j.optBoolean("isActive", true)
        )
    }
}

data class AdminPitch(
    val id: Int,
    val name: String,
    val area: String,
    val ownerName: String,
    val pricePerHour: Int,
    val isActive: Boolean,
    val bookings: Int
) {
    companion object {
        fun from(j: JSONObject) = AdminPitch(
            id = j.optInt("id"),
            name = j.optString("name"),
            area = j.optString("area"),
            ownerName = j.optString("ownerName"),
            pricePerHour = j.optInt("pricePerHour"),
            isActive = j.optBoolean("isActive", true),
            bookings = j.optInt("bookings")
        )
    }
}
