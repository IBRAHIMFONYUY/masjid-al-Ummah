package com.example.data

object NoorulBayanCurriculum {

    fun buildAllUnits(alphabet: List<ArabicLetterInfo>): List<NoorulUnit> = listOf(
        buildUnit1Alphabets(alphabet),
        buildUnit2Harakaat(),
        buildUnit3Joining(),
        buildUnit4QuranWords(),
        buildUnit5ShortAyat()
    )

    private fun buildUnit1Alphabets(alphabet: List<ArabicLetterInfo>): NoorulUnit {
        val groups = alphabet.chunked(7)
        val groupTitles = listOf(
            "Alif to Khaa (ا – خ)",
            "Dal to Saad (د – ص)",
            "Daad to Qaf (ض – ق)",
            "Kaf to Yaa (ك – ي)"
        )
        val lessons = groups.mapIndexed { idx, letters ->
            val challenges = mutableListOf<NoorulChallenge>()
            letters.take(4).forEach { info ->
                challenges.add(
                    NoorulChallenge(
                        id = "u1_l${idx}_spk_${info.id}",
                        type = NoorulChallengeType.SPEAK_REPEAT,
                        promptTitle = "Listen & repeat the letter",
                        displayArabic = info.letter,
                        spokenText = info.arabicName,
                        transliteration = "${info.englishName} (${info.phonetic})",
                        meaning = if (info.exampleWord.isNotBlank()) "As in ${info.exampleWord} (${info.exampleMeaning})" else info.arabicName,
                        tip = "Makhraj: ${info.makhraj}",
                        options = buildOptions(info.letter, letters.map { it.letter }, alphabet.map { it.letter }),
                        correctOption = info.letter,
                        acceptedAnswers = info.speechAliases + listOf(info.letter, info.arabicName, info.englishName)
                    )
                )
            }
            letters.drop(4).forEach { info ->
                challenges.add(
                    NoorulChallenge(
                        id = "u1_l${idx}_lst_${info.id}",
                        type = NoorulChallengeType.LISTEN_CHOOSE,
                        promptTitle = "Tap the letter you hear",
                        displayArabic = info.letter,
                        spokenText = info.arabicName,
                        transliteration = info.englishName,
                        tip = "Makhraj: ${info.makhraj}",
                        options = buildOptions(info.letter, letters.map { it.letter }, alphabet.map { it.letter }),
                        correctOption = info.letter
                    )
                )
            }
            val formSample = letters.firstOrNull { it.connectsLeft } ?: letters.first()
            challenges.add(
                NoorulChallenge(
                    id = "u1_l${idx}_frm_${formSample.id}",
                    type = NoorulChallengeType.IDENTIFY_MEANING,
                    promptTitle = "Which form is ${formSample.englishName} at the START of a word?",
                    displayArabic = formSample.letter,
                    spokenText = formSample.arabicName,
                    transliteration = formSample.englishName,
                    tip = "Isolated: ${formSample.letter} · Initial: ${formSample.initialForm} · Medial: ${formSample.medialForm} · Final: ${formSample.finalForm}",
                    options = listOf(formSample.initialForm, formSample.finalForm, formSample.medialForm, alphabet.last().initialForm)
                        .distinct()
                        .take(4)
                        .let { opts -> if (formSample.initialForm in opts) opts.shuffled() else (opts.dropLast(1) + formSample.initialForm).shuffled() },
                    correctOption = formSample.initialForm
                )
            )
            NoorulLesson(
                id = "u1_lesson_$idx",
                unitId = "unit_1",
                numberInUnit = idx + 1,
                title = groupTitles[idx],
                arabicPreview = letters.joinToString(" ") { it.letter },
                subtitle = "All 7 letters · Makharij & connected forms",
                xpReward = 20,
                challenges = challenges
            )
        }
        return NoorulUnit(
            id = "unit_1",
            number = 1,
            title = "Arabic Alphabet",
            arabicTitle = "الْحُرُوفُ الْهِجَائِيَّةُ",
            description = "Master all 28 letters, articulation points (Makharij), and 4 connected forms.",
            lessons = lessons
        )
    }

