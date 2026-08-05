package com.checkresultbd.app.ui.screens

import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.checkresultbd.app.data.Network
import com.checkresultbd.app.ui.theme.PrimaryGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HowToUseScreen(navController: NavController) {
    var videoUrl by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(key1 = true) {
        val url = Network.fetchVideoUrl()
        videoUrl = url
        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "How to Use", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(text = "TUTORIAL GUIDE", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen, letterSpacing = 2.sp)
            }
            Box(modifier = Modifier.size(48.dp))
        }

        // YouTube Player Box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.777f) // 16:9
                .clip(RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (isLoading) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(color = PrimaryGreen)
                        Text(
                            text = "Connecting to Stream...",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen,
                            letterSpacing = 1.sp
                        )
                    }
                } else {
                    videoUrl?.let { rawUrl ->
                        val embedUrl = getYouTubeEmbedUrl(rawUrl)
                        AndroidView(
                            factory = { context ->
                                WebView(context).apply {
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.mediaPlaybackRequiresUserGesture = false
                                    webChromeClient = WebChromeClient()
                                    webViewClient = WebViewClient()
                                    loadUrl(embedUrl)
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // Steps Title
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Steps", tint = PrimaryGreen)
            Text(
                text = "STEP-BY-STEP GUIDE",
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                color = PrimaryGreen,
                letterSpacing = 2.sp
            )
        }

        // Tutorial steps
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TutorialStep(
                num = "01",
                title = "Choose a Utility",
                desc = "Select Results, GPA Calculator, or Fake Result from the home screen grid based on your needs."
            )
            TutorialStep(
                num = "02",
                title = "Input Your Data",
                desc = "Fill in the required fields like your Roll Number, Registration, or Subject Grades carefully."
            )
            TutorialStep(
                num = "03",
                title = "Get Insights",
                desc = "Calculate your GPA instantly or browse the official government portal bridge to check your board result."
            )
        }

        // Issue Alert box
        Card(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PrimaryGreen.copy(alpha = 0.05f)),
            border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(PrimaryGreen.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Info, contentDescription = "Info", tint = PrimaryGreen)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Facing issues?",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                    Text(
                        text = "If the video doesn't play, please ensure your internet connection is stable. Join our community for real-time result updates.",
                        fontSize = 11.sp,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun TutorialStep(num: String, title: String, desc: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = num,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = PrimaryGreen.copy(alpha = 0.2f)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = desc,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

private fun getYouTubeEmbedUrl(url: String): String {
    var videoId = "dQw4w9WgXcQ" // Fallback YouTube video ID (Rickroll)
    try {
        videoId = when {
            url.contains("v=") -> {
                url.split("v=")[1].split("&")[0]
            }
            url.contains("youtu.be/") -> {
                url.split("youtu.be/")[1].split("?")[0]
            }
            url.contains("embed/") -> {
                url.split("embed/")[1].split("?")[0]
            }
            else -> videoId
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return "https://www.youtube.com/embed/$videoId"
}
