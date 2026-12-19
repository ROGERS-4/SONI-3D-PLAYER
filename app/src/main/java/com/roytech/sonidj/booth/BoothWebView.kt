package com.roytech.sonidj.booth

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Phase 1 WebView 3D booth.
 * Loads a local three.js scene from assets/booth/index.html.
 * In later phases this will bridge to native audio via JavascriptInterface.
 */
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
                loadUrl("file:///android_asset/booth/index.html")
            }
        }
    )
}