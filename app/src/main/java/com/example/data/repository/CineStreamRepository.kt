package com.example.data.repository

import com.example.data.catalog.StreamingCatalog
import com.example.data.local.AppSettingsEntity
import com.example.data.local.CineStreamDao
import com.example.data.local.RatingEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WatchProgressEntity
import com.example.data.local.WatchlistEntity
import com.example.data.model.MediaItemModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class CineStreamRepository(
    private val dao: CineStreamDao,
) {
    val profiles: Flow<List<UserProfileEntity>> = dao.observeProfiles()
    val settings: Flow<AppSettingsEntity> = dao.observeSettings().map { it ?: AppSettingsEntity() }

    suspend fun ensureSeeded() {
        if (dao.countProfiles() == 0) {
            dao.upsertProfile(
                UserProfileEntity(
                    id = "profile_main",
                    name = "Alex",
                    accentHex = 0xFFE50914,
                    isKids = false,
                    createdAt = 1L,
                )
            )
            dao.upsertProfile(
                UserProfileEntity(
                    id = "profile_cinema",
                    name = "Cinema",
                    accentHex = 0xFF38BDF8,
                    isKids = false,
                    createdAt = 2L,
                )
            )
            dao.upsertProfile(
                UserProfileEntity(
                    id = "profile_kids",
                    name = "Kids",
                    accentHex = 0xFF14B8A6,
                    isKids = true,
                    createdAt = 3L,
                )
            )
            dao.upsertSettings(AppSettingsEntity(id = 1, activeProfileId = "profile_main"))
        }
    }

    fun getAllCatalog(): List<MediaItemModel> = StreamingCatalog.allItems

    fun observeWatchlist(profileId: String): Flow<List<WatchlistEntity>> =
        dao.observeWatchlist(profileId)

    fun observeProgress(profileId: String): Flow<List<WatchProgressEntity>> =
        dao.observeWatchProgress(profileId)

    fun observeRatings(profileId: String): Flow<List<RatingEntity>> =
        dao.observeRatings(profileId)

    suspend fun toggleWatchlist(profileId: String, mediaId: String, isCurrentlySaved: Boolean) {
        if (isCurrentlySaved) {
            dao.removeFromWatchlist(profileId, mediaId)
        } else {
            dao.addToWatchlist(WatchlistEntity(profileId = profileId, mediaId = mediaId))
        }
    }

    suspend fun saveProgress(
        profileId: String,
        mediaId: String,
        seasonNumber: Int,
        episodeNumber: Int,
        positionMs: Long,
        durationMs: Long,
    ) {
        if (durationMs <= 0L) return
        val progressFraction = positionMs.toFloat() / durationMs.toFloat()
        // If user finished 95%+ of the video, remove from active Continue Watching row
        if (progressFraction >= 0.95f) {
            dao.deleteWatchProgress(profileId, mediaId)
        } else if (positionMs >= 3_000L) {
            dao.upsertWatchProgress(
                WatchProgressEntity(
                    profileId = profileId,
                    mediaId = mediaId,
                    seasonNumber = seasonNumber,
                    episodeNumber = episodeNumber,
                    positionMs = positionMs,
                    durationMs = durationMs,
                    updatedAt = System.currentTimeMillis(),
                )
            )
        }
    }

    suspend fun removeContinueWatching(profileId: String, mediaId: String) {
        dao.deleteWatchProgress(profileId, mediaId)
    }

    suspend fun clearWatchHistory(profileId: String) {
        dao.clearWatchHistory(profileId)
    }

    suspend fun setRating(profileId: String, mediaId: String, newValue: Int, currentValue: Int?) {
        if (currentValue == newValue) {
            dao.deleteRating(profileId, mediaId)
        } else {
            dao.upsertRating(RatingEntity(profileId = profileId, mediaId = mediaId, ratingValue = newValue))
        }
    }

    suspend fun createProfile(name: String, accentHex: Long, isKids: Boolean): UserProfileEntity {
        val profile = UserProfileEntity(
            id = "profile_${UUID.randomUUID().toString().take(8)}",
            name = name.trim().take(18),
            accentHex = accentHex,
            isKids = isKids,
            createdAt = System.currentTimeMillis(),
        )
        dao.upsertProfile(profile)
        return profile
    }

    suspend fun deleteProfile(profileId: String) {
        dao.deleteProfile(profileId)
    }

    suspend fun updateSettings(settings: AppSettingsEntity) {
        dao.upsertSettings(settings)
    }
}
