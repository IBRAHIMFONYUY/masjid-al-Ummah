package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_feed_posts")
data class CachedFeedPostEntity(
    @PrimaryKey val id: String,
    val authorId: String = "",
    val authorName: String = "Community Member",
    val authorRole: String = MemberRole.MEMBER.name,
    val category: String = FeedCategory.REMINDER.name,
    val title: String = "",
    val content: String = "",
    val mediaType: String = FeedMediaType.NONE.name,
    val mediaUrl: String = "",
    val imageBase64: String = "",
    val videoBase64: String = "",
    val likeCount: Long = 0L,
    val commentCount: Long = 0L,
    val shareCount: Long = 0L,
    val visibility: String = "PUBLIC",
    val dateLabel: String = "",
    val timestampSeconds: Long = 0L
)

@Entity(tableName = "cached_prayer_times")
data class CachedPrayerTimeEntity(
    @PrimaryKey val name: String,
    val arabicName: String = "",
    val adhanTime: String = "",
    val iqamahTime: String = "",
    val peakTime: Boolean = false,
    val adhan24h: String = "",
    val sortOrder: Int = 0,
    val city: String = PrayerTimesService.DEFAULT_CITY,
    val country: String = PrayerTimesService.DEFAULT_COUNTRY,
    val hijriDate: String = "",
    val gregorianDate: String = "",
    val latitude: Double = PrayerTimesService.DEFAULT_LATITUDE,
    val longitude: Double = PrayerTimesService.DEFAULT_LONGITUDE,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

fun FeedPost.toCachedEntity(): CachedFeedPostEntity = CachedFeedPostEntity(
    id = id,
    authorId = authorId,
    authorName = authorName,
    authorRole = authorRole,
    category = category,
    title = title,
    content = content,
    mediaType = mediaType,
    mediaUrl = mediaUrl,
    imageBase64 = imageBase64,
    videoBase64 = videoBase64,
    likeCount = likeCount,
    commentCount = commentCount,
    shareCount = shareCount,
    visibility = visibility,
    dateLabel = dateLabel,
    timestampSeconds = createdAt?.seconds ?: 0L
)

fun CachedFeedPostEntity.toFeedPost(): FeedPost = FeedPost(
    id = id,
    authorId = authorId,
    authorName = authorName,
    authorRole = authorRole,
    category = category,
    title = title,
    content = content,
    mediaType = mediaType,
    mediaUrl = mediaUrl,
    imageBase64 = imageBase64,
    videoBase64 = videoBase64,
    likeCount = likeCount,
    commentCount = commentCount,
    shareCount = shareCount,
    visibility = visibility,
    dateLabel = dateLabel,
    createdAt = if (timestampSeconds > 0L) Timestamp(timestampSeconds, 0) else null
)

fun LivePrayerData.toCachedEntities(): List<CachedPrayerTimeEntity> {
    val now = System.currentTimeMillis()
    return prayers.mapIndexed { index, item ->
        CachedPrayerTimeEntity(
            name = item.name,
            arabicName = item.arabicName,
            adhanTime = item.adhanTime,
            iqamahTime = item.iqamahTime,
            peakTime = item.peakTime,
            adhan24h = item.adhan24h,
            sortOrder = index,
            city = city,
            country = country,
            hijriDate = hijriDate,
            gregorianDate = gregorianDate,
            latitude = latitude,
            longitude = longitude,
            updatedAtMillis = now
        )
    }
}

fun List<CachedPrayerTimeEntity>.toLivePrayerData(
    updatedLabel: String = "Cached offline · Room"
): LivePrayerData? {
    if (isEmpty()) return null
    val sorted = sortedBy { it.sortOrder }
    val first = sorted.first()
    return LivePrayerData(
        city = first.city,
        country = first.country,
        hijriDate = first.hijriDate.ifBlank { "Cached schedule" },
        gregorianDate = first.gregorianDate,
        prayers = sorted.map {
            PrayerScheduleItem(
                name = it.name,
                arabicName = it.arabicName,
                adhanTime = it.adhanTime,
                iqamahTime = it.iqamahTime,
                peakTime = it.peakTime,
                adhan24h = it.adhan24h
            )
        },
        isLiveFromApi = false,
        updatedLabel = updatedLabel,
        latitude = first.latitude,
        longitude = first.longitude
    )
}

@Dao
interface MasjidLocalDao {
    @Query("SELECT * FROM cached_feed_posts ORDER BY timestampSeconds DESC")
    fun getCachedFeedPosts(): Flow<List<CachedFeedPostEntity>>

    @Query("SELECT * FROM cached_feed_posts ORDER BY timestampSeconds DESC")
    suspend fun getCachedFeedPostsOnce(): List<CachedFeedPostEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedPosts(posts: List<CachedFeedPostEntity>)

    @Query("DELETE FROM cached_feed_posts")
    suspend fun clearFeedPosts()

    @Transaction
    suspend fun replaceFeedPosts(posts: List<CachedFeedPostEntity>) {
        clearFeedPosts()
        if (posts.isNotEmpty()) {
            insertFeedPosts(posts)
        }
    }

    @Query("DELETE FROM cached_feed_posts WHERE id = :postId")
    suspend fun deleteCachedFeedPost(postId: String)

    @Query("SELECT * FROM cached_prayer_times ORDER BY sortOrder ASC")
    fun getCachedPrayerTimes(): Flow<List<CachedPrayerTimeEntity>>

    @Query("SELECT * FROM cached_prayer_times ORDER BY sortOrder ASC")
    suspend fun getCachedPrayerTimesOnce(): List<CachedPrayerTimeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrayerTimes(prayers: List<CachedPrayerTimeEntity>)

    @Query("DELETE FROM cached_prayer_times")
    suspend fun clearPrayerTimes()

    @Transaction
    suspend fun replacePrayerTimes(prayers: List<CachedPrayerTimeEntity>) {
        clearPrayerTimes()
        if (prayers.isNotEmpty()) {
            insertPrayerTimes(prayers)
        }
    }
}

@Database(
    entities = [CachedFeedPostEntity::class, CachedPrayerTimeEntity::class],
    version = 2,
    exportSchema = false
)
abstract class MasjidLocalDatabase : RoomDatabase() {
    abstract fun localDao(): MasjidLocalDao

    companion object {
        @Volatile
        private var INSTANCE: MasjidLocalDatabase? = null

        fun getDatabase(context: Context): MasjidLocalDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MasjidLocalDatabase::class.java,
                    "masjid_local_cache.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
