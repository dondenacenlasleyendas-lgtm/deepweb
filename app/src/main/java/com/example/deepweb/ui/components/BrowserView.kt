package com.example.deepweb.ui.components

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.CookieManager
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.ProxyConfig
import androidx.webkit.ProxyController
import androidx.webkit.WebViewFeature
import info.guardianproject.netcipher.webkit.WebkitProxy

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserView(
    url: String,
    useProxy: Boolean = true,
    gateway: String = ".onion.ly",
    modifier: Modifier = Modifier,
    onAddBookmark: (String, String) -> Unit = { _, _ -> }
) {
    var isLoading by remember { mutableStateOf(true) }
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }

    // Transform URL if not using proxy
    val targetUrl = remember(url, useProxy, gateway) {
        if (!useProxy && url.contains(".onion")) {
            url.replace(".onion", gateway)
        } else {
            url
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    webViewInstance = this
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    
                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            isLoading = true
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            isLoading = false
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?
                        ) {
                            isLoading = false
                        }
                    }

                    if (useProxy) {
                        try {
                            WebkitProxy.setProxy("com.example.deepweb", ctx.applicationContext, this, "127.0.0.1", 8118)
                        } catch (_: Exception) {
                            if (WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)) {
                                val proxyConfig = ProxyConfig.Builder()
                                    .addProxyRule("127.0.0.1:8118")
                                    .addDirect()
                                    .build()
                                ProxyController.getInstance().setProxyOverride(proxyConfig, {}, {})
                            }
                        }
                    } else {
                        // Clear proxy if not using it
                        if (WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)) {
                            ProxyController.getInstance().clearProxyOverride({}, {})
                        }
                    }
                }
            },
            update = { webView ->
                if (webView.url != targetUrl) {
                    webView.loadUrl(targetUrl)
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Floating Controls for Browser
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = { webViewInstance?.reload() },
                modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Recargar")
            }
            IconButton(
                onClick = { 
                    webViewInstance?.let { 
                        onAddBookmark(it.url ?: "", it.title ?: "Sin título")
                    }
                },
                modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.medium)
            ) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = "Guardar marcador")
            }
            IconButton(
                onClick = { 
                    webViewInstance?.clearCache(true)
                    webViewInstance?.clearHistory()
                    CookieManager.getInstance().removeAllCookies(null)
                },
                modifier = Modifier.background(MaterialTheme.colorScheme.errorContainer, MaterialTheme.shapes.medium)
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Borrar rastro", tint = MaterialTheme.colorScheme.error)
            }
        }

        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}
