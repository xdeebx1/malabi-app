package com.malabi.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.malabi.app.data.Api
import com.malabi.app.data.Session
import com.malabi.app.ui.components.ErrorBanner
import com.malabi.app.ui.components.LogoBadge
import com.malabi.app.ui.components.MalabiField
import com.malabi.app.ui.components.PrimaryButton
import com.malabi.app.ui.components.ServerDialog
import com.malabi.app.ui.theme.MalabiFont
import com.malabi.app.ui.theme.MalabiGreen
import com.malabi.app.ui.theme.MalabiGreenDeep
import com.malabi.app.ui.theme.MalabiMuted
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(onLoggedIn: () -> Unit, onGoRegister: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var showServer by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MalabiGreen, MalabiGreenDeep)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp),
                horizontalArrangement = Arrangement.End
            ) {
                ServerChip { showServer = true }
            }

            Spacer(Modifier.height(24.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LogoBadge(size = 112.dp)
                Spacer(Modifier.height(20.dp))
                Text(
                    text = "احجز ملعبك في دقيقة",
                    fontSize = 14.sp,
                    fontFamily = MalabiFont,
                    color = Color(0xFFCFE3D4)
                )
            }

            Spacer(Modifier.height(26.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Text(
                    text = "تسجيل الدخول",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = MalabiFont,
                    color = MalabiGreen
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "ادخل بحسابك عشان تحجز ملعبك وتتابع حجوزاتك",
                    fontSize = 12.sp,
                    fontFamily = MalabiFont,
                    color = MalabiMuted
                )
                Spacer(Modifier.height(18.dp))

                MalabiField(
                    label = "الإيميل",
                    value = email,
                    onValueChange = { email = it; error = "" },
                    keyboardType = KeyboardType.Email
                )
                Spacer(Modifier.height(12.dp))
                MalabiField(
                    label = "الباسورد",
                    value = password,
                    onValueChange = { password = it; error = "" },
                    isPassword = true
                )

                if (error.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    ErrorBanner(error)
                }

                Spacer(Modifier.height(18.dp))
                PrimaryButton(
                    text = "دخول",
                    loading = loading,
                    onClick = {
                        if (email.isBlank() || password.isBlank()) {
                            error = "اكتب الإيميل والباسورد"
                        } else {
                            scope.launch {
                                loading = true
                                error = ""
                                try {
                                    val result = Api.login(email.trim(), password)
                                    Session.save(result.first, result.second)
                                    onLoggedIn()
                                } catch (e: Exception) {
                                    error = e.message ?: "حصل خطأ، حاول تاني"
                                } finally {
                                    loading = false
                                }
                            }
                        }
                    }
                )

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "معندكش حساب؟ ",
                        fontSize = 13.sp,
                        fontFamily = MalabiFont,
                        color = MalabiMuted
                    )
                    Text(
                        text = "سجل دلوقتي",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = MalabiFont,
                        color = MalabiGreen,
                        modifier = Modifier.clickable { onGoRegister() }
                    )
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "تجربة سريعة: ",
                        fontSize = 11.sp,
                        fontFamily = MalabiFont,
                        color = MalabiMuted
                    )
                    Text(
                        text = "لاعب",
                        fontSize = 11.sp,
                        fontFamily = MalabiFont,
                        color = MalabiGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            email = "player@malabi.app"
                            password = "123456"
                            error = ""
                        }
                    )
                    Text(" · ", fontSize = 11.sp, color = MalabiMuted)
                    Text(
                        text = "صاحب ملعب",
                        fontSize = 11.sp,
                        fontFamily = MalabiFont,
                        color = MalabiGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            email = "owner@malabi.app"
                            password = "123456"
                            error = ""
                        }
                    )
                    Text(" · ", fontSize = 11.sp, color = MalabiMuted)
                    Text(
                        text = "أدمن",
                        fontSize = 11.sp,
                        fontFamily = MalabiFont,
                        color = MalabiGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            email = "admin@malabi.app"
                            password = "123456"
                            error = ""
                        }
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Text(
                text = "ملعبي · احجز · العب · كرر",
                fontSize = 11.sp,
                fontFamily = MalabiFont,
                color = Color(0xFF8FB3A0),
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showServer) {
        ServerDialog(
            onDismiss = { showServer = false },
            onSaved = { showServer = false }
        )
    }
}

@Composable
private fun ServerChip(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .background(Color(0x26FFFFFF), RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Settings,
            contentDescription = "السيرفر",
            tint = Color.White,
            modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = hostLabel(),
            fontSize = 11.sp,
            fontFamily = MalabiFont,
            color = Color.White
        )
    }
}

private fun hostLabel(): String {
    val raw = Session.serverUrl
        .removePrefix("https://")
        .removePrefix("http://")
        .removeSuffix("/")
    return if (raw.length > 26) raw.take(26) + "…" else raw
}
