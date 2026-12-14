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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.malabi.app.data.AdminOverview
import com.malabi.app.data.AdminPitch
import com.malabi.app.data.AdminUser
import com.malabi.app.data.Api
import com.malabi.app.ui.components.ErrorBanner
import com.malabi.app.ui.components.LoadingBox
import com.malabi.app.ui.components.ScreenHeader
import com.malabi.app.ui.components.SectionTitle
import com.malabi.app.ui.components.StatCard
import com.malabi.app.ui.money
import com.malabi.app.ui.pluralAr
import com.malabi.app.ui.theme.MalabiFont
import com.malabi.app.ui.theme.MalabiGreen
import com.malabi.app.ui.theme.MalabiLine
import com.malabi.app.ui.theme.MalabiMuted
import com.malabi.app.ui.theme.MalabiPaper
import com.malabi.app.ui.theme.MalabiRed
import kotlinx.coroutines.launch

@Composable
fun AdminScreen(startOnPitches: Boolean = false) {
    var overview by remember { mutableStateOf(AdminOverview(0, 0, 0, 0, 0, 0, 0)) }
    var users by remember { mutableStateOf<List<AdminUser>>(emptyList()) }
    var pitches by remember { mutableStateOf<List<AdminPitch>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var reloadKey by remember { mutableStateOf(0) }
    var showUsers by remember { mutableStateOf(!startOnPitches) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(reloadKey) {
        loading = true
        error = ""
        try {
            overview = Api.adminOverview()
            users = Api.adminUsers()
            pitches = Api.adminPitches()
        } catch (e: Exception) {
            error = e.message ?: "مش قادر أجيب بيانات الأدمن"
        } finally {
            loading = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MalabiPaper)) {
        ScreenHeader(title = "لوحة الأدمن", subtitle = "نظرة على التطبيق كله")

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
                        value = overview.users.toString(),
                        label = pluralAr(overview.users, "مستخدم", "مستخدمين", "مستخدمين", "مستخدم").substringAfter(' '),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        value = overview.pitches.toString(),
                        label = pluralAr(overview.pitches, "ملعب", "ملعبين", "ملاعب", "ملعب").substringAfter(' '),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        value = overview.bookings.toString(),
                        label = pluralAr(overview.bookings, "حجز", "حجزين", "حجوزات", "حجز").substringAfter(' '),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(
                        value = overview.todayBookings.toString(),
                        label = pluralAr(overview.todayBookings, "حجز", "حجزين", "حجوزات", "حجز").substringAfter(' ') + " النهاردة",
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        value = overview.players.toString(),
                        label = pluralAr(overview.players, "لاعب", "لاعبين", "لاعبين", "لاعب").substringAfter(' '),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        value = money(overview.revenue),
                        label = "الدخل",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TabPill(
                        text = "المستخدمين",
                        selected = showUsers,
                        modifier = Modifier.weight(1f),
                        onClick = { showUsers = true }
                    )
                    TabPill(
                        text = "الملاعب",
                        selected = !showUsers,
                        modifier = Modifier.weight(1f),
                        onClick = { showUsers = false }
                    )
                }

                Spacer(Modifier.height(12.dp))
                if (showUsers) {
                    SectionTitle(text = "المستخدمين")
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (u in users) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White, RoundedCornerShape(16.dp))
                                    .border(1.dp, MalabiLine, RoundedCornerShape(16.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = u.name,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = MalabiFont,
                                        color = MalabiGreen
                                    )
                                    Text(
                                        text = u.email + " · " + u.role,
                                        fontSize = 11.sp,
                                        fontFamily = MalabiFont,
                                        color = MalabiMuted
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (u.isActive) MalabiPaper else Color(0xFFFDECEA),
                                            RoundedCornerShape(50)
                                        )
                                        .border(
                                            1.dp,
                                            if (u.isActive) MalabiLine else Color(0xFFF3C9C3),
                                            RoundedCornerShape(50)
                                        )
                                        .clickable {
                                            scope.launch {
                                                try {
                                                    Api.adminToggleUser(u.id)
                                                    reloadKey += 1
                                                } catch (e: Exception) {
                                                    error = e.message ?: "مش قادر أعدّل المستخدم"
                                                }
                                            }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (u.isActive) "إيقاف" else "تشغيل",
                                        fontSize = 11.sp,
                                        fontFamily = MalabiFont,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (u.isActive) MalabiRed else MalabiGreen
                                    )
                                }
                            }
                        }
                    }
                } else {
                    SectionTitle(text = "الملاعب")
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (p in pitches) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White, RoundedCornerShape(16.dp))
                                    .border(1.dp, MalabiLine, RoundedCornerShape(16.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = p.name,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = MalabiFont,
                                        color = MalabiGreen
                                    )
                                    Text(
                                        text = p.area + " · " + p.ownerName + " · " + pluralAr(p.bookings, "حجز", "حجزين", "حجوزات", "حجز"),
                                        fontSize = 11.sp,
                                        fontFamily = MalabiFont,
                                        color = MalabiMuted
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (p.isActive) MalabiPaper else Color(0xFFFDECEA),
                                            RoundedCornerShape(50)
                                        )
                                        .border(
                                            1.dp,
                                            if (p.isActive) MalabiLine else Color(0xFFF3C9C3),
                                            RoundedCornerShape(50)
                                        )
                                        .clickable {
                                            scope.launch {
                                                try {
                                                    Api.adminTogglePitch(p.id)
                                                    reloadKey += 1
                                                } catch (e: Exception) {
                                                    error = e.message ?: "مش قادر أعدّل الملعب"
                                                }
                                            }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (p.isActive) "إيقاف" else "تشغيل",
                                        fontSize = 11.sp,
                                        fontFamily = MalabiFont,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (p.isActive) MalabiRed else MalabiGreen
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun TabPill(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .background(if (selected) MalabiGreen else Color.White, RoundedCornerShape(50))
            .border(1.dp, if (selected) MalabiGreen else MalabiLine, RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontFamily = MalabiFont,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color.White else MalabiGreen
        )
    }
}