    private fun buildUnit2Harakaat(): NoorulUnit {
        val lessons = listOf(
            NoorulLesson(
                id = "u2_lesson_0",
                unitId = "unit_2",
                numberInUnit = 1,
                title = "Fathah · Kasrah · Dammah",
                arabicPreview = "بَ بِ بُ · تَ تِ تُ",
                subtitle = "Short vowel marks across letters",
                xpReward = 25,
                challenges = listOf(
                    NoorulChallenge("u2_f1", NoorulChallengeType.SPEAK_REPEAT, "Pronounce with Fathah (short 'a')", "بَ", "بَ", "Ba", "", "Fathah sits ABOVE the letter for a crisp short 'a' sound.", listOf("بَ", "بِ", "بُ", "تَ"), "بَ", acceptedAnswers = listOf("ب", "با", "ba", "baa")),
                    NoorulChallenge("u2_k1", NoorulChallengeType.LISTEN_CHOOSE, "Which syllable has Kasrah (short 'i')?", "تِ", "تِ", "Ti", "", "Kasrah sits BELOW the letter giving a light 'i' (as in 'sit').", listOf("تَ", "تِ", "تُ", "ثِ"), "تِ"),
                    NoorulChallenge("u2_d1", NoorulChallengeType.SPEAK_REPEAT, "Pronounce with Dammah (short 'u')", "مُ", "مُ", "Mu", "", "Round your lips gently for the Dammah (like a tiny 'و' above the letter).", listOf("مَ", "مِ", "مُ", "نُ"), "مُ", acceptedAnswers = listOf("م", "مو", "mu", "moo")),
                    NoorulChallenge("u2_mix1", NoorulChallengeType.LISTEN_CHOOSE, "Match the vowelized letter", "سَ", "سَ", "Sa", "", "Listen for soft 's' with a short open 'a' sound.", listOf("سَ", "سِ", "سُ", "صَ"), "سَ"),
                    NoorulChallenge("u2_mix2", NoorulChallengeType.SPEAK_REPEAT, "Say the heavy vowelized syllable", "قُ", "قُ", "Qu", "", "Keep Qaf deep in the throat with rounded lips.", listOf("قَ", "قِ", "قُ", "كُ"), "قُ", acceptedAnswers = listOf("ق", "قو", "qu", "ku"))
                )
            ),
            NoorulLesson(
                id = "u2_lesson_1",
                unitId = "unit_2",
                numberInUnit = 2,
                title = "Tanween (Doubled Vowels)",
                arabicPreview = "بً بٍ بٌ · كِتَابٌ",
                subtitle = "Fathatain, Kasratain & Dammatain (-an, -in, -un)",
                xpReward = 25,
                challenges = listOf(
                    NoorulChallenge("u2_t1", NoorulChallengeType.SPEAK_REPEAT, "Read Fathatain ('-an' ending)", "عَلِيمًا", "عَلِيمًا", "‘Aleeman", "All-Knowing", "Two Fathahs add a gentle 'n' sound at the end of the word.", listOf("عَلِيمًا", "عَلِيمٍ", "عَلِيمٌ", "عَلِمَ"), "عَلِيمًا", acceptedAnswers = listOf("عليما", "aliman", "aleeman")),
                    NoorulChallenge("u2_t2", NoorulChallengeType.LISTEN_CHOOSE, "Which mark sounds like '-in'?", "كِتَابٍ", "كِتَابٍ", "Kitaabin", "A book", "Kasratain (two lines below) adds a crisp '-in' ending.", listOf("كِتَابًا", "كِتَابٍ", "كِتَابٌ", "كَتَبَ"), "كِتَابٍ"),
                    NoorulChallenge("u2_t3", NoorulChallengeType.IDENTIFY_MEANING, "What sound does Dammatain (ـٌ) make?", "أَحَدٌ", "أَحَدٌ", "Aḥadun", "One", "Dammatain (ـٌ) combines Dammah with a light 'n' sound: '-un'.", listOf("-un", "-an", "-in", "Silent"), "-un"),
                    NoorulChallenge("u2_t4", NoorulChallengeType.SPEAK_REPEAT, "Read with Tanween '-un'", "نُورٌ", "نُورٌ", "Noorun", "A light", "Hold the 'oo' for 2 counts and finish cleanly with '-run'.", listOf("نُورٌ", "نُورٍ", "نُورًا", "نَارٌ"), "نُورٌ", acceptedAnswers = listOf("نور", "noorun", "nurun", "noor"))
                )
            ),
            NoorulLesson(
                id = "u2_lesson_2",
                unitId = "unit_2",
                numberInUnit = 3,
                title = "Sukoon & Qalqalah Bounce",
                arabicPreview = "قُلْ · أَبْ · أَحَدْ",
                subtitle = "Resting stops & the 5 echoing letters",
                xpReward = 25,
                challenges = listOf(
                    NoorulChallenge("u2_s1", NoorulChallengeType.SPEAK_REPEAT, "Read with Sukoon (stop softly)", "قُلْ", "قُلْ", "Qul", "Say!", "Sukoon (ْ) removes the vowel so Lam stops cleanly after 'Qu'.", listOf("قُلْ", "قَلَ", "كُلْ", "قِيلَ"), "قُلْ", acceptedAnswers = listOf("قل", "qul", "kul")),
                    NoorulChallenge("u2_s2", NoorulChallengeType.SPEAK_REPEAT, "Practice Qalqalah bounce on د", "يَلِدْ", "يَلِدْ", "Yalid", "He begets", "Qalqalah letters (ق ط ب ج د) gently echo when resting with Sukoon.", listOf("يَلِدْ", "يُولَدْ", "قُلْ", "لَمْ"), "يَلِدْ", acceptedAnswers = listOf("يلد", "yalid")),
                    NoorulChallenge("u2_s3", NoorulChallengeType.IDENTIFY_MEANING, "Which group are the 5 Qalqalah (echo) letters?", "قُطْبُ جَدٍّ", "قُطْبُ جَدٍّ", "Quṭbu Jadd", "", "Memorize the classic mnemonic: ق ط ب ج د (Qaf, Taa, Baa, Jeem, Dal).", listOf("ق ط ب ج د", "ا د ذ ر ز", "س ش ص ض ط", "م ن و ي"), "ق ط ب ج د"),
                    NoorulChallenge("u2_s4", NoorulChallengeType.LISTEN_CHOOSE, "Spot the resting Sukoon stop", "مِنْ", "مِنْ", "Min", "From", "The Noon holds a resting Sukoon without a vowel after it.", listOf("مِنْ", "مَنَ", "مُنُ", "مَعَ"), "مِنْ")
                )
            ),
            NoorulLesson(
                id = "u2_lesson_3",
                unitId = "unit_2",
                numberInUnit = 4,
                title = "Shaddah, Ghunnah & Madd",
                arabicPreview = "رَبِّ · إِنَّ · قَالَ · نُور",
                subtitle = "Doubled letters, nasal hold & 2-count stretches",
                xpReward = 30,
                challenges = listOf(
                    NoorulChallenge("u2_sh1", NoorulChallengeType.SPEAK_REPEAT, "Hold the Shaddah (doubled letter)", "رَبِّ", "رَبِّ", "Rab-bi", "My Lord", "Shaddah (ّ) combines a resting + vowelized letter: press firmly on 'b'.", listOf("رَبِّ", "رَبَ", "رَبُ", "رَامَ"), "رَبِّ", acceptedAnswers = listOf("رب", "ربي", "rabbi", "rab")),
                    NoorulChallenge("u2_sh2", NoorulChallengeType.SPEAK_REPEAT, "Hold Ghunnah (nasal hum) on نّ", "إِنَّ", "إِنَّ", "In-na", "Indeed", "Whenever ن or م has a Shaddah, hum softly through the nose for 2 counts!", listOf("إِنَّ", "أَنَ", "إِلَى", "مِنْ"), "إِنَّ", acceptedAnswers = listOf("ان", "inna", "inn")),
                    NoorulChallenge("u2_m1", NoorulChallengeType.IDENTIFY_MEANING, "Which word contains a natural Madd Alif (2 counts)?", "قَالَ", "قَالَ", "Qaa-la", "He said", "Fathah followed by silent Alif stretches 2 natural counts (harakatain).", listOf("قَالَ", "قُلْ", "كَتَبَ", "عَلِمَ"), "قَالَ"),
                    NoorulChallenge("u2_m2", NoorulChallengeType.LISTEN_CHOOSE, "Which word stretches with Madd Yaa ('ee')?", "كَرِيمٌ", "كَرِيمٌ", "Kareemun", "Generous", "Kasrah + silent Yaa stretches smoothly into 'ree'.", listOf("كَرِيمٌ", "كَتَبَ", "سَجَدَ", "قُلْ"), "كَرِيمٌ")
                )
            )
        )
        return NoorulUnit(
            id = "unit_2",
            number = 2,
            title = "Harakaat & Tajweed Signs",
            arabicTitle = "الْحَرَكَاتُ وَالتَّنْوِينُ",
            description = "Master short vowels, Tanween, Sukoon/Qalqalah, Shaddah/Ghunnah, and Madd.",
            lessons = lessons
        )
    }

