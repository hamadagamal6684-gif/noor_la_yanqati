package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.staticdata.FaresAbbadAudioTrack
import com.example.data.staticdata.RecitersData
import com.example.model.Reciter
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
import java.util.concurrent.TimeUnit

enum class AudioTrackKind {
    QURAN,
    ADHKAR,
    DUAS,
    PRAYER
}

data class QuranAudioState(
    val activeTrackKind: AudioTrackKind = AudioTrackKind.QURAN,
    val activeTrackId: String? = null,
    val surahNumber: Int? = null,
    val surahName: String = "",
    val trackTitle: String = "",
    val trackSubtitle: String = "",
    val reciter: Reciter = RecitersData.defaultReciter,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isOfflinePlayback: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val errorMessage: String? = null,
    val downloadingSurahs: Map<String, Float> = emptyMap(),
    val downloadedKeys: Set<String> = emptySet()
)

class QuranAudioManager(context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val audioDir: File = File(context.filesDir, "quran_audio").apply { mkdirs() }
    private val faresAudioDir: File = File(context.filesDir, "fares_abbad_audio").apply { mkdirs() }

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _state = MutableStateFlow(QuranAudioState())
    val state: StateFlow<QuranAudioState> = _state.asStateFlow()

    init {
        refreshDownloadedKeys()
    }

    fun keyFor(reciterId: String, surahNumber: Int): String = "${reciterId}_$surahNumber"

    private fun localFile(reciterId: String, surahNumber: Int): File {
        val dir = File(audioDir, reciterId).apply { mkdirs() }
        return File(dir, "${surahNumber.toString().padStart(3, '0')}.mp3")
    }

    private fun localTrackFile(trackId: String): File {
        return File(faresAudioDir, "$trackId.mp3")
    }

    fun isSurahDownloaded(reciterId: String, surahNumber: Int): Boolean {
        val f = localFile(reciterId, surahNumber)
        return f.exists() && f.length() > 1024L
    }

    fun isTrackDownloaded(trackId: String): Boolean {
        val f = localTrackFile(trackId)
        return f.exists() && f.length() > 1024L
    }

    fun refreshDownloadedKeys() {
        val keys = mutableSetOf<String>()
        audioDir.listFiles()?.forEach { reciterDir ->
            if (reciterDir.isDirectory) {
                reciterDir.listFiles()?.forEach { file ->
                    if (file.extension == "mp3" && file.length() > 1024L) {
                        val surahNum = file.nameWithoutExtension.toIntOrNull()
                        if (surahNum != null) {
                            keys.add(keyFor(reciterDir.name, surahNum))
                        }
                    }
                }
            }
        }
        faresAudioDir.listFiles()?.forEach { file ->
            if (file.extension == "mp3" && file.length() > 1024L) {
                keys.add(file.nameWithoutExtension)
            }
        }
        _state.update { it.copy(downloadedKeys = keys) }
    }

    fun playSurah(surahNumber: Int, surahName: String, reciter: Reciter) {
        val current = _state.value
        val trackId = keyFor(reciter.id, surahNumber)
        if (current.activeTrackId == trackId && mediaPlayer != null) {
            togglePlayPause()
            return
        }

        val cachedFile = localFile(reciter.id, surahNumber)
        val useOffline = cachedFile.exists() && cachedFile.length() > 1024L
        startPlayback(
            kind = AudioTrackKind.QURAN,
            trackId = trackId,
            surahNumber = surahNumber,
            surahName = surahName,
            trackTitle = "سورة $surahName",
            trackSubtitle = reciter.nameAr,
            reciter = reciter,
            source = if (useOffline) cachedFile.absolutePath else reciter.urlForSurah(surahNumber),
            isOffline = useOffline
        )
    }

    fun playCustomTrack(track: FaresAbbadAudioTrack, kind: AudioTrackKind) {
        val current = _state.value
        if (current.activeTrackId == track.id && mediaPlayer != null) {
            togglePlayPause()
            return
        }

        val cachedFile = localTrackFile(track.id)
        val useOffline = cachedFile.exists() && cachedFile.length() > 1024L
        startPlayback(
            kind = kind,
            trackId = track.id,
            surahNumber = null,
            surahName = "",
            trackTitle = track.titleAr,
            trackSubtitle = track.subtitleAr,
            reciter = _state.value.reciter,
            source = if (useOffline) cachedFile.absolutePath else track.url,
            isOffline = useOffline
        )
    }

    fun playBundledAdhan(appContext: Context) {
        val trackId = "bundled_adhan"
        if (_state.value.activeTrackId == trackId && mediaPlayer != null) {
            togglePlayPause()
            return
        }
        val uri = android.net.Uri.parse("android.resource://${appContext.packageName}/${com.example.R.raw.adhan}")
        releasePlayer()
        _state.update {
            it.copy(
                activeTrackKind = AudioTrackKind.PRAYER,
                activeTrackId = trackId,
                surahNumber = null,
                surahName = "",
                trackTitle = "الأذان الشرعي",
                trackSubtitle = "يعمل دون إنترنت",
                isPlaying = false,
                isBuffering = true,
                isOfflinePlayback = true,
                positionMs = 0,
                durationMs = 0,
                errorMessage = null
            )
        }
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(appContext, uri)
                setOnPreparedListener { mp ->
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = true,
                            durationMs = mp.duration.coerceAtLeast(0),
                            errorMessage = null
                        )
                    }
                    mp.start()
                    startProgressTracking()
                }
                setOnCompletionListener {
                    _state.update { it.copy(isPlaying = false, positionMs = it.durationMs) }
                    progressJob?.cancel()
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (_: Exception) {
            _state.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = "تعذر تشغيل صوت الأذان."
                )
            }
        }
    }

    private fun startPlayback(
        kind: AudioTrackKind,
        trackId: String,
        surahNumber: Int?,
        surahName: String,
        trackTitle: String,
        trackSubtitle: String,
        reciter: Reciter,
        source: String,
        isOffline: Boolean
    ) {
        releasePlayer()
        _state.update {
            it.copy(
                activeTrackKind = kind,
                activeTrackId = trackId,
                surahNumber = surahNumber,
                surahName = surahName,
                trackTitle = trackTitle,
                trackSubtitle = trackSubtitle,
                reciter = reciter,
                isPlaying = false,
                isBuffering = true,
                isOfflinePlayback = isOffline,
                positionMs = 0,
                durationMs = 0,
                errorMessage = null
            )
        }

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(source)
                setOnPreparedListener { mp ->
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = true,
                            durationMs = mp.duration.coerceAtLeast(0),
                            errorMessage = null
                        )
                    }
                    mp.start()
                    startProgressTracking()
                }
                setOnCompletionListener {
                    _state.update { it.copy(isPlaying = false, positionMs = it.durationMs) }
                    progressJob?.cancel()
                }
                setOnErrorListener { _, _, _ ->
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = false,
                            errorMessage = if (isOffline) {
                                "تعذر تشغيل الملف الصوتي المحفوظ."
                            } else {
                                "تعذر التشغيل. تأكد من الاتصال بالإنترنت أو حمّل المقطع للاستماع دون إنترنت."
                            }
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (_: Exception) {
            _state.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = "تعذر بدء التشغيل الصوتي."
                )
            }
        }
    }

    fun togglePlayPause() {
        val player = mediaPlayer ?: return
        try {
            if (player.isPlaying) {
                player.pause()
                _state.update { it.copy(isPlaying = false) }
                progressJob?.cancel()
            } else {
                player.start()
                _state.update { it.copy(isPlaying = true, errorMessage = null) }
                startProgressTracking()
            }
        } catch (_: Exception) {
            // Ignore invalid state
        }
    }

    fun seekTo(positionMs: Int) {
        val player = mediaPlayer ?: return
        try {
            val clamped = positionMs.coerceIn(0, _state.value.durationMs.coerceAtLeast(0))
            player.seekTo(clamped)
            _state.update { it.copy(positionMs = clamped) }
        } catch (_: Exception) {
            // Ignore seek failure
        }
    }

    fun skipBy(deltaMs: Int) {
        seekTo(_state.value.positionMs + deltaMs)
    }

    fun stopPlayback() {
        releasePlayer()
        _state.update {
            it.copy(
                activeTrackId = null,
                surahNumber = null,
                surahName = "",
                trackTitle = "",
                trackSubtitle = "",
                isPlaying = false,
                isBuffering = false,
                positionMs = 0,
                durationMs = 0,
                errorMessage = null
            )
        }
    }

    fun downloadSurah(surahNumber: Int, reciter: Reciter) {
        val key = keyFor(reciter.id, surahNumber)
        downloadToFile(key = key, url = reciter.urlForSurah(surahNumber), target = localFile(reciter.id, surahNumber))
    }

    fun downloadCustomTrack(track: FaresAbbadAudioTrack) {
        downloadToFile(key = track.id, url = track.url, target = localTrackFile(track.id))
    }

    private fun downloadToFile(key: String, url: String, target: File) {
        if (_state.value.downloadingSurahs.containsKey(key)) return

        scope.launch {
            _state.update {
                it.copy(
                    downloadingSurahs = it.downloadingSurahs + (key to 0f),
                    errorMessage = null
                )
            }
            val success = withContext(Dispatchers.IO) {
                val temp = File(target.parentFile, "${target.name}.tmp")
                try {
                    val request = Request.Builder()
                        .url(url)
                        .header("User-Agent", "NoorLaYanqati-Android/1.0")
                        .build()
                    httpClient.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) return@withContext false
                        val body = response.body ?: return@withContext false
                        val totalBytes = body.contentLength()
                        var downloaded = 0L
                        body.byteStream().use { input ->
                            FileOutputStream(temp).use { output ->
                                val buffer = ByteArray(8192)
                                while (true) {
                                    val read = input.read(buffer)
                                    if (read == -1) break
                                    output.write(buffer, 0, read)
                                    downloaded += read
                                    if (totalBytes > 0) {
                                        val progress = (downloaded.toFloat() / totalBytes).coerceIn(0f, 1f)
                                        _state.update { s ->
                                            s.copy(downloadingSurahs = s.downloadingSurahs + (key to progress))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (target.exists()) target.delete()
                    temp.renameTo(target)
                } catch (_: Exception) {
                    temp.delete()
                    false
                }
            }
            _state.update {
                val updatedDownloads = it.downloadingSurahs - key
                it.copy(
                    downloadingSurahs = updatedDownloads,
                    errorMessage = if (success) null else "تعذر تحميل الملف الصوتي. تحقق من اتصال الإنترنت."
                )
            }
            refreshDownloadedKeys()
        }
    }

    fun deleteDownloadedSurah(surahNumber: Int, reciter: Reciter) {
        localFile(reciter.id, surahNumber).delete()
        refreshDownloadedKeys()
    }

    fun deleteDownloadedCustomTrack(trackId: String) {
        localTrackFile(trackId).delete()
        refreshDownloadedKeys()
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    private fun startProgressTracking() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null && mp.isPlaying) {
                    _state.update {
                        it.copy(
                            positionMs = mp.currentPosition,
                            durationMs = mp.duration.coerceAtLeast(it.durationMs)
                        )
                    }
                }
                delay(500)
            }
        }
    }

    fun releasePlayer() {
        progressJob?.cancel()
        progressJob = null
        mediaPlayer?.let { mp ->
            try {
                if (mp.isPlaying) mp.stop()
                mp.reset()
                mp.release()
            } catch (_: Exception) {
                // Ignore
            }
        }
        mediaPlayer = null
    }
}
