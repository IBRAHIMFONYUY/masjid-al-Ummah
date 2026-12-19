package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.util.Locale

class ArabicSpeechHelper(private val context: Context) {
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingUtterance: Triple<String, String, Boolean>? = null
    private var ayahPlayer: MediaPlayer? = null
    private var toneGenerator: ToneGenerator? = null

    private val _hasArabicVoice = MutableStateFlow(true)
    val hasArabicVoice: StateFlow<Boolean> = _hasArabicVoice.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    init {
        toneGenerator = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 65) }.getOrNull()
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    runCatching {
                        val localTts = tts ?: return@runCatching
                        localTts.setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .build()
                        )
                        val arLocale = Locale.forLanguageTag("ar-SA")
                        val res = localTts.setLanguage(arLocale)
                        val fallbackRes = if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                            localTts.setLanguage(Locale.forLanguageTag("ar"))
                        } else {
                            res
                        }
                        val available = fallbackRes != TextToSpeech.LANG_MISSING_DATA &&
                            fallbackRes != TextToSpeech.LANG_NOT_SUPPORTED
                        _hasArabicVoice.value = available
                        localTts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {
                                _isSpeaking.value = true
                            }

                            override fun onDone(utteranceId: String?) {
                                _isSpeaking.value = false
                            }

                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                _isSpeaking.value = false
                            }

                            override fun onError(utteranceId: String?, errorCode: Int) {
                                _isSpeaking.value = false
                            }
                        })
                        ttsReady = true
                        val queued = pendingUtterance
                        pendingUtterance = null
                        if (queued != null) {
                            speakArabic(queued.first, queued.second, queued.third)
                        }
                    }
                }
            }
        }
    }

    fun speakArabic(arabicText: String, fallbackLatin: String = "", slow: Boolean = false) {
        stopAyahAudio()
        val engine = tts ?: return
        if (!ttsReady) {
            pendingUtterance = Triple(arabicText, fallbackLatin, slow)
            return
        }
        runCatching {
            engine.setSpeechRate(if (slow) 0.56f else 0.84f)
            val textToRead = if (_hasArabicVoice.value) arabicText else fallbackLatin.ifBlank { arabicText }
            _isSpeaking.value = true
            engine.speak(textToRead, TextToSpeech.QUEUE_FLUSH, null, "noorul_${System.currentTimeMillis()}")
        }.onFailure {
            _isSpeaking.value = false
        }
    }

    /**
     * For complete Qur'anic Ayat lessons, prefers real Alafasy recitation (local cached MP3 first,
     * then CDN stream) and falls back seamlessly to Arabic TTS when offline & not yet downloaded.
     */
    fun playQuranAyahOrSpeak(
        globalAyahNumber: Int?,
        arabicText: String,
        fallbackLatin: String,
        slow: Boolean = false
    ) {
        if (globalAyahNumber == null || slow) {
            speakArabic(arabicText, fallbackLatin, slow = slow)
            return
        }
        stopAyahAudio()
        val localFile = findCachedAyahMp3(globalAyahNumber)
        val source = localFile?.absolutePath
            ?: "https://cdn.islamic.network/quran/audio/128/ar.alafasy/$globalAyahNumber.mp3"

        val started = runCatching {
            val mp = MediaPlayer()
            ayahPlayer = mp
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            mp.setOnPreparedListener { player ->
                if (ayahPlayer === player) {
                    _isSpeaking.value = true
                    player.start()
                }
            }
            mp.setOnCompletionListener {
                stopAyahAudio()
            }
            mp.setOnErrorListener { _, _, _ ->
                stopAyahAudio()
                speakArabic(arabicText, fallbackLatin, slow = false)
                true
            }
            mp.setDataSource(source)
            mp.prepareAsync()
        }.isSuccess

        if (!started) {
            speakArabic(arabicText, fallbackLatin, slow = false)
        }
    }

    private fun findCachedAyahMp3(globalNumber: Int): File? {
        val base = File(context.filesDir, "quran_offline/audio")
        if (!base.exists()) return null
        return base.walkTopDown().maxDepth(3)
            .firstOrNull { it.isFile && it.name == "$globalNumber.mp3" && it.length() > 1024L }
    }

    fun playFeedbackTone(isCorrect: Boolean, enabled: Boolean) {
        if (!enabled) return
        runCatching {
            val tone = if (isCorrect) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_BEEP2
            toneGenerator?.startTone(tone, if (isCorrect) 140 else 220)
        }
    }

    fun playLessonFanfare(enabled: Boolean) {
        if (!enabled) return
        runCatching {
            toneGenerator?.startTone(ToneGenerator.TONE_CDMA_CONFIRM, 280)
        }
    }

    fun stopAyahAudio() {
        val mp = ayahPlayer
        ayahPlayer = null
        _isSpeaking.value = false
        if (mp != null) {
            runCatching { mp.stop() }
            runCatching { mp.reset() }
            runCatching { mp.release() }
        }
    }

    fun release() {
        stopAyahAudio()
        runCatching {
            toneGenerator?.release()
            toneGenerator = null
        }
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }

    companion object {
        fun openInstallArabicVoice(context: Context) {
            val intent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(intent) }
        }
    }
}
