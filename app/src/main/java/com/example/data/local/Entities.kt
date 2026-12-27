package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val accentHex: Long,
    val isKids: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "watchlist_items",
    primaryKeys = ["profileId", "mediaId"],
)
data class WatchlistEntity(
    val profileId: String,
    val mediaId: String,
    val addedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "watch_progress",
    primaryKeys = ["profileId", "mediaId"],
)
data class WatchProgressEntity(
    val profileId: String,
    val mediaId: String,
    val seasonNumber: Int = 1,
    val episodeNumber: Int = 1,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "title_ratings",
    primaryKeys = ["profileId", "mediaId"],
)
data class RatingEntity(
    val profileId: String,
    val mediaId: String,
    /** -1 = Thumbs Down, 1 = Liked, 2 = Loved */
    val ratingValue: Int,
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val activeProfileId: String = "profile_main",
    val preferredQuality: String = "auto",
    val autoplayNext: Boolean = true,
    val wifiOnly: Boolean = false,
    val showSubtitles: Boolean = false,
)
