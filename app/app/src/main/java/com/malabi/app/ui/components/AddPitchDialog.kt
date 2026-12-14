package com.malabi.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.malabi.app.data.Api
import com.malabi.app.ui.theme.Glass
import com.malabi.app.ui.theme.MalabiFont
import com.malabi.app.ui.theme.MalabiGreen
import com.malabi.app.ui.theme.MalabiLime
import com.malabi.app.ui.theme.MalabiLine
import com.malabi.app.ui.theme.MalabiMuted
import kotlinx.coroutines.launch

@Composable
fun AddPitchDialog(onDismiss: () -> Unit, onSaved: () -> Unit) {
    Dialog(onDismissRequest = { onDismiss() }) {
        AddPitchSheet(onDismiss = onDismiss, onSaved = onSaved)
    }
}

@Composable
fun AddPitchSheet(onDismiss: () -> Unit, onSaved: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("150") }
    var phone by remember { mutableStateOf("") }
    var surface by remember { mutableStateOf("نجيل صناعي") }
    var size by remember { mutableStateOf("خماسي") }
    var error by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(22.dp))
                .padding(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Glass.sheetHeaderBg, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "ملعب جديد",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = MalabiFont,
                    color = Glass.onGlass
                )
            }
            Spacer(Modifier.height(12.dp))
            MalabiField("اسم الملعب", name, { name = it; error = "" })
            Spacer(Modifier.height(10.dp))
            MalabiField("المنطقة", area, { area = it; error = "" })
            Spacer(Modifier.height(10.dp))
            MalabiField("العنوان", address, { address = it })
            Spacer(Modifier.height(10.dp))
            MalabiField(
                "سعر الساعة",
                price,
                { price = it; error = "" },
                keyboardType = KeyboardType.Number
            )
            Spacer(Modifier.height(10.dp))
            MalabiField(
                "تليفون الملعب",
                phone,
                { phone = it },
                keyboardType = KeyboardType.Phone
            )
            Spacer(Modifier.height(10.dp))
            Text("الأرضية", fontSize = 12.sp, fontFamily = MalabiFont, color = MalabiMuted)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (opt in listOf("نجيل صناعي", "أسفلت", "باركيه")) {
                    ChoiceChip(
                        text = opt,
                        selected = surface == opt,
                        onClick = { surface = opt }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("الحجم", fontSize = 12.sp, fontFamily = MalabiFont, color = MalabiMuted)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (opt in listOf("ثلاثي", "خماسي", "سباعي")) {
                    ChoiceChip(
                        text = opt,
                        selected = size == opt,
                        onClick = { size = opt }
                    )
                }
            }

            if (error.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                ErrorBanner(error)
            }
            Spacer(Modifier.height(16.dp))
            PrimaryButton(
                text = "إضافة الملعب",
                loading = loading,
                onClick = {
                    val priceValue = price.toIntOrNull()
                    if (name.isBlank() || area.isBlank() || priceValue == null) {
                        error = "اكتب اسم الملعب والمنطقة والسعر"
                    } else {
                        scope.launch {
                            loading = true
                            error = ""
                            try {
                                Api.addPitch(
                                    name.trim(), area.trim(), address.trim(), priceValue,
                                    surface, size, phone.trim(), "10:00", "02:00", ""
                                )
                                onSaved()
                            } catch (e: Exception) {
                                error = e.message ?: "مش قادر أضيف الملعب"
                            } finally {
                                loading = false
                            }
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



@Composable
fun ChoiceChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(if (selected) MalabiLime else Color.White, RoundedCornerShape(50))
            .border(1.dp, if (selected) MalabiLime else MalabiLine, RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontFamily = MalabiFont,
            fontWeight = FontWeight.SemiBold,
            color = MalabiGreen
        )
    }
}
