package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CineStreamDao {

    // Profiles
    @Query("SELECT * FROM user_profiles ORDER BY createdAt ASC")
    fun observeProfiles(): Flow<List<UserProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("DELETE FROM user_profiles WHERE id = :profileId")
    suspend fun deleteProfile(profileId: String)

    @Query("SELECT COUNT(*) FROM user_profiles")
    suspend fun countProfiles(): Int

    // Watchlist (My List)
    @Query("SELECT * FROM watchlist_items WHERE profileId = :profileId ORDER BY addedAt DESC")
    fun observeWatchlist(profileId: String): Flow<List<WatchlistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToWatchlist(item: WatchlistEntity)

    @Query("DELETE FROM watchlist_items WHERE profileId = :profileId AND mediaId = :mediaId")
    suspend fun removeFromWatchlist(profileId: String, mediaId: String)

    // Watch Progress (Continue Watching)
    @Query("SELECT * FROM watch_progress WHERE profileId = :profileId ORDER BY updatedAt DESC")
    fun observeWatchProgress(profileId: String): Flow<List<WatchProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWatchProgress(progress: WatchProgressEntity)

    @Query("DELETE FROM watch_progress WHERE profileId = :profileId AND mediaId = :mediaId")
    suspend fun deleteWatchProgress(profileId: String, mediaId: String)

    @Query("DELETE FROM watch_progress WHERE profileId = :profileId")
    suspend fun clearWatchHistory(profileId: String)

    // Ratings
    @Query("SELECT * FROM title_ratings WHERE profileId = :profileId")
    fun observeRatings(profileId: String): Flow<List<RatingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRating(rating: RatingEntity)

    @Query("DELETE FROM title_ratings WHERE profileId = :profileId AND mediaId = :mediaId")
    suspend fun deleteRating(profileId: String, mediaId: String)

    // Settings
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)
}
