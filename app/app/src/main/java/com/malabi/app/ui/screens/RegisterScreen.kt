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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.malabi.app.data.Api
import com.malabi.app.data.Session
import com.malabi.app.ui.components.ErrorBanner
import com.malabi.app.ui.components.MalabiField
import com.malabi.app.ui.components.PrimaryButton
import com.malabi.app.ui.theme.MalabiFont
import com.malabi.app.ui.theme.MalabiGreen
import com.malabi.app.ui.theme.MalabiLime
import com.malabi.app.ui.theme.MalabiLine
import com.malabi.app.ui.theme.MalabiMuted
import com.malabi.app.ui.theme.MalabiPaper
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(onRegistered: () -> Unit, onBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("player") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize().background(MalabiPaper)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MalabiGreen)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = Color.White
                    )
                }
                Column {
                    Text(
                        text = "حساب جديد",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = MalabiFont,
                        color = Color.White
                    )
                    Text(
                        text = "دقيقة واحدة وتبقى جاهز تحجز",
                        fontSize = 11.sp,
                        fontFamily = MalabiFont,
                        color = Color(0xFFB9D6C6)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
                    .background(Color.White, RoundedCornerShape(22.dp))
                    .padding(18.dp)
            ) {
                Text(
                    text = "انت مين؟",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = MalabiFont,
                    color = MalabiGreen
                )
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    RoleChip(
                        text = "لاعب بيحجز",
                        selected = role == "player",
                        modifier = Modifier.weight(1f),
                        onClick = { role = "player" }
                    )
                    Spacer(Modifier.width(10.dp))
                    RoleChip(
                        text = "صاحب ملعب",
                        selected = role == "owner",
                        modifier = Modifier.weight(1f),
                        onClick = { role = "owner" }
                    )
                }

                Spacer(Modifier.height(16.dp))
                MalabiField("الاسم", name, { name = it; error = "" })
                Spacer(Modifier.height(12.dp))
                MalabiField(
                    "الإيميل",
                    email,
                    { email = it; error = "" },
                    keyboardType = KeyboardType.Email
                )
                Spacer(Modifier.height(12.dp))
                MalabiField(
                    "رقم الموبايل",
                    phone,
                    { phone = it; error = "" },
                    keyboardType = KeyboardType.Phone
                )
                Spacer(Modifier.height(12.dp))
                MalabiField(
                    "الباسورد",
                    password,
                    { password = it; error = "" },
                    isPassword = true
                )

                if (error.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    ErrorBanner(error)
                }

                Spacer(Modifier.height(18.dp))
                PrimaryButton(
                    text = "إنشاء الحساب",
                    loading = loading,
                    onClick = {
                        if (name.isBlank() || email.isBlank() || password.isBlank()) {
                            error = "اكمل الاسم والإيميل والباسورد"
                        } else if (password.length < 6) {
                            error = "الباسورد لازم ٦ حروف على الأقل"
                        } else {
                            scope.launch {
                                loading = true
                                error = ""
                                try {
                                    val result = Api.register(
                                        name.trim(), email.trim(), phone.trim(), password, role
                                    )
                                    Session.save(result.first, result.second)
                                    onRegistered()
                                } catch (e: Exception) {
                                    error = e.message ?: "حصل خطأ، حاول تاني"
                                } finally {
                                    loading = false
                                }
                            }
                        }
                    }
                )
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun RoleChip(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(46.dp)
            .background(
                if (selected) MalabiGreen else Color.White,
                RoundedCornerShape(14.dp)
            )
            .border(1.dp, if (selected) MalabiGreen else MalabiLine, RoundedCornerShape(14.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontFamily = MalabiFont,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color.White else MalabiMuted
        )
    }
}
