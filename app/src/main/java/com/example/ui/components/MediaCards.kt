package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ContinueWatchingItem
import com.example.data.model.MediaItemModel
import com.example.data.model.MediaType
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.LivePulseRed
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OutfitFontFamily

@Composable
fun PosterCard(
    item: MediaItemModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ElevatedCard,
        tonalElevation = 2.dp,
        modifier = modifier
            .width(126.dp)
            .aspectRatio(2f / 3f)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("poster_card_${item.id}"),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            MediaArtwork(
                artworkResId = item.artworkResId,
                title = item.title,
                accentStart = item.accentStart,
                accentEnd = item.accentEnd,
                type = item.type,
                showFallbackTitle = false,
                modifier = Modifier.fillMaxSize(),
            )
            // Bottom gradient scrim for readable title on every poster
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Transparent,
                                0.48f to Color.Transparent,
                                1.0f to ObsidianBlack.copy(alpha = 0.92f),
                            )
                        )
                    )
            )
            // Top micro badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (item.isNewRelease) {
                    QualityBadgePill(
                        text = "NEW",
                        containerColor = CinemaCrimson,
                        contentColor = CrispWhite,
                    )
                } else if (item.type == MediaType.LIVE) {
                    LiveBadgePill()
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        lineHeight = 16.sp,
                    ),
                    color = CrispWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (item.type == MediaType.SERIES) "${item.episodes.size} eps · HD"
                    else if (item.type == MediaType.LIVE) "Ch. ${item.channelNumber}"
                    else item.genres.firstOrNull().orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = CrispWhite.copy(alpha = 0.72f),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun TopTenPosterCard(
    rank: Int,
    item: MediaItemModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .width(158.dp)
            .height(174.dp)
            .clickable(onClick = onClick)
            .testTag("top_ten_card_${item.id}"),
    ) {
        // Large dramatic outlined numeral behind poster
        Text(
            text = rank.toString(),
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = OutfitFontFamily,
                fontSize = 112.sp,
                fontWeight = FontWeight.ExtraBold,
                drawStyle = Stroke(width = 6f, join = StrokeJoin.Round),
            ),
            color = CrispWhite.copy(alpha = 0.85f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-2).dp, y = 10.dp),
        )
        Text(
            text = rank.toString(),
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = OutfitFontFamily,
                fontSize = 112.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = ObsidianBlack,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-2).dp, y = 10.dp),
        )
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = ElevatedCard,
            modifier = Modifier
                .width(114.dp)
                .fillMaxHeight()
                .align(Alignment.CenterEnd)
                .border(1.dp, HairlineOutline.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                MediaArtwork(
                    artworkResId = item.artworkResId,
                    title = item.title,
                    accentStart = item.accentStart,
                    accentEnd = item.accentEnd,
                    type = item.type,
                    showFallbackTitle = false,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.88f))
                            )
                        )
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelLarge.copy(lineHeight = 15.sp),
                    color = CrispWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp),
                )
            }
        }
    }
}

@Composable
fun ContinueWatchingCard(
    entry: ContinueWatchingItem,
    onResume: () -> Unit,
    onInfo: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ElevatedCard,
        modifier = modifier
            .width(168.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onResume)
            .testTag("continue_card_${entry.media.id}"),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f),
            ) {
                MediaArtwork(
                    artworkResId = entry.media.artworkResId,
                    title = entry.media.title,
                    accentStart = entry.media.accentStart,
                    accentEnd = entry.media.accentEnd,
                    type = entry.media.type,
                    showFallbackTitle = false,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianBlack.copy(alpha = 0.35f)),
                )
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(ObsidianBlack.copy(alpha = 0.7f))
                        .border(1.5.dp, CrispWhite, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Resume ${entry.media.title}",
                        tint = CrispWhite,
                        modifier = Modifier.size(26.dp),
                    )
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("continue_remove_${entry.media.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Remove ${entry.media.title} from continue watching",
                        tint = CrispWhite,
                        modifier = Modifier
                            .size(20.dp)
                            .background(ObsidianBlack.copy(alpha = 0.6f), CircleShape)
                            .padding(2.dp),
                    )
                }
            }
            LinearProgressIndicator(
                progress = { entry.progressFraction },
                color = CinemaCrimson,
                trackColor = HairlineOutline,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.media.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = CrispWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (entry.media.type == MediaType.SERIES) {
                            "S${entry.seasonNumber} E${entry.episodeNumber} · ${entry.remainingLabel}"
                        } else {
                            entry.remainingLabel
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
                IconButton(
                    onClick = onInfo,
                    modifier = Modifier.testTag("continue_info_${entry.media.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "Details for ${entry.media.title}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun LiveBadgePill(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "live_pulse")
    val pulseAlpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = LivePulseRed,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(CrispWhite.copy(alpha = pulseAlpha))
            )
            Text(
                text = "LIVE",
                style = MaterialTheme.typography.labelSmall,
                color = CrispWhite,
            )
        }
    }
}

@Composable
fun LivePreviewCard(
    channel: MediaItemModel,
    onWatch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ElevatedCard,
        modifier = modifier
            .width(236.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onWatch)
            .testTag("live_preview_${channel.id}"),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
            ) {
                MediaArtwork(
                    artworkResId = channel.artworkResId,
                    title = channel.title,
                    accentStart = channel.accentStart,
                    accentEnd = channel.accentEnd,
                    type = MediaType.LIVE,
                    showFallbackTitle = false,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(ObsidianBlack.copy(alpha = 0.3f), ObsidianBlack.copy(alpha = 0.85f))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LiveBadgePill()
                    QualityBadgePill(text = "CH ${channel.channelNumber}")
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                ) {
                    Text(
                        text = channel.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CrispWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = channel.schedule.firstOrNull { it.isCurrent }?.title ?: channel.subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = CrispWhite.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
