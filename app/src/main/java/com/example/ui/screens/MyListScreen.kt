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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.ui.CineStreamUiState
import com.example.ui.components.MediaArtwork
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.ObsidianBlack

@Composable
fun MyListScreen(
    state: CineStreamUiState,
    onPlay: (MediaItemModel) -> Unit,
    onOpenDetails: (MediaItemModel) -> Unit,
    onRemoveFromList: (MediaItemModel) -> Unit,
    onBrowseHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val likedItems = remember(state.allItems, state.ratings) {
        state.allItems.filter { (state.ratings[it.id] ?: 0) >= 1 }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 112.dp),
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "My List",
                    style = MaterialTheme.typography.displayMedium,
                    color = CrispWhite,
                )
                Text(
                    text = "Saved for ${state.activeProfile?.name ?: "your profile"} · ${state.myListItems.size} titles",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (state.myListItems.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ElevatedCard,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkBorder,
                            contentDescription = null,
                            tint = CinemaCrimson,
                            modifier = Modifier.size(44.dp),
                        )
                        Text(
                            text = "Your watchlist is empty",
                            style = MaterialTheme.typography.titleLarge,
                            color = CrispWhite,
                        )
                        Text(
                            text = "Tap + My List on any movie, TV series, or live channel to save it here for instant access.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = onBrowseHome,
                            colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                            modifier = Modifier.testTag("mylist_browse_button"),
                        ) {
                            Text("Explore Catalog")
                        }
                    }
                }
            }
        } else {
            items(state.myListItems, key = { it.id }) { item ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ElevatedCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2f / 3f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenDetails(item) }
                        .testTag("mylist_card_${item.id}"),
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
                                        listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.9f))
                                    )
                                )
                        )
                        IconButton(
                            onClick = { onRemoveFromList(item) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .testTag("mylist_remove_${item.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Remove ${item.title} from My List",
                                tint = CrispWhite,
                                modifier = Modifier
                                    .size(20.dp)
                                    .background(ObsidianBlack.copy(alpha = 0.65f), CircleShape)
                                    .padding(2.dp),
                            )
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp),
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = CrispWhite,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        if (likedItems.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = "Titles You Liked",
                    style = MaterialTheme.typography.titleLarge,
                    color = CrispWhite,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
            items(likedItems, key = { "liked_${it.id}" }, span = { GridItemSpan(maxLineSpan) }) { item ->
                val rating = state.ratings[item.id] ?: 1
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ElevatedCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onPlay(item) }
                        .testTag("liked_row_${item.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = if (rating == 2) Icons.Rounded.Favorite else Icons.Rounded.ThumbUp,
                            contentDescription = null,
                            tint = CinemaCrimson,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = CrispWhite,
                                maxLines = 1,
                            )
                            Text(
                                text = if (rating == 2) "Loved by you" else "Liked by you",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { onPlay(item) }) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play ${item.title}", tint = CrispWhite)
                        }
                    }
                }
            }
        }
    }
}
