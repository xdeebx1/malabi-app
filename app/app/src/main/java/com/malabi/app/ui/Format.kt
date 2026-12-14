package com.malabi.app.ui

import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val weekdays = listOf("الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت", "الأحد")
private val months = listOf(
    "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
    "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
)

fun nextDays(count: Int): List<String> {
    val today = LocalDate.now()
    return (0 until count).map { today.plusDays(it.toLong()).toString() }
}

/** اسم اليوم بشكل مفهوم: اليوم / بكرة / الجمعة 12 */
fun dayLabel(day: String): String {
    val d = try {
        LocalDate.parse(day)
    } catch (e: Exception) {
        return day
    }
    val today = LocalDate.now()
    return when (d) {
        today -> "اليوم"
        today.plusDays(1) -> "بكرة"
        else -> weekdays[d.dayOfWeek.value - 1] + " " + d.dayOfMonth
    }
}

fun shortDate(day: String): String {
    return try {
        val d = LocalDate.parse(day)
        d.dayOfMonth.toString() + " " + months[d.monthValue - 1]
    } catch (e: Exception) {
        day
    }
}

fun prettyDate(day: String): String {
    return try {
        val d = LocalDate.parse(day)
        weekdays[d.dayOfWeek.value - 1] + " " + d.dayOfMonth + " " + months[d.monthValue - 1]
    } catch (e: Exception) {
        day
    }
}

fun money(v: Int): String = "$v ج.م"

fun statusLabel(status: String): String = when (status) {
    "confirmed" -> "محجوز"
    "played" -> "اتلعب"
    "cancelled" -> "ملغي"
    "booked" -> "محجوز"
    "open" -> "متاح"
    else -> status
}

fun twelveHour(time: String): String {
    return try {
        val h = time.substring(0, 2).toInt()
        val m = time.substring(3, 5)
        val suffix = if (h < 12) "ص" else "م"
        val hour = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        "$hour:$m $suffix"
    } catch (e: Exception) {
        time
    }
}

fun dateForHeader(): String {
    val d = LocalDate.now()
    return weekdays[d.dayOfWeek.value - 1] + " " + d.dayOfMonth + " " + months[d.monthValue - 1]
}

fun todayIso(): String = LocalDate.now().format(DateTimeFormatter.ISO_DATE)

/**
 * جمع عربي بسيط: 1 مفرد، 2 مثنى، 3-10 جمع، 11+ مفرد.
 * مثال: pluralAr(6, "حجز", "حجزين", "حجوزات", "حجز") = "6 حجوزات"
 */
fun pluralAr(n: Int, one: String, two: String, few: String, many: String): String {
    val word = when {
        n == 1 -> one
        n == 2 -> two
        n in 3..10 -> few
        else -> many
    }
    return "$n $word"
}
