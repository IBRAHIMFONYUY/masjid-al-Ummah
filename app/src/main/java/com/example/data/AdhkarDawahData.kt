package com.example.data

import java.util.Calendar

enum class AdhkarPeriod(val label: String, val subtitle: String) {
    MORNING("Morning", "After Fajr until sunrise"),
    EVENING("Evening", "After Asr until nightfall"),
    AFTER_SALAH("After Salah", "Following obligatory prayers"),
    SLEEP("Before Sleep", "Evening sanctuary & peace")
}

data class DhikrItem(
    val id: String,
    val period: AdhkarPeriod,
    val title: String,
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val targetCount: Int,
    val reference: String
)

data class DawahReminder(
    val id: String,
    val title: String,
    val body: String,
    val source: String
)

object AdhkarDawahData {

    val adhkarItems: List<DhikrItem> = listOf(
        // Morning Adhkar
        DhikrItem(
            id = "m_kursi",
            period = AdhkarPeriod.MORNING,
            title = "Ayat al-Kursi",
            arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ",
            transliteration = "Allahu la ilaha illa Huwal-Hayyul-Qayyum...",
            translation = "Allah — there is no deity except Him, the Ever-Living, the Sustainer of all existence. Whoever recites it in the morning is protected until evening.",
            targetCount = 1,
            reference = "Qur'an 2:255"
        ),
        DhikrItem(
            id = "m_sayyid",
            period = AdhkarPeriod.MORNING,
            title = "Sayyidul Istighfar",
            arabic = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ خَلَقْتَنِي وَأَنَا عَبْدُكَ",
            transliteration = "Allahumma Anta Rabbi la ilaha illa Anta, khalaqtani wa ana 'abduka...",
            translation = "O Allah, You are my Lord; none has the right to be worshipped except You. You created me and I am Your servant.",
            targetCount = 1,
            reference = "Sahih al-Bukhari 6306"
        ),
        DhikrItem(
            id = "m_bismillah",
            period = AdhkarPeriod.MORNING,
            title = "Protection by Allah's Name",
            arabic = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            transliteration = "Bismillahil-ladhi la yadurru ma'asmihi shay'un fil-ardi wa la fis-sama'i wa Huwas-Sami'ul-'Alim.",
            translation = "In the Name of Allah, with Whose Name nothing in the earth or heaven can harm, and He is the All-Hearing, the All-Knowing.",
            targetCount = 3,
            reference = "Abu Dawud 5088"
        ),
        DhikrItem(
            id = "m_raditu",
            period = AdhkarPeriod.MORNING,
            title = "Contentment in Faith",
            arabic = "رَضِيتُ بِاللَّهِ رَبًّا وَبِالْإِسْلَامِ دِينًا وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا",
            transliteration = "Raditu billahi Rabban, wa bil-Islami dinan, wa bi Muhammadin (sallallahu 'alayhi wa sallam) Nabiyya.",
            translation = "I am pleased with Allah as my Lord, with Islam as my religion, and with Muhammad (peace be upon him) as my Prophet.",
            targetCount = 3,
            reference = "Abu Dawud 5072"
        ),
        DhikrItem(
            id = "m_hasbi",
            period = AdhkarPeriod.MORNING,
            title = "Trust in Allah Alone",
            arabic = "حَسْبِيَ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ ۖ عَلَيْهِ تَوَكَّلْتُ ۖ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
            transliteration = "Hasbiyallahu la ilaha illa Huwa, 'alayhi tawakkaltu wa Huwa Rabbul-'Arshil-'Azim.",
            translation = "Allah is sufficient for me; there is no deity except Him. Upon Him I rely, and He is the Lord of the Mighty Throne.",
            targetCount = 7,
            reference = "Qur'an 9:129"
        ),

        // Evening Adhkar
        DhikrItem(
            id = "e_amsayna",
            period = AdhkarPeriod.EVENING,
            title = "Entering the Evening upon Tawhid",
            arabic = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ وَالْحَمْدُ لِلَّهِ لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            transliteration = "Amsayna wa amsal-mulku lillah, wal-hamdulillahi, la ilaha illallahu wahdahu la sharika lah.",
            translation = "We have reached the evening and unto Allah belongs all sovereignty, and all praise is for Allah.",
            targetCount = 1,
            reference = "Sahih Muslim 2723"
        ),
        DhikrItem(
            id = "e_quls",
            period = AdhkarPeriod.EVENING,
            title = "Al-Ikhlas, Al-Falaq & An-Nas",
            arabic = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ۝ قُلْ أَعُوذُ بِرَبِّ النَّاسِ",
            transliteration = "Qul Huwallahu Ahad, Qul A'udhu bi-Rabbil-Falaq, Qul A'udhu bi-Rabbin-Nas.",
            translation = "Reciting the three Quls three times in the morning and evening suffices you against every harm.",
            targetCount = 3,
            reference = "Abu Dawud 5082"
        ),
        DhikrItem(
            id = "e_afiyah",
            period = AdhkarPeriod.EVENING,
            title = "Asking for Well-Being ('Afiyah)",
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ",
            transliteration = "Allahumma inni as'alukal-'afwa wal-'afiyata fid-dunya wal-akhirah.",
            translation = "O Allah, I ask You for pardon and complete well-being in this world and the Hereafter.",
            targetCount = 1,
            reference = "Ibn Majah 3871"
        ),
        DhikrItem(
            id = "e_salawat",
            period = AdhkarPeriod.EVENING,
            title = "Salawat upon the Prophet ﷺ",
            arabic = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
            transliteration = "Allahumma salli wa sallim 'ala nabiyyina Muhammad.",
            translation = "O Allah, send peace and blessings upon our Prophet Muhammad.",
            targetCount = 10,
            reference = "Tabarani"
        ),

        // After Prayer Tasbih
        DhikrItem(
            id = "p_istighfar",
            period = AdhkarPeriod.AFTER_SALAH,
            title = "Istighfar & Peace",
            arabic = "أَسْتَغْفِرُ اللَّهَ (٣×) اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ",
            transliteration = "Astaghfirullah (3x), Allahumma Antas-Salamu wa minkas-Salam.",
            translation = "I seek Allah's forgiveness (3x). O Allah, You are Peace and from You comes peace.",
            targetCount = 3,
            reference = "Sahih Muslim 591"
        ),
        DhikrItem(
            id = "p_subhanallah",
            period = AdhkarPeriod.AFTER_SALAH,
            title = "SubhanAllah (Glory be to Allah)",
            arabic = "سُبْحَانَ اللَّهِ",
            transliteration = "SubhanAllah",
            translation = "Glory be to Allah — light on the tongue, heavy on the scale.",
            targetCount = 33,
            reference = "Sahih Muslim 597"
        ),
        DhikrItem(
            id = "p_alhamdulillah",
            period = AdhkarPeriod.AFTER_SALAH,
            title = "Alhamdulillah (All Praise to Allah)",
            arabic = "الْحَمْدُ لِلَّهِ",
            transliteration = "Alhamdulillah",
            translation = "All praise and gratitude belong to Allah — filling the scales.",
            targetCount = 33,
            reference = "Sahih Muslim 597"
        ),
        DhikrItem(
            id = "p_allahuakbar",
            period = AdhkarPeriod.AFTER_SALAH,
            title = "Allahu Akbar (Allah is Greatest)",
            arabic = "اللَّهُ أَكْبَرُ",
            transliteration = "Allahu Akbar",
            translation = "Allah is the Greatest — completing the Sunnah 99 + 1.",
            targetCount = 33,
            reference = "Sahih Muslim 597"
        ),

        // Sleep Adhkar
        DhikrItem(
            id = "s_bismika",
            period = AdhkarPeriod.SLEEP,
            title = "Rest in Allah's Name",
            arabic = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            transliteration = "Bismika Allahumma amutu wa ahya.",
            translation = "In Your Name, O Allah, I die and I live.",
            targetCount = 1,
            reference = "Sahih al-Bukhari 6324"
        ),
        DhikrItem(
            id = "s_baqarah",
            period = AdhkarPeriod.SLEEP,
            title = "Last Two Verses of Al-Baqarah",
            arabic = "آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ مِن رَّبِّهِ وَالْمُؤْمِنُونَ",
            transliteration = "Amanar-Rasulu bima unzila ilayhi mir-Rabbihi wal-mu'minun...",
            translation = "Whoever recites the last two verses of Surah Al-Baqarah at night, they will suffice him.",
            targetCount = 1,
            reference = "Sahih al-Bukhari 5009"
        )
    )

