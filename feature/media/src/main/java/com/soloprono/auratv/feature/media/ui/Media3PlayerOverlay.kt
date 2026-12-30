package com.soloprono.auratv.feature.media.ui

import android.net.Uri
import android.view.KeyEvent
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackGroup
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.soloprono.auratv.core.designsystem.AuraPalette
import com.soloprono.auratv.core.designsystem.tvFocusHighlight
import com.soloprono.auratv.core.storage.MediaSourceKind
import com.soloprono.auratv.feature.media.R
import com.soloprono.auratv.feature.media.data.MediaFileFilter
import com.soloprono.auratv.feature.media.data.SmbMediaDataSource
import kotlinx.coroutines.delay
import java.io.File
import java.util.Locale

private data class TrackOption(
    val group: TrackGroup,
    val index: Int,
    val label: String,
    val isSelected: Boolean
)

/**
 * Low-RAM-safe Media3 ExoPlayer overlay adapted from hubit's ExoPlayerView.
 * Supports local USB files, SAF content URIs, and direct SMB2/3 streaming via [SmbMediaDataSource].
 */
@OptIn(UnstableApi::class)
@Composable
fun Media3PlayerOverlay(
    request: ActivePlaybackRequest,
    initialResumeMs: Long,
    accentColor: Color,
    onSaveProgress: (positionMs: Long, durationMs: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var currentPos by remember { mutableFloatStateOf(0f) }
    var duration by remember { mutableFloatStateOf(1f) }
    var speed by remember { mutableFloatStateOf(1.0f) }
    var resizeMode by remember { mutableIntStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) }
    var controlsVisible by remember { mutableStateOf(true) }
    var interactionTick by remember { mutableIntStateOf(0) }
    var hasAppliedResume by remember(request.mediaKey) { mutableStateOf(false) }
    var showTracksSheet by remember { mutableStateOf(false) }
    var subtitlesEnabled by remember { mutableStateOf(true) }
    var audioTracks by remember { mutableStateOf<List<TrackOption>>(emptyList()) }
    var subtitleTracks by remember { mutableStateOf<List<TrackOption>>(emptyList()) }
    val rootFocus = remember { FocusRequester() }
    val isAudioOnly = remember(request.title, request.uriOrPath) {
        val ext = request.title.substringAfterLast('.', "").lowercase()
        ext in MediaFileFilter.AUDIO_EXTENSIONS
    }

    val trackSelector = remember { DefaultTrackSelector(context) }

    val exoPlayer = remember(request.mediaKey) {
        // Bounded LoadControl prevents OOM crashes on 2 GB RAM Android TV sticks
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs= */ 12_000,
                /* maxBufferMs= */ 28_000,
                /* bufferForPlaybackMs= */ 1_500,
                /* bufferForPlaybackAfterRebufferMs= */ 3_000
            )
            .setTargetBufferBytes(24 * 1024 * 1024) // Cap decoded buffer at 24 MB
            .build()

        val audioAttrs = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()

        ExoPlayer.Builder(context)
            .setAudioAttributes(audioAttrs, true)
            .setTrackSelector(trackSelector)
            .setLoadControl(loadControl)
            .build()
            .apply {
                if (request.sourceKind == MediaSourceKind.SMB_SHARE && request.smbShare != null && request.smbRelativePath != null) {
                    val factory = SmbMediaDataSource.Factory(request.smbShare, request.smbRelativePath)
                    val mediaSource = ProgressiveMediaSource.Factory(factory)
                        .createMediaSource(MediaItem.fromUri(Uri.parse(request.uriOrPath)))
                    setMediaSource(mediaSource)
                } else {
                    val uri = if (request.uriOrPath.startsWith("content://") || request.uriOrPath.startsWith("http")) {
                        Uri.parse(request.uriOrPath)
                    } else {
                        Uri.fromFile(File(request.uriOrPath))
                    }
                    setMediaItem(MediaItem.fromUri(uri))
                }
                prepare()
                playWhenReady = true
            }
    }

    LaunchedEffect(subtitlesEnabled) {
        trackSelector.parameters = trackSelector.parameters
            .buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !subtitlesEnabled)
            .build()
    }

    LaunchedEffect(controlsVisible, isPlaying, isBuffering, errorMessage, interactionTick) {
        if (controlsVisible && isPlaying && !isBuffering && errorMessage == null && !showTracksSheet) {
            delay(4_000L)
            controlsVisible = false
        }
    }

    LaunchedEffect(controlsVisible, showTracksSheet) {
        if (!controlsVisible && !showTracksSheet) {
            runCatching { rootFocus.requestFocus() }
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (!playing) controlsVisible = true
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    errorMessage = null
                    val dur = exoPlayer.duration
                    if (!hasAppliedResume && dur > 15_000L) {
                        if (initialResumeMs in 5_000L..(dur - 10_000L)) {
                            exoPlayer.seekTo(initialResumeMs)
                            currentPos = initialResumeMs.toFloat()
                        }
                        hasAppliedResume = true
                    }
                }
                if (playbackState == Player.STATE_ENDED) {
                    controlsVisible = true
                    val dur = exoPlayer.duration.coerceAtLeast(1L)
                    onSaveProgress(dur, dur)
                }
            }

            override fun onTracksChanged(tracks: Tracks) {
                val audio = mutableListOf<TrackOption>()
                val subs = mutableListOf<TrackOption>()
                tracks.groups.forEach { group ->
                    for (i in 0 until group.length) {
                        if (!group.isTrackSupported(i)) continue
                        val fmt = group.getTrackFormat(i)
                        val label = listOfNotNull(
                            fmt.label?.takeIf { it.isNotBlank() },
                            fmt.language?.takeIf { it.isNotBlank() }?.uppercase()
                        ).joinToString(" • ").ifEmpty { context.getString(R.string.media_player_track_number, i + 1) }
                        val opt = TrackOption(group.mediaTrackGroup, i, label, group.isTrackSelected(i))
                        if (group.type == C.TRACK_TYPE_AUDIO) audio.add(opt)
                        else if (group.type == C.TRACK_TYPE_TEXT) subs.add(opt)
                    }
                }
                audioTracks = audio
                subtitleTracks = subs
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                controlsVisible = true
                errorMessage = error.localizedMessage ?: "Playback error"
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            val dur = exoPlayer.duration
            val pos = exoPlayer.currentPosition
            if (dur > 0L) onSaveProgress(pos, dur)
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(exoPlayer) {
        var saveCounter = 0
        while (true) {
            val dur = exoPlayer.duration
            if (dur != C.TIME_UNSET && dur > 0L) {
                duration = dur.toFloat()
                currentPos = exoPlayer.currentPosition.toFloat()
                if (exoPlayer.isPlaying && ++saveCounter >= 10) {
                    saveCounter = 0
                    onSaveProgress(exoPlayer.currentPosition, dur)
                }
            }
            delay(500L)
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .focusRequester(rootFocus)
                .focusable()
                .onPreviewKeyEvent { event ->
                    val native = event.nativeKeyEvent
                    if (native.action != KeyEvent.ACTION_DOWN) return@onPreviewKeyEvent false
                    when (native.keyCode) {
                        KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_ESCAPE -> {
                            if (showTracksSheet) showTracksSheet = false else onDismiss()
                            true
                        }
                        KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                            controlsVisible = true; interactionTick++
                            if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                            true
                        }
                        KeyEvent.KEYCODE_DPAD_LEFT -> {
                            if (!controlsVisible) {
                                exoPlayer.seekTo((exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L))
                                controlsVisible = true; interactionTick++
                                true
                            } else {
                                interactionTick++; false
                            }
                        }
                        KeyEvent.KEYCODE_DPAD_RIGHT -> {
                            if (!controlsVisible && exoPlayer.duration > 0) {
                                exoPlayer.seekTo((exoPlayer.currentPosition + 10_000L).coerceAtMost(exoPlayer.duration))
                                controlsVisible = true; interactionTick++
                                true
                            } else {
                                interactionTick++; false
                            }
                        }
                        KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN -> {
                            if (!controlsVisible) {
                                controlsVisible = true; interactionTick++
                                true
                            } else {
                                interactionTick++; false
                            }
                        }
                        KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                            if (!controlsVisible) {
                                controlsVisible = true; interactionTick++
                                if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                                true
                            } else {
                                interactionTick++; false
                            }
                        }
                        else -> false
                    }
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    controlsVisible = !controlsVisible
                    if (controlsVisible) interactionTick++
                }
                .testTag("media3_player_overlay")
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        useController = false
                        this.resizeMode = resizeMode
                    }
                },
                update = { pv ->
                    pv.resizeMode = resizeMode
                },
                modifier = Modifier.fillMaxSize()
            )

            if (isAudioOnly && errorMessage == null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(116.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.16f))
                            .border(1.5.dp, accentColor.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(54.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = request.title,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 48.dp)
                    )
                }
            }

            if (isBuffering && errorMessage == null) {
                CircularProgressIndicator(
                    color = accentColor,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            errorMessage?.let { msg ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = AuraPalette.DarkSurface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .border(1.dp, AuraPalette.DarkBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(R.string.media_player_error_title), color = AuraPalette.CoralRed, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(msg, color = AuraPalette.TextSecondary, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PlayerChip(stringResource(R.string.media_player_retry), accentColor) {
                                errorMessage = null
                                isBuffering = true
                                exoPlayer.prepare()
                                exoPlayer.playWhenReady = true
                            }
                            PlayerChip(stringResource(R.string.media_player_close), AuraPalette.TextSecondary, onDismiss)
                        }
                    }
                }
            }

            AnimatedVisibility(visible = controlsVisible, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.align(Alignment.TopCenter)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.media_player_now_playing), color = accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text(request.title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .tvFocusHighlight(shape = CircleShape, focusedBorderColor = accentColor)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.media_player_close), tint = Color.White)
                    }
                }
            }

            AnimatedVisibility(visible = controlsVisible, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.align(Alignment.BottomCenter)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.84f))
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                ) {
                    if (duration > 1f) {
                        Slider(
                            value = currentPos.coerceIn(0f, duration),
                            onValueChange = {
                                interactionTick++
                                currentPos = it
                                exoPlayer.seekTo(it.toLong())
                            },
                            valueRange = 0f..duration.coerceAtLeast(1f),
                            colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(formatMediaTime(currentPos.toLong()), color = AuraPalette.TextSecondary, fontSize = 12.sp)
                            Text(formatMediaTime(duration.toLong()), color = AuraPalette.TextSecondary, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                interactionTick++
                                exoPlayer.seekTo((exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L))
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .tvFocusHighlight(shape = CircleShape, focusedBorderColor = accentColor)
                        ) {
                            Icon(Icons.Default.FastRewind, contentDescription = "Rewind", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        IconButton(
                            onClick = {
                                interactionTick++
                                if (isPlaying) exoPlayer.pause() else exoPlayer.play()
                            },
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(accentColor)
                                .tvFocusHighlight(shape = CircleShape, focusedBorderColor = Color.White)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = Color.Black,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        IconButton(
                            onClick = {
                                interactionTick++
                                if (exoPlayer.duration > 0) {
                                    exoPlayer.seekTo((exoPlayer.currentPosition + 10_000L).coerceAtMost(exoPlayer.duration))
                                }
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .tvFocusHighlight(shape = CircleShape, focusedBorderColor = accentColor)
                        ) {
                            Icon(Icons.Default.FastForward, contentDescription = "Forward", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(20.dp))
                        PlayerChip("${speed}x", accentColor) {
                            interactionTick++
                            speed = when (speed) {
                                1.0f -> 1.25f
                                1.25f -> 1.5f
                                1.5f -> 2.0f
                                else -> 1.0f
                            }
                            exoPlayer.setPlaybackSpeed(speed)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        IconButton(
                            onClick = {
                                interactionTick++
                                resizeMode = when (resizeMode) {
                                    AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                                    AspectRatioFrameLayout.RESIZE_MODE_FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                    else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                                }
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .tvFocusHighlight(shape = CircleShape, focusedBorderColor = accentColor)
                        ) {
                            Icon(Icons.Default.AspectRatio, contentDescription = "Aspect Ratio", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        IconButton(
                            onClick = { showTracksSheet = true },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .tvFocusHighlight(shape = CircleShape, focusedBorderColor = accentColor)
                        ) {
                            Icon(Icons.Default.Subtitles, contentDescription = stringResource(R.string.media_player_tracks), tint = accentColor)
                        }
                    }
                }
            }

            if (showTracksSheet) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xAA000000))
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = AuraPalette.DarkSurface),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .heightIn(max = 460.dp)
                            .border(1.dp, AuraPalette.DarkBorder, RoundedCornerShape(18.dp))
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(R.string.media_player_tracks), color = accentColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                PlayerChip(stringResource(R.string.media_player_close), AuraPalette.TextSecondary) { showTracksSheet = false }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                item { Text(stringResource(R.string.media_player_subtitles_heading), color = AuraPalette.TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                                item {
                                    TrackRow(stringResource(R.string.media_player_subtitles_off), !subtitlesEnabled, accentColor) {
                                        subtitlesEnabled = false
                                        showTracksSheet = false
                                    }
                                }
                                items(subtitleTracks) { sub ->
                                    TrackRow(sub.label, subtitlesEnabled && sub.isSelected, accentColor) {
                                        subtitlesEnabled = true
                                        trackSelector.parameters = trackSelector.parameters.buildUpon()
                                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                            .setOverrideForType(TrackSelectionOverride(sub.group, sub.index))
                                            .build()
                                        showTracksSheet = false
                                    }
                                }
                                item {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(stringResource(R.string.media_player_audio_heading), color = AuraPalette.TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                items(audioTracks) { aud ->
                                    TrackRow(aud.label, aud.isSelected, accentColor) {
                                        trackSelector.parameters = trackSelector.parameters.buildUpon()
                                            .setOverrideForType(TrackSelectionOverride(aud.group, aud.index))
                                            .build()
                                        showTracksSheet = false
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackRow(label: String, selected: Boolean, accentColor: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accentColor.copy(alpha = 0.2f) else AuraPalette.DarkSurfaceElevated)
            .tvFocusHighlight(shape = RoundedCornerShape(10.dp), focusedBorderColor = accentColor)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = if (selected) accentColor else AuraPalette.TextPrimary, fontSize = 13.sp)
        if (selected) Icon(Icons.Default.Check, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun PlayerChip(label: String, accentColor: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .tvFocusHighlight(shape = RoundedCornerShape(14.dp), focusedBorderColor = accentColor)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

internal fun formatMediaTime(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val hrs = totalSec / 3600L
    val mins = (totalSec % 3600L) / 60L
    val secs = totalSec % 60L
    return if (hrs > 0L) {
        String.format(Locale.getDefault(), "%d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
    }
}
