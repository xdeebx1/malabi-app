package com.malabi.app.ui.components

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.malabi.app.R
import com.malabi.app.ui.statusLabel
import com.malabi.app.ui.theme.MalabiFont
import com.malabi.app.ui.theme.MalabiGreen
import com.malabi.app.ui.theme.MalabiInk
import com.malabi.app.ui.theme.MalabiLime
import com.malabi.app.ui.theme.MalabiLine
import com.malabi.app.ui.theme.MalabiMuted
import com.malabi.app.ui.theme.MalabiPaper
import com.malabi.app.ui.theme.MalabiRed

/** أيقونة ملعبي الحقيقية (M + كورة + الاسم) */
@Composable
fun LogoBadge(size: Dp = 72.dp, dark: Boolean = false) {
    Image(
        painter = painterResource(id = R.drawable.brand_icon),
        contentDescription = "ملعبي",
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.26f))
    )
}

/** الاسم الحقيقي (wordmark) — كريمي على الخلفيات الغامقة، وأخضر على الفاتحة */
@Composable
fun Wordmark(height: Dp = 26.dp, dark: Boolean = false) {
    Image(
        painter = painterResource(
            id = if (dark) R.drawable.wordmark_cream else R.drawable.wordmark_green
        ),
        contentDescription = "ملعبي",
        modifier = Modifier.height(height)
    )
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        enabled = enabled && !loading,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MalabiLime,
            contentColor = MalabiGreen,
            disabledContainerColor = MalabiLine,
            disabledContentColor = MalabiMuted
        )
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = MalabiGreen,
                strokeWidth = 2.dp
            )
        } else {
            Text(text = text, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = MalabiFont)
        }
    }
}

@Composable
fun GhostButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = MalabiGreen
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
        Text(text = text, fontWeight = FontWeight.SemiBold, fontFamily = MalabiFont)
    }
}

@Composable
fun MalabiField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    singleLine: Boolean = true,
    placeholder: String = ""
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label, fontFamily = MalabiFont) },
        placeholder = if (placeholder.isBlank()) null else {
            { Text(placeholder, fontFamily = MalabiFont, color = MalabiMuted) }
        },
        singleLine = singleLine,
        shape = RoundedCornerShape(14.dp),
        textStyle = TextStyle(fontFamily = MalabiFont, fontSize = 15.sp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MalabiGreen,
            unfocusedBorderColor = MalabiLine,
            focusedLabelColor = MalabiGreen,
            unfocusedLabelColor = MalabiMuted,
            cursorColor = MalabiGreen,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        )
    )
}

@Composable
fun StatusChip(status: String) {
    val bg = when (status) {
        "confirmed", "booked" -> MalabiGreen
        "played" -> MalabiMuted
        "cancelled" -> MalabiRed
        "open" -> MalabiLime
        else -> MalabiLine
    }
    val fg = if (status == "open") MalabiGreen else Color.White
    Box(
        modifier = Modifier
            .background(bg, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = statusLabel(status),
            color = fg,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = MalabiFont
        )
    }
}

@Composable
fun InfoPill(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(MalabiPaper, RoundedCornerShape(50))
            .border(1.dp, MalabiLine, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(text = text, fontSize = 12.sp, color = MalabiGreen, fontFamily = MalabiFont)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = MalabiFont,
        color = MalabiInk
    )
}

@Composable
fun ScreenHeader(
    title: String,
    subtitle: String = "",
    onBack: (() -> Unit)? = null,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "رجوع",
                    tint = MalabiGreen
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = MalabiFont,
                color = MalabiInk
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    fontFamily = MalabiFont,
                    color = MalabiMuted
                )
            }
        }
        if (action != null) action()
    }
}

@Composable
fun ErrorBanner(message: String, onRetry: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFDECEA), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = message,
            color = MalabiRed,
            fontSize = 13.sp,
            fontFamily = MalabiFont,
            modifier = Modifier.weight(1f)
        )
        if (onRetry != null) {
            Text(
                text = "حاول تاني",
                color = MalabiRed,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = MalabiFont,
                modifier = Modifier
                    .clickable { onRetry() }
                    .padding(start = 8.dp)
            )
        }
    }
}

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = MalabiGreen, strokeWidth = 3.dp)
    }
}

@Composable
fun EmptyState(title: String, subtitle: String = "") {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LogoBadge(size = 56.dp)
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = MalabiFont,
            color = MalabiInk,
            textAlign = TextAlign.Center
        )
        if (subtitle.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                fontSize = 13.sp,
                fontFamily = MalabiFont,
                color = MalabiMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(18.dp))
            .border(1.dp, MalabiLine, RoundedCornerShape(18.dp))
            .padding(vertical = 14.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = MalabiFont,
            color = MalabiGreen
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontFamily = MalabiFont,
            color = MalabiMuted,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun DividerLine(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(MalabiLine)
    )
}
