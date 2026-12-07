package com.danidu.youtubeplayertest

import android.annotation.SuppressLint
import android.content.pm.ActivityInfo
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebViewAssetLoader
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlin.math.min

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = AndroidColor.rgb(11, 11, 18)
        window.navigationBarColor = AndroidColor.rgb(11, 11, 18)

        setContent {
            MaterialTheme {
                var pastedText by rememberSaveable { mutableStateOf("") }
                var errorText by rememberSaveable { mutableStateOf("") }
                var selectedVideoId by rememberSaveable { mutableStateOf<String?>(null) }
                var isFullscreen by rememberSaveable { mutableStateOf(false) }

                BackHandler(enabled = selectedVideoId != null && !isFullscreen) {
                    selectedVideoId = null
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0B0B12)
                ) {
                    val videoId = selectedVideoId
                    if (videoId == null) {
                        LinkScreen(
                            value = pastedText,
                            error = errorText,
                            onValueChange = {
                                pastedText = it
                                errorText = ""
                            },
                            onNext = {
                                val foundId = extractYouTubeVideoId(pastedText)
                                if (foundId == null) {
                                    errorText = "Valid YouTube video link එකක් ඇතුළත් කරන්න."
                                } else {
                                    errorText = ""
                                    selectedVideoId = foundId
                                }
                            }
                        )
                    } else {
                        TutorialScreen(
                            videoId = videoId,
                            isFullscreen = isFullscreen,
                            onFullscreenChange = { isFullscreen = it },
                            onBack = { selectedVideoId = null }
                        )
                    }
                }
            }
        }
    }

    private fun extractYouTubeVideoId(input: String): String? {
        val text = input.trim()
        val match = VIDEO_ID_REGEX.find(text)?.groupValues?.getOrNull(1)
        if (match != null) return match

        return text.takeIf { BARE_VIDEO_ID_REGEX.matches(it) }
    }

    companion object {
        private val VIDEO_ID_REGEX =
            Regex("""(?:embed/|v=|youtu\.be/|shorts/|live/)([\w-]{11})""")
        private val BARE_VIDEO_ID_REGEX = Regex("""[A-Za-z0-9_-]{11}""")
    }
}

