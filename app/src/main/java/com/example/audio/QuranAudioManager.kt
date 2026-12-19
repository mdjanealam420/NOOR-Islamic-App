package com.example.audio

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

enum class RepeatMode { NONE, REPEAT_AYAH, REPEAT_SURAH }

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentSurahNumber: Int? = null,
    val currentAyahNumber: Int? = null, // null when playing full surah
    val title: String = "",
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val repeatMode: RepeatMode = RepeatMode.NONE,
    val errorMessage: String? = null
)

class QuranAudioManager(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val httpClient = OkHttpClient()
    private val audioDir = File(context.filesDir, "quran_audio").apply { mkdirs() }

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _playbackState = MutableStateFlow(AudioPlaybackState())
    val playbackState: StateFlow<AudioPlaybackState> = _playbackState.asStateFlow()

    private val _downloadedSurahs = MutableStateFlow<Set<Int>>(scanDownloadedSurahs())
    val downloadedSurahs: StateFlow<Set<Int>> = _downloadedSurahs.asStateFlow()

    private val _downloadProgress = MutableStateFlow<Map<Int, Float>>(emptyMap())
    val downloadProgress: StateFlow<Map<Int, Float>> = _downloadProgress.asStateFlow()

    init {
        QuranAudioHolder.manager = this
    }

    private fun surahFile(surahNumber: Int): File = File(audioDir, "surah_$surahNumber.mp3")

    private fun scanDownloadedSurahs(): Set<Int> {
        return audioDir.listFiles()
            ?.mapNotNull { file ->
                val match = Regex("""surah_(\d+)\.mp3""").matchEntire(file.name)
                if (match != null && file.length() > 1024) match.groupValues[1].toIntOrNull() else null
            }
            ?.toSet()
            ?: emptySet()
    }

    fun isSurahDownloaded(surahNumber: Int): Boolean {
        val f = surahFile(surahNumber)
        return f.exists() && f.length() > 1024
    }

    fun totalOfflineStorageBytes(): Long {
        return audioDir.listFiles()?.sumOf { it.length() } ?: 0L
    }

    fun deleteDownloadedSurah(surahNumber: Int) {
        val f = surahFile(surahNumber)
        if (f.exists()) f.delete()
        _downloadedSurahs.value = scanDownloadedSurahs()
    }

    fun clearAllDownloads() {
        audioDir.listFiles()?.forEach { it.delete() }
        _downloadedSurahs.value = emptySet()
    }

    fun downloadSurah(surahNumber: Int, audioUrl: String) {
        if (_downloadProgress.value.containsKey(surahNumber)) return
        scope.launch {
            _downloadProgress.update { it + (surahNumber to 0f) }
            try {
                withContext(Dispatchers.IO) {
                    val req = Request.Builder().url(audioUrl).build()
                    httpClient.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                        val body = resp.body ?: throw IllegalStateException("Empty body")
                        val total = body.contentLength()
                        val tempFile = File(audioDir, "surah_${surahNumber}.tmp")
                        body.byteStream().use { input ->
                            FileOutputStream(tempFile).use { output ->
                                val buf = ByteArray(8192)
                                var copied = 0L
                                var read: Int
                                while (input.read(buf).also { read = it } != -1) {
                                    output.write(buf, 0, read)
                                    copied += read
                                    if (total > 0) {
                                        val pct = (copied.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                                        _downloadProgress.update { it + (surahNumber to pct) }
                                    }
                                }
                            }
                        }
                        val target = surahFile(surahNumber)
                        if (target.exists()) target.delete()
                        tempFile.renameTo(target)
                    }
                }
                _downloadedSurahs.value = scanDownloadedSurahs()
            } catch (e: Exception) {
                _playbackState.update { it.copy(errorMessage = "Download failed: ${e.localizedMessage ?: "Check internet"}") }
            } finally {
                _downloadProgress.update { it - surahNumber }
            }
        }
    }

    fun playSurah(surahNumber: Int, title: String, remoteUrl: String) {
        val local = surahFile(surahNumber)
        val source = if (local.exists() && local.length() > 1024) local.absolutePath else remoteUrl
        playSource(
            source = source,
            surahNumber = surahNumber,
            ayahNumber = null,
            title = title
        )
    }

    fun playAyah(surahNumber: Int, ayahNumber: Int, title: String, remoteUrl: String) {
        playSource(
            source = remoteUrl,
            surahNumber = surahNumber,
            ayahNumber = ayahNumber,
            title = "$title • Ayah $ayahNumber"
        )
    }

    private fun playSource(
        source: String,
        surahNumber: Int,
        ayahNumber: Int?,
        title: String
    ) {
        releasePlayer()
        _playbackState.update {
            it.copy(
                isPlaying = false,
                isBuffering = true,
                currentSurahNumber = surahNumber,
                currentAyahNumber = ayahNumber,
                title = title,
                positionMs = 0,
                durationMs = 0,
                errorMessage = null
            )
        }

        val mp = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnPreparedListener { player ->
                player.start()
                _playbackState.update {
                    it.copy(
                        isPlaying = true,
                        isBuffering = false,
                        durationMs = player.duration.coerceAtLeast(0),
                        errorMessage = null
                    )
                }
                startProgressLoop()
                startForegroundNotification(title, isPlaying = true)
            }
            setOnCompletionListener { player ->
                val mode = _playbackState.value.repeatMode
                val shouldLoop = (mode == RepeatMode.REPEAT_AYAH && ayahNumber != null) ||
                    (mode == RepeatMode.REPEAT_SURAH && ayahNumber == null)
                if (shouldLoop) {
                    player.seekTo(0)
                    player.start()
                } else {
                    _playbackState.update { it.copy(isPlaying = false, positionMs = 0) }
                    progressJob?.cancel()
                    stopForegroundNotification()
                }
            }
            setOnErrorListener { _, _, _ ->
                _playbackState.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = "Audio unavailable offline. Download Surah or connect to internet."
                    )
                }
                stopForegroundNotification()
                true
            }
        }
        mediaPlayer = mp

        scope.launch(Dispatchers.IO) {
            try {
                mp.setDataSource(source)
                mp.prepareAsync()
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _playbackState.update {
                        it.copy(
                            isPlaying = false,
                            isBuffering = false,
                            errorMessage = "Unable to stream audio. Check connection or try another reciter / download Surah."
                        )
                    }
                }
            }
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        if (_playbackState.value.isBuffering) return
        if (mp.isPlaying) {
            mp.pause()
            _playbackState.update { it.copy(isPlaying = false) }
            progressJob?.cancel()
            startForegroundNotification(_playbackState.value.title, isPlaying = false)
        } else {
            mp.start()
            _playbackState.update { it.copy(isPlaying = true) }
            startProgressLoop()
            startForegroundNotification(_playbackState.value.title, isPlaying = true)
        }
    }

    fun seekTo(positionMs: Int) {
        val mp = mediaPlayer ?: return
        runCatching {
            mp.seekTo(positionMs.coerceIn(0, _playbackState.value.durationMs))
            _playbackState.update { it.copy(positionMs = positionMs) }
        }
    }

    fun cycleRepeatMode() {
        _playbackState.update { state ->
            val next = when (state.repeatMode) {
                RepeatMode.NONE -> RepeatMode.REPEAT_SURAH
                RepeatMode.REPEAT_SURAH -> RepeatMode.REPEAT_AYAH
                RepeatMode.REPEAT_AYAH -> RepeatMode.NONE
            }
            state.copy(repeatMode = next)
        }
    }

    fun stop() {
        releasePlayer()
        _playbackState.value = AudioPlaybackState()
        stopForegroundNotification()
    }

    fun clearError() {
        _playbackState.update { it.copy(errorMessage = null) }
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null && _playbackState.value.isPlaying) {
                    runCatching {
                        _playbackState.update {
                            it.copy(
                                positionMs = mp.currentPosition.coerceAtLeast(0),
                                durationMs = mp.duration.coerceAtLeast(it.durationMs)
                            )
                        }
                    }
                }
                delay(350)
            }
        }
    }

    private fun startForegroundNotification(title: String, isPlaying: Boolean) {
        runCatching {
            val intent = Intent(context, QuranAudioService::class.java).apply {
                putExtra(QuranAudioService.EXTRA_TITLE, title)
                putExtra(QuranAudioService.EXTRA_IS_PLAYING, isPlaying)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }

    private fun stopForegroundNotification() {
        runCatching {
            QuranAudioService.stopService(context)
        }
    }

    private fun releasePlayer() {
        progressJob?.cancel()
        mediaPlayer?.runCatching {
            if (isPlaying) stop()
            reset()
            release()
        }
        mediaPlayer = null
    }
}
