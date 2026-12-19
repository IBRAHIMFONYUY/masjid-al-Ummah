package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.noorulBayanStore by preferencesDataStore(name = "noorul_bayan_progress")

data class ArabicLetterInfo(
    val id: String,
    val letter: String,
    val arabicName: String,
    val englishName: String,
    val phonetic: String,
    val makhraj: String,
    val initialForm: String,
    val medialForm: String,
    val finalForm: String,
    val connectsLeft: Boolean = true,
    val isHeavy: Boolean = false,
    val exampleWord: String = "",
    val exampleTranslit: String = "",
    val exampleMeaning: String = "",
    val speechAliases: List<String> = emptyList()
)

enum class NoorulChallengeType {
    SPEAK_REPEAT,
    LISTEN_CHOOSE,
    BUILD_WORD,
    IDENTIFY_MEANING
}

data class AyahWordPart(
    val arabic: String,
    val transliteration: String,
    val meaning: String
)

data class NoorulChallenge(
    val id: String,
    val type: NoorulChallengeType,
    val promptTitle: String,
    val displayArabic: String,
    val spokenText: String,
    val transliteration: String,
    val meaning: String = "",
    val tip: String,
    val options: List<String> = emptyList(),
    val correctOption: String = "",
    val builderLetters: List<String> = emptyList(),
    val acceptedAnswers: List<String> = emptyList(),
    val wordParts: List<AyahWordPart> = emptyList(),
    val quranGlobalAyah: Int? = null,
    val breakdownFormula: String = ""
)

data class NoorulLesson(
    val id: String,
    val unitId: String,
    val numberInUnit: Int,
    val title: String,
    val arabicPreview: String,
    val subtitle: String,
    val xpReward: Int = 20,
    val challenges: List<NoorulChallenge>
)

data class NoorulUnit(
    val id: String,
    val number: Int,
    val title: String,
    val arabicTitle: String,
    val description: String,
    val lessons: List<NoorulLesson>
)

data class NoorulProgressState(
    val xp: Int = 0,
    val dailyXp: Int = 0,
    val dailyGoalXp: Int = 50,
    val streak: Int = 1,
    val completedLessonIds: Set<String> = emptySet(),
    val totalChallengesSolved: Int = 0,
    val autoAdvance: Boolean = true,
    val soundFxEnabled: Boolean = true
)

class NoorulBayanProgressRepository(private val context: Context) {
    companion object {
        private val KEY_XP = intPreferencesKey("nb_xp")
        private val KEY_DAILY_XP = intPreferencesKey("nb_daily_xp")
        private val KEY_LAST_DAY = stringPreferencesKey("nb_last_study_day")
        private val KEY_STREAK = intPreferencesKey("nb_streak")
        private val KEY_COMPLETED_LESSONS = stringSetPreferencesKey("nb_completed_lessons")
        private val KEY_SOLVED = intPreferencesKey("nb_challenges_solved")
        private val KEY_AUTO_ADVANCE = booleanPreferencesKey("nb_auto_advance")
        private val KEY_SOUND_FX = booleanPreferencesKey("nb_sound_fx")

        private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    val progressFlow: Flow<NoorulProgressState> = context.noorulBayanStore.data.map { prefs ->
        val today = todayKey()
        val lastDay = prefs[KEY_LAST_DAY]
        val storedDaily = if (lastDay == today) (prefs[KEY_DAILY_XP] ?: 0) else 0
        NoorulProgressState(
            xp = prefs[KEY_XP] ?: 0,
            dailyXp = storedDaily,
            dailyGoalXp = 50,
            streak = (prefs[KEY_STREAK] ?: 1).coerceAtLeast(1),
            completedLessonIds = prefs[KEY_COMPLETED_LESSONS] ?: emptySet(),
            totalChallengesSolved = prefs[KEY_SOLVED] ?: 0,
            autoAdvance = prefs[KEY_AUTO_ADVANCE] ?: true,
            soundFxEnabled = prefs[KEY_SOUND_FX] ?: true
        )
    }

    suspend fun recordLessonComplete(lessonId: String, xpEarned: Int, solvedCount: Int) {
        val today = todayKey()
        context.noorulBayanStore.edit { prefs ->
            val currentCompleted = prefs[KEY_COMPLETED_LESSONS].orEmpty()
            val lastDay = prefs[KEY_LAST_DAY]
            val prevDaily = if (lastDay == today) (prefs[KEY_DAILY_XP] ?: 0) else 0
            if (lessonId != "quick_voice_drill") {
                prefs[KEY_COMPLETED_LESSONS] = currentCompleted + lessonId
            }
            prefs[KEY_XP] = (prefs[KEY_XP] ?: 0) + xpEarned
            prefs[KEY_DAILY_XP] = prevDaily + xpEarned
            prefs[KEY_LAST_DAY] = today
            prefs[KEY_SOLVED] = (prefs[KEY_SOLVED] ?: 0) + solvedCount
            if (lastDay != today) {
                prefs[KEY_STREAK] = (prefs[KEY_STREAK] ?: 0) + 1
            }
        }
    }

    suspend fun setAutoAdvance(enabled: Boolean) {
        context.noorulBayanStore.edit { it[KEY_AUTO_ADVANCE] = enabled }
    }

    suspend fun setSoundFxEnabled(enabled: Boolean) {
        context.noorulBayanStore.edit { it[KEY_SOUND_FX] = enabled }
    }
}

object NoorulBayanData {

