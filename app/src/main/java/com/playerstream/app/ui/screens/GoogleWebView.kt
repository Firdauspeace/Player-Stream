package com.playerstream.app.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay

const val GOOGLE_URL = "https://www.google.com"

private const val PAUSE_MEDIA_JS = "document.querySelectorAll('video,audio').forEach(function(m){m.pause();})"

/**
 * In-app Google. While [paused] (driving) every video/audio element is paused once a second, so a video
 * cannot be restarted while moving; searching and reading stay usable.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun GoogleWebView(paused: Boolean, modifier: Modifier = Modifier, onExit: () -> Unit = {}) {
    var webView by remember { mutableStateOf<WebView?>(null) }
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                webViewClient = WebViewClient()
                setBackgroundColor(android.graphics.Color.parseColor("#0A0C10"))
                loadUrl(GOOGLE_URL)
                webView = this
            }
        },
    )
    BackHandler {
        val wv = webView
        if (wv != null && wv.canGoBack()) wv.goBack() else onExit()
    }
    LaunchedEffect(paused, webView) {
        val wv = webView ?: return@LaunchedEffect
        while (paused) {
            wv.evaluateJavascript(PAUSE_MEDIA_JS, null)
            delay(1_000)
        }
    }
}
