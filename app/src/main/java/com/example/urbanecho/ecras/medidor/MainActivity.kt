package com.example.urbanecho.ecras.medidor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.urbanecho.ecras.NavegacaoUrbanEcho
import com.example.urbanecho.ui.theme.UrbanEchoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UrbanEchoTheme {
                NavegacaoUrbanEcho()
            }
        }
    }
}