    private fun buildUnit3Joining(): NoorulUnit {
        val lessons = listOf(
            NoorulLesson(
                id = "u3_lesson_0",
                unitId = "unit_3",
                numberInUnit = 1,
                title = "Build 3-Letter Joined Words",
                arabicPreview = "كَـ + تَـ + بَ = كَتَبَ",
                subtitle = "Assemble isolated letters into connected words",
                xpReward = 30,
                challenges = listOf(
                    NoorulChallenge("u3_b1", NoorulChallengeType.BUILD_WORD, "Build the joined word: Ka-ta-ba (He wrote)", "كَتَبَ", "كَتَبَ", "Kataba", "He wrote", "Notice how ك changes shape completely at the start of a word!", builderLetters = listOf("ك", "ت", "ب"), options = listOf("ك", "ت", "ب", "م", "س"), correctOption = "كتب", breakdownFormula = "كَـ + تَـ + بَ = كَتَبَ"),
                    NoorulChallenge("u3_b2", NoorulChallengeType.BUILD_WORD, "Build the joined word: Bi-s-mi (In the name of)", "بِسْمِ", "بِسْمِ", "Bismi", "In the name of", "Tap in right-to-left reading order: ب then س then م.", builderLetters = listOf("ب", "س", "م"), options = listOf("ب", "س", "م", "ن", "ر"), correctOption = "بسم", breakdownFormula = "بِـ + سْـ + مِ = بِسْمِ"),
                    NoorulChallenge("u3_b3", NoorulChallengeType.BUILD_WORD, "Build the joined word: Ḥa-m-du (Praise)", "حَمْدُ", "حَمْدُ", "Ḥamdu", "Praise", "ح opens smoothly into م with Sukoon before د.", builderLetters = listOf("ح", "م", "د"), options = listOf("ح", "م", "د", "ل", "ع"), correctOption = "حمد", breakdownFormula = "حَـ + مْـ + دُ = حَمْدُ"),
                    NoorulChallenge("u3_b4", NoorulChallengeType.BUILD_WORD, "Build the joined word: Sa-ja-da (He prostrated)", "سَجَدَ", "سَجَدَ", "Sajada", "He prostrated", "س connects to ج, then ج connects to د (which stops connecting left).", builderLetters = listOf("س", "ج", "د"), options = listOf("س", "ج", "د", "ق", "ل"), correctOption = "سجد", breakdownFormula = "سَـ + جَـ + دَ = سَجَدَ"),
                    NoorulChallenge("u3_s1", NoorulChallengeType.SPEAK_REPEAT, "Now read the joined word aloud", "عَلِمَ", "عَلِمَ", "‘Alima", "He knew", "Start from the middle throat for ‘Ayn, light Lam, crisp Meem.", listOf("عَلِمَ", "عَمِلَ", "كَتَبَ", "ذَكَرَ"), "عَلِمَ", acceptedAnswers = listOf("علم", "alima", "alim"))
                )
            ),
            NoorulLesson(
                id = "u3_lesson_1",
                unitId = "unit_3",
                numberInUnit = 2,
                title = "Non-Connecting Letters",
                arabicPreview = "ا د ذ ر ز و",
                subtitle = "The 6 letters that never join to the left",
                xpReward = 30,
                challenges = listOf(
                    NoorulChallenge("u3_nc1", NoorulChallengeType.BUILD_WORD, "Build: Dha-ka-ra (He remembered)", "ذَكَرَ", "ذَكَرَ", "Dhakara", "He remembered", "ذ NEVER joins left, so ك starts fresh in its initial shape!", builderLetters = listOf("ذ", "ك", "ر"), options = listOf("ذ", "ك", "ر", "د", "م"), correctOption = "ذكر", breakdownFormula = "ذَ  كـَ  رَ = ذَكَرَ"),
                    NoorulChallenge("u3_nc2", NoorulChallengeType.SPEAK_REPEAT, "Read clearly (notice the breaks!)", "رَسُولٌ", "رَسُولٌ", "Rasoolun", "A messenger", "ر stays separate from س, and و stays separate from ل.", listOf("رَسُولٌ", "نُورٌ", "سَلَامٌ", "كِتَابٌ"), "رَسُولٌ", acceptedAnswers = listOf("رسول", "rasool", "rasul")),
                    NoorulChallenge("u3_nc3", NoorulChallengeType.IDENTIFY_MEANING, "Which letter NEVER joins to the NEXT letter?", "ا د ذ ر ز و", "رَاء", "Raa", "", "The 6 right-only letters (ا د ذ ر ز و) connect from the right only.", listOf("ر", "س", "ك", "م"), "ر"),
                    NoorulChallenge("u3_nc4", NoorulChallengeType.BUILD_WORD, "Build: Wa-ja-da (He found)", "وَجَدَ", "وَجَدَ", "Wajada", "He found", "و stands alone on the right; ج and د connect right after it.", builderLetters = listOf("و", "ج", "د"), options = listOf("و", "ج", "د", "ب", "ف"), correctOption = "وجد", breakdownFormula = "وَ  جَـ + دَ = وَجَدَ")
                )
            ),
            NoorulLesson(
                id = "u3_lesson_2",
                unitId = "unit_3",
                numberInUnit = 3,
                title = "Heavy vs Light Letter Pairs",
                arabicPreview = "ص/س · ط/ت · ق/ك",
                subtitle = "Train your ear for Tafkheem vs Tarqeeq",
                xpReward = 35,
                challenges = listOf(
                    NoorulChallenge("u3_hl1", NoorulChallengeType.LISTEN_CHOOSE, "Which is the HEAVY 'ṣ' sound?", "صَ", "صَاد", "Ṣaad (heavy)", "", "Raise the back of your tongue to make ص deep and full.", listOf("صَ", "سَ", "شَ", "ثَ"), "صَ"),
                    NoorulChallenge("u3_hl2", NoorulChallengeType.SPEAK_REPEAT, "Compare light ت vs heavy ط — say طَ", "طَ", "طَاء", "Ṭaa (heavy)", "", "Keep the tongue root high for a bold, round 'ṭa'.", listOf("طَ", "تَ", "دَ", "ثَ"), "طَ", acceptedAnswers = listOf("ط", "طاء", "ta", "tah")),
                    NoorulChallenge("u3_hl3", NoorulChallengeType.LISTEN_CHOOSE, "Which letter is the deep throat 'q'?", "قَ", "قَاف", "Qaf (deep)", "", "ق hits the soft palate further back than light ك.", listOf("قَ", "كَ", "فَ", "غَ"), "قَ"),
                    NoorulChallenge("u3_hl4", NoorulChallengeType.IDENTIFY_MEANING, "Which word starts with a HEAVY letter?", "صَبْرٌ", "صَبْرٌ", "Ṣabr", "Patience", "ص (Saad) is one of the 7 heavy letters (خُصَّ ضَغْطٍ قِظْ).", listOf("صَبْرٌ", "سَلَامٌ", "تَقْوَى", "كِتَابٌ"), "صَبْرٌ")
                )
            )
        )
        return NoorulUnit(
            id = "unit_3",
            number = 3,
            title = "Combinations & Joining",
            arabicTitle = "تَرْكِيبُ الْحُرُوفِ",
            description = "Connect letters smoothly, handle non-connectors, and distinguish heavy vs light sounds.",
            lessons = lessons
        )
    }

