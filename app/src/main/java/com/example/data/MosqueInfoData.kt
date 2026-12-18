package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

data class PrayerScheduleItem(
    val name: String,
    val arabicName: String,
    val adhanTime: String,
    val iqamahTime: String,
    val peakTime: Boolean = false,
    val adhan24h: String = "12:00"
)

data class LeaderInfo(
    val name: String,
    val role: String,
    val bio: String,
    val initials: String
)

data class FacilityItem(
    val title: String,
    val detail: String,
    @DrawableRes val imageRes: Int
)

data class EducationCircleInfo(
    val name: String,
    val audience: String,
    val schedule: String,
    val summary: String
)

data class CeremonyServiceInfo(
    val title: String,
    val category: ServiceRequestCategory,
    val summary: String
)

data class ResourceMaterial(
    val title: String,
    val category: String,
    val formatLabel: String,
    val summary: String
)

object MosqueInfoData {
    val communityLeaderName = "Ameer Alhadji Joro Tume Mobtaru Fonyuy"
    val plusCode = "XG7Q+5J3"
    val phoneNumber = "+237 6 78 17 80 63"
    val emailAddress = "info@almidrar.com"
    val facebookSearchUrl = "https://www.facebook.com/search/top?q=Masjid%20Al-Ummah%20Nkozoa%20Yaounde"

    val historySummary =
        "Masjidul Umar in the Nkozoa Lac area of Yaoundé (Plus Code: $plusCode) stands as a welcoming sanctuary of worship, Qur'anic literacy, and mutual care led by $communityLeaderName. Open 24 hours daily, our mosque serves men, women, children, and families through daily congregational prayers, Madarassatu L-Ummah education, ceremonies, and the Baitul Mal relief fund."

    val missionStatement =
        "To preserve authentic Islamic knowledge, nurture strong families, and serve neighbors in need with dignity, justice, and transparent stewardship."

    val visionStatement =
        "A united, peaceful Muslim community where worship, lifelong education, and Baitul Mal social welfare flourish under principled leadership."

    val environmentHighlights = listOf(
        "Open 24 hours daily in the Nkozoa Lac area, Yaoundé (Google Maps Plus Code: XG7Q+5J3).",
        "Separate, dedicated prayer halls for men and women, welcoming children and families.",
        "On-site restroom facilities in a calm, clean, conducive setting for worship.",
        "Busiest during Maghrib, Isha, and Friday Jumu'ah · Typically quietest on Wednesday mornings."
    )

    val prayerSchedule = listOf(
        PrayerScheduleItem("Fajr", "الفجر", "5:48 AM", "6:10 AM", false, "05:48"),
        PrayerScheduleItem("Dhuhr", "الظهر", "12:12 PM", "12:35 PM", false, "12:12"),
        PrayerScheduleItem("Asr", "العصر", "2:46 PM", "3:05 PM", false, "14:46"),
        PrayerScheduleItem("Maghrib", "المغرب", "4:58 PM", "5:05 PM", peakTime = true, adhan24h = "16:58"),
        PrayerScheduleItem("Isha", "العشاء", "6:24 PM", "7:00 PM", peakTime = true, adhan24h = "18:24"),
        PrayerScheduleItem("Jumu'ah", "الجمعة", "1:00 PM", "1:20 PM", peakTime = true, adhan24h = "13:00")
    )

    val educationCircles = listOf(
        EducationCircleInfo(
            name = "Madarassatu L-Ummah",
            audience = "All Ages · Children, Youth & Adults",
            schedule = "Daily & Weekends",
            summary = "Structured Qur'anic reading, memorization (Hifz), Tajweed, and foundational Islamic studies for every generation."
        ),
        EducationCircleInfo(
            name = "Men's Study Circles",
            audience = "Brothers",
            schedule = "Evenings after Maghrib / Isha",
            summary = "Weekly tafsir, Hadith reflections, Fiqh of worship, and brotherhood discussions in the men's prayer hall."
        ),
        EducationCircleInfo(
            name = "An-Nur Women's Group",
            audience = "Sisters",
            schedule = "Weekends & Afternoon Sessions",
            summary = "Dedicated learning circles, Qur'an recitation, family mentorship, and charitable outreach led in the sisters' hall."
        )
    )

