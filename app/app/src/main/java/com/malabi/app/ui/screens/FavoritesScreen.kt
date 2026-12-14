package com.malabi.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.malabi.app.data.Api
import com.malabi.app.data.Pitch
import com.malabi.app.data.Session
import com.malabi.app.ui.components.EmptyState
import com.malabi.app.ui.components.ErrorBanner
import com.malabi.app.ui.components.LoadingBox
import com.malabi.app.ui.components.PitchCard
import com.malabi.app.ui.components.ScreenHeader
import com.malabi.app.ui.theme.MalabiFont
import com.malabi.app.ui.theme.MalabiPaper
import kotlinx.coroutines.launch

/** "ملاعبـي" للاعب: الملاعب اللي حطها في المفضلة */
@Composable
fun FavoritesScreen(onPitchClick: (Int) -> Unit) {
    var pitches by remember { mutableStateOf<List<Pitch>>(emptyList()) }
    var favorites by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var reloadKey by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(reloadKey) {
        loading = true
        error = ""
        try {
            val ids = if (Session.isLoggedIn) Api.favorites().toSet() else emptySet()
            favorites = ids
            pitches = Api.pitches("", "", Session.userLat, Session.userLng).filter { ids.contains(it.id) }
        } catch (e: Exception) {
            error = e.message ?: "مش قادر أجيب المفضلة"
        } finally {
            loading = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MalabiPaper)) {
        ScreenHeader(
            title = "ملاعبـي",
            subtitle = "الملاعب اللي حفظتها في المفضلة"
        )

        when {
            loading -> LoadingBox()
            error.isNotBlank() -> Box(modifier = Modifier.padding(16.dp)) {
                ErrorBanner(error) { reloadKey += 1 }
            }
            pitches.isEmpty() -> EmptyState(
                title = "مفيش ملاعب في المفضلة",
                subtitle = "دوس على القلب في أي ملعب وهو هيظهر هنا"
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(pitches) { pitch ->
                    PitchCard(
                        pitch = pitch,
                        favorite = favorites.contains(pitch.id),
                        onToggleFavorite = {
                            scope.launch {
                                try {
                                    val isFav = Api.toggleFavorite(pitch.id)
                                    favorites = if (isFav) favorites + pitch.id else favorites - pitch.id
                                    pitches = pitches.filter { favorites.contains(it.id) }
                                } catch (e: Exception) {
                                    error = e.message ?: "مش قادر أعدّل المفضلة"
                                }
                            }
                        },
                        onClick = { onPitchClick(pitch.id) }
                    )
                }
                item { Box(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}
