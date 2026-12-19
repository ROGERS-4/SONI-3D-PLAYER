package com.roytech.sonidj

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.roytech.sonidj.navigation.SoniNavHost
import com.roytech.sonidj.ui.theme.SoniDjTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            SoniDjTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SoniNavHost()
                }
            }
        }
    }
}