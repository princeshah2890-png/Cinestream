package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CastConnected
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.MediaItemModel
import com.example.data.model.MediaType
import com.example.ui.CineStreamUiState
import com.example.ui.components.LiveBadgePill
import com.example.ui.components.MediaArtwork
import com.example.ui.components.QualityBadgePill
import com.example.ui.theme.CastCyan
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.ObsidianBlack

@Composable
fun LiveTvScreen(
    state: CineStreamUiState,
    onSelectCategory: (String) -> Unit,
    onWatchChannel: (MediaItemModel) -> Unit,
    onOpenDetails: (MediaItemModel) -> Unit,
    onOpenCast: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val categories = remember(state.liveChannels) {
        listOf("All") + state.liveChannels.mapNotNull { it.liveCategory.takeIf(String::isNotBlank) }.distinct()
    }
    val filteredChannels = remember(state.liveChannels, state.selectedLiveCategory) {
        if (state.selectedLiveCategory == "All") state.liveChannels
        else state.liveChannels.filter { it.liveCategory == state.selectedLiveCategory }
    }
    val featured = filteredChannels.firstOrNull()
    val isCastConnected = state.castState.connectedDeviceName != null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item(key = "live_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "Live TV",
                            style = MaterialTheme.typography.displayMedium,
                            color = CrispWhite,
                        )
                        Text(
                            text = "${state.liveChannels.size} adaptive HLS broadcasts streaming now",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onOpenCast,
                        modifier = Modifier.testTag("live_cast_button"),
                    ) {
                        Icon(
                            imageVector = if (isCastConnected) Icons.Rounded.CastConnected else Icons.Rounded.Cast,
                            contentDescription = "Cast live stream",
                            tint = if (isCastConnected) CastCyan else CrispWhite,
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { category ->
                        val selected = category == state.selectedLiveCategory
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(category) },
                            label = { Text(category) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CinemaCrimson,
                                selectedLabelColor = CrispWhite,
                                containerColor = ElevatedCard,
                                labelColor = CrispWhite,
                            ),
                            border = null,
                            modifier = Modifier.testTag("live_category_${category.lowercase().replace(" ", "_")}"),
                        )
                    }
                }
            }
        }

        if (featured != null) {
            item(key = "live_featured") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ElevatedCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onWatchChannel(featured) }
                        .testTag("live_featured_card"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f),
                    ) {
                        MediaArtwork(
                            artworkResId = featured.artworkResId,
                            title = featured.title,
                            accentStart = featured.accentStart,
                            accentEnd = featured.accentEnd,
                            type = MediaType.LIVE,
                            showFallbackTitle = false,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            ObsidianBlack.copy(alpha = 0.25f),
                                            ObsidianBlack.copy(alpha = 0.92f),
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            LiveBadgePill()
                            QualityBadgePill(text = featured.qualityBadge)
                        }
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "CH ${featured.channelNumber} · ${featured.liveCategory.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CastCyan,
                                )
                                Text(
                                    text = featured.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = CrispWhite,
                                )
                                Text(
                                    text = featured.schedule.firstOrNull { it.isCurrent }?.title ?: featured.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CrispWhite.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(
                                onClick = { onWatchChannel(featured) },
                                colors = ButtonDefaults.buttonColors(containerColor = CrispWhite, contentColor = ObsidianBlack),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("live_featured_watch_button"),
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Watch")
                            }
                        }
                    }
                }
            }
        }

        item(key = "live_guide_header") {
            Text(
                text = "Channel Guide",
                style = MaterialTheme.typography.titleLarge,
                color = CrispWhite,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        items(filteredChannels, key = { it.id }) { channel ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ElevatedCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onWatchChannel(channel) }
                    .testTag("live_channel_row_${channel.id}"),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(104.dp)
                                .aspectRatio(16f / 10f)
                                .clip(RoundedCornerShape(10.dp)),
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
                            LiveBadgePill(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(6.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "CH ${channel.channelNumber}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CastCyan,
                                )
                                Text(
                                    text = channel.liveCategory,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = channel.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = CrispWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = channel.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = { onOpenDetails(channel) },
                            modifier = Modifier.testTag("live_info_${channel.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = "Channel schedule for ${channel.title}",
                                tint = CrispWhite,
                            )
                        }
                    }

                    if (channel.schedule.isNotEmpty()) {
                        HorizontalDivider(color = HairlineOutline.copy(alpha = 0.7f))
                        channel.schedule.take(2).forEach { program ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = program.timeSlot,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (program.isCurrent) CinemaCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(56.dp),
                                )
                                Text(
                                    text = program.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (program.isCurrent) CrispWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
