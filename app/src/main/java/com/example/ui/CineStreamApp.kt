package com.example.ui

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.VideoQualityOption
import com.example.ui.components.CastDeviceSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveTvScreen
import com.example.ui.screens.MyListScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.TitleDetailOverlay
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TheaterSurface

@Composable
fun CineStreamApp(
    viewModel: CineStreamViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by rememberSaveable { mutableStateOf(MainTab.HOME) }

    LaunchedEffect(state.toastMessage) {
        val message = state.toastMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.dismissToast()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail && state.activePlayback == null && state.activeDetailMedia == null) {
                    NavigationBar(
                        containerColor = TheaterSurface.copy(alpha = 0.96f),
                        contentColor = CrispWhite,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CrispWhite,
                                    selectedTextColor = CrispWhite,
                                    unselectedIconColor = MutedSlate,
                                    unselectedTextColor = MutedSlate,
                                    indicatorColor = CrimsonContainer,
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail && state.activePlayback == null) {
                    NavigationRail(
                        containerColor = TheaterSurface,
                        contentColor = CrispWhite,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = CrispWhite,
                                    selectedTextColor = CrispWhite,
                                    unselectedIconColor = MutedSlate,
                                    unselectedTextColor = MutedSlate,
                                    indicatorColor = CrimsonContainer,
                                ),
                                modifier = Modifier.testTag("rail_tab_${tab.route}"),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (currentTab) {
                        MainTab.HOME -> HomeScreen(
                            state = state,
                            onSelectFilter = viewModel::selectHomeFilter,
                            onPlay = { viewModel.playMedia(it) },
                            onOpenDetails = viewModel::openDetails,
                            onToggleMyList = viewModel::toggleWatchlist,
                            onRemoveContinue = viewModel::removeFromContinueWatching,
                            onOpenCast = viewModel::openCastSheet,
                            onOpenProfile = { currentTab = MainTab.PROFILE },
                            onSeeAllLive = { currentTab = MainTab.LIVE },
                        )
                        MainTab.LIVE -> LiveTvScreen(
                            state = state,
                            onSelectCategory = viewModel::selectLiveCategory,
                            onWatchChannel = { viewModel.playMedia(it) },
                            onOpenDetails = viewModel::openDetails,
                            onOpenCast = viewModel::openCastSheet,
                        )
                        MainTab.SEARCH -> SearchScreen(
                            state = state,
                            onQueryChange = viewModel::updateSearchQuery,
                            onSelectGenre = viewModel::selectSearchGenre,
                            onPlay = { viewModel.playMedia(it) },
                            onOpenDetails = viewModel::openDetails,
                        )
                        MainTab.MY_LIST -> MyListScreen(
                            state = state,
                            onPlay = { viewModel.playMedia(it) },
                            onOpenDetails = viewModel::openDetails,
                            onRemoveFromList = viewModel::toggleWatchlist,
                            onBrowseHome = { currentTab = MainTab.HOME },
                        )
                        MainTab.PROFILE -> ProfileScreen(
                            state = state,
                            onSwitchProfile = viewModel::switchProfile,
                            onCreateProfile = viewModel::createProfile,
                            onDeleteProfile = viewModel::deleteProfile,
                            onSelectQuality = viewModel::updatePreferredQuality,
                            onToggleAutoplay = viewModel::toggleAutoplayNext,
                            onToggleWifiOnly = viewModel::toggleWifiOnly,
                            onToggleSubtitles = viewModel::toggleSubtitles,
                            onOpenCast = viewModel::openCastSheet,
                            onClearHistory = viewModel::clearWatchHistory,
                        )
                    }
                }
            }
        }

        // Full-Screen Title Detail Overlay
        AnimatedVisibility(
            visible = state.activeDetailMedia != null,
            enter = slideInVertically { it / 2 } + fadeIn(),
            exit = slideOutVertically { it / 2 } + fadeOut(),
        ) {
            state.activeDetailMedia?.let { detailMedia ->
                val continueItem = state.continueWatching.firstOrNull { it.media.id == detailMedia.id }
                TitleDetailOverlay(
                    media = detailMedia,
                    isInMyList = state.myListIds.contains(detailMedia.id),
                    ratingValue = state.ratings[detailMedia.id],
                    continueItem = continueItem,
                    isCastConnected = state.castState.connectedDeviceName != null,
                    kidsOnly = state.activeProfile?.isKids == true,
                    onPlay = { media, episode -> viewModel.playMedia(media, episode = episode) },
                    onToggleMyList = { viewModel.toggleWatchlist(detailMedia) },
                    onSetRating = { value -> viewModel.setRating(detailMedia, value) },
                    onCast = viewModel::openCastSheet,
                    onShare = {
                        val intent = viewModel.buildShareIntent(detailMedia)
                        context.startActivity(Intent.createChooser(intent, "Share ${detailMedia.title}"))
                    },
                    onSelectRelated = viewModel::openDetails,
                    onClose = viewModel::closeDetails,
                )
            }
        }

        // Full-Screen Media3 ExoPlayer Screen
        AnimatedVisibility(
            visible = state.activePlayback != null,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            state.activePlayback?.let { playback ->
                VideoPlayerScreen(
                    request = playback,
                    initialQuality = VideoQualityOption.fromId(state.settings.preferredQuality),
                    initialSubtitlesEnabled = state.settings.showSubtitles,
                    autoplayNext = state.settings.autoplayNext,
                    isCastConnected = state.castState.connectedDeviceName != null,
                    connectedDeviceName = state.castState.connectedDeviceName,
                    onOpenCast = viewModel::openCastSheet,
                    onPlayNextEpisode = { viewModel.playNextEpisode(playback) },
                    onSaveProgress = { pos, dur ->
                        viewModel.savePlaybackProgress(
                            mediaId = playback.mediaId,
                            seasonNumber = playback.seasonNumber,
                            episodeNumber = playback.episodeNumber,
                            positionMs = pos,
                            durationMs = dur,
                        )
                    },
                    onClose = viewModel::closePlayer,
                )
            }
        }

        // Chromecast / MediaRouter Device Sheet
        if (state.isCastSheetOpen) {
            CastDeviceSheet(
                castState = state.castState,
                currentMediaTitle = state.activePlayback?.title ?: state.activeDetailMedia?.title,
                onRefresh = { viewModel.castController.refreshRoutes() },
                onSelectDevice = { deviceId ->
                    viewModel.castController.selectRoute(deviceId)
                    state.activePlayback?.let { viewModel.castController.castMedia(it) }
                },
                onToggleRemotePlayPause = { viewModel.castController.toggleRemotePlayPause() },
                onDisconnect = { viewModel.castController.disconnect() },
                onDismiss = viewModel::closeCastSheet,
            )
        }
    }
}

private fun tabIcon(tab: MainTab, selected: Boolean): ImageVector = when (tab) {
    MainTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    MainTab.LIVE -> if (selected) Icons.Rounded.LiveTv else Icons.Outlined.LiveTv
    MainTab.SEARCH -> if (selected) Icons.Rounded.Search else Icons.Outlined.Search
    MainTab.MY_LIST -> if (selected) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder
    MainTab.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
}
