package com.example.vocabapp.data

import android.content.Context
import android.util.Log
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class LessonRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }
    private val OFFLINE_FILE = "lessons/vocabulary-lessons.json"
    private val ONLINE_FILE_NAME = "vocabulary-lessons-online.json"

    fun loadLessons(useOnline: Boolean): LessonsPayload {
        return try {
            val raw = if (useOnline) {
                val file = File(context.filesDir, ONLINE_FILE_NAME)
                if (file.exists()) {
                    file.readText()
                } else {
                    // Fallback to assets if online file hasn't been downloaded yet
                    loadFromAssets()
                }
            } else {
                loadFromAssets()
            }
            json.decodeFromString(LessonsPayload.serializer(), raw)
        } catch (e: Exception) {
            Log.e("LessonRepository", "Error loading lessons", e)
            json.decodeFromString(LessonsPayload.serializer(), loadFromAssets())
        }
    }

    private fun loadFromAssets(): String {
        return context.assets.open(OFFLINE_FILE)
            .bufferedReader()
            .use { it.readText() }
    }

    suspend fun downloadOnlineLessons(baseUrl: String, onlinePath: String): Boolean {
        return try {
            val url = URL("$baseUrl/$onlinePath")
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            
            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val content = connection.inputStream.bufferedReader().use { it.readText() }
                // Validate JSON before saving
                json.decodeFromString(LessonsPayload.serializer(), content)
                
                val file = File(context.filesDir, ONLINE_FILE_NAME)
                file.writeText(content)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e("LessonRepository", "Failed to download online lessons", e)
            false
        }
    }
}