    val dailyDawahReminders: List<DawahReminder> = listOf(
        DawahReminder(
            id = "d1",
            title = "Guard the Five Daily Prayers",
            body = "Encourage one friend or family member gently toward praying on time today. A kind invitation builds lasting brotherhood and sisterhood.",
            source = "Qur'an 20:132 · Enjoin prayer upon your family and be steadfast therein."
        ),
        DawahReminder(
            id = "d2",
            title = "A Good Word is Charity",
            body = "Smile warmly, greet neighbors with Assalamu Alaikum, and speak gently — character is the clearest Da'wah at home, work, and in Yaoundé.",
            source = "Sahih al-Bukhari 2989 · A good word is charity."
        ),
        DawahReminder(
            id = "d3",
            title = "Care for Parents & Elders",
            body = "Call or visit a parent or elder today. Serving them with humility opens doors of barakah and mercy.",
            source = "Qur'an 17:23 · And lower to them the wing of humility out of mercy."
        ),
        DawahReminder(
            id = "d4",
            title = "Share One Ayah of Hope",
            body = "Share a comforting Qur'an verse in the Masjidul Umar Feed or with someone facing hardship: 'With every hardship comes ease.'",
            source = "Qur'an 94:6 · Indeed, with hardship comes ease."
        ),
        DawahReminder(
            id = "d5",
            title = "Sincere Charity Purifies Wealth",
            body = "Even a small Sadaqah given consistently or toward Baitul Mal softens the heart and sustains families in need.",
            source = "Sahih Muslim 2588 · Charity does not decrease wealth."
        ),
        DawahReminder(
            id = "d6",
            title = "Seek Sacred Knowledge Together",
            body = "Dedicate 10 minutes today to reciting Qur'an or joining Madarassatu L-Ummah and the Islamic Academy.",
            source = "Sahih Muslim 2699 · Whoever treads a path seeking knowledge, Allah makes easy a path to Paradise."
        ),
        DawahReminder(
            id = "d7",
            title = "Make Dua for the Entire Ummah",
            body = "When you pray for your brothers and sisters in secret, the angels respond: 'Ameen, and for you the same.'",
            source = "Sahih Muslim 2733"
        )
    )

    fun dawahReminderForToday(): DawahReminder {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR).coerceAtLeast(0)
        return dailyDawahReminders[day % dailyDawahReminders.size]
    }
}
