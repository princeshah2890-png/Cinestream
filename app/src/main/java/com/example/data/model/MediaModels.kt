package com.example.data.model

import androidx.annotation.DrawableRes

enum class MediaType {
    MOVIE,
    SERIES,
    LIVE,
}

enum class StreamFormat {
    HLS,
    MP4,
}

enum class VideoQualityOption(
    val id: String,
    val label: String,
    val maxHeight: Int,
) {
    AUTO("auto", "Auto (Best Speed)", Int.MAX_VALUE),
    UHD_4K("4k", "Ultra HD 4K", 2160),
    FHD_1080("1080p", "Full HD 1080p", 1080),
    HD_720("720p", "HD 720p", 720),
    SD_480("480p", "Data Saver 480p", 480);

    companion object {
        fun fromId(id: String): VideoQualityOption =
            entries.firstOrNull { it.id == id } ?: AUTO
    }
}

data class Episode(
    val seasonNumber: Int,
    val episodeNumber: Int,
    val title: String,
    val synopsis: String,
    val durationLabel: String,
    val durationMs: Long,
    val streamUrl: String,
    val streamFormat: StreamFormat,
    val accentStart: Long,
    val accentEnd: Long,
    @DrawableRes val artworkResId: Int? = null,
)

data class LiveProgram(
    val timeSlot: String,
    val title: String,
    val isCurrent: Boolean = false,
)

data class MediaItemModel(
    val id: String,
    val title: String,
    val subtitle: String,
    val type: MediaType,
    val year: String,
    val maturityRating: String,
    val qualityBadge: String,
    val durationOrSeasons: String,
    val genres: List<String>,
    val synopsis: String,
    val cast: List<String>,
    val creator: String,
    val matchScore: Int,
    val streamUrl: String,
    val streamFormat: StreamFormat,
    val isTrending: Boolean = false,
    val isNewRelease: Boolean = false,
    val isKidsFriendly: Boolean = false,
    val topTenRank: Int? = null,
    @DrawableRes val artworkResId: Int? = null,
    val accentStart: Long = 0xFF1F2937,
    val accentEnd: Long = 0xFF09090D,
    val liveCategory: String = "",
    val channelNumber: String = "",
    val schedule: List<LiveProgram> = emptyList(),
    val episodes: List<Episode> = emptyList(),
    val streamSourceNote: String = "Open-source / public adaptive stream",
) {
    val primaryEpisode: Episode?
        get() = episodes.firstOrNull()
}

data class PlaybackRequest(
    val mediaId: String,
    val title: String,
    val subtitle: String,
    val streamUrl: String,
    val streamFormat: StreamFormat,
    val isLive: Boolean,
    val startPositionMs: Long = 0L,
    val seasonNumber: Int = 1,
    val episodeNumber: Int = 1,
    @DrawableRes val artworkResId: Int? = null,
)

data class ContinueWatchingItem(
    val media: MediaItemModel,
    val progressFraction: Float,
    val positionMs: Long,
    val durationMs: Long,
    val episodeNumber: Int,
    val seasonNumber: Int,
    val remainingLabel: String,
)
