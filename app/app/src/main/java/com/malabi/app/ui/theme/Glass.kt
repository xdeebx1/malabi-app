package com.malabi.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * نظام الزجاج الأخضر (tinted glass):
 * أخضر التطبيق بشفافية + حدود فاتحة رفيعة + حواف موحّدة.
 * بيستخدم على الصور والبادجات والشرايط والشريط السفلي وهيدر الشيتات.
 * النص دايمًا فاتح (كريمي/أبيض) عشان يبان على أي صورة.
 */
object Glass {
    /** دايرة على الصورة (رجوع / مفضلة / مشاركة) */
    val circleBg = Color(0xB3083C24)
    val circleBorder = Color(0x59FFFFFF)

    /** بادج على الصورة (متاح 7 م / مفتوح لحد 12 م) */
    val pillBg = Color(0xB3083C24)
    val pillBorder = Color(0x4DFFFFFF)

    /** شرايط الفلترة */
    val chipBg = Color(0x8C083C24)
    val chipBorder = Color(0x40FFFFFF)

    /** الشريط السفلي في شاشة التفاصيل */
    val barBg = Color(0xFF07351F)
    val barBorder = Color(0x33FFFFFF)

    /** هيدر الشيتات */
    val sheetHeaderBg = Color(0xFF083C24)

    /** لون النص على الزجاج */
    val onGlass = Color(0xFFF7F5EE)
    val onGlassMuted = Color(0xFFC6D8CC)

    val radiusPill = 999.dp
    val radiusCard = 22.dp
}

val GlassCircleShape = CircleShape
val GlassPillShape = RoundedCornerShape(Glass.radiusPill)

fun Modifier.glassCircle(): Modifier = this
    .background(Glass.circleBg, GlassCircleShape)
    .border(1.dp, Glass.circleBorder, GlassCircleShape)

fun Modifier.glassPill(): Modifier = this
    .background(Glass.pillBg, GlassPillShape)
    .border(1.dp, Glass.pillBorder, GlassPillShape)

fun Modifier.glassChip(): Modifier = this
    .background(Glass.chipBg, GlassPillShape)
    .border(1.dp, Glass.chipBorder, GlassPillShape)
