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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.malabi.app.data.Api
import com.malabi.app.data.Area
import com.malabi.app.data.Pitch
import com.malabi.app.data.Session
import com.malabi.app.ui.components.EmptyState
import com.malabi.app.ui.components.ErrorBanner
import com.malabi.app.ui.components.LoadingBox
import com.malabi.app.ui.components.PitchCard
import com.malabi.app.ui.nextDays
import com.malabi.app.ui.pluralAr
import com.malabi.app.ui.theme.Glass
import com.malabi.app.ui.theme.MalabiFont
import com.malabi.app.ui.theme.MalabiGreen
import com.malabi.app.ui.theme.MalabiLime
import com.malabi.app.ui.theme.MalabiLine
import com.malabi.app.ui.theme.MalabiMuted
import com.malabi.app.ui.theme.MalabiPaper
import com.malabi.app.ui.theme.glassChip
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(onPitchClick: (Int) -> Unit) {
    var pitches by remember { mutableStateOf<List<Pitch>>(emptyList()) }
    var areas by remember { mutableStateOf<List<Area>>(emptyList()) }
    var favorites by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var query by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var dayFilter by remember { mutableStateOf("all") }
    var showAreas by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var reloadKey by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(area, reloadKey) {
        loading = true
        error = ""
        try {
            pitches = Api.pitches(query, area, Session.userLat, Session.userLng)
            if (areas.isEmpty()) {
                areas = Api.areas()
            }
            if (Session.isLoggedIn) {
                favorites = try { Api.favorites().toSet() } catch (e: Exception) { favorites }
            }
        } catch (e: Exception) {
            error = e.message ?: "مش قادر أجيب الملاعب"
        } finally {
            loading = false
        }
    }

    LaunchedEffect(query) {
        if (query.isNotBlank()) {
            delay(400)
            reloadKey += 1
        }
    }

    val today = nextDays(1).first()
    val tomorrow = nextDays(2).last()
    val visible = pitches.filter { p ->
        when (dayFilter) {
            "today" -> p.nextDay == today
            "tomorrow" -> p.nextDay == tomorrow
            else -> true
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MalabiPaper)) {
        // الهيدر
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = greeting(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = MalabiFont,
                    color = MalabiGreen
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "📍 " + Session.userArea + "، مصر",
                    fontSize = 11.sp,
                    fontFamily = MalabiFont,
                    color = MalabiMuted
                )
            }
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(MalabiGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial(),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = MalabiFont,
                    color = MalabiLime
                )
            }
        }

        // البحث
        OutlinedTextField(
            value = query,
            onValueChange = { text ->
                query = text
                if (text.isBlank()) reloadKey += 1
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            placeholder = {
                Text(
                    text = "دور على ملعب قريب منك",
                    fontFamily = MalabiFont,
                    color = MalabiMuted,
                    fontSize = 13.sp
                )
            },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = MalabiMuted,
                    modifier = Modifier.size(19.dp)
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            textStyle = TextStyle(fontFamily = MalabiFont, fontSize = 13.sp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MalabiLine,
                unfocusedBorderColor = MalabiLine,
                cursorColor = MalabiGreen,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        // الشرايط
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip("النهاردة", dayFilter == "today") { dayFilter = if (dayFilter == "today") "all" else "today" }
            FilterChip("بكرة", dayFilter == "tomorrow") { dayFilter = if (dayFilter == "tomorrow") "all" else "tomorrow" }
            FilterChip("الكل", dayFilter == "all") { dayFilter = "all" }
            Box(modifier = Modifier.weight(1f))
            FilterChip("فلترة", showAreas) { showAreas = !showAreas }
        }

        if (showAreas) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    AreaChip("كل المناطق", area.isBlank()) {
                        area = ""
                        Session.userArea = "القاهرة"
                        reloadKey += 1
                    }
                }
                items(areas) { a ->
                    AreaChip(a.name, area == a.name) {
                        area = if (area == a.name) "" else a.name
                        if (area.isBlank()) {
                            Session.userArea = "القاهرة"
                            Session.userLat = 30.0444
                            Session.userLng = 31.2357
                        } else {
                            Session.userArea = area
                            if (a.lat != null && a.lng != null) {
                                Session.userLat = a.lat
                                Session.userLng = a.lng
                            }
                        }
                        reloadKey += 1
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        // عنوان القسم
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ملاعب قريبة منك",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = MalabiFont,
                color = MalabiGreen,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "شوف الكل",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = MalabiFont,
                color = MalabiGreen,
                modifier = Modifier.clickable {
                    dayFilter = "all"
                    area = ""
                    query = ""
                    Session.userArea = "القاهرة"
                    reloadKey += 1
                }
            )
        }

        when {
            loading -> LoadingBox()
            error.isNotBlank() -> Box(modifier = Modifier.padding(16.dp)) {
                ErrorBanner(error) { reloadKey += 1 }
            }
            visible.isEmpty() -> EmptyState(
                title = if (query.isBlank() && area.isBlank()) "مفيش ملاعب متاحة دلوقتي" else "مفيش نتايج للبحث ده",
                subtitle = if (query.isBlank() && area.isBlank()) {
                    "الملاعب هتظهر هنا أول ما تتضاف"
                } else {
                    "جرّب اسم تاني أو شيل الفلتر"
                }
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = pluralAr(visible.size, "ملعب", "ملعبين", "ملاعب", "ملعب"),
                        fontSize = 11.sp,
                        fontFamily = MalabiFont,
                        color = MalabiMuted
                    )
                }
                items(visible) { pitch ->
                    PitchCard(
                        pitch = pitch,
                        favorite = favorites.contains(pitch.id),
                        onToggleFavorite = {
                            favorites = if (favorites.contains(pitch.id)) {
                                favorites - pitch.id
                            } else {
                                favorites + pitch.id
                            }
                            scope.launch {
                                try {
                                    Api.toggleFavorite(pitch.id)
                                } catch (e: Exception) {
                                    // لو فشل، نرجّع الحالة زي ما كانت
                                    favorites = if (favorites.contains(pitch.id)) {
                                        favorites - pitch.id
                                    } else {
                                        favorites + pitch.id
                                    }
                                }
                            }
                        },
                        onClick = { onPitchClick(pitch.id) }
                    )
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

private fun greeting(): String {
    val name = Session.userName.trim()
    return if (name.isBlank()) "أهلاً بك" else "أهلاً " + name.substringBefore(' ')
}

private fun initial(): String {
    val name = Session.userName.trim()
    return if (name.isBlank()) "م" else name.substring(0, 1)
}

@Composable
private fun FilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .then(if (selected) Modifier.background(MalabiGreen, RoundedCornerShape(50)) else Modifier.glassChip())
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontFamily = MalabiFont,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color.White else Glass.onGlass
        )
    }
}

@Composable
private fun AreaChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(if (selected) MalabiGreen else Color.White, RoundedCornerShape(50))
            .border(1.dp, if (selected) MalabiGreen else MalabiLine, RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontFamily = MalabiFont,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color.White else MalabiGreen
        )
    }
}
