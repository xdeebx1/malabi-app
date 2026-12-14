package com.malabi.app.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.malabi.app.data.Api
import com.malabi.app.data.Booking
import com.malabi.app.ui.components.EmptyState
import com.malabi.app.ui.components.ErrorBanner
import com.malabi.app.ui.components.LoadingBox
import com.malabi.app.ui.components.ScreenHeader
import com.malabi.app.ui.components.StatusChip
import com.malabi.app.ui.money
import com.malabi.app.ui.pluralAr
import com.malabi.app.ui.prettyDate
import com.malabi.app.ui.theme.MalabiFont
import com.malabi.app.ui.theme.MalabiGreen
import com.malabi.app.ui.theme.MalabiLine
import com.malabi.app.ui.theme.MalabiMuted
import com.malabi.app.ui.theme.MalabiPaper
import com.malabi.app.ui.theme.MalabiRed
import com.malabi.app.ui.twelveHour
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun MyBookingsScreen() {
    var bookings by remember { mutableStateOf<List<Booking>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var reloadKey by remember { mutableStateOf(0) }
    var actionError by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(reloadKey) {
        loading = true
        error = ""
        try {
            bookings = Api.myBookings()
        } catch (e: Exception) {
            error = e.message ?: "مش قادر أجيب حجوزاتك"
        } finally {
            loading = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MalabiPaper)) {
        ScreenHeader(
            title = "حجوزاتي",
            subtitle = if (bookings.isEmpty()) "لسه مفيش حجوزات" else pluralAr(bookings.size, "حجز", "حجزين", "حجوزات", "حجز")
        )
        if (actionError.isNotBlank()) {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                ErrorBanner(actionError) { actionError = "" }
            }
            Spacer(Modifier.height(8.dp))
        }
        when {
            loading -> LoadingBox()
            error.isNotBlank() -> Box(modifier = Modifier.padding(16.dp)) {
                ErrorBanner(error) { reloadKey += 1 }
            }
            bookings.isEmpty() -> EmptyState(
                title = "مفيش حجوزات لسه",
                subtitle = "روح لتاب الملاعب واختار موعد يناسبك"
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(bookings) { booking ->
                    BookingCard(
                        booking = booking,
                        onCancel = {
                            scope.launch {
                                actionError = ""
                                try {
                                    Api.cancelBooking(booking.id)
                                    reloadKey += 1
                                } catch (e: Exception) {
                                    actionError = e.message ?: "مش قادر ألغي الحجز"
                                }
                            }
                        }
                    )
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun BookingCard(booking: Booking, onCancel: () -> Unit) {
    val future = try {
        val d = LocalDate.parse(booking.day)
        val today = LocalDate.now()
        d.isAfter(today) || (d == today && booking.time >= currentTime())
    } catch (e: Exception) {
        false
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(18.dp))
            .border(1.dp, MalabiLine, RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = booking.pitchName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = MalabiFont,
                    color = MalabiGreen
                )
                Text(
                    text = booking.area,
                    fontSize = 11.sp,
                    fontFamily = MalabiFont,
                    color = MalabiMuted
                )
            }
            StatusChip(status = booking.status)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = prettyDate(booking.day) + " · " + twelveHour(booking.time),
            fontSize = 13.sp,
            fontFamily = MalabiFont,
            color = MalabiGreen
        )
        Text(
            text = booking.duration.toString() + " دقيقة · " + money(booking.price),
            fontSize = 11.sp,
            fontFamily = MalabiFont,
            color = MalabiMuted
        )
        if (booking.note.isNotBlank() && booking.note != "null") {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "ملاحظة: " + booking.note,
                fontSize = 11.sp,
                fontFamily = MalabiFont,
                color = MalabiMuted
            )
        }
        if (booking.status == "confirmed" && future) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "إلغاء الحجز",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = MalabiFont,
                color = MalabiRed,
                modifier = Modifier
                    .clickable { onCancel() }
                    .padding(vertical = 4.dp)
            )
        }
    }
}

private fun currentTime(): String {
    val now = java.util.Calendar.getInstance()
    val h = now.get(java.util.Calendar.HOUR_OF_DAY)
    val m = now.get(java.util.Calendar.MINUTE)
    return (if (h < 10) "0$h" else "$h") + ":" + (if (m < 10) "0$m" else "$m")
}
