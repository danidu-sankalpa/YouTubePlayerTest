package com.danidu.youtubeplayertest

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.graphics.Color
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(15, 15, 15)
        window.navigationBarColor = Color.rgb(15, 15, 15)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(15, 15, 15))
        }

        val title = TextView(this).apply {
            text = "YouTube Player Test"
            textSize = 20f
            setTextColor(Color.WHITE)
            setPadding(20, 22, 20, 18)
        }

        val webView = WebView(this).apply {
            setBackgroundColor(Color.rgb(15, 15, 15))
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = true
            settings.loadsImagesAutomatically = true
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView,
                    request: WebResourceRequest
                ): WebResourceResponse? {
                    if (request.url.host == "appassets.androidplatform.net" &&
                        request.url.path == "/assets/index.html"
                    ) {
                        return WebResourceResponse(
                            "text/html",
                            "UTF-8",
                            assets.open("index.html")
                        )
                    }
                    return super.shouldInterceptRequest(view, request)
                }

                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest
                ): Boolean {
                    if (!request.isForMainFrame) return false

                    // Keep the app's local page inside the WebView.
                    if (request.url.host == "appassets.androidplatform.net") {
                        return false
                    }

                    // Open normal external links with the device's supported app/browser.
                    return try {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(request.url.toString())))
                        true
                    } catch (e: Exception) {
                        false
                    }
                }
            }
        }

        root.addView(title, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        root.addView(webView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1f
        ))
        setContentView(root)

        webView.loadUrl("https://appassets.androidplatform.net/assets/index.html")
    }
}
