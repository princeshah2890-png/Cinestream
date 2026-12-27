package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CastConnected
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.MediaItemModel
import com.example.data.model.MediaType
import com.example.ui.CineStreamUiState
import com.example.ui.HomeFilter
import com.example.ui.components.CineStreamWordmark
import com.example.ui.components.ContinueWatchingCard
import com.example.ui.components.LiveBadgePill
import com.example.ui.components.LivePreviewCard
import com.example.ui.components.MediaArtwork
import com.example.ui.components.PosterCard
import com.example.ui.components.QualityBadgePill
import com.example.ui.components.TopTenPosterCard
import com.example.ui.theme.CastCyan
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ElevatedHigh
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.MatchEmerald
import com.example.ui.theme.ObsidianBlack

@Composable
fun HomeScreen(
    state: CineStreamUiState,
    onSelectFilter: (HomeFilter) -> Unit,
    onPlay: (MediaItemModel) -> Unit,
    onOpenDetails: (MediaItemModel) -> Unit,
    onToggleMyList: (MediaItemModel) -> Unit,
    onRemoveContinue: (String) -> Unit,
    onOpenCast: () -> Unit,
    onOpenProfile: () -> Unit,
    onSeeAllLive: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isCastConnected = state.castState.connectedDeviceName != null
    val hero = state.heroItem

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        // Hero Billboard with Top Overlay App Bar & Category Pills
        item(key = "hero_section") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(490.dp),
            ) {
                if (hero != null) {
                    MediaArtwork(
                        artworkResId = hero.artworkResId,
                        title = hero.title,
                        accentStart = hero.accentStart,
                        accentEnd = hero.accentEnd,
                        type = hero.type,
                        showFallbackTitle = false,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                // Cinematic top + bottom vignette scrims
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to ObsidianBlack.copy(alpha = 0.85f),
                                    0.22f to Color.Transparent,
                                    0.52f to Color.Transparent,
                                    0.84f to ObsidianBlack.copy(alpha = 0.90f),
                                    1.0f to ObsidianBlack,
                                )
                            )
                        )
                )

                // Top Header Bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        CineStreamWordmark()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onOpenCast,
                                modifier = Modifier.testTag("home_cast_button"),
                            ) {
                                Icon(
                                    imageVector = if (isCastConnected) {
                                        Icons.Rounded.CastConnected
                                    } else {
                                        Icons.Rounded.Cast
                                    },
                                    contentDescription = "Cast to device",
                                    tint = if (isCastConnected) CastCyan else CrispWhite,
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            val profileColor = Color(state.activeProfile?.accentHex ?: 0xFFE50914)
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onOpenProfile)
                                    .testTag("home_profile_avatar"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(profileColor)
                                        .border(1.5.dp, CrispWhite.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = state.activeProfile?.name?.take(1)?.uppercase() ?: "A",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CrispWhite,
                                    )
                                }
                            }
                        }
                    }

                    // Filter Chips Row
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(HomeFilter.entries) { filter ->
                            val selected = filter == state.selectedHomeFilter
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectFilter(filter) },
                                label = {
                                    Text(
                                        text = filter.label,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CrispWhite,
                                    selectedLabelColor = ObsidianBlack,
                                    containerColor = ObsidianBlack.copy(alpha = 0.55f),
                                    labelColor = CrispWhite,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = CrispWhite.copy(alpha = 0.35f),
                                    selectedBorderColor = CrispWhite,
                                ),
                                modifier = Modifier.testTag("home_filter_${filter.name.lowercase()}"),
                            )
                        }
                    }
                }

                // Hero Info & Action Buttons
                if (hero != null) {
                    val isSaved = state.myListIds.contains(hero.id)
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (hero.type == MediaType.LIVE) {
                                LiveBadgePill()
                            } else {
                                Text(
                                    text = "${hero.matchScore}% Match",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MatchEmerald,
                                )
                            }
                            QualityBadgePill(
                                text = hero.qualityBadge,
                                containerColor = ElevatedHigh.copy(alpha = 0.9f),
                            )
                            QualityBadgePill(
                                text = hero.maturityRating,
                                containerColor = ElevatedHigh.copy(alpha = 0.9f),
                            )
                        }
                        Text(
                            text = hero.title,
                            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = CrispWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = hero.genres.joinToString("  •  "),
                            style = MaterialTheme.typography.bodyMedium,
                            color = CrispWhite.copy(alpha = 0.85f),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Button(
                                onClick = { onPlay(hero) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CrispWhite,
                                    contentColor = ObsidianBlack,
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("hero_play_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (hero.type == MediaType.LIVE) "Watch Live" else "Play",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                )
                            }
                            OutlinedButton(
                                onClick = { onToggleMyList(hero) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = ElevatedHigh.copy(alpha = 0.72f),
                                    contentColor = CrispWhite,
                                ),
                                border = androidx.compose.foundation.BorderStroke(1.dp, HairlineOutline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("hero_my_list_button"),
                            ) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Rounded.Check else Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isSaved) "In My List" else "My List",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ElevatedHigh.copy(alpha = 0.72f),
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, HairlineOutline, RoundedCornerShape(10.dp))
                                    .clickable { onOpenDetails(hero) }
                                    .testTag("hero_info_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = "More info",
                                        tint = CrispWhite,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Continue Watching (only when user has saved progress)
        if (state.continueWatching.isNotEmpty() && state.selectedHomeFilter != HomeFilter.LIVE) {
            item(key = "continue_watching_row") {
                SectionRow(title = "Continue Watching") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.continueWatching, key = { it.media.id }) { entry ->
                            ContinueWatchingCard(
                                entry = entry,
                                onResume = { onPlay(entry.media) },
                                onInfo = { onOpenDetails(entry.media) },
                                onRemove = { onRemoveContinue(entry.media.id) },
                            )
                        }
                    }
                }
            }
        }

        // Live TV Now Strip
        if (state.liveChannels.isNotEmpty() &&
            (state.selectedHomeFilter == HomeFilter.ALL || state.selectedHomeFilter == HomeFilter.LIVE)
        ) {
            item(key = "live_now_row") {
                SectionRow(
                    title = "Live Streams Now",
                    actionLabel = if (state.selectedHomeFilter == HomeFilter.ALL) "See All" else null,
                    onAction = onSeeAllLive,
                ) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.liveChannels, key = { it.id }) { channel ->
                            LivePreviewCard(
                                channel = channel,
                                onWatch = { onPlay(channel) },
                            )
                        }
                    }
                }
            }
        }

        // Top 10 Ranked Row
        if (state.topTen.isNotEmpty() && state.selectedHomeFilter == HomeFilter.ALL) {
            item(key = "top_ten_row") {
                SectionRow(title = "Top 10 Streaming Today") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(state.topTen, key = { it.id }) { item ->
                            TopTenPosterCard(
                                rank = item.topTenRank ?: 1,
                                item = item,
                                onClick = { onOpenDetails(item) },
                            )
                        }
                    }
                }
            }
        }

        // Movies Row
        if (state.movies.isNotEmpty() &&
            (state.selectedHomeFilter == HomeFilter.ALL || state.selectedHomeFilter == HomeFilter.MOVIES)
        ) {
            item(key = "movies_row") {
                SectionRow(title = "Movies in HD & 4K") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.movies, key = { it.id }) { movie ->
                            PosterCard(
                                item = movie,
                                onClick = { onOpenDetails(movie) },
                            )
                        }
                    }
                }
            }
        }

        // TV Series Row
        if (state.series.isNotEmpty() &&
            (state.selectedHomeFilter == HomeFilter.ALL || state.selectedHomeFilter == HomeFilter.SERIES)
        ) {
            item(key = "series_row") {
                SectionRow(title = "Binge-Worthy TV Series") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.series, key = { it.id }) { show ->
                            PosterCard(
                                item = show,
                                onClick = { onOpenDetails(show) },
                            )
                        }
                    }
                }
            }
        }

        // New Releases Row
        if (state.newReleases.isNotEmpty() && state.selectedHomeFilter != HomeFilter.LIVE) {
            item(key = "new_releases_row") {
                SectionRow(title = "New & Remastered") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.newReleases, key = { "new_${it.id}" }) { item ->
                            PosterCard(
                                item = item,
                                onClick = { onOpenDetails(item) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionRow(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = CrispWhite,
            )
            if (actionLabel != null && onAction != null) {
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onAction)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = CinemaCrimson,
                    )
                }
            }
        }
        content()
    }
}
