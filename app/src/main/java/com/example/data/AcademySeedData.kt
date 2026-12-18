package com.example.data

object AcademySeedData {
    val starterQuestions: List<AcademyQuestion> = listOf(
        AcademyQuestion(
            id = "seed_quran_1",
            topic = AcademyTopic.QURAN.name,
            questionType = "MCQ",
            prompt = "Which Surah is known as 'Umm al-Kitab' (The Mother of the Book) and is recited in every unit of Salah?",
            options = listOf("Surah Al-Baqarah", "Surah Al-Fatihah", "Surah Al-Ikhlas", "Surah Ya-Sin"),
            correctIndex = 1L,
            explanation = "Surah Al-Fatihah is called Umm al-Kitab and As-Sab' al-Mathani. Reciting it is a pillar of every rak'ah in prayer.",
            reference = "Sahih al-Bukhari 4474",
            difficulty = "BEGINNER"
        ),
        AcademyQuestion(
            id = "seed_quran_2",
            topic = AcademyTopic.QURAN.name,
            questionType = "MCQ",
            prompt = "In Tajweed, what is the rule called when a Noon Sakinah (نْ) or Tanween is followed by one of the letters ي ن م و?",
            options = listOf("Izhar", "Idgham", "Iqlab", "Qalqalah"),
            correctIndex = 1L,
            explanation = "Idgham with Ghunnah occurs when Noon Sakinah or Tanween meets any letter of يَنْمُو (ya, noon, meem, waw), merging with nasalization.",
            reference = "Tuhfat al-Atfal",
            difficulty = "INTERMEDIATE"
        ),
        AcademyQuestion(
            id = "seed_quran_3",
            topic = AcademyTopic.QURAN.name,
            questionType = "MCQ",
            prompt = "How many Surahs are in the Noble Qur'an?",
            options = listOf("110", "112", "114", "120"),
            correctIndex = 2L,
            explanation = "The Qur'an consists of 114 Surahs divided across 30 Juz', beginning with Al-Fatihah and concluding with An-Nas.",
            reference = "Qur'an Mushaf",
            difficulty = "BEGINNER"
        ),
        AcademyQuestion(
            id = "seed_fiqh_1",
            topic = AcademyTopic.FIQH.name,
            questionType = "MCQ",
            prompt = "Which prayer is uniquely performed with two sermons (Khutbahs) before the two-rak'ah congregational prayer?",
            options = listOf("Eid al-Fitr", "Jumu'ah (Friday)", "Maghrib", "Tahajjud"),
            correctIndex = 1L,
            explanation = "On Friday (Jumu'ah), the Imam delivers two Khutbahs before leading the 2-rak'ah congregational prayer.",
            reference = "Surah Al-Jumu'ah 62:9",
            difficulty = "BEGINNER"
        ),
        AcademyQuestion(
            id = "seed_fiqh_2",
            topic = AcademyTopic.FIQH.name,
            questionType = "MCQ",
            prompt = "What is the Arabic term for the newborn naming and sacrifice ceremony encouraged on the seventh day after birth?",
            options = listOf("Walimah", "Aqiqah", "Janazah", "Waqf"),
            correctIndex = 1L,
            explanation = "Aqiqah is a prophetic Sunnah celebrating a newborn with gratitude, naming, shaving the hair, and sharing a meal with family and those in need.",
            reference = "Sunan Abu Dawud 2838",
            difficulty = "BEGINNER"
        ),
        AcademyQuestion(
            id = "seed_seerah_1",
            topic = AcademyTopic.SEERAH.name,
            questionType = "MCQ",
            prompt = "Which companion was given the title 'Al-Faruq' (the one who distinguishes truth from falsehood) — namesake of Masjidul Umar?",
            options = listOf("Abu Bakr as-Siddiq", "Umar ibn al-Khattab", "Uthman ibn Affan", "Ali ibn Abi Talib"),
            correctIndex = 1L,
            explanation = "Umar ibn al-Khattab (may Allah be pleased with him), the second Caliph, was renowned for justice, humility, and establishing Baitul Mal administration.",
            reference = "Classical Seerah",
            difficulty = "BEGINNER"
        ),
        AcademyQuestion(
            id = "seed_zakat_1",
            topic = AcademyTopic.ZAKAT.name,
            questionType = "MCQ",
            prompt = "What percentage is payable annually for Zakat al-Mal on eligible wealth held above the Nisab for one lunar year (Hawl)?",
            options = listOf("1.5%", "2.5%", "5%", "10%"),
            correctIndex = 1L,
            explanation = "Zakat al-Mal is 2.5% (one-fortieth) of net zakatable wealth held above Nisab for a full lunar year.",
            reference = "Sahih al-Bukhari 1454",
            difficulty = "BEGINNER"
        ),
        AcademyQuestion(
            id = "seed_zakat_2",
            topic = AcademyTopic.ZAKAT.name,
            questionType = "MCQ",
            prompt = "When must Zakat al-Fitr be distributed so that families in need can celebrate Eid joyfully?",
            options = listOf(
                "After Eid prayer only",
                "Anytime during Dhu al-Hijjah",
                "Before the Eid al-Fitr prayer",
                "At the end of the solar year"
            ),
            correctIndex = 2L,
            explanation = "Zakat al-Fitr purifies the fast and feeds the poor; it should be delivered before the Eid al-Fitr prayer.",
            reference = "Sunan Abu Dawud 1609",
            difficulty = "BEGINNER"
        ),
        AcademyQuestion(
            id = "seed_scenario_1",
            topic = AcademyTopic.SCENARIO.name,
            questionType = "SCENARIO",
            prompt = "Scenario: You arrive at Masjidul Umar during Friday Jumu'ah and notice the prayer hall is crowded. You see an elderly brother standing near the entrance without a spot. What is the best prophetic etiquette?",
            options = listOf(
                "Ignore him and keep scrolling on your phone",
                "Step over seated worshippers' necks to reach the front",
                "Politely offer your spot and make room gently alongside others",
                "Raise your voice loudly asking people to move"
            ),
            correctIndex = 2L,
            explanation = "Islam emphasizes honoring elders, avoiding stepping over people's necks during Jumu'ah, and making space with calm mercy and respect.",
            reference = "Sunan Abi Dawud 1118",
            difficulty = "BEGINNER"
        ),
        AcademyQuestion(
            id = "seed_scenario_2",
            topic = AcademyTopic.SCENARIO.name,
            questionType = "SCENARIO",
            prompt = "Scenario: A community member shares a rumor about another family in the mosque chat. How should a Muslim respond according to the Qur'an?",
            options = listOf(
                "Forward it immediately to warn everyone",
                "Verify truth first, avoid spreading unverified talk, and advise privately with wisdom",
                "Comment angrily in public to shame the poster",
                "Assume the worst to stay cautious"
            ),
            correctIndex = 1L,
            explanation = "Allah commands in Surah Al-Hujurat (49:6) to verify news before acting so we do not harm innocent people out of ignorance.",
            reference = "Surah Al-Hujurat 49:6",
            difficulty = "INTERMEDIATE"
        ),
        AcademyQuestion(
            id = "seed_scenario_3",
            topic = AcademyTopic.SCENARIO.name,
            questionType = "SCENARIO",
            prompt = "Scenario: You have $10,000 in savings, $2,000 in short-term debt due now, and you've held the balance above Nisab for a full lunar year. How should you estimate your Zakat al-Mal?",
            options = listOf(
                "Pay 2.5% of $12,000 ($300)",
                "Pay 2.5% of net wealth $8,000 ($200)",
                "Pay nothing because you have any debt",
                "Pay 10% of your monthly salary"
            ),
            correctIndex = 1L,
            explanation = "Subtract immediate short-term liabilities ($2,000) from eligible assets ($10,000), leaving $8,000 net zakatable wealth. 2.5% of $8,000 = $200.",
            reference = "Baitul Mal Fiqh Guide",
            difficulty = "INTERMEDIATE"
        )
    )
}
