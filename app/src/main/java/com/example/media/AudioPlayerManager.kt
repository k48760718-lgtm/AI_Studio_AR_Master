package com.example.media

import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

class AudioPlayerManager {
    private var mediaPlayer: MediaPlayer? = null

    private val _playingPath = MutableStateFlow<String?>(null)
    val playingPath: StateFlow<String?> = _playingPath.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun togglePlay(filePath: String) {
        if (_playingPath.value == filePath && _isPlaying.value) {
            pause()
            return
        }
        if (_playingPath.value == filePath && mediaPlayer != null) {
            runCatching {
                mediaPlayer?.start()
                _isPlaying.value = true
            }
            return
        }

        stop()
        val file = File(filePath)
        if (!file.exists()) {
            _errorMessage.value = "Audio file not found."
            return
        }

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(filePath)
                setOnCompletionListener {
                    _isPlaying.value = false
                }
                setOnErrorListener { _, _, _ ->
                    _isPlaying.value = false
                    _errorMessage.value = "Could not play audio file."
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = player
            _playingPath.value = filePath
            _isPlaying.value = true
            _errorMessage.value = null
        } catch (e: Exception) {
            _errorMessage.value = e.localizedMessage ?: "Playback failed."
            stop()
        }
    }

    fun pause() {
        runCatching { mediaPlayer?.pause() }
        _isPlaying.value = false
    }

    fun stop() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        _playingPath.value = null
        _isPlaying.value = false
    }
}
