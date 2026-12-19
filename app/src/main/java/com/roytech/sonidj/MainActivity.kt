package com.roytech.sonidj

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.roytech.sonidj.audio.DjAudioManager
import com.roytech.sonidj.navigation.SoniNavHost
import com.roytech.sonidj.ui.theme.SoniDjTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

class MainActivity : ComponentActivity() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var audioManager: DjAudioManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        audioManager = DjAudioManager(this, appScope)

        setContent {
            SoniDjTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SoniNavHost(audioManager = audioManager, scope = appScope)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        audioManager.release()
        appScope.cancel()
    }
}