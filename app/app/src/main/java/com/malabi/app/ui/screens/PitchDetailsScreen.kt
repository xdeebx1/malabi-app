package com.malabi.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.malabi.app.data.Api
import com.malabi.app.data.PitchDetails
import com.malabi.app.data.Session
import com.malabi.app.data.Slot
import com.malabi.app.ui.components.BookingDialog
import com.malabi.app.ui.components.ErrorBanner
import com.malabi.app.ui.components.InfoPill
import com.malabi.app.ui.components.LoadingBox
import com.malabi.app.ui.components.distanceText
import com.malabi.app.ui.components.ratingText
import com.malabi.app.ui.components.shortTime
import com.malabi.app.ui.dayLabel
import com.malabi.app.ui.money
import com.malabi.app.ui.pluralAr
import com.malabi.app.ui.nextDays
import com.malabi.app.ui.pitchPhotoRes
import com.malabi.app.ui.prettyDate
import com.malabi.app.ui.theme.Glass
import com.malabi.app.ui.theme.MalabiFont
import com.malabi.app.ui.theme.MalabiGreen
import com.malabi.app.ui.theme.MalabiInk
import com.malabi.app.ui.theme.MalabiLime
import com.malabi.app.ui.theme.MalabiLine
import com.malabi.app.ui.theme.MalabiMuted
import com.malabi.app.ui.theme.MalabiPaper
import com.malabi.app.ui.theme.glassCircle
import com.malabi.app.ui.theme.glassPill
import com.malabi.app.ui.twelveHour
import kotlinx.coroutines.launch