    private fun buildUnit4QuranWords(): NoorulUnit {
        val groups = listOf(
            Triple(
                "Light, Peace & Patience",
                "نُورٌ · سَلَامٌ · صَبْرٌ",
                listOf(
                    Triple("نُورٌ", "Noorun", "Light"),
                    Triple("سَلَامٌ", "Salaamun", "Peace"),
                    Triple("صَبْرٌ", "Ṣabrun", "Patience"),
                    Triple("شُكْرٌ", "Shukrun", "Gratitude"),
                    Triple("خَيْرٌ", "Khayrun", "Goodness"),
                    Triple("حَقٌّ", "Ḥaqqun", "Truth")
                )
            ),
            Triple(
                "Mercy, Book & Guidance",
                "رَحْمَةٌ · كِتَابٌ · هُدًى",
                listOf(
                    Triple("رَحْمَةٌ", "Raḥmatun", "Mercy"),
                    Triple("كِتَابٌ", "Kitaabun", "Book"),
                    Triple("هُدًى", "Hudan", "Guidance"),
                    Triple("عِلْمٌ", "‘Ilmun", "Knowledge"),
                    Triple("تَقْوَى", "Taqwaa", "God-consciousness"),
                    Triple("ذِكْرٌ", "Dhikrun", "Remembrance")
                )
            ),
            Triple(
                "Short Surah Key Words",
                "فَلَقِ · صَمَدُ · مَلِكِ",
                listOf(
                    Triple("صَمَدُ", "Ṣamadu", "Eternal Refuge"),
                    Triple("فَلَقِ", "Falaqi", "Daybreak"),
                    Triple("مَلِكِ", "Maliki", "Sovereign"),
                    Triple("صِرَاطَ", "Ṣiraaṭa", "Path"),
                    Triple("يَقِينٌ", "Yaqeenun", "Certainty"),
                    Triple("غَفُورٌ", "Ghafoorun", "Most Forgiving")
                )
            )
        )
        val lessons = groups.mapIndexed { gIdx, (title, preview, words) ->
            val challenges = words.mapIndexed { i, (ar, tr, en) ->
                when (i % 3) {
                    0 -> NoorulChallenge(
                        id = "u4_l${gIdx}_$i",
                        type = NoorulChallengeType.SPEAK_REPEAT,
                        promptTitle = "Read this Qur'anic word aloud",
                        displayArabic = ar,
                        spokenText = ar,
                        transliteration = tr,
                        meaning = en,
                        tip = "$ar ($tr) means \"$en\" and appears frequently in the Noble Qur'an.",
                        options = words.map { it.first }.filter { it != ar }.take(3).plus(ar).shuffled(),
                        correctOption = ar,
                        acceptedAnswers = listOf(NoorulBayanData.normalizeArabicForSpeech(ar), tr.lowercase(), tr.lowercase().removeSuffix("un"))
                    )
                    1 -> NoorulChallenge(
                        id = "u4_l${gIdx}_$i",
                        type = NoorulChallengeType.LISTEN_CHOOSE,
                        promptTitle = "Listen & select the Qur'anic word",
                        displayArabic = ar,
                        spokenText = ar,
                        transliteration = tr,
                        meaning = en,
                        tip = "$ar ($tr) — \"$en\".",
                        options = words.map { it.first }.filter { it != ar }.take(3).plus(ar).shuffled(),
                        correctOption = ar
                    )
                    else -> NoorulChallenge(
                        id = "u4_l${gIdx}_$i",
                        type = NoorulChallengeType.IDENTIFY_MEANING,
                        promptTitle = "What does $ar ($tr) mean?",
                        displayArabic = ar,
                        spokenText = ar,
                        transliteration = tr,
                        meaning = en,
                        tip = "$ar means \"$en\" — listen again to lock it into memory.",
                        options = listOf(en) + groups.flatMap { it.third }.map { it.third }.filter { it != en }.distinct().shuffled().take(3),
                        correctOption = en
                    )
                }
            }
            NoorulLesson("u4_lesson_$gIdx", "unit_4", gIdx + 1, title, preview, "6 core Qur'anic words", 35, challenges)
        }
        return NoorulUnit(
            id = "unit_4",
            number = 4,
            title = "Real Qur'anic Words",
            arabicTitle = "كَلِمَاتٌ قُرْآنِيَّةٌ",
            description = "Decode 18 frequent blessed words straight from the Qur'an with audio & meanings.",
            lessons = lessons
        )
    }

