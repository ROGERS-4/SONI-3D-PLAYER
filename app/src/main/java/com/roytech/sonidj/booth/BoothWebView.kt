package com.roytech.sonidj.booth

import android.annotation.SuppressLint
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BoothWebView(modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = true
                settings.allowContentAccess = true
                settings.mediaPlaybackRequiresUserGesture = false
                webViewClient = WebViewClient()
                addJavascriptInterface(BoothBridge(), "SoniNative")
                loadUrl("file:///android_asset/booth/index.html")
            }
        }
    )
}

class BoothBridge {
    @JavascriptInterface
    fun onDeckAngle(deck: String, angle: Float) {
        // Phase 3: forward scratching to audio engine.
    }

    @JavascriptInterface
    fun onBoothReady() {
        // Phase 3 will call webView.evaluateJavascript("SoniBooth.setPlay(...)", null)
    }
}