    val alphabet: List<ArabicLetterInfo> = listOf(
        ArabicLetterInfo("alif", "ا", "أَلِف", "Alif", "a / aa", "Empty space of the mouth (long vowel 'a')", "ا", "ـا", "ـا", connectsLeft = false, exampleWord = "أَحَدٌ", exampleTranslit = "Aḥad", exampleMeaning = "One", speechAliases = listOf("alif", "الف", "ألف", "ا", "ah", "aa")),
        ArabicLetterInfo("baa", "ب", "بَاء", "Baa", "b", "Pressing the wet part of both lips together", "بـ", "ـبـ", "ـب", exampleWord = "بِسْمِ", exampleTranslit = "Bismi", exampleMeaning = "In the name", speechAliases = listOf("ba", "baa", "ب", "باء", "با")),
        ArabicLetterInfo("taa", "ت", "تَاء", "Taa", "t", "Tip of the tongue against the roots of upper front teeth", "تـ", "ـتـ", "ـت", exampleWord = "تَقْوَى", exampleTranslit = "Taqwa", exampleMeaning = "God-consciousness", speechAliases = listOf("ta", "taa", "ت", "تاء", "تا")),
        ArabicLetterInfo("thaa", "ث", "ثَاء", "Thaa", "th (thin)", "Tip of the tongue gently touches the edge of upper teeth", "ثـ", "ـثـ", "ـث", exampleWord = "ثَوَابٌ", exampleTranslit = "Thawaab", exampleMeaning = "Reward", speechAliases = listOf("tha", "thaa", "ث", "ثاء", "ثا")),
        ArabicLetterInfo("jeem", "ج", "جِيم", "Jeem", "j", "Middle of the tongue meeting the hard palate", "جـ", "ـجـ", "ـج", exampleWord = "جَنَّةٌ", exampleTranslit = "Jannah", exampleMeaning = "Paradise", speechAliases = listOf("jeem", "jim", "ج", "جيم")),
        ArabicLetterInfo("haa", "ح", "حَاء", "Haa (soft)", "ḥ (breathy h)", "Middle of the throat — smooth whispering breath", "حـ", "ـحـ", "ـح", exampleWord = "حَمْدٌ", exampleTranslit = "Ḥamd", exampleMeaning = "Praise", speechAliases = listOf("ha", "haa", "ح", "حاء", "حا")),
        ArabicLetterInfo("khaa", "خ", "خَاء", "Khaa", "kh", "Top of the throat (like 'ch' in loch)", "خـ", "ـخـ", "ـخ", isHeavy = true, exampleWord = "خَيْرٌ", exampleTranslit = "Khayr", exampleMeaning = "Goodness", speechAliases = listOf("kha", "khaa", "خ", "خاء", "خا")),
        ArabicLetterInfo("dal", "د", "دَال", "Dal", "d", "Tip of the tongue against the upper gum ridge", "د", "ـد", "ـد", connectsLeft = false, exampleWord = "دِينٌ", exampleTranslit = "Deen", exampleMeaning = "Faith / Way", speechAliases = listOf("dal", "daal", "د", "دال")),
        ArabicLetterInfo("dhal", "ذ", "ذَال", "Dhal", "dh (this)", "Tip of the tongue gently against upper front teeth edge", "ذ", "ـذ", "ـذ", connectsLeft = false, exampleWord = "ذِكْرٌ", exampleTranslit = "Dhikr", exampleMeaning = "Remembrance", speechAliases = listOf("dhal", "zal", "ذ", "ذال")),
        ArabicLetterInfo("raa", "ر", "رَاء", "Raa", "r", "Tip of the tongue tapping the upper gum ridge", "ر", "ـر", "ـر", connectsLeft = false, isHeavy = true, exampleWord = "رَبِّ", exampleTranslit = "Rabbi", exampleMeaning = "My Lord", speechAliases = listOf("ra", "raa", "ر", "راء")),
        ArabicLetterInfo("zay", "ز", "زَاي", "Zay", "z", "Tip of the tongue near the lower front teeth with buzz", "ز", "ـز", "ـز", connectsLeft = false, exampleWord = "زَكَاةٌ", exampleTranslit = "Zakaah", exampleMeaning = "Purity / Charity", speechAliases = listOf("zay", "za", "zain", "ز", "زاي")),
        ArabicLetterInfo("seen", "س", "سِين", "Seen", "s", "Tip of the tongue behind lower teeth with soft whistle", "سـ", "ـسـ", "ـس", exampleWord = "سَلَامٌ", exampleTranslit = "Salaam", exampleMeaning = "Peace", speechAliases = listOf("seen", "sin", "س", "سين")),
        ArabicLetterInfo("sheen", "ش", "شِين", "Sheen", "sh", "Middle of the tongue near roof of mouth (spreading air)", "شـ", "ـشـ", "ـش", exampleWord = "شُكْرٌ", exampleTranslit = "Shukr", exampleMeaning = "Gratitude", speechAliases = listOf("sheen", "shin", "ش", "شين")),
        ArabicLetterInfo("sad", "ص", "صَاد", "Saad", "ṣ (heavy s)", "Heavy 's' with back of tongue raised toward palate", "صـ", "ـصـ", "ـص", isHeavy = true, exampleWord = "صَبْرٌ", exampleTranslit = "Ṣabr", exampleMeaning = "Patience", speechAliases = listOf("sad", "saad", "ص", "صاد")),
        ArabicLetterInfo("dad", "ض", "ضَاد", "Daad", "ḍ (heavy d)", "Side of tongue pressed against upper molars", "ضـ", "ـضـ", "ـض", isHeavy = true, exampleWord = "ضُحَى", exampleTranslit = "Ḍuḥaa", exampleMeaning = "Morning light", speechAliases = listOf("dad", "daad", "ض", "ضاد")),
        ArabicLetterInfo("tah", "ط", "طَاء", "Taa (heavy)", "ṭ (heavy t)", "Heavy 't' with back of tongue lifted", "طـ", "ـطـ", "ـط", isHeavy = true, exampleWord = "طَيِّبٌ", exampleTranslit = "Ṭayyib", exampleMeaning = "Pure / Good", speechAliases = listOf("ta", "taa", "tah", "ط", "طاء")),
        ArabicLetterInfo("zah", "ظ", "ظَاء", "Zaa (heavy)", "ẓ (heavy th)", "Heavy 'dh/th' with tongue edge at upper teeth", "ظـ", "ـظـ", "ـظ", isHeavy = true, exampleWord = "ظُلْمٌ", exampleTranslit = "Ẓulm", exampleMeaning = "Injustice", speechAliases = listOf("za", "zaa", "zah", "ظ", "ظاء")),
        ArabicLetterInfo("ayn", "ع", "عَيْن", "Ayn", "‘ (deep)", "Middle of the throat, gently squeezed", "عـ", "ـعـ", "ـع", exampleWord = "عِلْمٌ", exampleTranslit = "‘Ilm", exampleMeaning = "Knowledge", speechAliases = listOf("ayn", "ain", "ع", "عين")),
        ArabicLetterInfo("ghayn", "غ", "غَيْن", "Ghayn", "gh", "Upper throat, smooth gargling friction", "غـ", "ـغـ", "ـغ", isHeavy = true, exampleWord = "غَفُورٌ", exampleTranslit = "Ghafoor", exampleMeaning = "Forgiving", speechAliases = listOf("ghayn", "ghain", "غ", "غين")),
        ArabicLetterInfo("faa", "ف", "فَاء", "Faa", "f", "Edge of upper teeth resting lightly on lower lip", "فـ", "ـفـ", "ـف", exampleWord = "فَلَقِ", exampleTranslit = "Falaq", exampleMeaning = "Daybreak", speechAliases = listOf("fa", "faa", "ف", "فاء")),
        ArabicLetterInfo("qaf", "ق", "قَاف", "Qaf", "q (deep k)", "Deep back of tongue hitting the soft palate", "قـ", "ـقـ", "ـق", isHeavy = true, exampleWord = "قُلْ", exampleTranslit = "Qul", exampleMeaning = "Say!", speechAliases = listOf("qaf", "qaaf", "ق", "قاف")),
        ArabicLetterInfo("kaf", "ك", "كَاف", "Kaf", "k", "Back of tongue slightly forward from Qaf", "كـ", "ـكـ", "ـك", exampleWord = "كِتَابٌ", exampleTranslit = "Kitaab", exampleMeaning = "Book", speechAliases = listOf("kaf", "kaaf", "ك", "كاف")),
        ArabicLetterInfo("lam", "ل", "لَام", "Lam", "l", "Front edge of tongue against the upper gums", "لـ", "ـلـ", "ـل", exampleWord = "لَيْلٌ", exampleTranslit = "Layl", exampleMeaning = "Night", speechAliases = listOf("lam", "laam", "ل", "لام")),
        ArabicLetterInfo("meem", "م", "مِيم", "Meem", "m", "Gently closing both dry lips together", "مـ", "ـمـ", "ـم", exampleWord = "مَلِكِ", exampleTranslit = "Maliki", exampleMeaning = "Sovereign", speechAliases = listOf("meem", "mim", "م", "ميم")),
        ArabicLetterInfo("noon", "ن", "نُون", "Noon", "n", "Tip of tongue on upper gum with soft nasal hum", "نـ", "ـنـ", "ـن", exampleWord = "نُورٌ", exampleTranslit = "Noor", exampleMeaning = "Light", speechAliases = listOf("noon", "nun", "ن", "نون")),
        ArabicLetterInfo("ha_soft", "ه", "هَاء", "Ha (deep)", "h", "Deepest part of the throat (bottom/chest)", "هـ", "ـهـ", "ـه", exampleWord = "هُدًى", exampleTranslit = "Hudaa", exampleMeaning = "Guidance", speechAliases = listOf("ha", "haa", "ه", "هاء")),
        ArabicLetterInfo("waw", "و", "وَاو", "Waw", "w / oo", "Rounding both lips forward without touching", "و", "ـو", "ـو", connectsLeft = false, exampleWord = "وَحْيٌ", exampleTranslit = "Waḥy", exampleMeaning = "Revelation", speechAliases = listOf("waw", "wao", "و", "واو")),
        ArabicLetterInfo("yaa", "ي", "يَاء", "Yaa", "y / ee", "Middle of tongue raised toward roof of mouth", "يـ", "ـيـ", "ـي", exampleWord = "يَوْمِ", exampleTranslit = "Yawm", exampleMeaning = "Day", speechAliases = listOf("ya", "yaa", "ي", "ياء"))
    )

