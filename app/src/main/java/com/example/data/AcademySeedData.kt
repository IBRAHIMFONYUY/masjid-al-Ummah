package com.example.data

object AcademySeedData {
    val starterQuestions: List<AcademyQuestion> = listOf(
        // --- QUR'AN & TAJWEED (5) ---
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
            id = "seed_quran_4",
            topic = AcademyTopic.QURAN.name,
            questionType = "MCQ",
            prompt = "Which verse of the Qur'an is known as 'Ayat al-Kursi' (The Verse of the Throne) and brings protection when recited after Salah and before sleep?",
            options = listOf("Surah Al-Baqarah 2:255", "Surah Al-Imran 3:18", "Surah An-Nur 24:35", "Surah Al-Hashr 59:22"),
            correctIndex = 0L,
            explanation = "Ayat al-Kursi is verse 255 of Surah Al-Baqarah and highlights Allah's absolute sovereignty, knowledge, and eternal watchfulness.",
            reference = "Sahih Muslim 810",
            difficulty = "BEGINNER"
        ),
        AcademyQuestion(
            id = "seed_quran_5",
            topic = AcademyTopic.QURAN.name,
            questionType = "MCQ",
            prompt = "Which Surah is recommended to be recited every Friday (Jumu'ah) as a source of spiritual light between the two Fridays?",
            options = listOf("Surah Al-Mulk", "Surah Al-Kahf", "Surah Ar-Rahman", "Surah Al-Waqiah"),
            correctIndex = 1L,
            explanation = "Reciting Surah Al-Kahf on Friday illuminates the believer with guidance and remembrance until the next Jumu'ah.",
            reference = "Al-Mustadrak 3392",
            difficulty = "BEGINNER"
        ),

