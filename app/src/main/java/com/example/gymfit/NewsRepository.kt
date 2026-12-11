package com.example.gymfit

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class NewsRepository(private val context: Context) {

    private val cacheFile = File(context.cacheDir, "news_cache.json")

    // 1. Load the saved copy off the main thread. On the very first launch, preload it from assets.
    suspend fun loadCached(): List<News> = withContext(Dispatchers.IO) {
        try {
            if (!cacheFile.exists()) {
                val seed = context.assets.open("news.json").bufferedReader().use { it.readText() }
                cacheFile.writeText(seed)
            }
            parse(cacheFile.readText())
        } catch (e: Exception) {
            emptyList()
        }
    }

    // 2. Download fresh news and save it off the main thread. Returns null if offline or fails.
    suspend fun refresh(): List<News>? = withContext(Dispatchers.IO) {
        try {
            val connection = URL(NEWS_URL).openConnection() as HttpURLConnection
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            val text = connection.inputStream.bufferedReader().use { it.readText() }
            val list = parse(text)      // throws if the text is not valid news
            cacheFile.writeText(text)   // only saved when it is valid
            list
        } catch (e: Exception) {
            null
        }
    }

    // 3. When was the cache last saved (milliseconds)
    fun lastUpdated(): Long = if (cacheFile.exists()) cacheFile.lastModified() else 0L

    private fun parse(json: String): List<News> {
        val array = JSONArray(json)
        return List(array.length()) { i ->
            val o = array.getJSONObject(i)
            News(
                id = o.getInt("id"),
                title = o.getString("title"),
                date = o.getString("date"),
                category = o.getString("category")
            )
        }
    }

    companion object {
        const val NEWS_URL =
            "https://raw.githubusercontent.com/YaSsMInA-D/GymFit/main/news.json"
    }
}