@Composable
fun PitchDetailsScreen(pitchId: Int, onBack: () -> Unit) {
    var details by remember { mutableStateOf<PitchDetails?>(null) }
    var day by remember { mutableStateOf(nextDays(1).first()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var reloadKey by remember { mutableStateOf(0) }
    var selected by remember { mutableStateOf<Slot?>(null) }
    var showConfirm by remember { mutableStateOf(false) }
    var booking by remember { mutableStateOf(false) }
    var bookingError by remember { mutableStateOf("") }
    var doneMessage by remember { mutableStateOf("") }
    var favorite by remember { mutableStateOf(false) }
    var payment by remember { mutableStateOf("cash") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(pitchId, day, reloadKey) {
        loading = true
        error = ""
        try {
            details = Api.pitchDetails(pitchId, day, Session.userLat, Session.userLng)
        } catch (e: Exception) {
            error = e.message ?: "مش قادر أجيب تفاصيل الملعب"
        } finally {
            loading = false
        }
    }

    LaunchedEffect(pitchId) {
        if (Session.isLoggedIn) {
            favorite = try { Api.favorites().contains(pitchId) } catch (e: Exception) { false }
        }
    }

    val pitch = details?.pitch

    Box(modifier = Modifier.fillMaxSize().background(MalabiPaper)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // صورة الملعب + أزرار زجاجية
            Box {
                Image(
                    painter = painterResource(id = pitchPhotoRes(pitch?.photo ?: "")),
                    contentDescription = pitch?.name ?: "ملعب",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(225.dp)
                )
                Box(
                    modifier = Modifier
                        .padding(14.dp)
                        .size(38.dp)
                        .glassCircle()
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(14.dp)
                        .size(38.dp)
                        .glassCircle()
                        .clickable {
                            favorite = !favorite
                            if (Session.isLoggedIn) {
                                scope.launch {
                                    try {
                                        favorite = Api.toggleFavorite(pitchId)
                                    } catch (e: Exception) {
                                        favorite = !favorite
                                    }
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "المفضلة",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                // بادج الإتاحة
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 44.dp)
                        .glassPill()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (pitch?.openNow == true) {
                            "مفتوح لحد " + shortTime(pitch.closeTime)
                        } else {
                            "مقفول دلوقتي · يفتح " + shortTime(pitch?.openTime ?: "10:00")
                        },
                        fontSize = 11.sp,
                        fontFamily = MalabiFont,
                        fontWeight = FontWeight.Bold,
                        color = Glass.onGlass
                    )
                }
            }

            Column(modifier = Modifier.offset(y = (-26).dp)) {
                // كارت البيانات
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(22.dp))
                        .border(1.dp, MalabiLine, RoundedCornerShape(22.dp))
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = pitch?.name ?: " ",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = MalabiFont,
                            color = MalabiGreen,
                            modifier = Modifier.weight(1f)
                        )
                        if ((pitch?.rating ?: 0.0) > 0.0) {
                            Text(
                                text = "★",
                                fontSize = 12.sp,
                                color = MalabiGreen,
                                modifier = Modifier.padding(end = 3.dp)
                            )
                            Text(
                                text = ratingText(pitch?.rating ?: 0.0),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = MalabiFont,
                                color = MalabiGreen
                            )
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = listOfNotNull(
                            pitch?.area,
                            if (pitch?.distanceKm != null) distanceText(pitch.distanceKm!!) else null,
                            pitch?.size
                        ).filter { it.isNotBlank() }.joinToString(" · "),
                        fontSize = 12.sp,
                        fontFamily = MalabiFont,
                        color = MalabiMuted
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        if (pitch != null) {
                            InfoPill(text = pitch.surface)
                            InfoPill(text = pitch.size)
                            InfoPill(text = money(pitch.pricePerHour) + " / ساعة")
                        }
                    }
                    if (!pitch?.description.isNullOrBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = pitch?.description ?: "",
                            fontSize = 12.sp,
                            fontFamily = MalabiFont,
                            color = MalabiMuted
                        )
                    }
                }

                // معلومات الملعب (بيانات حقيقية من السيرفر)
                if (pitch != null) {
                    Spacer(Modifier.height(22.dp))
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(20.dp))
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = "معلومات الملعب",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = MalabiFont,
                            color = MalabiGreen
                        )
                        Spacer(Modifier.height(10.dp))
                        InfoRow("العنوان", pitch!!.address)
                        InfoRow("أوقات العمل", shortTime(pitch!!.openTime) + " - " + shortTime(pitch!!.closeTime))
                        InfoRow(
                            "التقييم",
                            ratingText(pitch!!.rating) + " من 5 · " +
                                pluralAr(pitch!!.ratingCount, "تقييم", "تقييمين", "تقييمات", "تقييم")
                        )
                        InfoRow("رسوم الخدمة", money(details!!.serviceFee))
                        InfoRow("صاحب الملعب", pitch!!.ownerName)
                    }
                }

                // المواعيد
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "المواعيد المتاحة",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = MalabiFont,
                        color = MalabiGreen,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = prettyDate(day),
                        fontSize = 11.sp,
                        fontFamily = MalabiFont,
                        color = MalabiMuted
                    )
                }

                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(nextDays(14)) { d ->
                        val isSelected = d == day
                        Box(
                            modifier = Modifier
                                .background(
                                    if (isSelected) MalabiGreen else Color.White,
                                    RoundedCornerShape(50)
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) MalabiGreen else MalabiLine,
                                    RoundedCornerShape(50)
                                )
                                .clickable {
                                    day = d
                                    selected = null
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = dayLabel(d),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = MalabiFont,
                                color = if (isSelected) Color.White else MalabiGreen
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                when {
                    loading -> LoadingBox()
                    error.isNotBlank() -> Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        ErrorBanner(error) { reloadKey += 1 }
                    }
                    details == null || details!!.slots.isEmpty() -> Text(
                        text = "مفيش مواعيد متاحة في اليوم ده، جرّب يوم تاني.",
                        fontSize = 13.sp,
                        fontFamily = MalabiFont,
                        color = MalabiMuted,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    else -> {
                        val slots = details!!.slots
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (row in slots.chunked(3)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    for (slot in row) {
                                        SlotCell(
                                            slot = slot,
                                            selected = selected?.id == slot.id,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                selected = slot
                                                bookingError = ""
                                            }
                                        )
                                    }
                                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(128.dp))
            }
        }

        // الشريط السفلي الزجاجي
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Glass.barBg, RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                .border(1.dp, Glass.barBorder, RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.padding(end = 14.dp)) {
                Text(
                    text = "السعر",
                    fontSize = 11.sp,
                    fontFamily = MalabiFont,
                    color = Glass.onGlassMuted
                )
                Text(
                    text = money(selected?.price ?: (pitch?.pricePerHour ?: 0)),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = MalabiFont,
                    color = Glass.onGlass
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .background(
                        if (selected != null) MalabiLime else MalabiPaper,
                        RoundedCornerShape(16.dp)
                    )
                    .clickable(enabled = selected != null) { showConfirm = true },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (selected != null) "احجز " + shortTime(selected!!.time) else "اختار موعد",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = MalabiFont,
                    color = MalabiGreen
                )
            }
        }
    }

    val slot = selected
    if (showConfirm && slot != null) {
        BookingDialog(
            pitchName = pitch?.name ?: "",
            area = pitch?.area ?: "",
            day = day,
            slot = slot,
            serviceFee = details?.serviceFee ?: 10,
            paymentMethod = payment,
            onPaymentChange = { payment = it },
            booking = booking,
            error = bookingError,
            onDismiss = { showConfirm = false },
            onConfirm = {
                scope.launch {
                    booking = true
                    bookingError = ""
                    try {
                        Api.book(slot.id, "", payment)
                        showConfirm = false
                        selected = null
                        reloadKey += 1
                        doneMessage = "تم حجز الملعب " + twelveHour(slot.time)
                    } catch (e: Exception) {
                        bookingError = e.message ?: "الحجز مكنش موفق"
                    } finally {
                        booking = false
                    }
                }
            }
        )
    }

    if (doneMessage.isNotBlank()) {
        BookingSuccessDialog(message = doneMessage, onDismiss = { doneMessage = "" })
    }
}

