package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbDownOffAlt
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.ThumbUpOffAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.StreamingCatalog
import com.example.data.model.ContinueWatchingItem
import com.example.data.model.Episode
import com.example.data.model.MediaItemModel
import com.example.data.model.MediaType
import com.example.ui.components.LiveBadgePill
import com.example.ui.components.MediaArtwork
import com.example.ui.components.PosterCard
import com.example.ui.components.QualityBadgePill
import com.example.ui.theme.CastCyan
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.ElevatedHigh
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.MatchEmerald
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TheaterSurface

@Composable
fun TitleDetailOverlay(
    media: MediaItemModel,
    isInMyList: Boolean,
    ratingValue: Int?,
    continueItem: ContinueWatchingItem?,
    isCastConnected: Boolean,
    kidsOnly: Boolean,
    onPlay: (MediaItemModel, Episode?) -> Unit,
    onToggleMyList: () -> Unit,
    onSetRating: (Int) -> Unit,
    onCast: () -> Unit,
    onShare: () -> Unit,
    onSelectRelated: (MediaItemModel) -> Unit,
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)

    val related = remember(media.id, kidsOnly) {
        StreamingCatalog.getRelated(media, kidsOnly)
    }

    Surface(
        color = TheaterSurface,
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 36.dp),
        ) {
            item(key = "detail_hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f),
                ) {
                    MediaArtwork(
                        artworkResId = media.artworkResId,
                        title = media.title,
                        accentStart = media.accentStart,
                        accentEnd = media.accentEnd,
                        type = media.type,
                        showFallbackTitle = false,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        ObsidianBlack.copy(alpha = 0.55f),
                                        Color.Transparent,
                                        TheaterSurface,
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        IconButton(
                            onClick = onCast,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(ObsidianBlack.copy(alpha = 0.55f))
                                .testTag("detail_cast_button"),
                        ) {
                            Icon(
                                imageVector = if (isCastConnected) Icons.Rounded.CastConnected else Icons.Rounded.Cast,
                                contentDescription = "Cast to TV",
                                tint = if (isCastConnected) CastCyan else CrispWhite,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(ObsidianBlack.copy(alpha = 0.55f))
                                .testTag("detail_close_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close details",
                                tint = CrispWhite,
                            )
                        }
                    }
                    if (media.type == MediaType.LIVE) {
                        LiveBadgePill(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp),
                        )
                    }
                }
            }

            item(key = "detail_meta") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = media.title,
                        style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = CrispWhite,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (media.type != MediaType.LIVE) {
                            Text(
                                text = "${media.matchScore}% Match",
                                style = MaterialTheme.typography.labelLarge,
                                color = MatchEmerald,
                            )
                        }
                        Text(
                            text = media.year,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        QualityBadgePill(text = media.maturityRating, containerColor = ElevatedHigh)
                        QualityBadgePill(text = media.qualityBadge, containerColor = ElevatedHigh)
                    }
                    Text(
                        text = media.durationOrSeasons,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    // Primary Play / Resume CTA
                    Button(
                        onClick = { onPlay(media, null) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrispWhite,
                            contentColor = ObsidianBlack,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("detail_play_button"),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        val playLabel = when {
                            media.type == MediaType.LIVE -> "Watch Live Broadcast"
                            continueItem != null -> "Resume (${continueItem.remainingLabel})"
                            else -> "Play Now"
                        }
                        Text(
                            text = playLabel,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }

                    Text(
                        text = media.synopsis,
                        style = MaterialTheme.typography.bodyLarge,
                        color = CrispWhite.copy(alpha = 0.92f),
                    )
                    Text(
                        text = "Cast: ${media.cast.joinToString(", ")}\nSource: ${media.streamSourceNote}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    // Netflix Action Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        DetailActionButton(
                            icon = if (isInMyList) Icons.Rounded.Check else Icons.Rounded.Add,
                            label = if (isInMyList) "Saved" else "My List",
                            tint = if (isInMyList) CinemaCrimson else CrispWhite,
                            onClick = onToggleMyList,
                            testTag = "detail_mylist_button",
                        )
                        DetailActionButton(
                            icon = if (ratingValue == 1) Icons.Rounded.ThumbUp else Icons.Rounded.ThumbUpOffAlt,
                            label = "Like",
                            tint = if (ratingValue == 1) MatchEmerald else CrispWhite,
                            onClick = { onSetRating(1) },
                            testTag = "detail_like_button",
                        )
                        DetailActionButton(
                            icon = if (ratingValue == 2) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            label = "Love",
                            tint = if (ratingValue == 2) CinemaCrimson else CrispWhite,
                            onClick = { onSetRating(2) },
                            testTag = "detail_love_button",
                        )
                        DetailActionButton(
                            icon = if (ratingValue == -1) Icons.Rounded.ThumbDown else Icons.Rounded.ThumbDownOffAlt,
                            label = "Not for me",
                            tint = if (ratingValue == -1) CinemaCrimson else CrispWhite,
                            onClick = { onSetRating(-1) },
                            testTag = "detail_dislike_button",
                        )
                        DetailActionButton(
                            icon = Icons.Rounded.Share,
                            label = "Share",
                            tint = CrispWhite,
                            onClick = onShare,
                            testTag = "detail_share_button",
                        )
                    }
                    HorizontalDivider(color = HairlineOutline)
                }
            }

            // Episodes List for TV Series
            if (media.episodes.isNotEmpty()) {
                item(key = "episodes_header") {
                    Text(
                        text = "Season 1 Episodes (${media.episodes.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = CrispWhite,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    )
                }
                items(media.episodes, key = { "ep_${it.seasonNumber}_${it.episodeNumber}" }) { ep ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ElevatedCard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onPlay(media, ep) }
                            .testTag("detail_episode_${ep.episodeNumber}"),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(104.dp)
                                        .aspectRatio(16f / 10f)
                                        .clip(RoundedCornerShape(8.dp)),
                                ) {
                                    MediaArtwork(
                                        artworkResId = ep.artworkResId ?: media.artworkResId,
                                        title = ep.title,
                                        accentStart = ep.accentStart,
                                        accentEnd = ep.accentEnd,
                                        type = MediaType.SERIES,
                                        showFallbackTitle = false,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .align(Alignment.Center)
                                            .clip(CircleShape)
                                            .background(ObsidianBlack.copy(alpha = 0.65f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = CrispWhite)
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${ep.episodeNumber}. ${ep.title}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = CrispWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${ep.durationLabel} · ${ep.streamFormat.name}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Text(
                                text = ep.synopsis,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Live TV Schedule
            if (media.schedule.isNotEmpty()) {
                item(key = "schedule_header") {
                    Text(
                        text = "Broadcast Schedule",
                        style = MaterialTheme.typography.titleLarge,
                        color = CrispWhite,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    )
                }
                items(media.schedule) { slot ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = slot.timeSlot,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (slot.isCurrent) CinemaCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(68.dp),
                        )
                        Text(
                            text = slot.title,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (slot.isCurrent) CrispWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // More Like This
            if (related.isNotEmpty()) {
                item(key = "more_like_this") {
                    Column(
                        modifier = Modifier.padding(top = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "More Like This",
                            style = MaterialTheme.typography.titleLarge,
                            color = CrispWhite,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(related, key = { "rel_${it.id}" }) { candidate ->
                                PosterCard(
                                    item = candidate,
                                    onClick = { onSelectRelated(candidate) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailActionButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .testTag(testTag),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = CrispWhite)
    }
}
