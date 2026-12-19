package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class LoginRolePortal(val label: String, val badge: String) {
    MEMBER("Community Member", "Member Access"),
    ADMIN("Mosque Admin", "Verified Admin")
}

enum class MemberRole(val label: String, val summary: String) {
    MEMBER("Member", "Community access · Qur'an, Feed & Baitul Mal"),
    VOLUNTEER("Volunteer", "Community + Volunteer briefings & service teams"),
    EDUCATOR("Educator", "Madarassatu faculty · Manage classes & Academy"),
    TREASURER("Treasurer", "Baitul Mal steward · Review receipts & reports"),
    ADMIN("Admin", "Full leadership governance & approvals");

    val isStaff: Boolean
        get() = this != MEMBER

    val canAccessVolunteerNotices: Boolean
        get() = this == VOLUNTEER || this == EDUCATOR || this == TREASURER || this == ADMIN

    val canAccessLeadershipNotices: Boolean
        get() = this == EDUCATOR || this == TREASURER || this == ADMIN

    val canManagePrograms: Boolean
        get() = this == EDUCATOR || this == ADMIN

    val canReviewFinance: Boolean
        get() = this == TREASURER || this == ADMIN

    companion object {
        fun safeValueOf(raw: String?): MemberRole =
            entries.firstOrNull { it.name == raw } ?: MEMBER
    }
}

enum class FeedCategory(val label: String) {
    QURAN("Qur'an"),
    HADITH("Hadith"),
    REMINDER("Reminder"),
    REFLECTION("Reflection"),
    EDUCATION("Madarassatu"),
    COMMUNITY("Community");

    companion object {
        fun safeValueOf(raw: String?): FeedCategory =
            entries.firstOrNull { it.name == raw } ?: REMINDER
    }
}

enum class AnnouncementCategory(val label: String) {
    PRAYER("Prayer"),
    COMMUNITY("Community"),
    EDUCATION("Education"),
    EMERGENCY("Urgent"),
    GENERAL("General");

    companion object {
        fun safeValueOf(raw: String?): AnnouncementCategory =
            entries.firstOrNull { it.name == raw } ?: GENERAL
    }
}

enum class EventCategory(val label: String) {
    WORSHIP("Worship"),
    YOUTH("Youth"),
    FAMILY("Family"),
    LEARNING("Learning"),
    SERVICE("Service");

    companion object {
        fun safeValueOf(raw: String?): EventCategory =
            entries.firstOrNull { it.name == raw } ?: WORSHIP
    }
}

enum class LearningTrack(val label: String) {
    QURAN("Qur'an"),
    TAJWEED("Tajweed"),
    ARABIC("Arabic"),
    FIQH("Fiqh"),
    SEERAH("Seerah"),
    YOUTH("An-Nur / Youth");

    companion object {
        fun safeValueOf(raw: String?): LearningTrack =
            entries.firstOrNull { it.name == raw } ?: QURAN
    }
}

enum class LearningLevel(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced"),
    ALL_LEVELS("All Ages");

    companion object {
        fun safeValueOf(raw: String?): LearningLevel =
            entries.firstOrNull { it.name == raw } ?: ALL_LEVELS
    }
}

enum class InitiativeCategory(val label: String) {
    SUPPORT("Baitul Mal"),
    YOUTH("Youth"),
    SOCIAL("An-Nur & Social"),
    VOLUNTEER("Volunteer");

    companion object {
        fun safeValueOf(raw: String?): InitiativeCategory =
            entries.firstOrNull { it.name == raw } ?: SUPPORT
    }
}

enum class ServiceRequestCategory(val label: String) {
    NIKAH("Marriage (Nikah)"),
    AQIQAH("Naming (Aqiqah)"),
    ZAKAT_AID("Baitul Mal Aid"),
    FAMILY("Family Support"),
    COUNSELING("Counseling"),
    NEW_MUSLIM("New Muslim Care"),
    OTHER("Other");

