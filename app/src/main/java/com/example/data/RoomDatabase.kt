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

@Entity(tableName = "liked_tracks")
data class LikedTrackEntity(
    @PrimaryKey val trackId: String,
    val likedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val trackIdsCsv: String,
    val isSmart: Boolean = false,
    val smartRuleJson: String? = null,
    val hmac: String,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_tracks")
data class LocalTrackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val uri: String,
    val format: String,
    val bitrateKbps: Int,
    val addedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "play_history")
data class PlayHistoryEntity(
    @PrimaryKey(autoGenerate = true) val rowId: Long = 0L,
    val trackId: String,
    val playedAtMs: Long = System.currentTimeMillis(),
    val durationListenedSec: Int = 0
)

@Dao
interface SmusicDao {
    @Query("SELECT trackId FROM liked_tracks ORDER BY likedAtMs DESC")
    fun observeLikedTrackIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun likeTrack(entity: LikedTrackEntity)

    @Query("DELETE FROM liked_tracks WHERE trackId = :trackId")
    suspend fun unlikeTrack(trackId: String)

    @Query("SELECT * FROM playlists ORDER BY createdAtMs DESC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlaylist(entity: PlaylistEntity)

    @Query("DELETE FROM playlists WHERE id = :id")
    suspend fun deletePlaylist(id: String)

    @Query("SELECT * FROM local_tracks ORDER BY addedAtMs DESC")
    fun observeLocalTracks(): Flow<List<LocalTrackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocalTracks(tracks: List<LocalTrackEntity>)

    @Query("DELETE FROM local_tracks")
    suspend fun clearLocalTracks()

    @Query("SELECT * FROM play_history ORDER BY playedAtMs DESC LIMIT 50")
    fun observeRecentHistory(): Flow<List<PlayHistoryEntity>>

    @Insert
    suspend fun insertPlayHistory(entry: PlayHistoryEntity)

    @Query("DELETE FROM play_history")
    suspend fun clearPlayHistory()
}

@Database(
    entities = [
        LikedTrackEntity::class,
        PlaylistEntity::class,
        LocalTrackEntity::class,
        PlayHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SmusicDatabase : RoomDatabase() {
    abstract fun smusicDao(): SmusicDao

    companion object {
        @Volatile
        private var INSTANCE: SmusicDatabase? = null

        fun getInstance(context: Context): SmusicDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SmusicDatabase::class.java,
                    "smusic_local.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}
