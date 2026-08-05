package com.checkresultbd.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.URLEncoder

object Network {
    private val client = OkHttpClient()

    private const val NEWS_SHEET_CSV_URL = "https://docs.google.com/spreadsheets/d/e/2PACX-1vSxO1bBjV4-smMHb4aXQLJUQFkNoRsWlavQNKtERg2mVTCCjDd0WfDqVhM76FejmOrAdOZprjKy-44I/pub?gid=0&single=true&output=csv"
    private const val VIDEO_SHEET_CSV_URL = "https://docs.google.com/spreadsheets/d/e/2PACX-1vR11bUh6vr1i4y1h5CswW3oS5iOeEd91NYbZZmVvmMhy1taQR3CQQ_CFaJ0JyjA4SKXpxoOdoS_lvRe/pub?gid=0&single=true&output=csv"
    private const val SCRIPT_URL = "https://script.google.com/macros/s/AKfycbyf47EvnPhzGRXOUvHTy95MqU62RBs-ep-Bs-tF3lX2tJORZ38VLj1oo4XK8rspsSd9/exec"

    suspend fun fetchNews(): List<String> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder().url(NEWS_SHEET_CSV_URL).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("Unexpected code $response")
                val csvText = response.body?.string() ?: ""
                val items = csvText.split("\n")
                    .map { it.replace("^\"|\"$".toRegex(), "").trim() }
                    .filter { item ->
                        val lowerItem = item.lowercase()
                        item.length > 2 &&
                                !lowerItem.contains("title") &&
                                !lowerItem.contains("news update") &&
                                !lowerItem.startsWith("news")
                    }
                items.ifEmpty { listOf("Welcome to Check Result BD - Your Academic Portal!") }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            listOf("Check Result BD: Fast education portal for SSC, HSC & equivalent results.")
        }
    }

    suspend fun fetchVideoUrl(): String = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder().url(VIDEO_SHEET_CSV_URL).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("Unexpected code $response")
                val csvText = response.body?.string() ?: ""
                val rows = csvText.split("\n")
                val url = rows.map { it.replace("^\"|\"$".toRegex(), "").trim() }
                    .firstOrNull { it.startsWith("http") }
                url ?: "https://www.youtube.com/watch?v=dQw4w9WgXcQ"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ"
        }
    }

    suspend fun verifyTransaction(txnId: String, deviceId: String): String = withContext(Dispatchers.IO) {
        try {
            val cleanTxn = txnId.trim().uppercase()
            val encodedTxn = URLEncoder.encode(cleanTxn, "UTF-8")
            val encodedDevice = URLEncoder.encode(deviceId, "UTF-8")
            val url = "$SCRIPT_URL?key=$encodedTxn&deviceID=$encodedDevice"
            
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext "ERROR"
                response.body?.string()?.trim() ?: "ERROR"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            "ERROR"
        }
    }
}