    companion object {
        fun safeValueOf(raw: String?): ServiceRequestCategory =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

enum class AttendanceCategory(val label: String) {
    JUMUAH("Jumu'ah"),
    HALAQA("Study Circle"),
    QURAN_CLASS("Madarassatu"),
    VOLUNTEER("Volunteer"),
    BOARD("Leadership");

    companion object {
        fun safeValueOf(raw: String?): AttendanceCategory =
            entries.firstOrNull { it.name == raw } ?: JUMUAH
    }
}

enum class NoticeAudience(val label: String) {
    ALL_MEMBERS("All Members"),
    VOLUNTEERS("Volunteers"),
    LEADERSHIP("Leadership");

    companion object {
        fun safeValueOf(raw: String?): NoticeAudience =
            entries.firstOrNull { it.name == raw } ?: ALL_MEMBERS
    }
}

enum class FundType(val label: String, val description: String) {
    ZAKAT_AL_MAL("Zakat al-Mal", "Annual obligatory charity via Baitul Mal"),
    ZAKAT_AL_FITR("Zakat al-Fitr", "Eid food & relief distribution"),
    SADAQAH("Sadaqah", "Ongoing voluntary charity"),
    GENERAL("General Fund", "Mosque maintenance & amenities"),
    WAQF("Waqf Endowment", "Long-term sanctuary & expansion"),
    EDUCATION("Madarassatu", "Qur'anic education & learning circles"),
    COMMUNITY_CARE("Community Care", "Support for households in need");

    companion object {
        fun safeValueOf(raw: String?): FundType =
            when (raw) {
                "ZAKAT" -> ZAKAT_AL_MAL
                else -> entries.firstOrNull { it.name == raw } ?: GENERAL
            }
    }
}

@Keep
@IgnoreExtraProperties
data class MemberProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val role: String = "MEMBER",
    val householdSize: Long = 1L,
    val skills: String = "",
    val committee: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MemberPrivateInfo(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val emergencyContact: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FeedPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorRole: String = "MEMBER",
    val category: String = "REMINDER",
    val title: String = "",
    val content: String = "",
    val mediaType: String = "NONE",
    val mediaUrl: String = "",
    val imageBase64: String = "",
    val videoBase64: String = "",
    val likeCount: Long = 0L,
    val commentCount: Long = 0L,
    val shareCount: Long = 0L,
    val visibility: String = "PUBLIC",
    val dateLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FeedComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val text: String = "",
    val parentCommentId: String = "",
    val replyToName: String = "",
    val likeCount: Long = 0L,
    val dateLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class PaymentMethod(val label: String, val shortLabel: String, val defaultUssd: String = "") {
    MTN_MOMO("MTN Mobile Money", "MTN MoMo", "*126#"),
    ORANGE_MONEY("Orange Money", "Orange Money", "#150#"),
    BANK_TRANSFER("Bank Transfer", "Bank Transfer", ""),
    CASH("Cash at Mosque", "Cash", ""),
    OTHER("Other Method", "Other", "");

    companion object {
        fun safeValueOf(raw: String?): PaymentMethod =
            entries.firstOrNull { it.name == raw } ?: MTN_MOMO
    }
}

@Keep
@IgnoreExtraProperties
data class PaymentSettings(
    @DocumentId val id: String = "paymentConfig",
    val currencyCode: String = "XAF",
    val mtnMomoName: String = "",
    val mtnMomoNumber: String = "",
    val mtnUssdCode: String = "*126#",
    val orangeMoneyName: String = "",
    val orangeMoneyNumber: String = "",
    val orangeUssdCode: String = "#150#",
    val bankName: String = "",
    val bankAccountName: String = "",
    val bankAccountNumber: String = "",
    val bankNotes: String = "",
    val instructions: String = "Send your contribution using one of the official accounts below, then copy and paste the SMS/USSD confirmation message so leadership can verify it.",
    val nisabAmount: Long = 3500000L,
    val nisabStandard: String = "MANUAL",
    val nisabUpdatedLabel: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val hasAnyAccountConfigured: Boolean
        get() = mtnMomoNumber.isNotBlank() || orangeMoneyNumber.isNotBlank() || bankAccountNumber.isNotBlank()
}

@Keep
@IgnoreExtraProperties
data class BaitulMalCampaign(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val fundType: String = "ZAKAT_AL_MAL",
    val goalCents: Long = 100000L,
    val raisedCents: Long = 0L,
    val currency: String = "XAF",
    val status: String = "ACTIVE",
    val deadlineLabel: String = "",
    val visibility: String = "PUBLIC",
    val authorId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "GENERAL",
    val authorId: String = "",
    val authorName: String = "",
    val pinned: Boolean = false,
    val status: String = "ACTIVE",
    val visibility: String = "PUBLIC",
    val dateLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MosqueEvent(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val dateLabel: String = "",
    val timeLabel: String = "",
    val location: String = "",
    val category: String = "WORSHIP",
    val capacity: Long = 100L,
    val status: String = "ACTIVE",
    val visibility: String = "PUBLIC",
    val authorId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LearningProgram(
    @DocumentId val id: String = "",
    val title: String = "",
    val instructor: String = "",
    val summary: String = "",
    val schedule: String = "",
    val track: String = "QURAN",
    val level: String = "ALL_LEVELS",
    val totalLessons: Long = 12L,
    val status: String = "ACTIVE",
    val visibility: String = "PUBLIC",
    val authorId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Enrollment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val programId: String = "",
    val programTitle: String = "",
    val completedLessons: Long = 0L,
    val totalLessons: Long = 12L,
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityInitiative(
    @DocumentId val id: String = "",
    val title: String = "",
    val summary: String = "",
    val category: String = "SUPPORT",
    val schedule: String = "",
    val coordinator: String = "",
    val spotsAvailable: Long = 20L,
    val visibility: String = "PUBLIC",
    val authorId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EventRsvp(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetId: String = "",
    val targetTitle: String = "",
    val kind: String = "EVENT",
    val attendees: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ServiceRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "OTHER",
    val subject: String = "",
    val details: String = "",
    val status: String = "SUBMITTED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AttendanceRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val activityTitle: String = "",
    val category: String = "JUMUAH",
    val dateLabel: String = "",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class InternalNotice(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val audience: String = "ALL_MEMBERS",
    val authorId: String = "",
    val authorName: String = "",
    val dateLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DonationRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val donorName: String = "",
    val fundType: String = "GENERAL",
    val amountCents: Long = 0L,
    val currency: String = "USD",
    val paymentMethod: String = "MTN_MOMO",
    val receiptMessage: String = "",
    val transactionRef: String = "",
    val reviewNote: String = "",
    val reviewedBy: String = "",
    val note: String = "",
    val campaignId: String = "",
    val status: String = "PENDING_REVIEW",
    val dateLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FinancialReport(
    @DocumentId val id: String = "",
    val periodLabel: String = "",
    val incomeCents: Long = 0L,
    val expenseCents: Long = 0L,
    val zakatDistributedCents: Long = 0L,
    val currency: String = "XAF",
    val summary: String = "",
    val visibility: String = "PUBLIC",
    val authorId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class FeedMediaType(val label: String) {
    NONE("Text Only"),
    IMAGE("Image / Photo"),
    YOUTUBE("YouTube Video"),
    VIDEO("Video / Clip");

    companion object {
        fun safeValueOf(raw: String?): FeedMediaType =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

enum class AcademyTopic(val label: String) {
    QURAN("Qur'an & Tajweed"),
    FIQH("Fiqh & Worship"),
    SEERAH("Seerah & History"),
    ZAKAT("Baitul Mal & Zakat"),
    SCENARIO("Real-Life Scenarios");

    companion object {
        fun safeValueOf(raw: String?): AcademyTopic =
            entries.firstOrNull { it.name == raw } ?: QURAN
    }
}

@Keep
@IgnoreExtraProperties
data class AcademyQuestion(
    @DocumentId val id: String = "",
    val topic: String = "QURAN",
    val questionType: String = "MCQ", // MCQ or SCENARIO
    val prompt: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val explanation: String = "",
    val reference: String = "",
    val difficulty: String = "BEGINNER",
    val status: String = "ACTIVE",
    val visibility: String = "PUBLIC",
    val authorId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class PostReportReason(val label: String) {
    INAPPROPRIATE("Inappropriate content"),
    MISINFORMATION("Incorrect Islamic info"),
    SPAM("Spam or promotion"),
    HARASSMENT("Disrespect / harassment"),
    OFF_TOPIC("Off-topic"),
    OTHER("Other concern");

    companion object {
        fun safeValueOf(raw: String?): PostReportReason =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

@Keep
@IgnoreExtraProperties
data class PostReport(
    @DocumentId val id: String = "",
    val postId: String = "",
    val postAuthorName: String = "",
    val postExcerpt: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val reason: String = "INAPPROPRIATE",
    val details: String = "",
    val status: String = "OPEN",
    val resolutionNote: String = "",
    val reviewedBy: String = "",
    val dateLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AcademyProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val topic: String = "QURAN",
    val answeredCount: Long = 0L,
    val correctCount: Long = 0L,
    val xp: Long = 0L,
    val lastSurahNumber: Long = 1L,
    val lastAyahNumber: Long = 1L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuranBookmark(
    @DocumentId val id: String = "",
    val userId: String = "",
    val surahNumber: Long = 1L,
    val surahName: String = "Al-Faatiha",
    val ayahNumber: Long = 1L,
    val note: String = "",
    val excerpt: String = "",
    val updatedLabel: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class AdminApprovalStatus(val label: String) {
    PENDING("Pending Approval"),
    APPROVED("Approved"),
    REJECTED("Declined");

    companion object {
        fun safeValueOf(raw: String?): AdminApprovalStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class AdminAccessRequest(
    @DocumentId val id: String = "",
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val requestedTitle: String = "",
    val note: String = "",
    val status: String = "PENDING",
    val adminMessage: String = "",
    val reviewedBy: String = "",
    val dateLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// --- Khutbah / Lecture Audio Archive ---

enum class KhutbahCategory(val label: String) {
    JUMUAH("Jumu'ah"),
    TAFSIR("Tafsir"),
    FIQH("Fiqh"),
    SEERAH("Seerah"),
    YOUTH("Youth"),
    RAMADAN("Ramadan");

    companion object {
        fun safeValueOf(raw: String?): KhutbahCategory =
            entries.firstOrNull { it.name == raw } ?: JUMUAH
    }
}

@Keep
@IgnoreExtraProperties
data class KhutbahRecording(
    @DocumentId val id: String = "",
    val title: String = "",
    val speaker: String = "",
    val category: String = "JUMUAH",
    val summary: String = "",
    val audioUrl: String = "",
    val durationLabel: String = "",
    val dateLabel: String = "",
    val visibility: String = "PUBLIC",
    val authorId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// --- Ramadan & Personal Habit Tracker ---

enum class FastingStatus(val label: String) {
    COMPLETED("Fasted"),
    QADA("Qada (Missed)"),
    MADE_UP("Qada Made Up"),
    SUNNAH("Sunnah Fast");

    companion object {
        fun safeValueOf(raw: String?): FastingStatus =
            entries.firstOrNull { it.name == raw } ?: COMPLETED
    }
}

@Keep
@IgnoreExtraProperties
data class FastingLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val status: String = "COMPLETED",
    val note: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HabitLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val quranRead: Boolean = false,
    val hifzDone: Boolean = false,
    val prayersDone: Boolean = false,
    val adhkarDone: Boolean = false,
    val xpEarned: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// --- Private Imam Q&A & Counseling Requests ---

enum class ImamRequestType(val label: String) {
    FATWA_QA("Religious Q&A"),
    COUNSELING("Book Counseling");

    companion object {
        fun safeValueOf(raw: String?): ImamRequestType =
            entries.firstOrNull { it.name == raw } ?: FATWA_QA
    }
}

enum class ImamRequestTopic(val label: String) {
    WORSHIP("Worship"),
    FAMILY("Family"),
    MARRIAGE("Marriage"),
    YOUTH("Youth"),
    FINANCE("Finance"),
    NEW_MUSLIM("New Muslim"),
    GENERAL("General");

    companion object {
        fun safeValueOf(raw: String?): ImamRequestTopic =
            entries.firstOrNull { it.name == raw } ?: GENERAL
    }
}

enum class ImamRequestStatus(val label: String) {
    SUBMITTED("Submitted"),
    ANSWERED("Answered"),
    SCHEDULED("Scheduled"),
    CLOSED("Closed");

    companion object {
        fun safeValueOf(raw: String?): ImamRequestStatus =
            entries.firstOrNull { it.name == raw } ?: SUBMITTED
    }
}

@Keep
@IgnoreExtraProperties
data class ImamRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val senderName: String = "",
    val requestType: String = "FATWA_QA",
    val topic: String = "GENERAL",
    val subject: String = "",
    val message: String = "",
    val preferredDate: String = "",
    val preferredTime: String = "",
    val anonymous: Boolean = false,
    val status: String = "SUBMITTED",
    val imamReply: String = "",
    val repliedByName: String = "",
    val scheduledSlot: String = "",
    val dateLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// --- In-App Notification Inbox ---

enum class AppNotificationType(val label: String) {
    POST_LIKE("Like"),
    COMMENT_REPLY("Reply"),
    DONATION_STATUS("Donation"),
    EVENT_REMINDER("Event"),
    IMAM_REPLY("Imam Reply"),
    ANNOUNCEMENT("Announcement"),
    SYSTEM("Update");

    companion object {
        fun safeValueOf(raw: String?): AppNotificationType =
            entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val targetUserId: String = "",
    val actorId: String = "",
    val actorName: String = "",
    val type: String = "SYSTEM",
    val title: String = "",
    val body: String = "",
    val targetRefId: String = "",
    val read: Boolean = false,
    val dateLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

