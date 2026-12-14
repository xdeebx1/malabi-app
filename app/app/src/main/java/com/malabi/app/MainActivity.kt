package com.malabi.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.malabi.app.data.Session
import com.malabi.app.ui.AppRoot
import com.malabi.app.ui.theme.MalabiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Session.init(applicationContext)
        setContent {
            MalabiTheme {
                AppRoot()
            }
        }
    }
}