    val units: List<NoorulUnit> by lazy {
        NoorulBayanCurriculum.buildAllUnits(alphabet)
    }

    /**
     * Generates a randomized 6-question hands-free Voice & Reading drill across all units
     * so learners can practice daily even after finishing the main path.
     */
    fun buildQuickVoiceDrill(): NoorulLesson {
        val speakPool = units.flatMap { it.lessons }
            .flatMap { it.challenges }
            .filter { it.type == NoorulChallengeType.SPEAK_REPEAT || it.type == NoorulChallengeType.LISTEN_CHOOSE }
            .shuffled()
            .take(6)

        return NoorulLesson(
            id = "quick_voice_drill",
            unitId = "drill",
            numberInUnit = 1,
            title = "Daily Voice & Listening Drill",
            arabicPreview = "تَدْرِيبٌ سَرِيعٌ",
            subtitle = "6 rapid mixed pronunciation & ear exercises",
            xpReward = 25,
            challenges = speakPool
        )
    }

    /**
     * Strips Arabic harakaat/diacritics and normalizes common glyph variants so
     * on-device SpeechRecognizer output validates learner recitation reliably.
     */
    fun normalizeArabicForSpeech(input: String): String {
        return input
            .lowercase()
            .replace(Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]"), "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun matchSpokenArabic(spokenCandidates: List<String>, challenge: NoorulChallenge): Boolean {
        if (spokenCandidates.isEmpty()) return false
        val normalizedAccepted = buildSet {
            add(normalizeArabicForSpeech(challenge.displayArabic))
            add(normalizeArabicForSpeech(challenge.spokenText))
            if (challenge.transliteration.isNotBlank()) {
                add(normalizeArabicForSpeech(challenge.transliteration.substringBefore(" ")))
            }
            challenge.acceptedAnswers.forEach { add(normalizeArabicForSpeech(it)) }
        }.filter { it.isNotBlank() }

        for (raw in spokenCandidates) {
            val clean = normalizeArabicForSpeech(raw)
            if (clean.isBlank()) continue
            if (normalizedAccepted.any { target ->
                    clean == target || clean.contains(target) || (target.length >= 2 && target.contains(clean) && clean.length >= 2)
                }
            ) {
                return true
            }
            // Partial word overlap allowance for full Ayah recitation
            if (challenge.displayArabic.contains(" ")) {
                val targetWords = normalizeArabicForSpeech(challenge.spokenText).split(" ").filter { it.length >= 2 }
                val spokenWords = clean.split(" ").filter { it.length >= 2 }
                if (targetWords.isNotEmpty()) {
                    val hits = targetWords.count { tw -> spokenWords.any { sw -> sw == tw || sw.contains(tw) || tw.contains(sw) } }
                    if (hits.toFloat() / targetWords.size.toFloat() >= 0.5f) {
                        return true
                    }
                }
            }
        }
        return false
    }
}