    val ceremonyServices = listOf(
        CeremonyServiceInfo(
            title = "Islamic Marriages (Nikah)",
            category = ServiceRequestCategory.NIKAH,
            summary = "Schedule pre-marital guidance, documentation, and solemnization of Nikah at the mosque."
        ),
        CeremonyServiceInfo(
            title = "Naming Ceremonies (Aqiqah)",
            category = ServiceRequestCategory.AQIQAH,
            summary = "Coordinate blessings, dua gatherings, and community hospitality for newborns."
        ),
        CeremonyServiceInfo(
            title = "Baitul Mal Aid & Zakat Support",
            category = ServiceRequestCategory.ZAKAT_AID,
            summary = "Request confidential assistance from Zakat al-Mal or Zakat al-Fitr distributions."
        ),
        CeremonyServiceInfo(
            title = "Family & Spiritual Counseling",
            category = ServiceRequestCategory.COUNSELING,
            summary = "Connect privately with leadership for guidance, mediation, or new Muslim support."
        )
    )

    val leadershipTeam = listOf(
        LeaderInfo(
            name = "Ameer Alhadji Joro Tume Mobtaru Fonyuy",
            role = "Community Leader & Ameer",
            bio = "Oversees mosque governance, legal & official community announcements, ceremonies, and Baitul Mal stewardship.",
            initials = "AF"
        ),
        LeaderInfo(
            name = "Madarassatu L-Ummah Faculty",
            role = "Qur'anic Education & Tajweed",
            bio = "Leads Qur'anic instruction for all ages alongside dedicated men's study circles.",
            initials = "MU"
        ),
        LeaderInfo(
            name = "An-Nur Women's Group Leadership",
            role = "Sisters' Education & Care",
            bio = "Guides weekly women's halaqas, family welcome initiatives, and community hospitality.",
            initials = "AN"
        ),
        LeaderInfo(
            name = "Baitul Mal Committee",
            role = "Zakat al-Fitr & Zakat al-Mal",
            bio = "Collects, safeguards, and transparently distributes charitable funds to community members in need.",
            initials = "BM"
        )
    )

    val facilitiesGallery = listOf(
        FacilityItem(
            title = "Men's & Women's Prayer Halls",
            detail = "Separate, dedicated prayer halls welcoming children and families for all five daily prayers and Jumu'ah.",
            imageRes = R.drawable.img_prayer_hall_1797620509978
        ),
        FacilityItem(
            title = "Madarassatu L-Ummah",
            detail = "Dedicated classrooms and quiet study area for Qur'anic classes across all ages and study circles.",
            imageRes = R.drawable.img_quran_study_1797620507256
        ),
        FacilityItem(
            title = "Family & Community Courtyard",
            detail = "Welcoming gathering space for Eid celebrations, Nikah, naming ceremonies, and An-Nur Women's Group events.",
            imageRes = R.drawable.img_community_hall_1797620510409
        ),
        FacilityItem(
            title = "Amenities & Worship Sanctuary",
            detail = "On-site restroom facilities and a calm, conducive environment busiest during Maghrib, Isha, and Jumu'ah.",
            imageRes = R.drawable.img_masjid_hero_1797620509262
        )
    )

    val studyMaterials = listOf(
        ResourceMaterial(
            title = "Madarassatu L-Ummah Qur'an Guide",
            category = "Qur'an",
            formatLabel = "All Ages · Core Track",
            summary = "Letter recognition, Tajweed fundamentals, and memorization revision schedule."
        ),
        ResourceMaterial(
            title = "An-Nur Women's Group Reflection Notes",
            category = "An-Nur",
            formatLabel = "Study Pack · Weekly",
            summary = "Reflections on Prophetic character, family harmony, and spiritual growth."
        ),
        ResourceMaterial(
            title = "Baitul Mal Zakat al-Fitr & al-Mal Handbook",
            category = "Baitul Mal",
            formatLabel = "Guide · Essential Fiqh",
            summary = "Clear explanation of Nisab, eligibility criteria, and community distribution principles."
        ),
        ResourceMaterial(
            title = "Nikah & Aqiqah Sunnah Checklist",
            category = "Ceremonies",
            formatLabel = "Family Guide · Practical",
            summary = "Step-by-step preparation checklist for Islamic marriages and newborn naming ceremonies."
        )
    )
}