        // --- FIQH & WORSHIP (5) ---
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
            id = "seed_fiqh_3",
            topic = AcademyTopic.FIQH.name,
            questionType = "MCQ",
            prompt = "During Wudu (ablution), which four acts are obligatory pillars mentioned explicitly in Surah Al-Ma'idah (5:6)?",
            options = listOf(
                "Rinsing mouth, nose, ears, and neck",
                "Washing face, washing arms to elbows, wiping head, and washing feet to ankles",
                "Using Miswak, making dua, and drying with a towel",
                "Praying two rak'ahs immediately afterward"
            ),
            correctIndex = 1L,
            explanation = "Surah Al-Ma'idah (5:6) specifies washing the face, arms up to the elbows, wiping the head, and washing the feet up to the ankles.",
            reference = "Surah Al-Ma'idah 5:6",
            difficulty = "INTERMEDIATE"
        ),
        AcademyQuestion(
            id = "seed_fiqh_4",
            topic = AcademyTopic.FIQH.name,
            questionType = "MCQ",
            prompt = "What is the Sunnah prayer consisting of 2 or more units performed during the last third of the night after waking from sleep?",
            options = listOf("Duha", "Tahajjud", "Istisqa", "Kusuf"),
            correctIndex = 1L,
            explanation = "Tahajjud is the beloved night prayer offered in stillness when supplications are especially answered.",
            reference = "Sahih al-Bukhari 1145",
            difficulty = "BEGINNER"
        ),
        AcademyQuestion(
            id = "seed_fiqh_5",
            topic = AcademyTopic.FIQH.name,
            questionType = "MCQ",
            prompt = "When entering a masjid, which foot should a Muslim step in with first and what should they recite?",
            options = listOf(
                "Left foot with Bismillah only",
                "Right foot, asking Allah to open the doors of His mercy",
                "Either foot silently without dua",
                "Right foot with Istighfar only"
            ),
            correctIndex = 1L,
            explanation = "The Sunnah when entering the mosque is to step in with the right foot and say: 'Allahumma iftah li abwaba rahmatik' (O Allah, open for me the gates of Your mercy).",
            reference = "Sahih Muslim 713",
            difficulty = "BEGINNER"
        ),

        // --- SEERAH & HISTORY (5) ---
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
            id = "seed_seerah_2",
            topic = AcademyTopic.SEERAH.name,
            questionType = "MCQ",
            prompt = "What was the very first institution the Prophet Muhammad (peace be upon him) established upon arriving in Madinah?",
            options = listOf("A marketplace", "A masjid (Masjid Quba & Masjid an-Nabawi)", "A treasury building", "A defensive wall"),
            correctIndex = 1L,
            explanation = "Building the masjid was the Prophet's first priority in Madinah, anchoring worship, brotherhood, education, and community care.",
            reference = "Sirah Ibn Hisham",
            difficulty = "BEGINNER"
        ),
        AcademyQuestion(
            id = "seed_seerah_3",
            topic = AcademyTopic.SEERAH.name,
            questionType = "MCQ",
            prompt = "Who was the first caller to prayer (Mu'adhdhin) in Islam, known for his steadfastness in Makkah and his resonant Adhan in Madinah?",
            options = listOf("Salman al-Farsi", "Bilal ibn Rabah", "Mus'ab ibn Umayr", "Zayd ibn Harithah"),
            correctIndex = 1L,
            explanation = "Bilal ibn Rabah (may Allah be pleased with him) was appointed by the Prophet as the first Mu'adhdhin, symbolizing dignity and brotherhood regardless of background.",
            reference = "Sahih al-Bukhari 604",
            difficulty = "BEGINNER"
        ),
        AcademyQuestion(
            id = "seed_seerah_4",
            topic = AcademyTopic.SEERAH.name,
            questionType = "MCQ",
            prompt = "Which treaty in 6 AH was described by the Qur'an as a 'Clear Victory' (Fathun Mubin) because it opened doors for peaceful Da'wah?",
            options = listOf("Treaty of Hudaybiyyah", "Constitution of Madinah", "Pledge of Aqabah", "Truce of Tabuk"),
            correctIndex = 0L,
            explanation = "Though seemingly modest at first, the Treaty of Hudaybiyyah brought peace and allowed Islam to spread rapidly across Arabia.",
            reference = "Surah Al-Fath 48:1",
            difficulty = "INTERMEDIATE"
        ),
        AcademyQuestion(
            id = "seed_seerah_5",
            topic = AcademyTopic.SEERAH.name,
            questionType = "MCQ",
            prompt = "Who accompanied the Prophet (peace be upon him) during the Hijrah journey and hid with him in the Cave of Thawr?",
            options = listOf("Umar ibn al-Khattab", "Abu Bakr as-Siddiq", "Hamzah ibn Abd al-Muttalib", "Ja'far ibn Abi Talib"),
            correctIndex = 1L,
            explanation = "Abu Bakr as-Siddiq (may Allah be pleased with him) accompanied the Prophet in the Cave of Thawr, mentioned in Surah At-Tawbah 9:40: 'Do not grieve; indeed Allah is with us.'",
            reference = "Surah At-Tawbah 9:40",
            difficulty = "BEGINNER"
        ),

        // --- ZAKAT & CHARITY (5) ---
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
            id = "seed_zakat_3",
            topic = AcademyTopic.ZAKAT.name,
            questionType = "MCQ",
            prompt = "How many categories of Zakat recipients are specified by Allah in Surah At-Tawbah (9:60)?",
            options = listOf("Four", "Six", "Eight", "Ten"),
            correctIndex = 2L,
            explanation = "Surah At-Tawbah (9:60) outlines eight rightful categories including the poor, the needy, Zakat administrators, those in debt, and travelers in need.",
            reference = "Surah At-Tawbah 9:60",
            difficulty = "INTERMEDIATE"
        ),
        AcademyQuestion(
            id = "seed_zakat_4",
            topic = AcademyTopic.ZAKAT.name,
            questionType = "MCQ",
            prompt = "What is 'Sadaqah Jariyah' (Ongoing Charity)?",
            options = listOf(
                "Charity given only during Ramadan",
                "A lasting charitable act whose benefit continues after a person's lifetime, like a water well or Qur'an education",
                "Tax paid on agricultural crops only",
                "A refundable community loan"
            ),
            correctIndex = 1L,
            explanation = "The Prophet taught that ongoing charity, beneficial knowledge, and righteous children praying for their parents continue bringing reward even after death.",
            reference = "Sahih Muslim 1631",
            difficulty = "BEGINNER"
        ),
        AcademyQuestion(
            id = "seed_zakat_5",
            topic = AcademyTopic.ZAKAT.name,
            questionType = "MCQ",
            prompt = "In classical Fiqh, which two precious metals establish the Nisab threshold for cash and savings?",
            options = listOf(
                "Gold (85g) or Silver (595g)",
                "Platinum (50g) or Copper (1kg)",
                "Diamonds or Pearls",
                "Bronze or Iron"
            ),
            correctIndex = 0L,
            explanation = "Nisab is benchmarked to 85 grams of gold or 595 grams of silver; scholars often recommend using the silver threshold to benefit more needy families.",
            reference = "Baitul Mal Zakat Standard",
            difficulty = "INTERMEDIATE"
        ),

        // --- REAL-LIFE SCENARIOS (5) ---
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
        ),
        AcademyQuestion(
            id = "seed_scenario_4",
            topic = AcademyTopic.SCENARIO.name,
            questionType = "SCENARIO",
            prompt = "Scenario: A young student visiting Madarassatu L-Ummah feels shy because they still struggle to pronounce Arabic letters fluently during circle recitation. How should you encourage them?",
            options = listOf(
                "Correct every pause sharply in front of everyone",
                "Remind them of the Hadith that one who struggles while reciting the Qur'an receives double the reward",
                "Tell them to sit quietly and only listen for a year",
                "Skip their turn so the class finishes faster"
            ),
            correctIndex = 1L,
            explanation = "The Prophet (peace be upon him) assured us that the one who recites the Qur'an with difficulty yet perseveres earns a double reward.",
            reference = "Sahih Muslim 798",
            difficulty = "BEGINNER"
        ),
        AcademyQuestion(
            id = "seed_scenario_5",
            topic = AcademyTopic.SCENARIO.name,
            questionType = "SCENARIO",
            prompt = "Scenario: You see a family friend privately struggling with medical bills and unsure whether to approach Baitul Mal. What is the most dignified way to help?",
            options = listOf(
                "Announce their financial situation during Friday announcements",
                "Privately connect them with Masjidul Umar's confidential Care & Baitul Mal support desk while protecting their privacy",
                "Post their phone number in the community feed",
                "Wait until Ramadan before mentioning it"
            ),
            correctIndex = 1L,
            explanation = "Honoring a believer's dignity and concealing hardship while connecting them to trustworthy Baitul Mal assistance is true Islamic brotherhood.",
            reference = "Sahih Muslim 2699",
            difficulty = "BEGINNER"
        )
    )
}
