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
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_feed_posts")
data class CachedFeedPostEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val authorName: String,
    val authorRole: String,
    val category: String,
    val mediaType: String,
    val mediaUrl: String,
    val imageBase64: String,
    val videoBase64: String,
    val likeCount: Long,
    val commentCount: Long,
    val shareCount: Long,
    val dateLabel: String,
    val timestamp: Long
)

@Entity(tableName = "cached_prayer_times")
data class CachedPrayerTimeEntity(
    @PrimaryKey val name: String,
    val time: String,
    val time24h: String,
    val isNext: Boolean,
    val dateLabel: String
)

@Dao
interface MasjidLocalDao {
    @Query("SELECT * FROM cached_feed_posts ORDER BY timestamp DESC")
    fun getCachedFeedPosts(): Flow<List<CachedFeedPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedPosts(posts: List<CachedFeedPostEntity>)

    @Query("SELECT * FROM cached_prayer_times")
    fun getCachedPrayerTimes(): Flow<List<CachedPrayerTimeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrayerTimes(prayers: List<CachedPrayerTimeEntity>)
}

@Database(entities = [CachedFeedPostEntity::class, CachedPrayerTimeEntity::class], version = 1, exportSchema = false)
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
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
