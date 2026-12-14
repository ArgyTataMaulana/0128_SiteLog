package com.argy.sitelog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.argy.sitelog.ui.theme.SiteLogTheme
import com.argy.sitelog.uicontroller.SiteLogApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SiteLogTheme {
                SiteLogApp()
            }
        }
    }
}
