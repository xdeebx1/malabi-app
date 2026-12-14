package com.malabi.app.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.malabi.app.data.Session
import com.malabi.app.ui.components.LogoBadge
import com.malabi.app.ui.components.ScreenHeader
import com.malabi.app.ui.components.ServerDialog
import com.malabi.app.ui.components.Wordmark
import com.malabi.app.ui.theme.MalabiFont
import com.malabi.app.ui.theme.MalabiGreen
import com.malabi.app.ui.theme.MalabiLine
import com.malabi.app.ui.theme.MalabiMuted
import com.malabi.app.ui.theme.MalabiPaper
import com.malabi.app.ui.theme.MalabiRed

@Composable
fun ProfileScreen(onLogout: () -> Unit) {
    var showServer by remember { mutableStateOf(false) }
    val user = Session.currentUser()

    Column(modifier = Modifier.fillMaxSize().background(MalabiPaper)) {
        ScreenHeader(title = "حسابي", subtitle = "بياناتك وإعدادات التطبيق")
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(20.dp))
                    .border(1.dp, MalabiLine, RoundedCornerShape(20.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LogoBadge(size = 54.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.name.ifBlank { "مستخدم ملعبي" },
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = MalabiFont,
                        color = MalabiGreen
                    )
                    Text(
                        text = user.roleLabel,
                        fontSize = 12.sp,
                        fontFamily = MalabiFont,
                        color = MalabiMuted
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            InfoRow(label = "الإيميل", value = user.email)
            Spacer(Modifier.height(8.dp))
            InfoRow(label = "الموبايل", value = user.phone.ifBlank { "مش متسجل" })

            Spacer(Modifier.height(18.dp))
            Text(
                text = "إعدادات",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = MalabiFont,
                color = MalabiGreen
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(18.dp))
                    .border(1.dp, MalabiLine, RoundedCornerShape(18.dp))
                    .clickable { showServer = true }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "لينك السيرفر",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = MalabiFont,
                        color = MalabiGreen
                    )
                    Text(
                        text = Session.serverUrl,
                        fontSize = 11.sp,
                        fontFamily = MalabiFont,
                        color = MalabiMuted
                    )
                }
                Text(
                    text = "تغيير",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = MalabiFont,
                    color = MalabiGreen
                )
            }

            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(18.dp))
                    .border(1.dp, MalabiLine, RoundedCornerShape(18.dp))
                    .clickable { onLogout() }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "تسجيل خروج",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = MalabiFont,
                    color = MalabiRed,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "تسجيل خروج",
                    tint = MalabiRed,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
            ) {
                Wordmark(height = 14.dp)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "الإصدار " + "\u202A" + com.malabi.app.BuildConfig.VERSION_NAME + "\u202C",
                    fontSize = 11.sp,
                    fontFamily = MalabiFont,
                    color = MalabiMuted
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showServer) {
        ServerDialog(onDismiss = { showServer = false }, onSaved = { showServer = false })
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(16.dp))
            .border(1.dp, MalabiLine, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 13.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontFamily = MalabiFont,
            color = MalabiMuted,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontFamily = MalabiFont,
            fontWeight = FontWeight.SemiBold,
            color = MalabiGreen
        )
    }
}
