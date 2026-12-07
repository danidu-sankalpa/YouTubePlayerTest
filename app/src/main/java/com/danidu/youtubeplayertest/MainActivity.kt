package com.danidu.youtubeplayertest

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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

                BackHandler(enabled = selectedVideoId != null) {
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
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val webViewHolder = remember { mutableStateOf<WebView?>(null) }

    DisposableEffect(videoId) {
        onDispose {
            webViewHolder.value?.let { webView ->
                webView.onPause()
                webView.pauseTimers()
                webView.stopLoading()
                webView.loadUrl("about:blank")
                webView.removeAllViews()
                webView.destroy()
            }
            webViewHolder.value = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0B12))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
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
                text = "Tutorial",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val videoHeight = (maxWidth - 32.dp) * 9f / 16f
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(videoHeight + 150.dp)
                    .clip(RoundedCornerShape(20.dp)),
                factory = { viewContext ->
                    val html = viewContext.assets.open("player.html")
                        .bufferedReader()
                        .use { it.readText() }
                        .replace("__VIDEO_ID__", videoId)

                    WebView(viewContext).apply {
                        webViewHolder.value = this
                        setBackgroundColor(AndroidColor.BLACK)
                        setLayerType(View.LAYER_TYPE_HARDWARE, null)
                        isVerticalScrollBarEnabled = false
                        isHorizontalScrollBarEnabled = false
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.loadsImagesAutomatically = true
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        webChromeClient = WebChromeClient()
                        loadDataWithBaseURL(
                            "https://www.youtube.com",
                            html,
                            "text/html",
                            "utf-8",
                            null
                        )
                    }
                }
            )
        }
    }
}
