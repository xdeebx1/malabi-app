package com.malabi.app.ui

import com.malabi.app.R

/**
 * صور الملاعب بتيجي من السيرفر كاسم (pitch_1 ... pitch_4)
 * والصور نفسها متجمّعة جوه التطبيق، فبتشتغل من غير إنترنت.
 */
fun pitchPhotoRes(name: String): Int = when (name) {
    "pitch_2" -> R.drawable.pitch_2
    "pitch_3" -> R.drawable.pitch_3
    "pitch_4" -> R.drawable.pitch_4
    else -> R.drawable.pitch_1
}
