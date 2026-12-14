package com.malabi.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.malabi.app.data.Slot
import com.malabi.app.ui.money
import com.malabi.app.ui.prettyDate
import com.malabi.app.ui.theme.Glass
import com.malabi.app.ui.theme.MalabiFont
import com.malabi.app.ui.theme.MalabiGreen
import com.malabi.app.ui.theme.MalabiLime
import com.malabi.app.ui.theme.MalabiLine
import com.malabi.app.ui.theme.MalabiMuted
import com.malabi.app.ui.twelveHour

/** شيت تأكيد الحجز: البيانات + طريقة الدفع + تفصيل السعر */
@Composable
fun BookingDialog(
    pitchName: String,
    area: String,
    day: String,
    slot: Slot,
    serviceFee: Int,
    paymentMethod: String,
    onPaymentChange: (String) -> Unit,
    booking: Boolean,
    error: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = { if (!booking) onDismiss() }) {
        BookingSheet(
            pitchName = pitchName,
            area = area,
            day = day,
            slot = slot,
            serviceFee = serviceFee,
            paymentMethod = paymentMethod,
            onPaymentChange = onPaymentChange,
            booking = booking,
            error = error,
            onConfirm = onConfirm,
            onDismiss = onDismiss
        )
    }
}

@Composable
fun BookingSheet(
    pitchName: String,
    area: String,
    day: String,
    slot: Slot,
    serviceFee: Int,
    paymentMethod: String,
    onPaymentChange: (String) -> Unit,
    booking: Boolean,
    error: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(22.dp))
            .padding(18.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Glass.sheetHeaderBg, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = "تأكيد الحجز",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = MalabiFont,
                color = Glass.onGlass
            )
        }
        Spacer(Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MalabiLine, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 4.dp)
        ) {
            DetailRow("الملعب", pitchName)
            DetailRow("المنطقة", area)
            DetailRow("التاريخ", prettyDate(day))
            DetailRow("الوقت", twelveHour(slot.time))
            DetailRow("المدة", slot.duration.toString() + " دقيقة")
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = "طريقة الدفع",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = MalabiFont,
            color = MalabiGreen
        )
        Spacer(Modifier.height(8.dp))
        PaymentOption(
            title = "كاش في الملعب",
            subtitle = "تدفع لما توصل",
            selected = paymentMethod == "cash",
            onClick = { onPaymentChange("cash") }
        )
        Spacer(Modifier.height(8.dp))
        PaymentOption(
            title = "فودافون كاش",
            subtitle = "تحويل قبل الميعاد",
            selected = paymentMethod == "vodafone",
            onClick = { onPaymentChange("vodafone") }
        )

        Spacer(Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MalabiLine, RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = money(slot.price) + if (slot.duration == 60) " للساعة" else " لـ " + slot.duration + " دقيقة",
                    fontSize = 12.sp,
                    fontFamily = MalabiFont,
                    color = MalabiMuted,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = money(slot.price),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = MalabiFont,
                    color = Color(0xFF101613)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "رسوم الخدمة",
                    fontSize = 12.sp,
                    fontFamily = MalabiFont,
                    color = MalabiMuted,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = money(serviceFee),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = MalabiFont,
                    color = Color(0xFF101613)
                )
            }
            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MalabiLine))
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "الإجمالي",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = MalabiFont,
                    color = MalabiGreen,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = money(slot.price + serviceFee),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = MalabiFont,
                    color = MalabiGreen
                )
            }
        }

        if (error.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            ErrorBanner(error)
        }

        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(MalabiLime, RoundedCornerShape(16.dp))
                .clickable(enabled = !booking) { onConfirm() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (booking) "بيتأكد..." else "أكّد الحجز",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = MalabiFont,
                color = MalabiGreen
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "الحجز بيتأكد فورًا، وتقدر تلغي قبل الميعاد",
            fontSize = 11.sp,
            fontFamily = MalabiFont,
            color = MalabiMuted,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "إلغاء",
            fontSize = 12.sp,
            fontFamily = MalabiFont,
            color = MalabiMuted,
            modifier = Modifier
                .clickable { if (!booking) onDismiss() }
                .padding(vertical = 4.dp)
        )
    }
}

@Composable
private fun PaymentOption(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                if (selected) 1.5.dp else 1.dp,
                if (selected) MalabiGreen else MalabiLine,
                RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .border(
                    if (selected) 6.dp else 1.5.dp,
                    if (selected) MalabiGreen else MalabiLine,
                    CircleShape
                )
        )
        Spacer(Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = MalabiFont,
                color = Color(0xFF101613)
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                fontFamily = MalabiFont,
                color = MalabiMuted
            )
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp)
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
            fontWeight = FontWeight.Bold,
            fontFamily = MalabiFont,
            color = Color(0xFF101613)
        )
    }
}
