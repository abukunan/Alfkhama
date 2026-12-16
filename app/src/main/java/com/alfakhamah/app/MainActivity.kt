package com.alfakhamah.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {

    private lateinit var web: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        web = WebView(this)
        web.setBackgroundColor(0xFF041033.toInt())
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = true
        web.settings.setSupportMultipleWindows(false)

        web.addJavascriptInterface(object {
            @JavascriptInterface
            fun open(url: String) {
                runOnUiThread { safeOpen(url) }
            }
        }, "AndroidApp")

        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val url = request?.url?.toString() ?: return false
                if (url.startsWith("file:///android_asset/")) return false
                safeOpen(url)
                return true
            }
        }

        setContentView(web)
        web.loadUrl("file:///android_asset/index.html")
    }

    private fun safeOpen(url: String) {
        val uri = Uri.parse(url)
        val scheme = uri.scheme?.lowercase() ?: return
        if (scheme !in listOf("http", "https", "whatsapp", "tel", "mailto", "sms")) return
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: Exception) {
        }
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack()
        else super.onBackPressed()
    }
}
