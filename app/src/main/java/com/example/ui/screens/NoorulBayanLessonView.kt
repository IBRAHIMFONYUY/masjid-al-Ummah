package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.NoorulBayanData
import com.example.data.NoorulChallenge
import com.example.data.NoorulChallengeType
import com.example.data.NoorulLesson
import com.example.data.tr
import com.example.data.trText
import com.example.data.LocalAppLanguage
import com.example.ui.components.InfoBadge
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldInk
import com.example.ui.theme.DeepEmeraldCard
import com.example.ui.theme.EmeraldGlassButton
import com.example.ui.theme.EmeraldMutedText
import com.example.ui.theme.QuranArabicFontFamily
import kotlinx.coroutines.delay

/**
 * Full-focus Duolingo-style interactive lesson runner with:
 * - Real Arabic TTS & offline-first Alafasy Ayah recitation
 * - SpeechRecognizer voice validation + live RMS volume meter
 * - Animated hands-free Auto-Advance after valid pronunciation
 * - Word-by-word tappable breakdowns on Qur'anic Ayat
 * - Smart mistake review queue (missed items return at end of lesson)
 * - Offline sound feedback chimes
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoorulBayanLessonView(
    lesson: NoorulLesson,
    speechHelper: ArabicSpeechHelper,
    autoAdvanceEnabled: Boolean = true,
    soundFxEnabled: Boolean = true,
    onToggleAutoAdvance: (Boolean) -> Unit = {},
    onToggleSoundFx: (Boolean) -> Unit = {},
    onCompleteLesson: (xpEarned: Int, solvedCount: Int) -> Unit,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    val appLanguage = LocalAppLanguage.current
    val hasArabicVoice by speechHelper.hasArabicVoice.collectAsStateWithLifecycle()
    val isSpeaking by speechHelper.isSpeaking.collectAsStateWithLifecycle()
    BackHandler { onExit() }

    // Dynamic queue so missed items return at the end for real mastery
    val queue = remember(lesson.id) { mutableStateListOf<NoorulChallenge>().apply { addAll(lesson.challenges) } }
    val requeuedIds = remember(lesson.id) { mutableSetOf<String>() }
    val initialCount = lesson.challenges.size.coerceAtLeast(1)

    var challengeIndex by remember(lesson.id) { mutableIntStateOf(0) }
    var hearts by remember(lesson.id) { mutableIntStateOf(5) }
    var solvedCount by remember(lesson.id) { mutableIntStateOf(0) }
    var comboCount by remember(lesson.id) { mutableIntStateOf(0) }
    var isFinished by remember(lesson.id) { mutableStateOf(false) }

    // Per-challenge interactive states
    var selectedOption by remember(lesson.id, challengeIndex) { mutableStateOf<String?>(null) }
    var feedbackState by remember(lesson.id, challengeIndex) { mutableStateOf<Boolean?>(null) }
    var heardTranscript by remember(lesson.id, challengeIndex) { mutableStateOf<String?>(null) }
    var isListening by remember(lesson.id, challengeIndex) { mutableStateOf(false) }
    var rmsLevel by remember(lesson.id, challengeIndex) { mutableFloatStateOf(0f) }
    var speechError by remember(lesson.id, challengeIndex) { mutableStateOf<String?>(null) }
    var useFallbackQuiz by remember(lesson.id, challengeIndex) { mutableStateOf(false) }
    var autoAdvanceProgress by remember(lesson.id, challengeIndex) { mutableFloatStateOf(0f) }
    var autoAdvancePaused by remember(lesson.id, challengeIndex) { mutableStateOf(false) }
    val builtLetters = remember(lesson.id, challengeIndex) { mutableStateListOf<String>() }

    val challenge = queue.getOrNull(challengeIndex)
    val isReviewItem = challenge != null && challengeIndex >= initialCount

    fun advanceNext() {
        if (challengeIndex + 1 < queue.size) {
            challengeIndex++
        } else {
            speechHelper.playLessonFanfare(soundFxEnabled)
            isFinished = true
        }
    }

    // Auto-play target Arabic letter / word / real Qur'an ayah when a challenge opens
    LaunchedEffect(challenge?.id, challengeIndex) {
        if (challenge != null) {
            speechHelper.playQuranAyahOrSpeak(
                globalAyahNumber = challenge.quranGlobalAyah,
                arabicText = challenge.spokenText,
                fallbackLatin = challenge.transliteration,
                slow = false
            )
        }
    }

    // Hands-free Duolingo auto-advance countdown on correct answer!
    LaunchedEffect(feedbackState, autoAdvanceEnabled, autoAdvancePaused, challengeIndex) {
        if (feedbackState == true && autoAdvanceEnabled && !autoAdvancePaused) {
            val steps = 15
            for (i in 1..steps) {
                autoAdvanceProgress = i.toFloat() / steps.toFloat()
                delay(100L)
            }
            advanceNext()
        } else {
            autoAdvanceProgress = 0f
        }
    }

    val speechRecognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else {
            null
        }
    }

    DisposableEffect(speechRecognizer) {
        onDispose {
            speechHelper.stopAyahAudio()
            runCatching { speechRecognizer?.destroy() }
        }
    }

    fun handleValidationResult(isCorrect: Boolean, target: NoorulChallenge) {
        feedbackState = isCorrect
        speechHelper.playFeedbackTone(isCorrect, soundFxEnabled)
        if (isCorrect) {
            solvedCount++
            comboCount++
        } else {
            comboCount = 0
            hearts = (hearts - 1).coerceAtLeast(1)
            if (target.id !in requeuedIds) {
                requeuedIds.add(target.id)
                queue.add(target)
            }
        }
    }

    fun startArabicListening(targetChallenge: NoorulChallenge) {
        speechHelper.stopAyahAudio()
        val recognizer = speechRecognizer
        if (recognizer == null) {
            speechError = trText(
                appLanguage,
                "Speech recognition unavailable on this device. Tap 'Switch to Quiz' below.",
                "La reconnaissance vocale n'est pas disponible sur cet appareil. Appuyez sur « Passer au quiz ».",
                "التعرف على الصوت غير متاح على هذا الجهاز. اضغط على «التبديل إلى الاختبار» أدناه."
            )
            return
        }
        speechError = null
        heardTranscript = null
        rmsLevel = 0f
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { isListening = true }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {
                rmsLevel = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
            }
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                isListening = false
                rmsLevel = 0f
            }
            override fun onError(error: Int) {
                isListening = false
                rmsLevel = 0f
                speechError = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> trText(
                        appLanguage,
                        "Didn't hear Arabic speech clearly — tap Mic and speak close to the microphone.",
                        "Aucune voix arabe détectée — appuyez sur le micro et parlez plus près.",
                        "لم يُسمع النطق العربي بوضوح — اضغط على الميكروفون وتحدث بالقرب منه."
                    )
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> trText(
                        appLanguage,
                        "Speech check needs internet unless an offline Arabic voice pack is downloaded — tap Quiz mode to continue offline.",
                        "La reconnaissance vocale nécessite internet sans pack vocal arabe hors ligne — utilisez le mode Quiz.",
                        "التعرف على الصوت يحتاج إلى الإنترنت ما لم يتم تحميل حزمة العربية — يمكنك المتابعة بوضع الاختبار."
                    )
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> trText(
                        appLanguage,
                        "Microphone permission is required to validate your speech.",
                        "L'autorisation du micro est requise pour valider votre prononciation.",
                        "إذن الميكروفون مطلوب للتحقق من نطقك."
                    )
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> trText(
                        appLanguage,
                        "Microphone is busy — wait a moment and tap Mic again.",
                        "Le micro est occupé — patientez un instant et réessayez.",
                        "الميكروفون مشغول — انتظر لحظة ثم حاول مجدداً."
                    )
                    else -> trText(
                        appLanguage,
                        "Didn't catch that clearly — tap Mic to try again or switch to Quiz.",
                        "Pas bien entendu — appuyez sur le micro pour réessayer ou passez au quiz.",
                        "لم أسمع بوضوح — اضغط على الميكروفون للمحاولة مجدداً أو انتقل إلى الاختبار."
                    )
                }
            }
            override fun onResults(results: Bundle?) {
                isListening = false
                rmsLevel = 0f
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                heardTranscript = matches.firstOrNull()
                val ok = NoorulBayanData.matchSpokenArabic(matches, targetChallenge)
                handleValidationResult(ok, targetChallenge)
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!partial.isNullOrBlank()) heardTranscript = partial
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ar-SA")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        runCatching {
            recognizer.cancel()
            recognizer.startListening(intent)
        }.onFailure {
            isListening = false
            speechError = trText(
                appLanguage,
                "Could not start microphone. Try again or use Quiz mode.",
                "Impossible de démarrer le micro. Réessayez ou utilisez le mode quiz.",
                "تعذر تشغيل الميكروفون. حاول مجدداً أو استخدم وضع الاختبار."
            )
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && challenge != null) {
            startArabicListening(challenge)
        } else {
            speechError = trText(
                appLanguage,
                "Microphone permission is needed to validate pronunciation. You can also tap 'Switch to Quiz'.",
                "L'autorisation du micro est nécessaire pour valider la prononciation. Vous pouvez aussi appuyer sur « Passer au quiz ».",
                "إذن الميكروفون مطلوب للتحقق من النطق. يمكنك أيضاً الضغط على «التبديل إلى الاختبار»."
            )
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "micPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "pulseScale"
    )

    if (isFinished) {
        val accuracyPct = if (queue.isNotEmpty()) ((solvedCount.toFloat() / queue.size.toFloat()) * 100).toInt().coerceIn(0, 100) else 100
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = DeepEmeraldCard, contentColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(68.dp))
                Text(
                    text = tr("Masha'Allah! Lesson Complete", "Mach'Allah ! Leçon terminée", "ما شاء الله! اكتمل الدرس"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = ChampagneGold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NoorulStatBadge(Icons.Rounded.Star, "+${lesson.xpReward} XP", ChampagneGold)
                    NoorulStatBadge(
                        Icons.Rounded.CheckCircle,
                        tr("$accuracyPct% Mastery", "$accuracyPct % Maîtrise", "إتقان $accuracyPct%"),
                        Color(0xFF81C784)
                    )
                }
                if (requeuedIds.isNotEmpty()) {
                    Text(
                        text = tr(
                            "You reviewed and mastered ${requeuedIds.size} tricky item(s)!",
                            "Vous avez révisé et maîtrisé ${requeuedIds.size} élément(s) difficile(s) !",
                            "لقد راجعت وأتقنت ${requeuedIds.size} عنصراً صعباً!"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldMutedText,
                        textAlign = TextAlign.Center
                    )
                }
                Button(
                    onClick = {
                        onCompleteLesson(lesson.xpReward, solvedCount)
                        onExit()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ChampagneGoldInk),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("nb_lesson_finish_button")
                ) {
                    Text(tr("Save Progress & Continue", "Enregistrer et continuer", "حفظ التقدم والمتابعة"), fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    if (challenge == null) return

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Progress & Utility Controls Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = onExit,
                modifier = Modifier.testTag("nb_lesson_close_button")
            ) {
                Icon(Icons.Rounded.Close, contentDescription = tr("Exit lesson", "Quitter la leçon", "إنهاء الدرس"))
            }
            LinearProgressIndicator(
                progress = { ((challengeIndex + 1).toFloat() / queue.size.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier
                    .weight(1f)
                    .height(10.dp),
                color = MaterialTheme.colorScheme.primary
            )
            IconButton(
                onClick = { onToggleAutoAdvance(!autoAdvanceEnabled) },
                modifier = Modifier.testTag("nb_toggle_autoadvance_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoMode,
                    contentDescription = if (autoAdvanceEnabled) tr("Disable auto-advance", "Désactiver l'avance auto", "تعطيل الانتقال التلقائي") else tr("Enable auto-advance", "Activer l'avance auto", "تفعيل الانتقال التلقائي"),
                    tint = if (autoAdvanceEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = { onToggleSoundFx(!soundFxEnabled) },
                modifier = Modifier.testTag("nb_toggle_sfx_button")
            ) {
                Icon(
                    imageVector = if (soundFxEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    contentDescription = if (soundFxEnabled) tr("Mute chimes", "Couper les sons", "كتم الأصوات") else tr("Enable chimes", "Activer les sons", "تفعيل الأصوات"),
                    tint = if (soundFxEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = tr("Hearts", "Vies", "القلوب"), tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(14.dp))
                    Text("$hearts", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
        }

        // Optional prompt to install offline Arabic TTS pack if missing
        if (!hasArabicVoice) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(
                        text = tr(
                            "Tip: Install Android's Arabic voice for crisp offline letter speech.",
                            "Astuce : installez la voix arabe Android pour une prononciation hors ligne claire.",
                            "نصيحة: ثبّت الصوت العربي على أندرويد لنطق واضح للحروف بدون إنترنت."
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { ArabicSpeechHelper.openInstallArabicVoice(context) }) {
                        Text(tr("Install", "Installer", "تثبيت"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Main Interactive Challenge Card
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isReviewItem) {
                        InfoBadge(
                            label = tr("Previous Mistake Review", "Révision d'une erreur", "مراجعة خطأ سابق"),
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        )
                    } else {
                        InfoBadge(
                            label = when (challenge.type) {
                                NoorulChallengeType.SPEAK_REPEAT -> if (useFallbackQuiz) tr("Listen & Match", "Écouter & associer", "استمع وطابق") else tr("Speak & Validate", "Parler & valider", "انطق وتحقق")
                                NoorulChallengeType.LISTEN_CHOOSE -> tr("Listening Drill", "Exercice d'écoute", "تدريب استماع")
                                NoorulChallengeType.BUILD_WORD -> tr("Build & Join", "Former & lier", "ركّب وصل الحروف")
                                NoorulChallengeType.IDENTIFY_MEANING -> tr("Recognition", "Reconnaissance", "تعرّف على المعنى")
                            },
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text(
                        text = "${challengeIndex + 1}/${queue.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    text = challenge.promptTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                // Large Deep Emerald Arabic Stage Card
                val showArabicGlyph = challenge.type != NoorulChallengeType.LISTEN_CHOOSE || feedbackState != null
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DeepEmeraldCard,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 20.dp, horizontal = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (showArabicGlyph) challenge.displayArabic else "؟",
                            fontFamily = QuranArabicFontFamily,
                            fontSize = when {
                                !showArabicGlyph -> 58.sp
                                challenge.displayArabic.length > 35 -> 24.sp
                                challenge.displayArabic.length > 14 -> 29.sp
                                else -> 54.sp
                            },
                            lineHeight = when {
                                challenge.displayArabic.length > 35 -> 44.sp
                                challenge.displayArabic.length > 14 -> 48.sp
                                else -> 72.sp
                            },
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        if (showArabicGlyph && challenge.transliteration.isNotBlank()) {
                            Text(
                                text = buildString {
                                    append(challenge.transliteration)
                                    if (challenge.meaning.isNotBlank()) append(" · \"${challenge.meaning}\"")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldMutedText,
                                textAlign = TextAlign.Center
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilledTonalButton(
                                onClick = {
                                    speechHelper.playQuranAyahOrSpeak(
                                        globalAyahNumber = challenge.quranGlobalAyah,
                                        arabicText = challenge.spokenText,
                                        fallbackLatin = challenge.transliteration,
                                        slow = false
                                    )
                                },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = ChampagneGold,
                                    contentColor = ChampagneGoldInk
                                ),
                                modifier = Modifier
                                    .scale(if (isSpeaking) 1.04f else 1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("nb_speak_normal_button")
                            ) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Rounded.GraphicEq else Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    when {
                                        isSpeaking -> tr("Speaking...", "Lecture...", "جاري النطق...")
                                        challenge.quranGlobalAyah != null -> tr("Recite", "Réciter", "تلاوة")
                                        else -> tr("Listen", "Écouter", "استماع")
                                    }
                                )
                            }
                            FilledTonalButton(
                                onClick = {
                                    speechHelper.speakArabic(challenge.spokenText, challenge.transliteration, slow = true)
                                },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = EmeraldGlassButton,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("nb_speak_slow_button")
                            ) {
                                Icon(Icons.Rounded.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Slow", "Lent", "بطيء"))
                            }
                        }
                    }
                }

                // Tappable Word-by-Word Breakdown Chips for Complete Ayat!
                if (challenge.wordParts.isNotEmpty() && showArabicGlyph) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = tr("Tap any word to hear it individually:", "Appuyez sur un mot pour l'écouter :", "اضغط على أي كلمة لسماعها منفردة:"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            challenge.wordParts.forEach { part ->
                                Surface(
                                    onClick = { speechHelper.speakArabic(part.arabic, part.transliteration, slow = true) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = part.arabic,
                                            fontFamily = QuranArabicFontFamily,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = part.meaning,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Interaction Area based on challenge type
                if (challenge.type == NoorulChallengeType.SPEAK_REPEAT && !useFallbackQuiz) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isListening) {
                                Box(
                                    modifier = Modifier
                                        .size((90 + (rmsLevel * 28)).dp)
                                        .background(Color(0xFFD32F2F).copy(alpha = 0.18f), CircleShape)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .scale(if (isListening) pulseScale else 1f)
                                    .size(82.dp)
                                    .background(
                                        color = if (isListening) Color(0xFFD32F2F) else MaterialTheme.colorScheme.primary,
                                        shape = CircleShape
                                    )
                                    .clickable(enabled = feedbackState != true) {
                                        if (isListening) {
                                            runCatching { speechRecognizer?.stopListening() }
                                            isListening = false
                                            rmsLevel = 0f
                                        } else {
                                            val granted = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.RECORD_AUDIO
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (granted) {
                                                startArabicListening(challenge)
                                            } else {
                                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        }
                                    }
                                    .testTag("nb_mic_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isListening) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                                    contentDescription = tr("Tap to repeat aloud", "Appuyez pour répéter à voix haute", "اضغط للتكرار بصوت مسموع"),
                                    tint = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }

                        if (isListening) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.height(32.dp)
                            ) {
                                val weights = listOf(0.55f, 0.85f, 1f, 0.8f, 0.5f)
                                weights.forEachIndexed { idx, w ->
                                    val phase = if (idx % 2 == 0) pulseScale else (2.15f - pulseScale)
                                    val barHeight = (10f + (rmsLevel * 20f * w * phase)).coerceIn(8f, 30f)
                                    Box(
                                        modifier = Modifier
                                            .width(6.dp)
                                            .height(barHeight.dp)
                                            .background(Color(0xFFD32F2F), RoundedCornerShape(50))
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (isListening) tr("Listening in Arabic... repeat clearly", "Écoute en arabe... répétez clairement", "جاري الاستماع بالعربية... كرر بوضوح") else tr("Tap mic & repeat aloud", "Appuyez sur le micro et répétez", "اضغط على الميكروفون وكرر بصوتك"),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )

                        if (feedbackState == true) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFFD8F3DC),
                                border = BorderStroke(1.dp, Color(0xFF2D6A4F))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF1B4332),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = tr("Pronunciation matched!", "Prononciation validée !", "النطق صحيح ومطابق!"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1B4332)
                                    )
                                }
                            }
                        }

                        if (!heardTranscript.isNullOrBlank()) {
                            Text(
                                text = tr("Heard: \"$heardTranscript\"", "Entendu : « $heardTranscript »", "المسموع: «$heardTranscript»"),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        val currentSpeechError = speechError
                        if (!currentSpeechError.isNullOrBlank()) {
                            Text(
                                text = currentSpeechError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                        }

                        TextButton(
                            onClick = { useFallbackQuiz = true },
                            modifier = Modifier.testTag("nb_switch_to_quiz_button")
                        ) {
                            Icon(Icons.Rounded.Hearing, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(tr("Can't speak now? Switch to Tap Quiz", "Impossible de parler ? Passer au quiz tactile", "لا يمكنك التحدث الآن؟ انتقل إلى اختبار اللمس"))
                        }
                    }
                } else if (challenge.type == NoorulChallengeType.BUILD_WORD) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 66.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                if (builtLetters.isEmpty()) {
                                    Text(
                                        tr("Tap letters below in reading order →", "Touchez les lettres dans l'ordre de lecture →", "اضغط على الحروف أدناه بترتيب القراءة ←"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    Text(
                                        text = builtLetters.joinToString(""),
                                        fontFamily = QuranArabicFontFamily,
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (feedbackState != null && challenge.breakdownFormula.isNotBlank()) {
                                    Text(
                                        text = challenge.breakdownFormula,
                                        fontFamily = QuranArabicFontFamily,
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            challenge.options.forEach { tile ->
                                Surface(
                                    onClick = {
                                        if (feedbackState == null && builtLetters.size < challenge.builderLetters.size) {
                                            builtLetters.add(tile)
                                            speechHelper.speakArabic(tile, tile, slow = true)
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                                    modifier = Modifier.size(60.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = tile,
                                            fontFamily = QuranArabicFontFamily,
                                            fontSize = 28.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            TextButton(
                                onClick = { if (builtLetters.isNotEmpty()) builtLetters.removeAt(builtLetters.lastIndex) },
                                enabled = builtLetters.isNotEmpty() && feedbackState == null
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(tr("Undo", "Annuler", "تراجع"))
                            }
                            Button(
                                onClick = {
                                    val attempt = builtLetters.joinToString("")
                                    val ok = NoorulBayanData.normalizeArabicForSpeech(attempt) ==
                                        NoorulBayanData.normalizeArabicForSpeech(challenge.correctOption)
                                    speechHelper.speakArabic(challenge.spokenText, challenge.transliteration, slow = false)
                                    handleValidationResult(ok, challenge)
                                },
                                enabled = builtLetters.size == challenge.builderLetters.size && feedbackState == null,
                                modifier = Modifier.testTag("nb_check_word_button")
                            ) {
                                Text(tr("Check Word", "Vérifier le mot", "تحقق من الكلمة"))
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        challenge.options.forEach { option ->
                            val isSelected = selectedOption == option
                            val isCorrectOpt = option == challenge.correctOption
                            val bgColor = when {
                                feedbackState != null && isCorrectOpt -> Color(0xFFD8F3DC)
                                feedbackState == false && isSelected && !isCorrectOpt -> MaterialTheme.colorScheme.errorContainer
                                isSelected -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceContainerLow
                            }
                            val borderColor = when {
                                feedbackState != null && isCorrectOpt -> Color(0xFF2D6A4F)
                                feedbackState == false && isSelected && !isCorrectOpt -> MaterialTheme.colorScheme.error
                                isSelected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                            Surface(
                                onClick = {
                                    if (feedbackState == null) {
                                        selectedOption = option
                                        val ok = option == challenge.correctOption
                                        handleValidationResult(ok, challenge)
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = bgColor,
                                border = BorderStroke(1.5.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = option,
                                        fontFamily = if (option.any { it in '\u0600'..'\u06FF' }) QuranArabicFontFamily else MaterialTheme.typography.titleMedium.fontFamily,
                                        fontSize = if (option.any { it in '\u0600'..'\u06FF' }) 24.sp else 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Animated Duolingo-Style Feedback Banner with Auto-Advance Progress
        AnimatedVisibility(visible = feedbackState != null) {
            val isCorrect = feedbackState == true
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isCorrect) Color(0xFFD8F3DC) else MaterialTheme.colorScheme.errorContainer,
                border = BorderStroke(1.5.dp, if (isCorrect) Color(0xFF2D6A4F) else MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isCorrect) tr("Excellent! BarakAllahu Feek", "Excellent ! BarakAllahu Fik", "ممتاز! بارك الله فيك") else tr("Not quite — we'll review this again!", "Pas tout à fait — nous le reverrons !", "ليس تماماً — سنراجع هذا مجدداً!"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isCorrect) Color(0xFF1B4332) else MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        if (isCorrect && comboCount >= 2) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ChampagneGold
                            ) {
                                Text(
                                    text = tr("🔥 $comboCount in a row!", "🔥 $comboCount d'affilée !", "🔥 $comboCount متتالية!"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ChampagneGoldInk,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = challenge.tip,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isCorrect) Color(0xFF2D6A4F) else MaterialTheme.colorScheme.onErrorContainer
                    )
                    if (isCorrect && autoAdvanceEnabled && !autoAdvancePaused) {
                        LinearProgressIndicator(
                            progress = { autoAdvanceProgress },
                            color = Color(0xFF1B4332),
                            trackColor = Color(0xFF1B4332).copy(alpha = 0.2f),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        if (!isCorrect) {
                            FilledTonalButton(
                                onClick = {
                                    feedbackState = null
                                    selectedOption = null
                                    builtLetters.clear()
                                    heardTranscript = null
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(tr("Try Again", "Réessayer", "حاول مجدداً"))
                            }
                        } else if (autoAdvanceEnabled && !autoAdvancePaused) {
                            TextButton(onClick = { autoAdvancePaused = true }) {
                                Text(tr("Stay", "Rester", "ابقَ هنا"))
                            }
                        }
                        Button(
                            onClick = { advanceNext() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCorrect) Color(0xFF1B4332) else MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("nb_continue_button")
                        ) {
                            Text(
                                if (challengeIndex + 1 < queue.size) tr("Continue", "Continuer", "متابعة") else tr("Finish Lesson", "Terminer la leçon", "إنهاء الدرس"),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
