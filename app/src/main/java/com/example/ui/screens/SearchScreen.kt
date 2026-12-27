package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.StreamingCatalog
import com.example.data.model.MediaItemModel
import com.example.data.model.MediaType
import com.example.ui.CineStreamUiState
import com.example.ui.components.LiveBadgePill
import com.example.ui.components.MediaArtwork
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.ElevatedHigh
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.ObsidianBlack

@Composable
fun SearchScreen(
    state: CineStreamUiState,
    onQueryChange: (String) -> Unit,
    onSelectGenre: (String?) -> Unit,
    onPlay: (MediaItemModel) -> Unit,
    onOpenDetails: (MediaItemModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val results = remember(state.allItems, state.searchQuery, state.selectedSearchGenre) {
        val q = state.searchQuery.trim().lowercase()
        state.allItems.filter { item ->
            val matchesGenre = state.selectedSearchGenre == null ||
                item.genres.any { it.equals(state.selectedSearchGenre, ignoreCase = true) }
            val matchesQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.subtitle.lowercase().contains(q) ||
                item.synopsis.lowercase().contains(q) ||
                item.genres.any { it.lowercase().contains(q) } ||
                item.cast.any { it.lowercase().contains(q) }
            matchesGenre && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "search_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Search",
                    style = MaterialTheme.typography.displayMedium,
                    color = CrispWhite,
                )
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = "Movies, TV shows, genres, or live TV...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier.testTag("search_clear_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = CrispWhite,
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ElevatedCard,
                        unfocusedContainerColor = ElevatedCard,
                        focusedBorderColor = CinemaCrimson,
                        unfocusedBorderColor = HairlineOutline,
                        focusedTextColor = CrispWhite,
                        unfocusedTextColor = CrispWhite,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_input_field"),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(StreamingCatalog.allGenres) { genre ->
                        val selected = state.selectedSearchGenre == genre
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectGenre(genre) },
                            label = { Text(genre) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CinemaCrimson,
                                selectedLabelColor = CrispWhite,
                                containerColor = ElevatedCard,
                                labelColor = CrispWhite,
                            ),
                            border = null,
                            modifier = Modifier.testTag("search_genre_${genre.lowercase()}"),
                        )
                    }
                }
            }
        }

        item(key = "search_results_heading") {
            val heading = when {
                state.searchQuery.isBlank() && state.selectedSearchGenre == null -> "Top Searches"
                state.selectedSearchGenre != null && state.searchQuery.isBlank() -> "${state.selectedSearchGenre} Titles (${results.size})"
                else -> "Results (${results.size})"
            }
            Text(
                text = heading,
                style = MaterialTheme.typography.titleLarge,
                color = CrispWhite,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        if (results.isEmpty()) {
            item(key = "search_empty") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp, vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(48.dp),
                    )
                    Text(
                        text = "No matching titles",
                        style = MaterialTheme.typography.titleLarge,
                        color = CrispWhite,
                    )
                    Text(
                        text = "Try searching for Sci-Fi, Sintel, NASA TV, or clear the genre filter.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(results, key = { it.id }) { item ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ElevatedCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenDetails(item) }
                        .testTag("search_result_${item.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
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
                                artworkResId = item.artworkResId,
                                title = item.title,
                                accentStart = item.accentStart,
                                accentEnd = item.accentEnd,
                                type = item.type,
                                showFallbackTitle = false,
                                modifier = Modifier.fillMaxSize(),
                            )
                            if (item.type == MediaType.LIVE) {
                                LiveBadgePill(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(6.dp),
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = CrispWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = item.genres.take(2).joinToString(" · "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                            Text(
                                text = item.qualityBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = CinemaCrimson,
                            )
                        }
                        IconButton(
                            onClick = { onPlay(item) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(ElevatedHigh)
                                .testTag("search_play_${item.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play ${item.title}",
                                tint = CrispWhite,
                            )
                        }
                    }
                }
            }
        }
    }
}
