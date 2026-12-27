package com.example.ui.screens

import android.app.Activity
import android.view.ViewGroup
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CastConnected
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.data.catalog.StreamingCatalog
import com.example.data.model.PlaybackRequest
import com.example.data.model.StreamFormat
import com.example.data.model.VideoQualityOption
import com.example.ui.components.LiveBadgePill
import com.example.ui.theme.CastCyan
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TheaterSurface
import com.example.ui.util.formatDuration
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(
    request: PlaybackRequest,
    initialQuality: VideoQualityOption,
    initialSubtitlesEnabled: Boolean,
    autoplayNext: Boolean,
    isCastConnected: Boolean,
    connectedDeviceName: String?,
    onOpenCast: () -> Unit,
    onPlayNextEpisode: () -> Unit,
    onSaveProgress: (positionMs: Long, durationMs: Long) -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current

    val mediaItemModel = remember(request.mediaId) { StreamingCatalog.findById(request.mediaId) }
    val hasNextEpisode = remember(request.mediaId, request.episodeNumber) {
        mediaItemModel?.episodes?.any { it.episodeNumber == request.episodeNumber + 1 } == true
    }

    var isControlsVisible by remember { mutableStateOf(true) }
    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var currentPosMs by remember { mutableLongStateOf(request.startPositionMs) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var bufferedPosMs by remember { mutableLongStateOf(0L) }
    var isDraggingSlider by remember { mutableStateOf(false) }
    var sliderDragPos by remember { mutableFloatStateOf(0f) }
    var selectedQuality by remember { mutableStateOf(initialQuality) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var subtitlesEnabled by remember { mutableStateOf(initialSubtitlesEnabled) }
    var resizeMode by remember { mutableIntStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) }
    var showQualityDialog by remember { mutableStateOf(false) }
    var showSpeedDialog by remember { mutableStateOf(false) }

    val trackSelector = remember { DefaultTrackSelector(context) }
    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context)
            .setTrackSelector(trackSelector)
            .build()
    }

    // Immersive system bars & keep screen on during video playback
    DisposableEffect(view) {
        val window = (context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())

        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    // Load MediaItem whenever playback request changes
    LaunchedEffect(request.streamUrl, request.episodeNumber, request.startPositionMs) {
        errorMessage = null
        isBuffering = true
        val mimeType = when (request.streamFormat) {
            StreamFormat.HLS -> MimeTypes.APPLICATION_M3U8
            StreamFormat.MP4 -> MimeTypes.VIDEO_MP4
        }
        val mediaItem = MediaItem.Builder()
            .setUri(request.streamUrl)
            .setMimeType(mimeType)
            .build()
        exoPlayer.setMediaItem(mediaItem, if (request.isLive) C.TIME_UNSET else request.startPositionMs)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    // Apply quality & caption parameters reactively
    LaunchedEffect(selectedQuality, subtitlesEnabled) {
        val builder = trackSelector.buildUponParameters()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !subtitlesEnabled)
        if (selectedQuality == VideoQualityOption.AUTO) {
            builder.clearVideoSizeConstraints()
        } else {
            builder.setMaxVideoSize(Int.MAX_VALUE, selectedQuality.maxHeight)
        }
        trackSelector.setParameters(builder)
    }

    LaunchedEffect(playbackSpeed) {
        exoPlayer.setPlaybackSpeed(playbackSpeed)
    }

    // Player listener & lifecycle release
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                isBuffering = state == Player.STATE_BUFFERING
                if (state == Player.STATE_ENDED && autoplayNext && hasNextEpisode && !request.isLive) {
                    onPlayNextEpisode()
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlayerError(error: PlaybackException) {
                if (error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) {
                    exoPlayer.seekToDefaultPosition()
                    exoPlayer.prepare()
                } else {
                    errorMessage = "Unable to stream right now (${error.errorCodeName}). Check network connection and retry."
                    isBuffering = false
                }
            }
        }
        exoPlayer.addListener(listener)

        onDispose {
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            val dur = exoPlayer.duration.coerceAtLeast(0L)
            if (!request.isLive && dur > 0L) {
                onSaveProgress(pos, dur)
            }
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    // Periodic progress & Room persistence loop
    LaunchedEffect(exoPlayer, request.mediaId, request.episodeNumber) {
        var tick = 0
        while (true) {
            if (!isDraggingSlider) {
                currentPosMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                bufferedPosMs = exoPlayer.bufferedPosition.coerceAtLeast(0L)
                durationMs = exoPlayer.duration.coerceAtLeast(0L)
            }
            tick++
            if (tick % 8 == 0 && !request.isLive && durationMs > 0L) {
                onSaveProgress(currentPosMs, durationMs)
            }
            delay(500L)
        }
    }

    // Auto-hide controls while playing
    LaunchedEffect(isControlsVisible, isPlaying, isDraggingSlider, showQualityDialog, showSpeedDialog) {
        if (isControlsVisible && isPlaying && !isDraggingSlider && !showQualityDialog && !showSpeedDialog) {
            delay(4000L)
            isControlsVisible = false
        }
    }

    BackHandler {
        if (!request.isLive && durationMs > 0L) {
            onSaveProgress(exoPlayer.currentPosition.coerceAtLeast(0L), durationMs)
        }
        onClose()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                isControlsVisible = !isControlsVisible
            },
    ) {
        // Real Media3 PlayerView surface
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    player = exoPlayer
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    this.resizeMode = resizeMode
                }
            },
            update = { playerView ->
                playerView.resizeMode = resizeMode
            },
            modifier = Modifier.fillMaxSize(),
        )

        // Buffering spinner
        if (isBuffering && errorMessage == null) {
            CircularProgressIndicator(
                color = CinemaCrimson,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(48.dp),
            )
        }

        // Error card with retry
        errorMessage?.let { message ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = TheaterSurface.copy(alpha = 0.94f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = CinemaCrimson,
                        modifier = Modifier.size(36.dp),
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrispWhite,
                    )
                    Button(
                        onClick = {
                            errorMessage = null
                            isBuffering = true
                            exoPlayer.prepare()
                            exoPlayer.playWhenReady = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                        modifier = Modifier.testTag("player_retry_button"),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Retry Stream")
                    }
                }
            }
        }

        // Custom Netflix-style Overlay Controls
        AnimatedVisibility(
            visible = isControlsVisible || errorMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to ObsidianBlack.copy(alpha = 0.85f),
                                0.25f to ObsidianBlack.copy(alpha = 0.25f),
                                0.72f to ObsidianBlack.copy(alpha = 0.35f),
                                1.0f to ObsidianBlack.copy(alpha = 0.92f),
                            )
                        )
                    ),
            ) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(
                        onClick = {
                            if (!request.isLive && durationMs > 0L) {
                                onSaveProgress(exoPlayer.currentPosition.coerceAtLeast(0L), durationMs)
                            }
                            onClose()
                        },
                        modifier = Modifier.testTag("player_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = CrispWhite,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = request.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CrispWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = connectedDeviceName?.let { "Casting to $it" } ?: request.subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (connectedDeviceName != null) CastCyan else CrispWhite.copy(alpha = 0.75f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(
                        onClick = {
                            resizeMode = if (resizeMode == AspectRatioFrameLayout.RESIZE_MODE_FIT) {
                                AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                            } else {
                                AspectRatioFrameLayout.RESIZE_MODE_FIT
                            }
                        },
                        modifier = Modifier.testTag("player_aspect_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AspectRatio,
                            contentDescription = "Toggle Fit or Zoom",
                            tint = CrispWhite,
                        )
                    }
                    IconButton(
                        onClick = onOpenCast,
                        modifier = Modifier.testTag("player_cast_button"),
                    ) {
                        Icon(
                            imageVector = if (isCastConnected) Icons.Rounded.CastConnected else Icons.Rounded.Cast,
                            contentDescription = "Cast video",
                            tint = if (isCastConnected) CastCyan else CrispWhite,
                        )
                    }
                }

                // Center Transport Controls
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                ) {
                    if (!request.isLive) {
                        IconButton(
                            onClick = {
                                val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                                exoPlayer.seekTo(target)
                                currentPosMs = target
                            },
                            modifier = Modifier
                                .size(56.dp)
                                .testTag("player_rewind_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay10,
                                contentDescription = "Rewind 10 seconds",
                                tint = CrispWhite,
                                modifier = Modifier.size(38.dp),
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(ObsidianBlack.copy(alpha = 0.55f))
                            .clickable {
                                if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                            }
                            .testTag("player_play_pause_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = CrispWhite,
                            modifier = Modifier.size(46.dp),
                        )
                    }

                    if (!request.isLive) {
                        IconButton(
                            onClick = {
                                val maxDur = if (durationMs > 0) durationMs else Long.MAX_VALUE
                                val target = (exoPlayer.currentPosition + 10_000L).coerceAtMost(maxDur)
                                exoPlayer.seekTo(target)
                                currentPosMs = target
                            },
                            modifier = Modifier
                                .size(56.dp)
                                .testTag("player_forward_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Forward10,
                                contentDescription = "Forward 10 seconds",
                                tint = CrispWhite,
                                modifier = Modifier.size(38.dp),
                            )
                        }
                    }
                }

                // Bottom Scrub Bar & Controls
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (request.isLive) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                LiveBadgePill()
                                Text(
                                    text = "Live adaptive broadcast",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CrispWhite.copy(alpha = 0.85f),
                                )
                            }
                            TextButton(
                                onClick = { exoPlayer.seekToDefaultPosition() },
                                modifier = Modifier.testTag("player_jump_live_button"),
                            ) {
                                Text("Jump to Live", color = CastCyan)
                            }
                        }
                    } else {
                        val sliderMax = durationMs.coerceAtLeast(1L).toFloat()
                        val displayPos = if (isDraggingSlider) sliderDragPos else currentPosMs.toFloat().coerceIn(0f, sliderMax)
                        Slider(
                            value = displayPos,
                            onValueChange = {
                                isDraggingSlider = true
                                sliderDragPos = it
                            },
                            onValueChangeFinished = {
                                isDraggingSlider = false
                                exoPlayer.seekTo(sliderDragPos.toLong())
                                currentPosMs = sliderDragPos.toLong()
                            },
                            valueRange = 0f..sliderMax,
                            colors = SliderDefaults.colors(
                                thumbColor = CinemaCrimson,
                                activeTrackColor = CinemaCrimson,
                                inactiveTrackColor = CrispWhite.copy(alpha = 0.25f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("player_scrubber"),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = formatDuration(displayPos.toLong()),
                                style = MaterialTheme.typography.labelMedium,
                                color = CrispWhite,
                            )
                            Text(
                                text = "-${formatDuration((durationMs - displayPos.toLong()).coerceAtLeast(0L))}",
                                style = MaterialTheme.typography.labelMedium,
                                color = CrispWhite.copy(alpha = 0.8f),
                            )
                        }
                    }

                    // Bottom utility row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PlayerChipAction(
                            icon = Icons.Rounded.Tune,
                            label = if (selectedQuality == VideoQualityOption.AUTO) "Auto HD" else selectedQuality.id.uppercase(),
                            onClick = { showQualityDialog = true },
                            testTag = "player_quality_button",
                        )
                        if (!request.isLive) {
                            PlayerChipAction(
                                icon = Icons.Rounded.Speed,
                                label = "${playbackSpeed}x",
                                onClick = { showSpeedDialog = true },
                                testTag = "player_speed_button",
                            )
                        }
                        PlayerChipAction(
                            icon = Icons.Rounded.ClosedCaption,
                            label = if (subtitlesEnabled) "CC On" else "CC Off",
                            active = subtitlesEnabled,
                            onClick = { subtitlesEnabled = !subtitlesEnabled },
                            testTag = "player_captions_button",
                        )
                        if (hasNextEpisode) {
                            PlayerChipAction(
                                icon = Icons.Rounded.SkipNext,
                                label = "Next Ep",
                                onClick = onPlayNextEpisode,
                                testTag = "player_next_episode_button",
                            )
                        }
                    }
                }
            }
        }
    }

    if (showQualityDialog) {
        AlertDialog(
            onDismissRequest = { showQualityDialog = false },
            containerColor = TheaterSurface,
            title = { Text("Stream Quality", color = CrispWhite) },
            text = {
                Column {
                    VideoQualityOption.entries.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    selectedQuality = option
                                    showQualityDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = option == selectedQuality,
                                onClick = {
                                    selectedQuality = option
                                    showQualityDialog = false
                                },
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(option.label, color = CrispWhite)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQualityDialog = false }) { Text("Close") }
            },
        )
    }

    if (showSpeedDialog) {
        val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
        AlertDialog(
            onDismissRequest = { showSpeedDialog = false },
            containerColor = TheaterSurface,
            title = { Text("Playback Speed", color = CrispWhite) },
            text = {
                Column {
                    speeds.forEach { speed ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    playbackSpeed = speed
                                    showSpeedDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = speed == playbackSpeed,
                                onClick = {
                                    playbackSpeed = speed
                                    showSpeedDialog = false
                                },
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (speed == 1.0f) "1.0x (Normal)" else "${speed}x", color = CrispWhite)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSpeedDialog = false }) { Text("Close") }
            },
        )
    }
}

@Composable
private fun PlayerChipAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean = false,
    onClick: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) CinemaCrimson else CrispWhite,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (active) CinemaCrimson else CrispWhite,
        )
    }
}
