package com.checkresultbd.app.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.checkresultbd.app.ui.components.ConfettiEffect
import com.checkresultbd.app.ui.theme.PrimaryGreen
import java.util.Base64

class ResultJavascriptInterface(
    private val onResult: (Boolean) -> Unit
) {
    @JavascriptInterface
    fun onResultSuccess() {
        onResult(true)
    }

    @JavascriptInterface
    fun onResultFail() {
        onResult(false)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebViewScreen(
    navController: NavController,
    url: String,
    base64PostData: String? = null
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE) }
    val isPremium = remember { prefs.getBoolean("premium_status", false) }

    var isLoading by remember { mutableStateOf(true) }
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var currentUrl by remember { mutableStateOf(url) }
    var showConfetti by remember { mutableStateOf(false) }

    if (showConfetti) {
        ConfettiEffect(onFinished = { showConfetti = false })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // WebView Toolbar header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(0.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                    Column {
                        Text(
                            text = "Bridge Active",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "SECURE CONNECTION",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { webViewInstance?.reload() },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh", modifier = Modifier.size(18.dp))
                    }

                    Button(
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(currentUrl))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Cannot open browser", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.height(36.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp)
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Open", tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Open in Browser", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        // WebView and Progress Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        webViewInstance = this
                        
                        // WebView settings
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.databaseEnabled = true
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        
                        // Set Chrome standard mobile browser User Agent
                        val chromeMobileUserAgent = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/119.0.0.0 Mobile Safari/537.36"
                        settings.userAgentString = chromeMobileUserAgent
                        
                        // Setup WebViewClient
                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, finishedUrl: String?) {
                                isLoading = false
                                finishedUrl?.let { currentUrl = it }
                                
                                // Inject Scraper logic only for Premium Users
                                if (isPremium) {
                                    val scraperScript = """
                                        (function() {
                                            var checkResultInterval = setInterval(function() {
                                                var content = document.body.innerText || "";
                                                if (content.indexOf("GPA") !== -1 || content.indexOf("Grade") !== -1 || content.indexOf("Passed") !== -1) {
                                                    clearInterval(checkResultInterval);
                                                    if (window.AndroidBridge) {
                                                        window.AndroidBridge.onResultSuccess();
                                                    }
                                                } else if (content.indexOf("FAIL") !== -1 || content.indexOf("Failed") !== -1 || content.indexOf("FGrade") !== -1) {
                                                    clearInterval(checkResultInterval);
                                                    if (window.AndroidBridge) {
                                                        window.AndroidBridge.onResultFail();
                                                    }
                                                }
                                            }, 1000);
                                        })();
                                    """.trimIndent()
                                    view?.evaluateJavascript(scraperScript, null)
                                }
                            }
                        }
                        
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                if (newProgress < 100) {
                                    isLoading = true
                                }
                            }
                        }

                        // Add JS Interface
                        addJavascriptInterface(
                            ResultJavascriptInterface { isSuccess ->
                                if (isSuccess) {
                                    showConfetti = true
                                    post {
                                        Toast.makeText(context, "Congratulations! GPA Found! 🎉", Toast.LENGTH_LONG).show()
                                    }
                                } else {
                                    post {
                                        Toast.makeText(context, "Do not lose hope! Try again harder. 💪", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            "AndroidBridge"
                        )

                        // Load Page (Normal GET or form POST)
                        if (!base64PostData.isNullOrEmpty()) {
                            try {
                                val postDataBytes = Base64.getDecoder().decode(base64PostData)
                                postUrl(url, postDataBytes)
                            } catch (e: Exception) {
                                loadUrl(url)
                            }
                        } else {
                            loadUrl(url)
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Loading overlay
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(color = PrimaryGreen)
                        Text(
                            text = "Establishing Secure Native Bridge...",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    }
}
