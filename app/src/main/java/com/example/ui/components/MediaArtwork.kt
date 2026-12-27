package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.MediaType
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ObsidianBlack

@Composable
fun MediaArtwork(
    @DrawableRes artworkResId: Int?,
    title: String,
    accentStart: Long,
    accentEnd: Long,
    type: MediaType,
    modifier: Modifier = Modifier,
    showFallbackTitle: Boolean = true,
    contentDescription: String? = title,
) {
    if (artworkResId != null) {
        val previewPainter = if (LocalInspectionMode.current) {
            painterResource(artworkResId)
        } else {
            null
        }
        AsyncImage(
            model = artworkResId,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    } else {
        val startColor = Color(accentStart)
        val endColor = Color(accentEnd)
        Box(
            modifier = modifier.background(
                Brush.linearGradient(
                    colors = listOf(startColor, endColor, ObsidianBlack),
                    start = Offset.Zero,
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                )
            )
        ) {
            // Subtle atmospheric radial spotlight and filmic geometry
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(startColor.copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(size.width * 0.8f, size.height * 0.18f),
                        radius = size.maxDimension * 0.72f,
                    ),
                    radius = size.maxDimension * 0.72f,
                    center = Offset(size.width * 0.8f, size.height * 0.18f),
                )
                drawCircle(
                    color = CrispWhite.copy(alpha = 0.06f),
                    radius = size.minDimension * 0.42f,
                    center = Offset(size.width * 0.18f, size.height * 0.85f),
                )
                drawLine(
                    color = CrispWhite.copy(alpha = 0.08f),
                    start = Offset(0f, size.height * 0.65f),
                    end = Offset(size.width, size.height * 0.35f),
                    strokeWidth = 2f,
                )
            }

            if (showFallbackTitle) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Icon(
                        imageVector = when (type) {
                            MediaType.MOVIE -> Icons.Rounded.Movie
                            MediaType.SERIES -> Icons.Rounded.Tv
                            MediaType.LIVE -> Icons.Rounded.LiveTv
                        },
                        contentDescription = null,
                        tint = CrispWhite.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 19.sp,
                        ),
                        color = CrispWhite,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun QualityBadgePill(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = ObsidianBlack.copy(alpha = 0.72f),
    contentColor: Color = CrispWhite,
) {
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = containerColor,
        modifier = modifier,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

@Composable
fun CineStreamWordmark(modifier: Modifier = Modifier) {
    Surface(
        color = Color.Transparent,
        modifier = modifier,
    ) {
        androidx.compose.foundation.layout.Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "CINE",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.6.sp,
                ),
                color = CinemaCrimson,
            )
            Text(
                text = "STREAM",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.2.sp,
                ),
                color = CrispWhite,
            )
        }
    }
}
