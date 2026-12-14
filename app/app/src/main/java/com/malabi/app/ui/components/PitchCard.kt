package com.malabi.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.malabi.app.data.Pitch
import com.malabi.app.ui.money
import com.malabi.app.ui.pitchPhotoRes
import com.malabi.app.ui.theme.Glass
import com.malabi.app.ui.theme.MalabiFont
import com.malabi.app.ui.theme.MalabiGreen
import com.malabi.app.ui.theme.MalabiLime
import com.malabi.app.ui.theme.MalabiLine
import com.malabi.app.ui.theme.MalabiMuted
import com.malabi.app.ui.theme.glassCircle
import com.malabi.app.ui.theme.glassPill

/** كارت الملعب: صورة + مفضلة + بادج الإتاحة + الاسم والتقييم والمسافة + السعر وزرار احجز */
@Composable
fun PitchCard(
    pitch: Pitch,
    favorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(20.dp))
            .border(1.dp, MalabiLine, RoundedCornerShape(20.dp))
            .clickable { onClick() }
    ) {
        Box {
            Image(
                painter = painterResource(id = pitchPhotoRes(pitch.photo)),
                contentDescription = pitch.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            )
            // ظل خفيف تحت الصورة عشان النص يبان
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0x00000000), Color(0x00000000), Color(0x8A000000))
                        )
                    )
            )
            // مفضلة
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .size(34.dp)
                    .glassCircle()
                    .clickable { onToggleFavorite() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "المفضلة",
                    tint = Color.White,
                    modifier = Modifier.size(17.dp)
                )
            }
            // الإتاحة
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .glassPill()
                    .padding(horizontal = 11.dp, vertical = 5.dp)
            ) {
                Text(
                    text = if (pitch.openSlots > 0 && pitch.nextTime.isNotBlank()) {
                        "متاح " + shortTime(pitch.nextTime)
                    } else {
                        "مكتمل"
                    },
                    fontSize = 11.sp,
                    fontFamily = MalabiFont,
                    fontWeight = FontWeight.Bold,
                    color = Glass.onGlass
                )
            }
            // مواصفات الملعب على الصورة
            Text(
                text = pitch.surface + " · " + pitch.size,
                fontSize = 11.sp,
                fontFamily = MalabiFont,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(horizontal = 12.dp, vertical = 9.dp)
            )
        }

        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = pitch.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = MalabiFont,
                    color = MalabiGreen,
                    modifier = Modifier.weight(1f)
                )
                if (pitch.rating > 0) {
                    Text(
                        text = "★",
                        fontSize = 12.sp,
                        color = MalabiGreen,
                        modifier = Modifier.padding(end = 3.dp)
                    )
                    Text(
                        text = ratingText(pitch.rating),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = MalabiFont,
                        color = MalabiGreen
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = listOfNotNull(
                    pitch.area,
                    if (pitch.distanceKm != null) distanceText(pitch.distanceKm) else null
                ).joinToString(" · "),
                fontSize = 11.sp,
                fontFamily = MalabiFont,
                color = MalabiMuted
            )

            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = pitch.pricePerHour.toString(),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = MalabiFont,
                        color = MalabiGreen
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "ج / ساعة",
                        fontSize = 11.sp,
                        fontFamily = MalabiFont,
                        color = MalabiMuted,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .background(MalabiLime, RoundedCornerShape(12.dp))
                        .clickable { onClick() }
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "احجز",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = MalabiFont,
                        color = MalabiGreen
                    )
                }
            }
        }
    }
}

/** 4.8 */
fun ratingText(value: Double): String {
    val rounded = Math.round(value * 10) / 10.0
    return rounded.toString()
}

/** 1.2 كم */
fun distanceText(km: Double): String = "$km كم"

/** 7 م */
fun shortTime(time: String): String {
    return try {
        val h = time.substring(0, 2).toInt()
        val suffix = if (h < 12) "ص" else "م"
        val hour = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        "$hour $suffix"
    } catch (e: Exception) {
        time
    }
}

/** 150 ج */
@Composable
fun PriceText(value: Int) {
    Text(
        text = money(value),
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = MalabiFont,
        color = MalabiGreen
    )
}

@Composable
fun Spacer8() = Spacer(Modifier.height(8.dp))

@Composable
fun FullSizeBox(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
}
