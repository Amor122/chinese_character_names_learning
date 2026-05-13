package com.example.myapplication

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.platform.LocalContext

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun HanziWebView(
    character: String,
    modifier: Modifier = Modifier,
    onLoaded: () -> Unit = {},
    onError: () -> Unit = {},
    autoAnimate: Boolean = false
) {
    val context = LocalContext.current
    var webView by remember { mutableStateOf<WebView?>(null) }
    var isReady by remember { mutableStateOf(false) }
    
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = true
                settings.allowContentAccess = true
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                settings.builtInZoomControls = false
                settings.displayZoomControls = false
                
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        webView?.postDelayed({
                            webView?.evaluateJavascript("initCharacter('$character')", null)
                        }, 500)
                    }
                }
                
                webChromeClient = WebChromeClient()
                
                addJavascriptInterface(object : Any() {
                    @JavascriptInterface
                    fun onCharacterLoaded() {
                        isReady = true
                        onLoaded()
                    }
                    
                    @JavascriptInterface
                    fun onCharacterError() {
                        onError()
                    }
                }, "Android")
                
                loadUrl("file:///android_asset/hanzi_writer.html")
                
                webView = this
            }
        },
        update = { view ->
            if (isReady && character.isNotEmpty()) {
                view.evaluateJavascript("initCharacter('$character')", null)
            }
        }
    )
    
    LaunchedEffect(isReady, autoAnimate) {
        if (isReady && autoAnimate) {
            kotlinx.coroutines.delay(300)
            webView?.evaluateJavascript("animate()", null)
        }
    }
    
    DisposableEffect(Unit) {
        onDispose {
            webView?.destroy()
        }
    }
}