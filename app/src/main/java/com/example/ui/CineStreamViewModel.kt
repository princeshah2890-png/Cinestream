package com.example.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.StreamingCatalog
import com.example.data.local.AppDatabase
import com.example.data.local.AppSettingsEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.ContinueWatchingItem
import com.example.data.model.Episode
import com.example.data.model.MediaItemModel
import com.example.data.model.MediaType
import com.example.data.model.PlaybackRequest
import com.example.data.model.VideoQualityOption
import com.example.data.repository.CineStreamRepository
import com.example.media.CastController
import com.example.media.CastUiState
import com.example.ui.util.formatRemainingLabel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab(val route: String, val label: String) {
    HOME("home", "Home"),
    LIVE("live", "Live"),
    SEARCH("search", "Search"),
    MY_LIST("my_list", "My List"),
    PROFILE("profile", "Profile"),
}

enum class HomeFilter(val label: String) {
    ALL("All"),
    MOVIES("Movies"),
    SERIES("TV Shows"),
    LIVE("Live"),
}

data class CineStreamUiState(
    val profiles: List<UserProfileEntity> = emptyList(),
    val activeProfile: UserProfileEntity? = null,
    val settings: AppSettingsEntity = AppSettingsEntity(),
    val heroItem: MediaItemModel? = null,
    val allItems: List<MediaItemModel> = emptyList(),
    val continueWatching: List<ContinueWatchingItem> = emptyList(),
    val topTen: List<MediaItemModel> = emptyList(),
    val movies: List<MediaItemModel> = emptyList(),
    val series: List<MediaItemModel> = emptyList(),
    val liveChannels: List<MediaItemModel> = emptyList(),
    val trending: List<MediaItemModel> = emptyList(),
    val newReleases: List<MediaItemModel> = emptyList(),
    val myListIds: Set<String> = emptySet(),
    val myListItems: List<MediaItemModel> = emptyList(),
    val ratings: Map<String, Int> = emptyMap(),
    val selectedHomeFilter: HomeFilter = HomeFilter.ALL,
    val selectedLiveCategory: String = "All",
    val searchQuery: String = "",
    val selectedSearchGenre: String? = null,
    val activeDetailMedia: MediaItemModel? = null,
    val activePlayback: PlaybackRequest? = null,
    val isCastSheetOpen: Boolean = false,
    val toastMessage: String? = null,
    val castState: CastUiState = CastUiState(),
)

