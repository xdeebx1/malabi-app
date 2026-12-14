package com.malabi.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.malabi.app.data.Api
import com.malabi.app.data.OwnerBooking
import com.malabi.app.data.OwnerPitch
import com.malabi.app.data.OwnerSummary
import com.malabi.app.ui.components.AddPitchDialog
import com.malabi.app.ui.components.ChoiceChip
import com.malabi.app.ui.components.EmptyState
import com.malabi.app.ui.components.ErrorBanner
import com.malabi.app.ui.components.LoadingBox
import com.malabi.app.ui.components.MalabiField
import com.malabi.app.ui.components.PrimaryButton
import com.malabi.app.ui.components.ScreenHeader
import com.malabi.app.ui.components.SectionTitle
import com.malabi.app.ui.components.StatCard
import com.malabi.app.ui.components.StatusChip
import com.malabi.app.ui.money
import com.malabi.app.ui.pluralAr
import com.malabi.app.ui.prettyDate
import com.malabi.app.ui.theme.MalabiFont
import com.malabi.app.ui.theme.MalabiGreen
import com.malabi.app.ui.theme.MalabiLime
import com.malabi.app.ui.theme.MalabiLine
import com.malabi.app.ui.theme.MalabiMuted
import com.malabi.app.ui.theme.MalabiPaper
import com.malabi.app.ui.theme.MalabiRed
import com.malabi.app.ui.todayIso
import com.malabi.app.ui.twelveHour
import kotlinx.coroutines.launch

