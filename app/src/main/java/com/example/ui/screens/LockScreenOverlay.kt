package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.RenderEffect
import android.graphics.Shader
import android.hardware.camera2.CameraManager
import android.os.Build
import android.provider.MediaStore
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActiveMediaState
import com.example.data.ClockTimeZoneOption
import com.example.data.ElecSystemBridge
import com.example.data.LauncherSettings
import com.example.data.LockNotificationItem
import com.example.ui.glass.ElecMotion
import com.example.ui.glass.LocalLiquidGlassState
import com.example.ui.glass.liquidGlassSurface
import com.example.ui.theme.ClockCondensedFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Exact iOS 26 Liquid Glass Lock Screen:
 * - Zero Battery label (as requested)
 * - Coastal sunset wallpaper & stretched translucent glass clock with crisp white rim
 * - Accurate timezone-aware clock + seconds (IST / UTC / EST / PST / System / etc.)
 * - Real-time Liquid Glass notification stack via NotificationListenerService
 * - Live Music Player Lock Screen takeover (full-bleed blurred album art + frosted player controls)
 * - Live persistent Countdown Timer pill (Days : Hours : Minutes : Seconds) when active
 * - Pop-out motion blur unlock animation driven by continuous swipe-up progress
 */
@Composable
fun LockScreenOverlay(
    unlockProgress: Float,
    settings: LauncherSettings,
    lockWallpaper: Bitmap?,
    notifications: List<LockNotificationItem>,
    mediaState: ActiveMediaState?,
    isTabletMode: Boolean,
    onDragUnlock: (Float) -> Unit,
    onDragUnlockEnd: (Float) -> Unit,
    onTapUnlock: () -> Unit,
    onPauseTimer: () -> Unit,
    onResumeTimer: () -> Unit,
    onResetTimer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val glassState = LocalLiquidGlassState.current
    val timeZone = remember(settings.clockTimeZone) { settings.clockTimeZone.resolveTimeZone() }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var torchOn by remember { mutableStateOf(false) }
    var musicExpanded by remember { mutableStateOf(true) }
    var isFavoriteTrack by remember { mutableStateOf(false) }

    val showMusicTakeover = mediaState != null && musicExpanded

    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            val msToNext = (1000L - (nowMs % 1000L)).coerceAtLeast(100L)
            delay(msToNext)
        }
    }

    val nowDate = remember(nowMs) { Date(nowMs) }
    val timePattern = if (settings.use24HourClock) "HH:mm" else "h:mm"
    val timeText = remember(nowDate, timePattern, timeZone) {
        SimpleDateFormat(timePattern, Locale.getDefault()).apply {
            this.timeZone = timeZone
        }.format(nowDate)
    }
    val secondsText = remember(nowDate, timeZone) {
        SimpleDateFormat("ss", Locale.getDefault()).apply {
            this.timeZone = timeZone
        }.format(nowDate)
    }
    val dateText = remember(nowDate, timeZone) {
        SimpleDateFormat("EEE MMM d", Locale.getDefault()).apply {
            this.timeZone = timeZone
        }.format(nowDate)
    }

    val timerRemainingMs = remember(
        nowMs,
        settings.timerIsRunning,
        settings.timerTargetEpochMs,
        settings.timerPausedRemainingMs,
    ) {
        when {
            settings.timerIsRunning && settings.timerTargetEpochMs > 0L ->
                (settings.timerTargetEpochMs - nowMs).coerceAtLeast(0L)
            settings.timerPausedRemainingMs > 0L -> settings.timerPausedRemainingMs
            else -> 0L
        }
    }
    val hasActiveTimer = timerRemainingMs > 0L || (settings.timerIsRunning && settings.timerDurationMs > 0L)

    var localDrag by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                val p = unlockProgress.coerceIn(0f, 1f)
                translationY = -p * size.height * 0.44f
                scaleX = 1f + p * 0.08f
                scaleY = 1f + p * 0.08f
                alpha = (1f - p * 1.28f).coerceIn(0f, 1f)
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { localDrag = 0f },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        localDrag = (localDrag - dragAmount).coerceIn(0f, size.height * 0.6f)
                        val progress = (localDrag / (size.height * 0.36f)).coerceIn(0f, 1f)
                        onDragUnlock(progress)
                    },
                    onDragEnd = {
                        val finalP = (localDrag / (size.height * 0.36f)).coerceIn(0f, 1f)
                        onDragUnlockEnd(finalP)
                        localDrag = 0f
                    },
                    onDragCancel = {
                        onDragUnlockEnd(0f)
                        localDrag = 0f
                    },
                )
            },
    ) {
        // Full-bleed Lock Screen Background: Coastal Sunset OR blurred Album Art when Music is playing!
        val albumArt = if (showMusicTakeover) mediaState?.albumArt else null
        AnimatedContent(
            targetState = Pair(showMusicTakeover, albumArt),
            transitionSpec = { fadeIn(ElecMotion.iOSSnappy) togetherWith fadeOut(ElecMotion.iOSSnappy) },
            label = "lock_bg_switch",
        ) { (isMusic, art) ->
            when {
                isMusic && art != null -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            bitmap = art.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = 1.18f
                                    scaleY = 1.18f
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                        renderEffect = RenderEffect.createBlurEffect(
                                            46f,
                                            46f,
                                            Shader.TileMode.CLAMP,
                                        ).asComposeRenderEffect()
                                    }
                                },
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0x66090B10),
                                            Color(0x38090B10),
                                            Color(0xAA050609),
                                        )
                                    )
                                ),
                        )
                    }
                }
                isMusic -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF1F1B24),
                                        Color(0xFF3E3136),
                                        Color(0xFF0D0D11),
                                    )
                                )
                            ),
                    )
                }
                lockWallpaper != null -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            bitmap = lockWallpaper.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val zoom = 1.05f + unlockProgress * 0.06f
                                    scaleX = zoom
                                    scaleY = zoom
                                },
                        )
                        // Subtle top/bottom contrast vignette matching the reference sunset shot
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.08f),
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.24f),
                                            Color.Black.copy(alpha = 0.56f),
                                        )
                                    )
                                ),
                        )
                    }
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF101826)),
                    )
                }
            }
        }

        // Foreground Lock Screen Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = if (isTabletMode) 560.dp else 460.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (showMusicTakeover && mediaState != null) {
                // Exact iOS 26 Music Lock Screen Header: "9:41  Tue Apr 1"
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { musicExpanded = false }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = timeText,
                        style = TextStyle(
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp,
                            color = Color.White,
                            shadow = Shadow(Color.Black.copy(alpha = 0.4f), blurRadius = 8f),
                        ),
                    )
                    Text(
                        text = dateText,
                        style = TextStyle(
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp,
                            color = Color.White.copy(alpha = 0.86f),
                            shadow = Shadow(Color.Black.copy(alpha = 0.4f), blurRadius = 8f),
                        ),
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Centered Album Art tile when album art exists (crisp floating glass frame)
                if (mediaState.albumArt != null) {
                    Image(
                        bitmap = mediaState.albumArt.asImageBitmap(),
                        contentDescription = mediaState.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(if (isTabletMode) 280.dp else 230.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.34f),
                                shape = RoundedCornerShape(28.dp),
                            )
                            .clickable { ElecSystemBridge.openMediaApp(context) },
                    )
                    Spacer(modifier = Modifier.height(26.dp))
                }

                // Active Timer pill above music card if running
                AnimatedVisibility(visible = hasActiveTimer) {
                    Box(modifier = Modifier.padding(bottom = 12.dp)) {
                        LockTimerGlassPill(
                            remainingMs = timerRemainingMs,
                            isRunning = settings.timerIsRunning,
                            onPause = onPauseTimer,
                            onResume = onResumeTimer,
                            onReset = onResetTimer,
                        )
                    }
                }

                // Exact iOS 26 Liquid Glass Music Player Card
                LockMusicGlassCard(
                    mediaState = mediaState,
                    isFavorite = isFavoriteTrack,
                    onToggleFavorite = { isFavoriteTrack = !isFavoriteTrack },
                    onPlayPause = { ElecSystemBridge.togglePlayPause() },
                    onPrev = { ElecSystemBridge.skipPrevious() },
                    onNext = { ElecSystemBridge.skipNext() },
                    onSeek = { ElecSystemBridge.seekTo(it) },
                    onOpenPlayer = { ElecSystemBridge.openMediaApp(context) },
                )

                Spacer(modifier = Modifier.height(14.dp))
            } else {
                // Exact iOS 26 Center Lock Screen: Date + Huge Stretched Liquid Glass Clock (NO Battery label!)
                Spacer(modifier = Modifier.height(if (isTabletMode) 48.dp else 30.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = dateText,
                        style = TextStyle(
                            fontFamily = DisplayFontFamily,
                            color = Color.White.copy(alpha = 0.94f),
                            fontSize = if (isTabletMode) 22.sp else 19.sp,
                            fontWeight = FontWeight.Medium,
                            shadow = Shadow(color = Color.Black.copy(alpha = 0.25f), blurRadius = 10f),
                        ),
                    )
                    if (settings.clockTimeZone != ClockTimeZoneOption.SYSTEM) {
                        Text(
                            text = settings.clockTimeZone.label,
                            style = TextStyle(
                                fontFamily = DisplayFontFamily,
                                color = Color.White.copy(alpha = 0.78f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                }

                // Layered translucent Liquid Glass stretched clock matching screenshot "9:41"
                val safeStretch = settings.clockStretchFactor.coerceIn(1.1f, 1.95f)
                val fontSize = if (isTabletMode) 128.sp else 112.sp
                Box(
                    modifier = Modifier
                        .height((fontSize.value * safeStretch * 0.84f).dp)
                        .clickable {
                            if (mediaState != null) musicExpanded = true
                        },
                    contentAlignment = Alignment.TopCenter,
                ) {
                    // Subtle frosted inner fill
                    Text(
                        text = timeText,
                        style = TextStyle(
                            fontFamily = ClockCondensedFontFamily,
                            fontWeight = FontWeight.Light,
                            fontSize = fontSize,
                            lineHeight = fontSize,
                            letterSpacing = (-2).sp,
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = if (glassState.enabled) 0.56f else 0.96f),
                                    Color.White.copy(alpha = if (glassState.enabled) 0.26f else 0.88f),
                                    Color.White.copy(alpha = if (glassState.enabled) 0.44f else 0.92f),
                                )
                            ),
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.22f),
                                blurRadius = 18f,
                            ),
                        ),
                        modifier = Modifier.graphicsLayer {
                            scaleY = safeStretch
                            scaleX = 1f - ((safeStretch - 1f) * 0.03f)
                            transformOrigin = TransformOrigin(0.5f, 0f)
                        },
                    )
                    // Crisp refractive white glass rim outline
                    if (glassState.enabled) {
                        Text(
                            text = timeText,
                            style = TextStyle(
                                fontFamily = ClockCondensedFontFamily,
                                fontWeight = FontWeight.Light,
                                fontSize = fontSize,
                                lineHeight = fontSize,
                                letterSpacing = (-2).sp,
                                color = Color.White.copy(alpha = 0.84f),
                                drawStyle = Stroke(
                                    width = 3.2f,
                                    join = StrokeJoin.Round,
                                ),
                            ),
                            modifier = Modifier.graphicsLayer {
                                scaleY = safeStretch
                                scaleX = 1f - ((safeStretch - 1f) * 0.03f)
                                transformOrigin = TransformOrigin(0.5f, 0f)
                            },
                        )
                    }
                }

                // Crisp live seconds pill when enabled
                if (settings.showClockSeconds) {
                    Text(
                        text = ":$secondsText",
                        style = TextStyle(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.86f),
                            shadow = Shadow(Color.Black.copy(alpha = 0.35f), blurRadius = 6f),
                        ),
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Active Countdown Timer Pill
                AnimatedVisibility(
                    visible = hasActiveTimer,
                    enter = fadeIn() + scaleIn(initialScale = 0.9f),
                    exit = fadeOut() + scaleOut(targetScale = 0.92f),
                ) {
                    Box(modifier = Modifier.padding(bottom = 10.dp)) {
                        LockTimerGlassPill(
                            remainingMs = timerRemainingMs,
                            isRunning = settings.timerIsRunning,
                            onPause = onPauseTimer,
                            onResume = onResumeTimer,
                            onReset = onResetTimer,
                        )
                    }
                }

                // Compact Music Return Pill when media is active and user tapped back to clock view
                AnimatedVisibility(visible = mediaState != null && !musicExpanded) {
                    if (mediaState != null) {
                        Row(
                            modifier = Modifier
                                .padding(bottom = 10.dp)
                                .liquidGlassSurface(
                                    cornerRadius = 22.dp,
                                    tintOverride = Color(0xFF141820),
                                    tintAlphaOverride = 0.36f,
                                    strokeAlpha = 0.50f,
                                )
                                .clickable { musicExpanded = true }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = "Now playing",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = mediaState.title,
                                style = MaterialTheme.typography.labelLarge.copy(color = Color.White),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 180.dp),
                            )
                            IconButton(
                                onClick = { ElecSystemBridge.togglePlayPause() },
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(
                                    imageVector = if (mediaState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Real-time Stacked Liquid Glass Notifications (from Android NotificationListenerService)
                if (notifications.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((notifications.size.coerceAtMost(3) * 86).dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        notifications.forEach { item ->
                            LiquidGlassNotificationCard(
                                item = item,
                                nowMs = nowMs,
                                onOpen = { ElecSystemBridge.openNotification(item) },
                                onDismiss = { ElecSystemBridge.dismissNotification(item.key) },
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            // Iconic Bottom Flashlight + Camera Liquid Glass Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .liquidGlassSurface(
                            cornerRadius = 27.dp,
                            tintOverride = if (torchOn) Color.White else Color(0xFF1A1B1E),
                            tintAlphaOverride = if (torchOn) 0.78f else 0.34f,
                            refractionMultiplier = 1.15f,
                            strokeAlpha = 0.56f,
                        )
                        .clickable {
                            torchOn = toggleTorch(context, !torchOn)
                        }
                        .testTag("lock_torch_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (torchOn) Icons.Rounded.FlashlightOn
                        else Icons.Rounded.FlashlightOff,
                        contentDescription = "Flashlight",
                        tint = if (torchOn) Color(0xFF0B1120) else Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .liquidGlassSurface(
                            cornerRadius = 27.dp,
                            tintOverride = Color(0xFF1A1B1E),
                            tintAlphaOverride = 0.34f,
                            refractionMultiplier = 1.15f,
                            strokeAlpha = 0.56f,
                        )
                        .clickable {
                            runCatching {
                                val cam = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(cam)
                            }
                        }
                        .testTag("lock_camera_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoCamera,
                        contentDescription = "Camera",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            // Home Indicator Unlock Bar
            Box(
                modifier = Modifier
                    .testTag("lock_unlock_bar")
                    .clickable(onClick = onTapUnlock)
                    .padding(vertical = 8.dp, horizontal = 36.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(134.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.88f)),
                )
            }
        }
    }
}

@Composable
private fun LiquidGlassNotificationCard(
    item: LockNotificationItem,
    nowMs: Long,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
) {
    var swipeX by remember { mutableFloatStateOf(0f) }
    val animSwipeX by animateFloatAsState(
        targetValue = swipeX,
        animationSpec = ElecMotion.iOSSnappy,
        label = "notif_swipe",
    )
    val relTime = remember(item.timestampMs, nowMs) {
        val diffSec = ((nowMs - item.timestampMs) / 1000L).coerceAtLeast(0L)
        when {
            diffSec < 60L -> "now"
            diffSec < 3600L -> "${diffSec / 60L}m"
            diffSec < 86_400L -> "${diffSec / 3600L}h"
            else -> "${diffSec / 86_400L}d"
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .offset { IntOffset(animSwipeX.roundToInt(), 0) }
            .graphicsLayer {
                alpha = (1f - abs(animSwipeX) / 420f).coerceIn(0.25f, 1f)
            }
            .liquidGlassSurface(
                cornerRadius = 24.dp,
                tintOverride = Color(0xFF2B241E),
                tintAlphaOverride = 0.36f,
                refractionMultiplier = 1.25f,
                blurMixOverride = 0.80f,
                strokeAlpha = 0.56f,
            )
            .pointerInput(item.key) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, drag ->
                        change.consume()
                        swipeX += drag
                    },
                    onDragEnd = {
                        if (abs(swipeX) > 180f) {
                            onDismiss()
                        } else {
                            swipeX = 0f
                        }
                    },
                    onDragCancel = { swipeX = 0f },
                )
            }
            .clickable(onClick = onOpen)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (item.appIcon != null) {
            Image(
                bitmap = item.appIcon.asImageBitmap(),
                contentDescription = item.appName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp)),
            )
        } else {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.24f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = item.appName.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White),
                )
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = DisplayFontFamily,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = relTime,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White.copy(alpha = 0.68f),
                        fontSize = 11.sp,
                    ),
                )
            }
            if (item.text.isNotBlank()) {
                Text(
                    text = item.text,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = DisplayFontFamily,
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 13.sp,
                        lineHeight = 16.sp,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun LockMusicGlassCard(
    mediaState: ActiveMediaState,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onPlayPause: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit,
    onOpenPlayer: () -> Unit,
) {
    var progressBarWidth by remember { mutableFloatStateOf(1f) }
    var tick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(mediaState.isPlaying) {
        while (mediaState.isPlaying) {
            tick++
            delay(500L)
        }
    }
    val currentPos = remember(mediaState, tick) { mediaState.currentPositionMs() }
    val duration = mediaState.durationMs.coerceAtLeast(1L)
    val fraction = if (mediaState.durationMs > 0L) (currentPos.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                cornerRadius = 30.dp,
                tintOverride = Color(0xFF1F1E22),
                tintAlphaOverride = 0.42f,
                refractionMultiplier = 1.25f,
                blurMixOverride = 0.86f,
                strokeAlpha = 0.56f,
            )
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = mediaState.title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = DisplayFontFamily,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.clickable(onClick = onOpenPlayer),
        )
        Text(
            text = mediaState.artist,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = DisplayFontFamily,
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 14.sp,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Seekbar matching exact reference thin frosted bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.24f))
                .onSizeChanged { progressBarWidth = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(mediaState.durationMs) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        if (mediaState.durationMs > 0L) {
                            val f = (change.position.x / progressBarWidth).coerceIn(0f, 1f)
                            onSeek((f * mediaState.durationMs).toLong())
                        }
                    }
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.94f)),
            )
        }

        if (mediaState.durationMs > 0L) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = formatMediaTime(currentPos),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White.copy(alpha = 0.68f),
                        fontSize = 10.sp,
                    ),
                )
                Text(
                    text = "-${formatMediaTime((mediaState.durationMs - currentPos).coerceAtLeast(0L))}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White.copy(alpha = 0.68f),
                        fontSize = 10.sp,
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Controls row matching reference: Star · Rewind · Play/Pause · Forward · Spacer
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) Color(0xFFFFD60A) else Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(22.dp),
                )
            }
            IconButton(onClick = onPrev) {
                Icon(
                    imageVector = Icons.Rounded.FastRewind,
                    contentDescription = "Previous",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp),
                )
            }
            IconButton(
                onClick = onPlayPause,
                modifier = Modifier.testTag("lock_music_play_pause"),
            ) {
                Icon(
                    imageVector = if (mediaState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = "Play or pause",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp),
                )
            }
            IconButton(onClick = onNext) {
                Icon(
                    imageVector = Icons.Rounded.FastForward,
                    contentDescription = "Next",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp),
                )
            }
            Spacer(modifier = Modifier.size(48.dp))
        }
    }
}

