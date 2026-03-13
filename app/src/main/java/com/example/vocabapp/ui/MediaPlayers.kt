package com.example.vocabapp.ui

import android.content.Context
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import java.io.File

/**
 * Resolves the final URL for media loading.
 * Pattern is ALWAYS: {base url}/coav/flashmp3/{filename}
 */
private fun resolveMediaUrl(baseUrl: String, path: String): String {
    val filename = path.substringAfterLast('/')
    val sanitizedBaseUrl = baseUrl.trim().removeSuffix("/")
    return "$sanitizedBaseUrl/coav/flashmp3/$filename"
}

fun playAssetAudio(context: Context, player: ExoPlayer, baseUrl: String, assetPath: String) {
    try {
        val url = resolveMediaUrl(baseUrl, assetPath)
        Log.d("MediaPlayers", "Playing online audio: $url")
        player.stop()
        player.clearMediaItems()
        player.setMediaItem(MediaItem.fromUri(url))
        player.prepare()
        player.playWhenReady = true
    } catch (e: Exception) {
        Log.e("MediaPlayers", "Error playing audio: $assetPath", e)
    }
}

fun prepareAssetVideo(context: Context, player: ExoPlayer, baseUrl: String, assetPath: String) {
    try {
        val url = resolveMediaUrl(baseUrl, assetPath)
        Log.d("MediaPlayers", "Preparing online media: $url")
        player.stop()
        player.clearMediaItems()
        player.setMediaItem(MediaItem.fromUri(url))
        player.prepare()
    } catch (e: Exception) {
        Log.e("MediaPlayers", "Error preparing media: $assetPath", e)
    }
}