    private fun buildUnit5ShortAyat(): NoorulUnit {
        val fatihah = NoorulLesson(
            id = "u5_lesson_0",
            unitId = "unit_5",
            numberInUnit = 1,
            title = "Surah Al-Fatihah (Complete)",
            arabicPreview = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            subtitle = "All 7 ayat · Word-by-word & real recitation",
            xpReward = 55,
            challenges = listOf(
                NoorulChallenge(
                    "u5_f1", NoorulChallengeType.SPEAK_REPEAT, "Recite Al-Fatihah 1:1",
                    "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ",
                    "Bismillaahir-Raḥmaanir-Raḥeem", "In the name of Allah, the Entirely Merciful, the Especially Merciful.",
                    "Tap any word chip above to hear it individually, then recite smoothly and stretch 'Raḥeem'.",
                    listOf("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "قُلْ هُوَ اللَّهُ أَحَدٌ", "مَالِكِ يَوْمِ الدِّينِ"),
                    "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                    acceptedAnswers = listOf("بسم الله الرحمن الرحيم", "بسم الله", "bismillah"),
                    wordParts = listOf(
                        AyahWordPart("بِسْمِ", "Bismi", "In the name"),
                        AyahWordPart("اللَّهِ", "Allaahi", "of Allah"),
                        AyahWordPart("الرَّحْمَٰنِ", "Ar-Raḥmaani", "the Entirely Merciful"),
                        AyahWordPart("الرَّحِيمِ", "Ar-Raḥeem", "the Especially Merciful")
                    ),
                    quranGlobalAyah = 1
                ),
                NoorulChallenge(
                    "u5_f2", NoorulChallengeType.SPEAK_REPEAT, "Recite Al-Fatihah 1:2",
                    "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                    "Al-ḥamdu lillaahi Rabbil-‘aalameen", "All praise is due to Allah, Lord of the worlds.",
                    "Keep 'ḥaa' in Al-ḥamdu smooth from the middle throat.",
                    listOf("الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "مَالِكِ يَوْمِ الدِّينِ", "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "الرَّحْمَٰنِ الرَّحِيمِ"),
                    "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                    acceptedAnswers = listOf("الحمد لله رب العالمين", "الحمد لله", "alhamdulillah"),
                    wordParts = listOf(
                        AyahWordPart("الْحَمْدُ", "Al-ḥamdu", "All praise"),
                        AyahWordPart("لِلَّهِ", "lillaahi", "to Allah"),
                        AyahWordPart("رَبِّ", "Rabbi", "Lord"),
                        AyahWordPart("الْعَالَمِينَ", "al-‘aalameen", "of the worlds")
                    ),
                    quranGlobalAyah = 2
                ),
                NoorulChallenge(
                    "u5_f3", NoorulChallengeType.SPEAK_REPEAT, "Recite Al-Fatihah 1:3",
                    "الرَّحْمَٰنِ الرَّحِيمِ", "الرَّحْمَنِ الرَّحِيمِ",
                    "Ar-Raḥmaanir-Raḥeem", "The Entirely Merciful, the Especially Merciful.",
                    "Double the 'Raa' cleanly with Shaddah on both words.",
                    listOf("الرَّحْمَٰنِ الرَّحِيمِ", "مَالِكِ يَوْمِ الدِّينِ", "اللَّهُ الصَّمَدُ", "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ"),
                    "الرَّحْمَٰنِ الرَّحِيمِ",
                    acceptedAnswers = listOf("الرحمن الرحيم", "rahmanir rahim"),
                    wordParts = listOf(
                        AyahWordPart("الرَّحْمَٰنِ", "Ar-Raḥmaani", "The Entirely Merciful"),
                        AyahWordPart("الرَّحِيمِ", "Ar-Raḥeem", "The Especially Merciful")
                    ),
                    quranGlobalAyah = 3
                ),
                NoorulChallenge(
                    "u5_f4", NoorulChallengeType.SPEAK_REPEAT, "Recite Al-Fatihah 1:4",
                    "مَالِكِ يَوْمِ الدِّينِ", "مَالِكِ يَوْمِ الدِّينِ",
                    "Maaliki yawmid-deen", "Sovereign of the Day of Recompense.",
                    "Stretch 'Maa' for 2 counts and soften 'deen' into a quiet pause.",
                    listOf("مَالِكِ يَوْمِ الدِّينِ", "الرَّحْمَٰنِ الرَّحِيمِ", "قُلْ هُوَ اللَّهُ أَحَدٌ", "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ"),
                    "مَالِكِ يَوْمِ الدِّينِ",
                    acceptedAnswers = listOf("مالك يوم الدين", "maliki yawmid deen"),
                    wordParts = listOf(
                        AyahWordPart("مَالِكِ", "Maaliki", "Master / Sovereign"),
                        AyahWordPart("يَوْمِ", "yawmi", "of the Day"),
                        AyahWordPart("الدِّينِ", "ad-deen", "of Judgment")
                    ),
                    quranGlobalAyah = 4
                ),
                NoorulChallenge(
                    "u5_f5", NoorulChallengeType.SPEAK_REPEAT, "Recite Al-Fatihah 1:5",
                    "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
                    "Iyyaaka na‘budu wa iyyaaka nasta‘een", "It is You we worship and You we ask for help.",
                    "Press the Shaddah on the Yaa in 'Iyyaaka' so the meaning stays crisp.",
                    listOf("إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "مَالِكِ يَوْمِ الدِّينِ", "اللَّهُ الصَّمَدُ"),
                    "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
                    acceptedAnswers = listOf("اياك نعبد واياك نستعين", "iyyaka na'budu"),
                    wordParts = listOf(
                        AyahWordPart("إِيَّاكَ", "Iyyaaka", "You alone"),
                        AyahWordPart("نَعْبُدُ", "na‘budu", "we worship"),
                        AyahWordPart("وَإِيَّاكَ", "wa iyyaaka", "and You alone"),
                        AyahWordPart("نَسْتَعِينُ", "nasta‘een", "we ask for help")
                    ),
                    quranGlobalAyah = 5
                ),
                NoorulChallenge(
                    "u5_f6", NoorulChallengeType.SPEAK_REPEAT, "Recite Al-Fatihah 1:6",
                    "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
                    "Ihdinaṣ-ṣiraaṭal-mustaqeem", "Guide us to the straight path.",
                    "Keep both ص and ط heavy in 'Ṣiraaṭ', and contrast with light س and ت in 'mustaqeem'.",
                    listOf("اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "قُلْ هُوَ اللَّهُ أَحَدٌ", "مَالِكِ يَوْمِ الدِّينِ"),
                    "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
                    acceptedAnswers = listOf("اهدنا الصراط المستقيم", "ihdinas siratal mustaqim"),
                    wordParts = listOf(
                        AyahWordPart("اهْدِنَا", "Ihdinaa", "Guide us"),
                        AyahWordPart("الصِّرَاطَ", "aṣ-ṣiraaṭa", "to the path"),
                        AyahWordPart("الْمُسْتَقِيمَ", "al-mustaqeem", "the straight")
                    ),
                    quranGlobalAyah = 6
                ),
                NoorulChallenge(
                    "u5_f7", NoorulChallengeType.SPEAK_REPEAT, "Recite Al-Fatihah 1:7",
                    "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
                    "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
                    "Ṣiraaṭalladheena an‘amta ‘alayhim ghayril-maghḍoobi ‘alayhim wa laḍ-ḍaalleen",
                    "The path of those upon whom You have bestowed favor, not of those who have evoked anger or of those who are astray.",
                    "Hold the long Madd (6 counts) on 'ḍaal-leen' before closing cleanly on Noon.",
                    listOf("صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "قُلْ هُوَ اللَّهُ أَحَدٌ"),
                    "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
                    acceptedAnswers = listOf("صراط الذين انعمت عليهم", "ولا الضالين", "siratal ladhina"),
                    wordParts = listOf(
                        AyahWordPart("صِرَاطَ", "Ṣiraaṭa", "The path"),
                        AyahWordPart("الَّذِينَ", "alladheena", "of those"),
                        AyahWordPart("أَنْعَمْتَ", "an‘amta", "You favored"),
                        AyahWordPart("عَلَيْهِمْ", "‘alayhim", "upon them"),
                        AyahWordPart("الضَّالِّينَ", "aḍ-ḍaalleen", "who go astray")
                    ),
                    quranGlobalAyah = 7
                )
            )
        )

        val ikhlas = NoorulLesson(
            id = "u5_lesson_1",
            unitId = "unit_5",
            numberInUnit = 2,
            title = "Surah Al-Ikhlas (Complete)",
            arabicPreview = "قُلْ هُوَ اللَّهُ أَحَدٌ",
            subtitle = "All 4 ayat · Qalqalah & Tawheed recitation",
            xpReward = 45,
            challenges = listOf(
                NoorulChallenge(
                    "u5_i1", NoorulChallengeType.SPEAK_REPEAT, "Recite Al-Ikhlas 112:1",
                    "قُلْ هُوَ اللَّهُ أَحَدٌ", "قُلْ هُوَ اللَّهُ أَحَدٌ",
                    "Qul Huwallaahu Aḥad", "Say, 'He is Allah, [who is] One.'",
                    "Give the final د a gentle echoing Qalqalah bounce when pausing.",
                    listOf("قُلْ هُوَ اللَّهُ أَحَدٌ", "اللَّهُ الصَّمَدُ", "لَمْ يَلِدْ وَلَمْ يُولَدْ", "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ"),
                    "قُلْ هُوَ اللَّهُ أَحَدٌ",
                    acceptedAnswers = listOf("قل هو الله احد", "qul huwallahu ahad"),
                    wordParts = listOf(
                        AyahWordPart("قُلْ", "Qul", "Say"),
                        AyahWordPart("هُوَ", "Huwa", "He is"),
                        AyahWordPart("اللَّهُ", "Allaahu", "Allah"),
                        AyahWordPart("أَحَدٌ", "Aḥad", "One")
                    ),
                    quranGlobalAyah = 6222
                ),
                NoorulChallenge(
                    "u5_i2", NoorulChallengeType.SPEAK_REPEAT, "Recite Al-Ikhlas 112:2",
                    "اللَّهُ الصَّمَدُ", "اللَّهُ الصَّمَدُ",
                    "Allaahuṣ-Ṣamad", "Allah, the Eternal Refuge.",
                    "Keep ص heavy and finish د with a gentle Qalqalah.",
                    listOf("اللَّهُ الصَّمَدُ", "قُلْ هُوَ اللَّهُ أَحَدٌ", "لَمْ يَلِدْ وَلَمْ يُولَدْ", "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ"),
                    "اللَّهُ الصَّمَدُ",
                    acceptedAnswers = listOf("الله الصمد", "allahus samad"),
                    wordParts = listOf(
                        AyahWordPart("اللَّهُ", "Allaahu", "Allah"),
                        AyahWordPart("الصَّمَدُ", "aṣ-Ṣamad", "the Eternal Refuge")
                    ),
                    quranGlobalAyah = 6223
                ),
                NoorulChallenge(
                    "u5_i3", NoorulChallengeType.SPEAK_REPEAT, "Recite Al-Ikhlas 112:3",
                    "لَمْ يَلِدْ وَلَمْ يُولَدْ", "لَمْ يَلِدْ وَلَمْ يُولَدْ",
                    "Lam yalid wa lam yoolad", "He neither begets nor is born.",
                    "Bounce BOTH resting د letters gently (yalid / yoolad).",
                    listOf("لَمْ يَلِدْ وَلَمْ يُولَدْ", "اللَّهُ الصَّمَدُ", "قُلْ هُوَ اللَّهُ أَحَدٌ", "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ"),
                    "لَمْ يَلِدْ وَلَمْ يُولَدْ",
                    acceptedAnswers = listOf("لم يلد ولم يولد", "lam yalid wa lam yulad"),
                    wordParts = listOf(
                        AyahWordPart("لَمْ", "Lam", "Not"),
                        AyahWordPart("يَلِدْ", "yalid", "He begets"),
                        AyahWordPart("وَلَمْ", "wa lam", "and not"),
                        AyahWordPart("يُولَدْ", "yoolad", "is He born")
                    ),
                    quranGlobalAyah = 6224
                ),
                NoorulChallenge(
                    "u5_i4", NoorulChallengeType.SPEAK_REPEAT, "Recite Al-Ikhlas 112:4",
                    "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ",
                    "Wa lam yakul-lahoo kufuwan aḥad", "Nor is there to Him any equivalent.",
                    "Merge the Noon of 'yakun' smoothly into the Lam of 'lahoo' (Idghaam without Ghunnah).",
                    listOf("وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "لَمْ يَلِدْ وَلَمْ يُولَدْ", "اللَّهُ الصَّمَدُ", "قُلْ هُوَ اللَّهُ أَحَدٌ"),
                    "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ",
                    acceptedAnswers = listOf("ولم يكن له كفوا احد", "wa lam yakun lahu"),
                    wordParts = listOf(
                        AyahWordPart("وَلَمْ", "Wa lam", "And not"),
                        AyahWordPart("يَكُن لَّهُ", "yakul-lahoo", "is to Him"),
                        AyahWordPart("كُفُوًا", "kufuwan", "equivalent"),
                        AyahWordPart("أَحَدٌ", "aḥad", "anyone")
                    ),
                    quranGlobalAyah = 6225
                )
            )
        )

        val protection = NoorulLesson(
            id = "u5_lesson_2",
            unitId = "unit_5",
            numberInUnit = 3,
            title = "Al-Falaq & An-Nas Openings",
            arabicPreview = "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ",
            subtitle = "Opening verses of the two protection Surahs",
            xpReward = 45,
            challenges = listOf(
                NoorulChallenge(
                    "u5_p1", NoorulChallengeType.SPEAK_REPEAT, "Recite Al-Falaq 113:1",
                    "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ",
                    "Qul a‘oodhu bi-Rabbil-falaq", "Say, 'I seek refuge in the Lord of daybreak.'",
                    "Bounce the final ق (Qalqalah) cleanly when stopping.",
                    listOf("قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "مِن شَرِّ مَا خَلَقَ", "قُلْ هُوَ اللَّهُ أَحَدٌ"),
                    "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ",
                    acceptedAnswers = listOf("قل اعوذ برب الفلق", "qul audhu birabbil falaq"),
                    wordParts = listOf(
                        AyahWordPart("قُلْ", "Qul", "Say"),
                        AyahWordPart("أَعُوذُ", "a‘oodhu", "I seek refuge"),
                        AyahWordPart("بِرَبِّ", "bi-Rabbi", "in the Lord"),
                        AyahWordPart("الْفَلَقِ", "al-falaq", "of daybreak")
                    ),
                    quranGlobalAyah = 6226
                ),
                NoorulChallenge(
                    "u5_p2", NoorulChallengeType.SPEAK_REPEAT, "Recite An-Nas 114:1",
                    "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "قُلْ أَعُوذُ بِرَبِّ النَّاسِ",
                    "Qul a‘oodhu bi-Rabbin-naas", "Say, 'I seek refuge in the Lord of mankind.'",
                    "Hold the Ghunnah (nasal hum) on the doubled نّ of 'An-naas' for 2 counts!",
                    listOf("قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "مَلِكِ النَّاسِ", "إِلَٰهِ النَّاسِ"),
                    "قُلْ أَعُوذُ بِرَبِّ النَّاسِ",
                    acceptedAnswers = listOf("قل اعوذ برب الناس", "qul audhu birabbin nas"),
                    wordParts = listOf(
                        AyahWordPart("قُلْ", "Qul", "Say"),
                        AyahWordPart("أَعُوذُ", "a‘oodhu", "I seek refuge"),
                        AyahWordPart("بِرَبِّ", "bi-Rabbi", "in the Lord"),
                        AyahWordPart("النَّاسِ", "an-naas", "of mankind")
                    ),
                    quranGlobalAyah = 6231
                ),
                NoorulChallenge(
                    "u5_p3", NoorulChallengeType.SPEAK_REPEAT, "Recite An-Nas 114:2",
                    "مَلِكِ النَّاسِ", "مَلِكِ النَّاسِ",
                    "Malikin-naas", "The Sovereign of mankind.",
                    "Keep the nasal hum warm on نّ before pausing cleanly.",
                    listOf("مَلِكِ النَّاسِ", "إِلَٰهِ النَّاسِ", "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "اللَّهُ الصَّمَدُ"),
                    "مَلِكِ النَّاسِ",
                    acceptedAnswers = listOf("ملك الناس", "malikin nas"),
                    wordParts = listOf(
                        AyahWordPart("مَلِكِ", "Maliki", "The Sovereign"),
                        AyahWordPart("النَّاسِ", "an-naas", "of mankind")
                    ),
                    quranGlobalAyah = 6232
                )
            )
        )

        return NoorulUnit(
            id = "unit_5",
            number = 5,
            title = "Reading Complete Ayat",
            arabicTitle = "قِرَاءَةُ الْآيَاتِ",
            description = "Word-by-word practice + real recitation for Al-Fatihah, Al-Ikhlas, Al-Falaq & An-Nas.",
            lessons = listOf(fatihah, ikhlas, protection)
        )
    }

    private fun buildOptions(correct: String, preferredPool: List<String>, fallbackPool: List<String>): List<String> {
        val distractors = (preferredPool + fallbackPool)
            .distinct()
            .filter { it != correct }
            .shuffled()
            .take(3)
        return (distractors + correct).shuffled()
    }
}