@Composable
fun OwnerScreen(onOpenPitch: (Int) -> Unit) {
    var pitches by remember { mutableStateOf<List<OwnerPitch>>(emptyList()) }
    var bookings by remember { mutableStateOf<List<OwnerBooking>>(emptyList()) }
    var summary by remember { mutableStateOf(OwnerSummary(0, 0, 0)) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var reloadKey by remember { mutableStateOf(0) }
    var actionError by remember { mutableStateOf("") }
    var showAddPitch by remember { mutableStateOf(false) }
    var slotsPitch by remember { mutableStateOf<OwnerPitch?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(reloadKey) {
        loading = true
        error = ""
        try {
            pitches = Api.ownerPitches()
            summary = Api.ownerSummary()
            bookings = Api.ownerBookings(null)
        } catch (e: Exception) {
            error = e.message ?: "مش قادر أجيب بيانات ملاعبك"
        } finally {
            loading = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MalabiPaper)) {
        ScreenHeader(
            title = "لوحة صاحب الملعب",
            subtitle = "ملاعبك ومواعيدها وحجوزاتها"
        )

        if (loading) {
            LoadingBox()
        } else if (error.isNotBlank()) {
            Box(modifier = Modifier.padding(16.dp)) { ErrorBanner(error) { reloadKey += 1 } }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(
                        value = summary.pitches.toString(),
                        label = pluralAr(summary.pitches, "ملعب", "ملعبين", "ملاعب", "ملعب").substringAfter(' '),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        value = summary.todayBookings.toString(),
                        label = pluralAr(summary.todayBookings, "حجز", "حجزين", "حجوزات", "حجز").substringAfter(' ') + " النهاردة",
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        value = summary.income.toString(),
                        label = "إجمالي الدخل",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle(text = "ملاعبي", modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .background(MalabiLime, RoundedCornerShape(12.dp))
                            .clickable { showAddPitch = true }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "+ ملعب جديد",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = MalabiFont,
                            color = MalabiGreen
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))

                if (pitches.isEmpty()) {
                    EmptyState(
                        title = "لسه مضفتش ملعب",
                        subtitle = "دوس على ملعب جديد واكتب بيانات ملعبك"
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (p in pitches) {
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
                                            text = p.name,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = MalabiFont,
                                            color = MalabiGreen
                                        )
                                        Text(
                                            text = p.area + " · " + money(p.pricePerHour) + " / ساعة",
                                            fontSize = 11.sp,
                                            fontFamily = MalabiFont,
                                            color = MalabiMuted
                                        )
                                    }
                                    Text(
                                        text = if (p.isActive) "شغال" else "موقوف",
                                        fontSize = 11.sp,
                                        fontFamily = MalabiFont,
                                        color = if (p.isActive) MalabiGreen else MalabiRed
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "مواعيد فاضية ${p.openSlots} · محجوزة ${p.bookedSlots}",
                                    fontSize = 11.sp,
                                    fontFamily = MalabiFont,
                                    color = MalabiMuted
                                )
                                Spacer(Modifier.height(10.dp))
                                Row {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(MalabiPaper, RoundedCornerShape(12.dp))
                                            .border(1.dp, MalabiLine, RoundedCornerShape(12.dp))
                                            .clickable { slotsPitch = p }
                                            .padding(vertical = 9.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "أضف مواعيد",
                                            fontSize = 12.sp,
                                            fontFamily = MalabiFont,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MalabiGreen
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(MalabiGreen, RoundedCornerShape(12.dp))
                                            .clickable { onOpenPitch(p.id) }
                                            .padding(vertical = 9.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "اعرض الملعب",
                                            fontSize = 12.sp,
                                            fontFamily = MalabiFont,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                SectionTitle(text = "الحجوزات")
                Spacer(Modifier.height(8.dp))
                if (actionError.isNotBlank()) {
                    ErrorBanner(actionError) { actionError = "" }
                    Spacer(Modifier.height(8.dp))
                }
                if (bookings.isEmpty()) {
                    EmptyState(title = "مفيش حجوزات لسه")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (b in bookings.take(30)) {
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
                                            text = b.playerName + " · " + b.pitchName,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = MalabiFont,
                                            color = MalabiGreen
                                        )
                                        Text(
                                            text = prettyDate(b.day) + " · " + twelveHour(b.time),
                                            fontSize = 11.sp,
                                            fontFamily = MalabiFont,
                                            color = MalabiMuted
                                        )
                                    }
                                    StatusChip(status = b.status)
                                }
                                if (b.playerPhone.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "تليفون: " + b.playerPhone,
                                        fontSize = 11.sp,
                                        fontFamily = MalabiFont,
                                        color = MalabiMuted
                                    )
                                }
                                if (b.status == "confirmed") {
                                    Spacer(Modifier.height(10.dp))
                                    Row {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .background(MalabiLime, RoundedCornerShape(12.dp))
                                                .clickable {
                                                    scope.launch {
                                                        actionError = ""
                                                        try {
                                                            Api.setBookingStatus(b.id, "played")
                                                            reloadKey += 1
                                                        } catch (e: Exception) {
                                                            actionError = e.message ?: "مش قادر أعدّل الحجز"
                                                        }
                                                    }
                                                }
                                                .padding(vertical = 9.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "اتلعب",
                                                fontSize = 12.sp,
                                                fontFamily = MalabiFont,
                                                fontWeight = FontWeight.Bold,
                                                color = MalabiGreen
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .background(Color.White, RoundedCornerShape(12.dp))
                                                .border(1.dp, MalabiLine, RoundedCornerShape(12.dp))
                                                .clickable {
                                                    scope.launch {
                                                        actionError = ""
                                                        try {
                                                            Api.setBookingStatus(b.id, "cancelled")
                                                            reloadKey += 1
                                                        } catch (e: Exception) {
                                                            actionError = e.message ?: "مش قادر أعدّل الحجز"
                                                        }
                                                    }
                                                }
                                                .padding(vertical = 9.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "إلغاء",
                                                fontSize = 12.sp,
                                                fontFamily = MalabiFont,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MalabiRed
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showAddPitch) {
        AddPitchDialog(
            onDismiss = { showAddPitch = false },
            onSaved = { showAddPitch = false; reloadKey += 1 }
        )
    }

    val sp = slotsPitch
    if (sp != null) {
        AddSlotsDialog(
            pitchId = sp.id,
            pitchName = sp.name,
            onDismiss = { slotsPitch = null },
            onSaved = { slotsPitch = null; reloadKey += 1 }
        )
    }
}

@Composable
private fun AddSlotsDialog(
    pitchId: Int,
    pitchName: String,
    onDismiss: () -> Unit,
    onSaved: () -> Unit
) {
    var day by remember { mutableStateOf(todayIso()) }
    var from by remember { mutableStateOf("16:00") }
    var to by remember { mutableStateOf("23:00") }
    var duration by remember { mutableStateOf(60) }
    var error by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Dialog(onDismissRequest = { if (!loading) onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(22.dp))
                .padding(20.dp)
        ) {
            Text(
                text = "مواعيد " + pitchName,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = MalabiFont,
                color = MalabiGreen
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "اكتب اليوم من كام لكام، والسيرفر هيقطّع المواعيد لوحده.",
                fontSize = 11.sp,
                fontFamily = MalabiFont,
                color = MalabiMuted
            )
            Spacer(Modifier.height(12.dp))
            MalabiField("التاريخ (سنة-شهر-يوم)", day, { day = it; error = "" })
            Spacer(Modifier.height(10.dp))
            Row {
                Box(modifier = Modifier.weight(1f)) {
                    MalabiField("من", from, { from = it; error = "" })
                }
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    MalabiField("لـ", to, { to = it; error = "" })
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("مدة الموعد", fontSize = 12.sp, fontFamily = MalabiFont, color = MalabiMuted)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (opt in listOf(60, 90, 120)) {
                    ChoiceChip(
                        text = "$opt دقيقة",
                        selected = duration == opt,
                        onClick = { duration = opt }
                    )
                }
            }
            if (error.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                ErrorBanner(error)
            }
            if (done.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = done,
                    fontSize = 12.sp,
                    fontFamily = MalabiFont,
                    color = MalabiGreen
                )
            }
            Spacer(Modifier.height(16.dp))
            PrimaryButton(
                text = "إضافة المواعيد",
                loading = loading,
                onClick = {
                    scope.launch {
                        loading = true
                        error = ""
                        done = ""
                        try {
                            val created = Api.generateSlots(pitchId, day.trim(), from.trim(), to.trim(), duration)
                            done = "تمت إضافة $created موعد"
                            onSaved()
                        } catch (e: Exception) {
                            error = e.message ?: "مش قادر أضيف المواعيد"
                        } finally {
                            loading = false
                        }
                    }
                }
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "إلغاء",
                fontSize = 13.sp,
                fontFamily = MalabiFont,
                color = MalabiMuted,
                modifier = Modifier
                    .clickable { if (!loading) onDismiss() }
                    .padding(vertical = 6.dp)
            )
        }
    }
}

