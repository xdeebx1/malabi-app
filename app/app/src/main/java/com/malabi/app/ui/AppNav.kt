package com.malabi.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.malabi.app.R
import com.malabi.app.data.Session
import com.malabi.app.ui.screens.AdminScreen
import com.malabi.app.ui.screens.FavoritesScreen
import com.malabi.app.ui.screens.HomeScreen
import com.malabi.app.ui.screens.LoginScreen
import com.malabi.app.ui.screens.MyBookingsScreen
import com.malabi.app.ui.screens.OwnerScreen
import com.malabi.app.ui.screens.PitchDetailsScreen
import com.malabi.app.ui.screens.ProfileScreen
import com.malabi.app.ui.screens.RegisterScreen
import com.malabi.app.ui.theme.MalabiFont
import com.malabi.app.ui.theme.MalabiGreen
import com.malabi.app.ui.theme.MalabiGreenDeep
import com.malabi.app.ui.theme.MalabiLime
import com.malabi.app.ui.theme.MalabiMuted
import com.malabi.app.ui.theme.MalabiPaper
import kotlinx.coroutines.delay

data class TabItem(val key: String, val label: String, val icon: ImageVector)

@Composable
fun AppRoot() {
    var splash by remember { mutableStateOf(true) }
    var loggedIn by remember { mutableStateOf(Session.isLoggedIn) }
    var role by remember { mutableStateOf(Session.userRole) }
    var registering by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(1500)
        splash = false
    }

    if (splash) {
        SplashScreen()
        return
    }

    if (!loggedIn) {
        if (registering) {
            RegisterScreen(
                onRegistered = {
                    loggedIn = true
                    role = Session.userRole
                    registering = false
                },
                onBack = { registering = false }
            )
        } else {
            LoginScreen(
                onLoggedIn = {
                    loggedIn = true
                    role = Session.userRole
                },
                onGoRegister = { registering = true }
            )
        }
    } else {
        MainTabs(
            role = role,
            onLogout = {
                Session.clear()
                loggedIn = false
                registering = false
            }
        )
    }
}

@Composable
private fun SplashScreen() {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val alpha by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(durationMillis = 650),
        label = "splashAlpha"
    )
    val scale by animateFloatAsState(
        targetValue = if (shown) 1f else 0.88f,
        animationSpec = tween(durationMillis = 650),
        label = "splashScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MalabiPaper),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.splash_logo),
            contentDescription = "ملعبي",
            modifier = Modifier
                .width(300.dp)
                .graphicsLayer {
                    this.alpha = alpha
                    scaleX = scale
                    scaleY = scale
                }
        )
    }
}

@Composable
private fun MainTabs(role: String, onLogout: () -> Unit) {
    val tabs = remember(role) { tabsForRole(role) }
    var tab by remember { mutableStateOf(0) }
    var detailsPitchId by remember { mutableStateOf<Int?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(MalabiPaper)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) {
                when (tabs[tab].key) {
                    "home" -> HomeScreen(onPitchClick = { detailsPitchId = it })
                    "bookings" -> MyBookingsScreen()
                    "owner" -> OwnerScreen(onOpenPitch = { detailsPitchId = it })
                    "favorites" -> FavoritesScreen(onPitchClick = { detailsPitchId = it })
                    "admin" -> AdminScreen()
                    else -> ProfileScreen(onLogout = onLogout)
                }
            }
            MalabiBottomBar(
                role = role,
                selectedKey = tabs[tab].key,
                onSelect = { key -> tab = tabs.indexOfFirst { it.key == key }.coerceAtLeast(0) }
            )
        }

        val id = detailsPitchId
        if (id != null) {
            Surface(modifier = Modifier.fillMaxSize(), color = MalabiPaper) {
                PitchDetailsScreen(pitchId = id, onBack = { detailsPitchId = null })
            }
        }
    }
}

/** تابات كل دور، مستخدمة في البوتوم ناف بار. */
fun tabsForRole(role: String): List<TabItem> = when (role) {
    "owner" -> listOf(
        TabItem("home", "الرئيسية", Icons.Filled.Home),
        TabItem("bookings", "حجوزاتي", Icons.Filled.DateRange),
        TabItem("owner", "ملاعبي", Icons.Filled.SportsSoccer),
        TabItem("profile", "حسابي", Icons.Filled.Person)
    )
    "admin" -> listOf(
        TabItem("home", "الرئيسية", Icons.Filled.Home),
        TabItem("bookings", "حجوزاتي", Icons.Filled.DateRange),
        TabItem("admin", "الأدمن", Icons.Filled.Settings),
        TabItem("profile", "حسابي", Icons.Filled.Person)
    )
    else -> listOf(
        TabItem("home", "الرئيسية", Icons.Filled.Home),
        TabItem("bookings", "حجوزاتي", Icons.Filled.DateRange),
        TabItem("favorites", "ملاعبي", Icons.Filled.SportsSoccer),
        TabItem("profile", "حسابي", Icons.Filled.Person)
    )
}

/** البوتوم ناف بار الموحّد لكل الشاشات. */
@Composable
fun MalabiBottomBar(role: String, selectedKey: String, onSelect: (String) -> Unit) {
    val tabs = tabsForRole(role)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in tabs.indices) {
            val item = tabs[i]
            val selected = item.key == selectedKey
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelect(item.key) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.label,
                    tint = if (selected) MalabiGreen else MalabiMuted,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = item.label,
                    fontSize = 11.sp,
                    fontFamily = MalabiFont,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    color = if (selected) MalabiGreen else MalabiMuted
                )
                Spacer(Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .size(width = 18.dp, height = 3.dp)
                        .background(
                            if (selected) MalabiLime else Color.Transparent,
                            RoundedCornerShape(50)
                        )
                )
            }
        }
    }
}