@Composable
private fun LinkScreen(
    value: String,
    error: String,
    onValueChange: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0B12))
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "YouTube Player",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Tutorial video එකේ link එක හෝ embed code එක paste කරන්න.",
            color = Color(0xFFAAA6C2),
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 5,
            label = { Text("YouTube link / embed code") },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None
            ),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFF8B6CFF),
                unfocusedBorderColor = Color(0xFF49445C),
                focusedLabelColor = Color(0xFFB49BFF),
                unfocusedLabelColor = Color(0xFFAAA6C2),
                cursorColor = Color(0xFFB49BFF)
            )
        )
        if (error.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = error,
                color = Color(0xFFFF7777),
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF8B6CFF),
                contentColor = Color.White
            )
        ) {
            Text("Next", fontWeight = FontWeight.Bold)
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun TutorialScreen(
    videoId: String,
    isFullscreen: Boolean,
    onFullscreenChange: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val activity = LocalContext.current as ComponentActivity
    val webViewHolder = remember { arrayOfNulls<WebView>(1) }
    val fullscreenFlag = remember { mutableStateOf(isFullscreen) }

    var pageProgress by remember { mutableStateOf(0) }
    var pageError by remember { mutableStateOf<String?>(null) }

    fun applyFullscreen(enabled: Boolean) {
        activity.requestedOrientation = if (enabled) {
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }

        val controller = WindowInsetsControllerCompat(
            activity.window,
            activity.window.decorView
        )
        if (enabled) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }

        webViewHolder[0]?.evaluateJavascript(
            "document.body.classList.toggle('fs', $enabled)",
            null
        )
        onFullscreenChange(enabled)
    }

    BackHandler(enabled = isFullscreen) {
        applyFullscreen(false)
    }

    SideEffect {
        fullscreenFlag.value = isFullscreen
        webViewHolder[0]?.evaluateJavascript(
            "document.body.classList.toggle('fs', $isFullscreen)",
            null
        )
    }

    DisposableEffect(videoId) {
        onDispose {
            if (isFullscreen) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                WindowInsetsControllerCompat(
                    activity.window,
                    activity.window.decorView
                ).show(WindowInsetsCompat.Type.systemBars())
            }
            webViewHolder[0]?.let { webView ->
                webView.onPause()
                webView.pauseTimers()
                webView.stopLoading()
                webView.loadUrl("about:blank")
                webView.removeAllViews()
                webView.destroy()
            }
            webViewHolder[0] = null
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        val normalWidth = maxWidth - 32.dp
        val normalHeight = normalWidth * 9f / 16f
        val fullscreenWidth = min(maxWidth.value, maxHeight.value * 16f / 9f).dp
        val fullscreenHeight = fullscreenWidth * 9f / 16f

        // One AndroidView stays in the composition in both modes.
        AndroidView(
            modifier = if (isFullscreen) {
                Modifier
                    .align(Alignment.Center)
                    .size(fullscreenWidth, fullscreenHeight)
            } else {
                Modifier
                    .offset(x = 16.dp, y = 74.dp)
                    .size(normalWidth, normalHeight)
            },
            factory = { viewContext ->
                val assetLoader = WebViewAssetLoader.Builder()
                    .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(viewContext))
                    .build()

                WebView(viewContext).apply {
                    resumeTimers()
                    webViewHolder[0] = this
                    setBackgroundColor(AndroidColor.BLACK)
                    isLongClickable = false
                    isHapticFeedbackEnabled = false
                    setOnLongClickListener { true }
                    isVerticalScrollBarEnabled = false
                    isHorizontalScrollBarEnabled = false
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.mediaPlaybackRequiresUserGesture = false
                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            pageProgress = newProgress
                        }
                    }
                    webViewClient = object : WebViewClient() {
                        override fun shouldInterceptRequest(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): WebResourceResponse? {
                            val url = request?.url ?: return null
                            return assetLoader.shouldInterceptRequest(url)
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?
                        ) {
                            if (request?.isForMainFrame == true) {
                                pageError = "Page load වුණේ නෑ: ${error?.description}"
                            }
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            view?.evaluateJavascript(
                                "document.body.classList.toggle('fs', ${fullscreenFlag.value})",
                                null
                            )
                        }
                    }
                    loadUrl("https://appassets.androidplatform.net/assets/player.html?v=$videoId")
                }
            }
        )

        val errorText = pageError
        if (!isFullscreen && (pageProgress < 100 || errorText != null)) {
            Box(
                modifier = Modifier
                    .offset(x = 16.dp, y = 74.dp)
                    .size(normalWidth, normalHeight),
                contentAlignment = Alignment.Center
            ) {
                if (errorText != null) {
                    Text(errorText, color = Color(0xFFFF7777), fontSize = 12.sp)
                } else {
                    CircularProgressIndicator(color = Color(0xFF8B6CFF))
                }
            }
        }

        if (!isFullscreen) {
            Row(
                modifier = Modifier
                    .offset(x = 16.dp, y = 10.dp)
                    .height(52.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onBack,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF211B36)
                    )
                ) {
                    Text("‹", fontSize = 25.sp, color = Color.White)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Tutorial · v1.2",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Button(
                onClick = { applyFullscreen(true) },
                modifier = Modifier
                    .offset(x = 16.dp, y = 74.dp + normalHeight + 12.dp)
                    .width(normalWidth)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF211B36),
                    contentColor = Color.White
                )
            ) {
                Text("⛶  Full screen", fontWeight = FontWeight.SemiBold)
            }
        } else {
            Button(
                onClick = { applyFullscreen(false) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xCC211B36),
                    contentColor = Color.White
                )
            ) {
                Text("✕", fontSize = 18.sp)
            }
        }
    }
}
