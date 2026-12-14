package com.malabi.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.malabi.app.data.Session
import com.malabi.app.ui.theme.MalabiFont
import com.malabi.app.ui.theme.MalabiGreen
import com.malabi.app.ui.theme.MalabiLime
import com.malabi.app.ui.theme.MalabiMuted
import com.malabi.app.ui.theme.MalabiPaper
import com.malabi.app.ui.theme.MalabiRed
import kotlinx.coroutines.launch

/**
 * بوكس السيرفر: بيتفتح من أي مكان، بيتحط فيه لينك السيرفر،
 * وفيه زرار اختبار اتصال قبل الحفظ.
 */
@Composable
fun ServerDialog(onDismiss: () -> Unit, onSaved: () -> Unit) {
    Dialog(onDismissRequest = { onDismiss() }) {
        ServerCard(onDismiss = onDismiss, onSaved = onSaved)
    }
}

/** محتوى بوكس السيرفر، منفصل عن الـDialog عشان يترندر لوحده. */
@Composable
fun ServerCard(onDismiss: () -> Unit, onSaved: () -> Unit) {
    var url by remember { mutableStateOf(Session.serverUrl) }
    var testing by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(22.dp))
                .padding(20.dp)
        ) {
            Text(
                text = "لينك السيرفر",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = MalabiFont,
                color = MalabiGreen
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "حط لينك السيرفر اللي شغال على جهازك، أو لينك الترنل https، وبعدها اختبر الاتصال واحفظ.",
                fontSize = 12.sp,
                fontFamily = MalabiFont,
                color = MalabiMuted
            )
            Spacer(Modifier.height(14.dp))
            MalabiField(
                label = "لينك السيرفر",
                value = url,
                onValueChange = { url = it; message = "" },
                keyboardType = KeyboardType.Uri,
                placeholder = "http://192.168.1.5:4000"
            )
            if (message.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = message,
                    fontSize = 12.sp,
                    fontFamily = MalabiFont,
                    color = if (isError) MalabiRed else MalabiGreen
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        if (url.isBlank()) {
                            isError = true
                            message = "اكتب اللينك الأول"
                        } else {
                            Session.serverUrl = url
                            onSaved()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MalabiLime,
                        contentColor = MalabiGreen
                    )
                ) {
                    Text("حفظ", fontFamily = MalabiFont, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(10.dp))
                Button(
                    onClick = {
                        scope.launch {
                            testing = true
                            message = ""
                            try {
                                val res = Api.ping(url)
                                isError = false
                                message = res
                            } catch (e: Exception) {
                                isError = true
                                message = e.message ?: "مش قادر أوصل للسيرفر"
                            } finally {
                                testing = false
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    enabled = !testing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MalabiPaper,
                        contentColor = MalabiGreen
                    )
                ) {
                    Text(
                        text = if (testing) "بيختبر..." else "اختبار الاتصال",
                        fontFamily = MalabiFont,
                        fontSize = 13.sp
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "على المحاكي استخدم: " + Session.DEFAULT_URL,
                fontSize = 11.sp,
                fontFamily = MalabiFont,
                color = MalabiMuted
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "سيب اللينك من غير / في الآخر. ولو اللينك اتغير، ارجع هنا وغيّره.",
                fontSize = 11.sp,
                fontFamily = MalabiFont,
                color = MalabiMuted
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "إلغاء",
                fontSize = 13.sp,
                fontFamily = MalabiFont,
                color = MalabiMuted,
                modifier = Modifier
                    .clickable { onDismiss() }
                    .padding(vertical = 4.dp)
            )
        }
}
