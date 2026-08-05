package com.checkresultbd.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.checkresultbd.app.ui.screens.*
import com.checkresultbd.app.ui.theme.CheckResultBDTheme
import java.net.URLDecoder

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Check splash visual settings and premium status
        val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val isPremium = prefs.getBoolean("premium_status", false)
        val lastSplashPrompt = prefs.getLong("last_splash_prompt", 0L)
        val now = System.currentTimeMillis()
        val twentyFourHours = 24 * 60 * 60 * 1000L
        
        // Show splash if not premium AND (never shown OR shown more than 24 hours ago)
        val shouldShowSplash = !isPremium && (lastSplashPrompt == 0L || (now - lastSplashPrompt > twentyFourHours))
        val startDestination = if (shouldShowSplash) "splash" else "home"

        setContent {
            // Manage dark theme state locally
            val systemDark = isSystemInDarkTheme()
            var darkTheme by remember { 
                mutableStateOf(prefs.getBoolean("dark_theme_enabled", systemDark)) 
            }

            CheckResultBDTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = startDestination
                    ) {
                        composable("splash") {
                            SplashScreen(
                                navController = navController,
                                onSkip = {
                                    navController.navigate("home") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }
                        
                        composable("home") {
                            HomeScreen(
                                navController = navController,
                                darkTheme = darkTheme,
                                onToggleTheme = {
                                    darkTheme = !darkTheme
                                    prefs.edit().putBoolean("dark_theme_enabled", darkTheme).apply()
                                }
                            )
                        }
                        
                        composable("results") {
                            ResultsScreen(navController = navController)
                        }
                        
                        composable("calculator") {
                            CalculatorScreen(navController = navController)
                        }
                        
                        composable("fake_result") {
                            FakeResultScreen(navController = navController)
                        }
                        
                        composable("how_to_use") {
                            HowToUseScreen(navController = navController)
                        }
                        
                        composable("support") {
                            SupportScreen(navController = navController)
                        }
                        
                        composable(
                            route = "webview?url={url}&postData={postData}",
                            arguments = listOf(
                                navArgument("url") { type = NavType.StringType },
                                navArgument("postData") { 
                                    type = NavType.StringType
                                    nullable = true
                                    defaultValue = null
                                }
                            )
                        ) { backStackEntry ->
                            val encodedUrl = backStackEntry.arguments?.getString("url") ?: ""
                            val decodedUrl = URLDecoder.decode(encodedUrl, "UTF-8")
                            val postData = backStackEntry.arguments?.getString("postData")
                            
                            WebViewScreen(
                                navController = navController,
                                url = decodedUrl,
                                base64PostData = postData
                            )
                        }
                    }
                }
            }
        }
    }
}