@Composable
fun BookingSuccessDialog(message: String, onDismiss: () -> Unit) {
    androidx.compose.ui.window.Dialog(onDismissRequest = { onDismiss() }) {
        BookingSuccessCard(message = message, onDismiss = onDismiss)
    }
}

/** محتوى رسالة نجاح الحجز، منفصل عن الـDialog عشان يترندر ويتعرض لوحده. */
@Composable
fun BookingSuccessCard(message: String, onDismiss: () -> Unit) {
    run {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(22.dp))
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(MalabiLime, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✓",
                        fontSize = 26.sp,
                        color = MalabiGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "تم الحجز",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = MalabiFont,
                    color = MalabiGreen
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = message,
                    fontSize = 13.sp,
                    fontFamily = MalabiFont,
                    color = MalabiMuted
                )
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(MalabiLime, RoundedCornerShape(14.dp))
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "تمام",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = MalabiFont,
                        color = MalabiGreen
                    )
                }
            }
        }
}

@Composable
private fun SlotCell(
    slot: Slot,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val available = slot.status == "open"
    val bg = when {
        selected -> MalabiGreen
        available -> Color.White
        else -> Color(0xFFF0F3EE)
    }
    val borderColor = if (selected) MalabiGreen else MalabiLine
    val textColor = when {
        selected -> Color.White
        available -> MalabiInk
        else -> Color(0xFFB4BEB6)
    }
    Box(
        modifier = modifier
            .height(46.dp)
            .background(bg, RoundedCornerShape(14.dp))
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(enabled = available) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = shortTime(slot.time),
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontFamily = MalabiFont,
            color = textColor,
            textDecoration = if (!available) TextDecoration.LineThrough else null
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontFamily = MalabiFont,
            color = MalabiMuted
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = MalabiFont,
            color = MalabiGreen
        )
    }
}