private data class LocalOverlays(
    val selectedHomeFilter: HomeFilter = HomeFilter.ALL,
    val selectedLiveCategory: String = "All",
    val searchQuery: String = "",
    val selectedSearchGenre: String? = null,
    val activeDetailMedia: MediaItemModel? = null,
    val activePlayback: PlaybackRequest? = null,
    val isCastSheetOpen: Boolean = false,
    val toastMessage: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class CineStreamViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val repository = CineStreamRepository(database.cineStreamDao())
    val castController = CastController(application)

    private val overlays = MutableStateFlow(LocalOverlays())

    private val activeProfileIdFlow = repository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettingsEntity())

    private val watchlistFlow = activeProfileIdFlow.flatMapLatest { settings ->
        repository.observeWatchlist(settings.activeProfileId)
    }

    private val progressFlow = activeProfileIdFlow.flatMapLatest { settings ->
        repository.observeProgress(settings.activeProfileId)
    }

    private val ratingsFlow = activeProfileIdFlow.flatMapLatest { settings ->
        repository.observeRatings(settings.activeProfileId)
    }

    val uiState: StateFlow<CineStreamUiState> = combine(
        repository.profiles,
        repository.settings,
        watchlistFlow,
        progressFlow,
        ratingsFlow,
    ) { profiles, settings, watchlist, progress, ratings ->
        ProfileBundle(profiles, settings, watchlist, progress, ratings)
    }.combine(overlays) { bundle, overlay ->
        bundle to overlay
    }.combine(castController.state) { (bundle, overlay), castState ->
        val activeProfile = bundle.profiles.firstOrNull { it.id == bundle.settings.activeProfileId }
            ?: bundle.profiles.firstOrNull()
        val kidsOnly = activeProfile?.isKids == true

        val catalog = repository.getAllCatalog().filter { !kidsOnly || it.isKidsFriendly }
        val movies = catalog.filter { it.type == MediaType.MOVIE }
        val series = catalog.filter { it.type == MediaType.SERIES }
        val liveChannels = catalog.filter { it.type == MediaType.LIVE }
        val topTen = catalog.filter { it.topTenRank != null }.sortedBy { it.topTenRank }
        val trending = catalog.filter { it.isTrending }
        val newReleases = catalog.filter { it.isNewRelease }

        val myListIds = bundle.watchlist.map { it.mediaId }.toSet()
        val myListItems = bundle.watchlist.mapNotNull { entry ->
            catalog.firstOrNull { it.id == entry.mediaId }
        }

        val continueItems = bundle.progress.mapNotNull { p ->
            val media = catalog.firstOrNull { it.id == p.mediaId } ?: return@mapNotNull null
            val fraction = if (p.durationMs > 0) (p.positionMs.toFloat() / p.durationMs.toFloat()).coerceIn(0.03f, 0.99f) else 0.05f
            ContinueWatchingItem(
                media = media,
                progressFraction = fraction,
                positionMs = p.positionMs,
                durationMs = p.durationMs,
                episodeNumber = p.episodeNumber,
                seasonNumber = p.seasonNumber,
                remainingLabel = formatRemainingLabel(p.positionMs, p.durationMs),
            )
        }

        val heroCandidate = when (overlay.selectedHomeFilter) {
            HomeFilter.ALL -> catalog.firstOrNull { it.id == "tears_of_steel" } ?: catalog.firstOrNull()
            HomeFilter.MOVIES -> movies.firstOrNull()
            HomeFilter.SERIES -> series.firstOrNull()
            HomeFilter.LIVE -> liveChannels.firstOrNull()
        }

        CineStreamUiState(
            profiles = bundle.profiles,
            activeProfile = activeProfile,
            settings = bundle.settings,
            heroItem = heroCandidate,
            allItems = catalog,
            continueWatching = continueItems,
            topTen = topTen,
            movies = movies,
            series = series,
            liveChannels = liveChannels,
            trending = trending,
            newReleases = newReleases,
            myListIds = myListIds,
            myListItems = myListItems,
            ratings = bundle.ratings.associate { it.mediaId to it.ratingValue },
            selectedHomeFilter = overlay.selectedHomeFilter,
            selectedLiveCategory = overlay.selectedLiveCategory,
            searchQuery = overlay.searchQuery,
            selectedSearchGenre = overlay.selectedSearchGenre,
            activeDetailMedia = overlay.activeDetailMedia,
            activePlayback = overlay.activePlayback,
            isCastSheetOpen = overlay.isCastSheetOpen,
            toastMessage = overlay.toastMessage,
            castState = castState,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CineStreamUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectHomeFilter(filter: HomeFilter) {
        overlays.update { it.copy(selectedHomeFilter = filter) }
    }

    fun selectLiveCategory(category: String) {
        overlays.update { it.copy(selectedLiveCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        overlays.update { it.copy(searchQuery = query) }
    }

    fun selectSearchGenre(genre: String?) {
        overlays.update { it.copy(selectedSearchGenre = if (it.selectedSearchGenre == genre) null else genre) }
    }

    fun openDetails(media: MediaItemModel) {
        overlays.update { it.copy(activeDetailMedia = media) }
    }

    fun closeDetails() {
        overlays.update { it.copy(activeDetailMedia = null) }
    }

    fun playMedia(media: MediaItemModel, episode: Episode? = null, startPositionMs: Long? = null) {
        val existingProgress = uiState.value.continueWatching.firstOrNull { it.media.id == media.id }
        val targetEpisode = episode ?: media.episodes.firstOrNull {
            existingProgress != null && it.episodeNumber == existingProgress.episodeNumber
        } ?: media.primaryEpisode

        val resumeMs = when {
            media.type == MediaType.LIVE -> 0L
            startPositionMs != null -> startPositionMs
            existingProgress != null && (episode == null || episode.episodeNumber == existingProgress.episodeNumber) ->
                existingProgress.positionMs
            else -> 0L
        }

        val request = if (targetEpisode != null) {
            PlaybackRequest(
                mediaId = media.id,
                title = media.title,
                subtitle = "S${targetEpisode.seasonNumber} · E${targetEpisode.episodeNumber} — ${targetEpisode.title}",
                streamUrl = targetEpisode.streamUrl,
                streamFormat = targetEpisode.streamFormat,
                isLive = false,
                startPositionMs = resumeMs,
                seasonNumber = targetEpisode.seasonNumber,
                episodeNumber = targetEpisode.episodeNumber,
                artworkResId = targetEpisode.artworkResId ?: media.artworkResId,
            )
        } else {
            PlaybackRequest(
                mediaId = media.id,
                title = media.title,
                subtitle = if (media.type == MediaType.LIVE) "LIVE · Ch. ${media.channelNumber}" else media.subtitle,
                streamUrl = media.streamUrl,
                streamFormat = media.streamFormat,
                isLive = media.type == MediaType.LIVE,
                startPositionMs = resumeMs,
                artworkResId = media.artworkResId,
            )
        }

        // If actively connected to a Chromecast, also route the stream there
        if (castController.state.value.connectedDeviceName != null) {
            val sent = castController.castMedia(request)
            if (sent) {
                overlays.update {
                    it.copy(
                        toastMessage = "Casting ${request.title} to ${castController.state.value.connectedDeviceName}",
                    )
                }
            }
        }

        overlays.update {
            it.copy(
                activeDetailMedia = null,
                activePlayback = request,
            )
        }
    }

    fun playNextEpisode(current: PlaybackRequest) {
        val media = StreamingCatalog.findById(current.mediaId) ?: return
        val next = media.episodes.firstOrNull { it.episodeNumber == current.episodeNumber + 1 }
        if (next != null) {
            playMedia(media, episode = next, startPositionMs = 0L)
        } else {
            overlays.update { it.copy(toastMessage = "Finished all episodes of ${media.title}") }
        }
    }

    fun closePlayer() {
        overlays.update { it.copy(activePlayback = null) }
    }

    fun savePlaybackProgress(
        mediaId: String,
        seasonNumber: Int,
        episodeNumber: Int,
        positionMs: Long,
        durationMs: Long,
    ) {
        val profileId = uiState.value.activeProfile?.id ?: return
        val media = StreamingCatalog.findById(mediaId) ?: return
        if (media.type == MediaType.LIVE) return
        viewModelScope.launch {
            repository.saveProgress(
                profileId = profileId,
                mediaId = mediaId,
                seasonNumber = seasonNumber,
                episodeNumber = episodeNumber,
                positionMs = positionMs,
                durationMs = durationMs,
            )
        }
    }

    fun removeFromContinueWatching(mediaId: String) {
        val profileId = uiState.value.activeProfile?.id ?: return
        viewModelScope.launch {
            repository.removeContinueWatching(profileId, mediaId)
            overlays.update { it.copy(toastMessage = "Removed from Continue Watching") }
        }
    }

    fun clearWatchHistory() {
        val profileId = uiState.value.activeProfile?.id ?: return
        viewModelScope.launch {
            repository.clearWatchHistory(profileId)
            overlays.update { it.copy(toastMessage = "Watch history cleared") }
        }
    }

    fun toggleWatchlist(media: MediaItemModel) {
        val profileId = uiState.value.activeProfile?.id ?: return
        val isSaved = uiState.value.myListIds.contains(media.id)
        viewModelScope.launch {
            repository.toggleWatchlist(profileId, media.id, isSaved)
            overlays.update {
                it.copy(
                    toastMessage = if (isSaved) "Removed from My List" else "Added to My List"
                )
            }
        }
    }

    fun setRating(media: MediaItemModel, newValue: Int) {
        val profileId = uiState.value.activeProfile?.id ?: return
        val current = uiState.value.ratings[media.id]
        viewModelScope.launch {
            repository.setRating(profileId, media.id, newValue, current)
            val msg = when {
                current == newValue -> "Rating cleared"
                newValue == 2 -> "Loved it! We'll surface more like this."
                newValue == 1 -> "Liked ${media.title}"
                else -> "We'll show fewer like this"
            }
            overlays.update { it.copy(toastMessage = msg) }
        }
    }

    fun switchProfile(profile: UserProfileEntity) {
        viewModelScope.launch {
            val current = uiState.value.settings
            repository.updateSettings(current.copy(activeProfileId = profile.id))
            overlays.update {
                it.copy(
                    selectedHomeFilter = HomeFilter.ALL,
                    activeDetailMedia = null,
                    toastMessage = "Switched to ${profile.name}",
                )
            }
        }
    }

    fun createProfile(name: String, accentHex: Long, isKids: Boolean) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val created = repository.createProfile(name, accentHex, isKids)
            val current = uiState.value.settings
            repository.updateSettings(current.copy(activeProfileId = created.id))
            overlays.update { it.copy(toastMessage = "Profile '${created.name}' created") }
        }
    }

    fun deleteProfile(profile: UserProfileEntity) {
        if (uiState.value.profiles.size <= 1) {
            overlays.update { it.copy(toastMessage = "At least one profile is required") }
            return
        }
        viewModelScope.launch {
            repository.deleteProfile(profile.id)
            if (uiState.value.activeProfile?.id == profile.id) {
                val fallback = uiState.value.profiles.firstOrNull { it.id != profile.id } ?: return@launch
                repository.updateSettings(uiState.value.settings.copy(activeProfileId = fallback.id))
            }
            overlays.update { it.copy(toastMessage = "Removed profile '${profile.name}'") }
        }
    }

    fun updatePreferredQuality(quality: VideoQualityOption) {
        viewModelScope.launch {
            repository.updateSettings(uiState.value.settings.copy(preferredQuality = quality.id))
            overlays.update { it.copy(toastMessage = "Streaming quality: ${quality.label}") }
        }
    }

    fun toggleAutoplayNext(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings(uiState.value.settings.copy(autoplayNext = enabled))
        }
    }

    fun toggleWifiOnly(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings(uiState.value.settings.copy(wifiOnly = enabled))
        }
    }

    fun toggleSubtitles(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings(uiState.value.settings.copy(showSubtitles = enabled))
        }
    }

    fun openCastSheet() {
        castController.refreshRoutes()
        overlays.update { it.copy(isCastSheetOpen = true) }
    }

    fun closeCastSheet() {
        overlays.update { it.copy(isCastSheetOpen = false) }
    }

    fun dismissToast() {
        overlays.update { it.copy(toastMessage = null) }
    }

    fun buildShareIntent(media: MediaItemModel): Intent {
        val text = "Watch ${media.title} (${media.qualityBadge}) on CineStream!\n${media.synopsis}\nStream: ${media.streamUrl}"
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Watch ${media.title} on CineStream")
            putExtra(Intent.EXTRA_TEXT, text)
        }
    }

    override fun onCleared() {
        castController.release()
        super.onCleared()
    }
}

private data class ProfileBundle(
    val profiles: List<UserProfileEntity>,
    val settings: AppSettingsEntity,
    val watchlist: List<com.example.data.local.WatchlistEntity>,
    val progress: List<com.example.data.local.WatchProgressEntity>,
    val ratings: List<com.example.data.local.RatingEntity>,
)