@Composable
private fun LockTimerGlassPill(
    remainingMs: Long,
    isRunning: Boolean,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onReset: () -> Unit,
) {
    val totalSec = (remainingMs / 1000L).coerceAtLeast(0L)
    val days = totalSec / 86_400L
    val hours = (totalSec % 86_400L) / 3600L
    val mins = (totalSec % 3600L) / 60L
    val secs = totalSec % 60L
    val formatted = if (days > 0L) {
        String.format(Locale.US, "%dd %02d:%02d:%02d", days, hours, mins, secs)
    } else {
        String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)
    }

    Row(
        modifier = Modifier
            .liquidGlassSurface(
                cornerRadius = 24.dp,
                tintOverride = Color(0xFF141820),
                tintAlphaOverride = 0.42f,
                strokeAlpha = 0.56f,
            )
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Timer,
            contentDescription = "Timer",
            tint = Color(0xFFFFD60A),
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = formatted,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = MonoFontFamily,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
            ),
        )
        IconButton(
            onClick = if (isRunning) onPause else onResume,
            modifier = Modifier.size(36.dp),
        ) {
            Icon(
                imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isRunning) "Pause" else "Resume",
                tint = Color.White,
                modifier = Modifier.size(18.dp),
            )
        }
        IconButton(
            onClick = onReset,
            modifier = Modifier.size(36.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = "Reset",
                tint = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

private fun formatMediaTime(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format(Locale.US, "%d:%02d", mins, secs)
}

private fun toggleTorch(context: Context, enable: Boolean): Boolean {
    return runCatching {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return false
        val id = cm.cameraIdList.firstOrNull() ?: return false
        cm.setTorchMode(id, enable)
        enable
    }.getOrDefault(false)
}
