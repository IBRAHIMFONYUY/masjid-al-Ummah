package com.example.data

import kotlin.random.Random

data class QuranWidgetVerse(
    val arabic: String,
    val translation: String,
    val reference: String
)

object QuranVerseWidgetData {
    val verses: List<QuranWidgetVerse> = listOf(
        QuranWidgetVerse(
            arabic = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا",
            translation = "For indeed, with hardship comes ease. Indeed, with hardship comes ease.",
            reference = "Surah Ash-Sharh · 94:5–6"
        ),
        QuranWidgetVerse(
            arabic = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            translation = "Unquestionably, by the remembrance of Allah do hearts find rest.",
            reference = "Surah Ar-Ra'd · 13:28"
        ),
        QuranWidgetVerse(
            arabic = "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ",
            translation = "So remember Me; I will remember you. And be grateful to Me and do not deny Me.",
            reference = "Surah Al-Baqarah · 2:152"
        ),
        QuranWidgetVerse(
            arabic = "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            translation = "Allah does not burden a soul beyond that it can bear.",
            reference = "Surah Al-Baqarah · 2:286"
        ),
        QuranWidgetVerse(
            arabic = "وَهُوَ مَعَكُمْ أَيْنَ مَا كُنتُمْ",
            translation = "And He is with you wherever you are.",
            reference = "Surah Al-Hadid · 57:4"
        ),
        QuranWidgetVerse(
            arabic = "وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ",
            translation = "And whoever relies upon Allah — then He is sufficient for him.",
            reference = "Surah At-Talaq · 65:3"
        ),
        QuranWidgetVerse(
            arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            translation = "Our Lord, grant us good in this world and good in the Hereafter, and protect us from the punishment of the Fire.",
            reference = "Surah Al-Baqarah · 2:201"
        ),
        QuranWidgetVerse(
            arabic = "إِنَّ اللَّهَ مَعَ الصَّابِرِينَ",
            translation = "Indeed, Allah is with the patient.",
            reference = "Surah Al-Baqarah · 2:153"
        ),
        QuranWidgetVerse(
            arabic = "ادْعُونِي أَسْتَجِبْ لَكُمْ",
            translation = "Call upon Me; I will respond to you.",
            reference = "Surah Ghafir · 40:60"
        ),
        QuranWidgetVerse(
            arabic = "وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ",
            translation = "And your Lord is going to give you, and you will be satisfied.",
            reference = "Surah Ad-Duhaa · 93:5"
        ),
        QuranWidgetVerse(
            arabic = "رَّبِّ زِدْنِي عِلْمًا",
            translation = "My Lord, increase me in knowledge.",
            reference = "Surah Taha · 20:114"
        ),
        QuranWidgetVerse(
            arabic = "لَئِن شَكَرْتُمْ لَأَزِيدَنَّكُمْ",
            translation = "If you are grateful, I will surely increase you in favor.",
            reference = "Surah Ibrahim · 14:7"
        ),
        QuranWidgetVerse(
            arabic = "إِنَّ أَكْرَمَكُمْ عِندَ اللَّهِ أَتْقَاكُمْ",
            translation = "Indeed, the most noble of you in the sight of Allah is the most righteous of you.",
            reference = "Surah Al-Hujurat · 49:13"
        ),
        QuranWidgetVerse(
            arabic = "وَتَعَاوَنُوا عَلَى الْبِرِّ وَالتَّقْوَىٰ",
            translation = "And cooperate in righteousness and piety.",
            reference = "Surah Al-Ma'idah · 5:2"
        ),
        QuranWidgetVerse(
            arabic = "قُلْ إِنَّ صَلَاتِي وَنُسُكِي وَمَحْيَايَ وَمَمَاتِي لِلَّهِ رَبِّ الْعَالَمِينَ",
            translation = "Say: Indeed, my prayer, my sacrifice, my living and my dying are for Allah, Lord of the worlds.",
            reference = "Surah Al-An'am · 6:162"
        )
    )

    fun nextIndex(currentIndex: Int): Int {
        if (verses.size <= 1) return 0
        var candidate = Random.nextInt(verses.size)
        if (candidate == currentIndex) {
            candidate = (currentIndex + 1) % verses.size
        }
        return candidate
    }
}
