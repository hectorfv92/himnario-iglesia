package com.himnario.iglesia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.himnario.iglesia.ui.navigation.HimnarioRoot
import com.himnario.iglesia.ui.theme.HimnarioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HimnarioTheme {
                HimnarioRoot()
            }
        }
    }
}
