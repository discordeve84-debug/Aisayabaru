package com.example.ui.screens

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.ui.RouterStatus
import com.example.ui.components.DmSansFontFamily
import com.example.ui.components.LoadingProgressMath
import com.example.ui.components.StartupLoadingBar
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.max

private val LoadingBgCenter = Color(0xFF4A1440)
private val LoadingBgMid = Color(0xFF1B0916)
private val LoadingBgEdge = Color(0xFF12060F)

private val LoadingPillBorder = Color(0xFF2F8F6A)
private val LoadingPillFill = Color(0x2E143C2D) // rgba(20, 60, 45, 0.18)
private val LoadingPillText = Color(0xFFE8FFF4)
private val LoadingPillDot = Color(0xFF3DDC97)

private val LoadingVideoBorder = Color(0xFFFF5CAB)
private val LoadingVideoGlow = Color(0x66FF2F95) // #ff2f9566
private val LoadingPlayOverlayBg = Color(0xA612060F) // rgba(18, 6, 15, 0.65)
private val LoadingPlayOverlayGlow = Color(0xAAFF2F95) // #ff2f95aa
private val LoadingPlayIconTint = Color(0xFFFFD0E6)
private val LoadingDisconnectedBorder = Color(0xFF6E2352)
private val LoadingDisconnectedFill = Color(0x2E3C1429)
private val LoadingDisconnectedDot = Color(0xFFFF6B9E)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun StartupVideoSplashScreen(
    routerStatus: RouterStatus,
    onCheckStatus: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") sharedTransitionScope: SharedTransitionScope? = null,
    @Suppress("UNUSED_PARAMETER") animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestOnFinished by rememberUpdatedState(onFinished)

    var videoProgress by remember { mutableFloatStateOf(0f) }
    var isVideoPrepared by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var isPausedByUser by remember { mutableStateOf(false) }
    var isVideoEnded by remember { mutableStateOf(false) }
    var hasCompleted by remember { mutableStateOf(false) }
    var useFallbackTimer by remember { mutableStateOf(false) }
    var dotCount by remember { mutableIntStateOf(3) }

    var videoWidth by remember { mutableIntStateOf(1920) }
    var videoHeight by remember { mutableIntStateOf(1080) }

    val mediaPlayerHolder = remember { mutableStateOf<MediaPlayer?>(null) }
    val textureViewHolder = remember { mutableStateOf<TextureView?>(null) }
    val surfaceHolder = remember { mutableStateOf<Surface?>(null) }

    // 1. Animated dots on "9Router loading" (. -> .. -> ... every 0.4s)
    LaunchedEffect(Unit) {
        var step = 0
        while (isActive) {
            delay(400L)
            step = (step + 1) % 3
            dotCount = step + 1
        }
    }

    // Release MediaPlayer & Surface and follow Activity pause/resume
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            val player = mediaPlayerHolder.value ?: return@LifecycleEventObserver
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    try {
                        if (player.isPlaying) {
                            player.pause()
                            isPlaying = false
                        }
                    } catch (_: Throwable) {
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    try {
                        if (isVideoPrepared && !isPausedByUser && !isVideoEnded && !hasCompleted && !player.isPlaying) {
                            player.start()
                            isPlaying = true
                        }
                    } catch (_: Throwable) {
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            try {
                mediaPlayerHolder.value?.apply {
                    setSurface(null)
                    if (isPlaying) stop()
                    release()
                }
            } catch (_: Throwable) {
            }
            mediaPlayerHolder.value = null
            textureViewHolder.value = null
            try {
                surfaceHolder.value?.release()
            } catch (_: Throwable) {
            }
            surfaceHolder.value = null
        }
    }

    // 2. Poll MediaPlayer.currentPosition every frame (~16ms) for smooth keyframe progress
    LaunchedEffect(isVideoPrepared, isPlaying, isVideoEnded) {
        if (isVideoPrepared && isPlaying && !isVideoEnded) {
            while (isActive && isPlaying && !isVideoEnded) {
                val player = mediaPlayerHolder.value
                if (player != null) {
                    try {
                        val positionMs = player.currentPosition.toLong()
                        videoProgress = LoadingProgressMath.computeProgressFromMillis(
                            positionMs = positionMs,
                            isCompleted = false,
                        )
                    } catch (_: Throwable) {
                    }
                }
                delay(16L)
            }
        }
    }

    // 3. Safety fallback only if MediaPlayer fails to prepare within timeout
    LaunchedEffect(isVideoPrepared, useFallbackTimer, hasCompleted) {
        if (!isVideoPrepared && !useFallbackTimer && !hasCompleted) {
            delay(3_500L)
            if (!isVideoPrepared && !hasCompleted) {
                useFallbackTimer = true
            }
        }
    }

    // Fallback timeline if device codec/surface fails
    LaunchedEffect(useFallbackTimer) {
        if (useFallbackTimer && !hasCompleted) {
            val steps = 50
            val start = videoProgress.coerceIn(0f, 0.9f)
            for (i in 1..steps) {
                if (hasCompleted) break
                val fraction = i.toFloat() / steps.toFloat()
                videoProgress = start + (1f - start) * fraction
                delay(45L)
            }
            videoProgress = 1f
            isVideoEnded = true
            hasCompleted = true
        }
    }

    // 4. Preserve existing transition rule to Home once loading completes
    LaunchedEffect(hasCompleted) {
        if (hasCompleted) {
            videoProgress = 1f
            delay(320L)
            if (hasCompleted) {
                latestOnFinished()
            }
        }
    }

    val percent = LoadingProgressMath.computePercent(videoProgress)
    val isBarFull = percent >= 100
    val pillAlpha by animateFloatAsState(
        targetValue = if (isBarFull) 0f else 1f,
        animationSpec = tween(durationMillis = 600),
        label = "loading_router_pill_fade",
    )

    val videoCd = stringResource(R.string.startup_video_cd)
    val routerStatusLabel = when (routerStatus) {
        RouterStatus.Checking, RouterStatus.Starting -> "Memeriksa koneksi 9Router"
        is RouterStatus.Connected -> "9Router terhubung"
        is RouterStatus.Disconnected -> "9Router terputus"
    }

    val togglePlayPause = {
        val player = mediaPlayerHolder.value
        if (player != null && isVideoPrepared && !useFallbackTimer && !isVideoEnded) {
            try {
                if (player.isPlaying) {
                    player.pause()
                    isPlaying = false
                    isPausedByUser = true
                } else {
                    player.start()
                    isPlaying = true
                    isPausedByUser = false
                }
            } catch (_: Throwable) {
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(LoadingBgEdge)
            .drawBehind {
                val radius = max(size.width * 0.72f, size.height * 0.52f)
                drawRect(
                    brush = Brush.radialGradient(
                        0.0f to LoadingBgCenter,
                        0.45f to LoadingBgMid,
                        0.80f to LoadingBgEdge,
                        center = Offset(size.width * 0.5f, size.height * 0.55f),
                        radius = radius,
                    ),
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("startup_video_splash_screen"),
    ) {
        val viewportHeight = maxHeight
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = viewportHeight)
                .verticalScroll(rememberScrollState()),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(22.dp, Alignment.CenterVertically),
                modifier = Modifier
                    .widthIn(max = 400.dp)
                    .fillMaxWidth()
                    .padding(18.dp),
            ) {
                // 1. Pil status 9Router ("9Router terhubung" / "9Router loading..." / "9Router terputus")
                val pillText = when (routerStatus) {
                    is RouterStatus.Connected -> stringResource(R.string.startup_router_connected)
                    RouterStatus.Checking, is RouterStatus.Starting -> "9Router loading" + ".".repeat(dotCount)
                    is RouterStatus.Disconnected -> stringResource(R.string.startup_router_disconnected)
                }
                val isDisconnected = routerStatus is RouterStatus.Disconnected
                val activePillDot = if (isDisconnected) LoadingDisconnectedDot else LoadingPillDot
                val activePillBorder = if (isDisconnected) LoadingDisconnectedBorder else LoadingPillBorder
                val activePillFill = if (isDisconnected) LoadingDisconnectedFill else LoadingPillFill

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .graphicsLayer { alpha = pillAlpha }
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(CircleShape)
                        .background(activePillFill, CircleShape)
                        .border(2.dp, activePillBorder, CircleShape)
                        .clickable(
                            enabled = !isBarFull,
                            role = Role.Button,
                            onClick = onCheckStatus,
                        )
                        .padding(horizontal = 22.dp, vertical = 9.dp)
                        .semantics {
                            contentDescription = "$pillText ($routerStatusLabel)"
                        }
                        .testTag("startup_router_status_pill"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .drawBehind {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        0.0f to activePillDot,
                                        0.55f to activePillDot.copy(alpha = 0.7f),
                                        1.0f to Color.Transparent,
                                        center = center,
                                        radius = size.minDimension * 0.5f + 8.dp.toPx(),
                                    ),
                                    radius = size.minDimension * 0.5f + 8.dp.toPx(),
                                )
                            }
                            .background(activePillDot, CircleShape),
                    )
                    Text(
                        text = pillText,
                        style = TextStyle(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 17.sp,
                            color = LoadingPillText,
                        ),
                    )
                }

                // 2. Kotak video 16:9 dengan garis 3dp #ff5cab, sudut 22dp, cahaya pink, tap play/pause
                val videoShape = RoundedCornerShape(22.dp)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .drawBehind {
                            val cornerPx = 22.dp.toPx()
                            val blurPx = 28.dp.toPx()
                            drawIntoCanvas { canvas ->
                                val paint = android.graphics.Paint().apply {
                                    isAntiAlias = true
                                    color = android.graphics.Color.TRANSPARENT
                                    setShadowLayer(
                                        blurPx,
                                        0f,
                                        0f,
                                        LoadingVideoGlow.toArgb(),
                                    )
                                }
                                canvas.nativeCanvas.drawRoundRect(
                                    0f,
                                    0f,
                                    size.width,
                                    size.height,
                                    cornerPx,
                                    cornerPx,
                                    paint,
                                )
                            }
                        }
                        .clip(videoShape)
                        .background(Color.Black)
                        .clickable(
                            enabled = isVideoPrepared && !useFallbackTimer && !isVideoEnded,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = LoadingVideoBorder),
                            onClick = togglePlayPause,
                        )
                        .semantics { contentDescription = videoCd }
                        .testTag("startup_intro_video"),
                ) {
                    AndroidView(
                        factory = { ctx ->
                            TextureView(ctx).apply {
                                textureViewHolder.value = this
                                isOpaque = false
                                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                                    override fun onSurfaceTextureAvailable(
                                        surfaceTexture: SurfaceTexture,
                                        width: Int,
                                        height: Int,
                                    ) {
                                        if (hasCompleted || useFallbackTimer || mediaPlayerHolder.value != null) {
                                            applyCenterCropTransform(
                                                textureView = this@apply,
                                                viewWidth = width,
                                                viewHeight = height,
                                                videoWidth = videoWidth,
                                                videoHeight = videoHeight,
                                            )
                                            return
                                        }
                                        val renderSurface = Surface(surfaceTexture)
                                        surfaceHolder.value = renderSurface
                                        try {
                                            val mp = MediaPlayer()
                                            mediaPlayerHolder.value = mp
                                            mp.setAudioAttributes(
                                                AudioAttributes.Builder()
                                                    .setUsage(AudioAttributes.USAGE_MEDIA)
                                                    .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                                                    .build(),
                                            )
                                            mp.isLooping = false
                                            mp.setVolume(1f, 1f)
                                            mp.setSurface(renderSurface)
                                            val afd = context.resources.openRawResourceFd(R.raw.video_loading)
                                            if (afd == null) {
                                                useFallbackTimer = true
                                                return
                                            }
                                            afd.use { descriptor ->
                                                mp.setDataSource(
                                                    descriptor.fileDescriptor,
                                                    descriptor.startOffset,
                                                    descriptor.length,
                                                )
                                            }
                                            mp.setOnVideoSizeChangedListener { _, vw, vh ->
                                                if (vw > 0 && vh > 0) {
                                                    videoWidth = vw
                                                    videoHeight = vh
                                                    applyCenterCropTransform(
                                                        textureView = this@apply,
                                                        viewWidth = this@apply.width,
                                                        viewHeight = this@apply.height,
                                                        videoWidth = vw,
                                                        videoHeight = vh,
                                                    )
                                                }
                                            }
                                            mp.setOnPreparedListener { preparedPlayer ->
                                                val vw = preparedPlayer.videoWidth
                                                val vh = preparedPlayer.videoHeight
                                                if (vw > 0 && vh > 0) {
                                                    videoWidth = vw
                                                    videoHeight = vh
                                                    applyCenterCropTransform(
                                                        textureView = this@apply,
                                                        viewWidth = this@apply.width,
                                                        viewHeight = this@apply.height,
                                                        videoWidth = vw,
                                                        videoHeight = vh,
                                                    )
                                                }
                                                preparedPlayer.setVolume(1f, 1f)
                                                isVideoPrepared = true
                                                isVideoEnded = false
                                                isPausedByUser = false
                                                preparedPlayer.start()
                                                isPlaying = true
                                            }
                                            mp.setOnCompletionListener {
                                                isPlaying = false
                                                isPausedByUser = false
                                                isVideoEnded = true
                                                videoProgress = 1f
                                                hasCompleted = true
                                            }
                                            mp.setOnErrorListener { _, _, _ ->
                                                useFallbackTimer = true
                                                true
                                            }
                                            mp.prepareAsync()
                                        } catch (_: Throwable) {
                                            useFallbackTimer = true
                                        }
                                    }

                                    override fun onSurfaceTextureSizeChanged(
                                        surfaceTexture: SurfaceTexture,
                                        width: Int,
                                        height: Int,
                                    ) {
                                        applyCenterCropTransform(
                                            textureView = this@apply,
                                            viewWidth = width,
                                            viewHeight = height,
                                            videoWidth = videoWidth,
                                            videoHeight = videoHeight,
                                        )
                                    }

                                    override fun onSurfaceTextureDestroyed(
                                        surfaceTexture: SurfaceTexture,
                                    ): Boolean {
                                        try {
                                            mediaPlayerHolder.value?.apply {
                                                setSurface(null)
                                                if (isPlaying) stop()
                                                release()
                                            }
                                        } catch (_: Throwable) {
                                        }
                                        mediaPlayerHolder.value = null
                                        textureViewHolder.value = null
                                        try {
                                            surfaceHolder.value?.release()
                                        } catch (_: Throwable) {
                                        }
                                        surfaceHolder.value = null
                                        return true
                                    }

                                    override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                    )

                    // Border on top of video surface for crisp 3dp frame
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(3.dp, LoadingVideoBorder, videoShape),
                    )

                    // Play button overlay when paused by user
                    androidx.compose.animation.AnimatedVisibility(
                        visible = isVideoPrepared && !isPlaying && !isVideoEnded && !useFallbackTimer,
                        enter = fadeIn(tween(150)),
                        exit = fadeOut(tween(150)),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(64.dp)
                                .drawBehind {
                                    val blurPx = 18.dp.toPx()
                                    drawIntoCanvas { canvas ->
                                        val paint = android.graphics.Paint().apply {
                                            isAntiAlias = true
                                            color = android.graphics.Color.TRANSPARENT
                                            setShadowLayer(
                                                blurPx,
                                                0f,
                                                0f,
                                                LoadingPlayOverlayGlow.toArgb(),
                                            )
                                        }
                                        canvas.nativeCanvas.drawCircle(
                                            size.width * 0.5f,
                                            size.height * 0.5f,
                                            size.minDimension * 0.5f,
                                            paint,
                                        )
                                    }
                                }
                                .clip(CircleShape)
                                .background(LoadingPlayOverlayBg, CircleShape)
                                .border(2.dp, LoadingVideoBorder, CircleShape)
                                .clickable(
                                    role = Role.Button,
                                    onClick = togglePlayPause,
                                )
                                .testTag("startup_video_play_overlay"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Putar video",
                                tint = LoadingPlayIconTint,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }
                }

                // 3. Bar loading (lebar penuh, rasio 4:1)
                StartupLoadingBar(
                    progress = videoProgress,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private fun applyCenterCropTransform(
    textureView: TextureView,
    viewWidth: Int,
    viewHeight: Int,
    videoWidth: Int,
    videoHeight: Int,
) {
    if (viewWidth <= 0 || viewHeight <= 0 || videoWidth <= 0 || videoHeight <= 0) return
    val viewAspect = viewWidth.toFloat() / viewHeight.toFloat()
    val videoAspect = videoWidth.toFloat() / videoHeight.toFloat()
    val scaleX: Float
    val scaleY: Float
    if (videoAspect > viewAspect) {
        scaleX = videoAspect / viewAspect
        scaleY = 1f
    } else {
        scaleX = 1f
        scaleY = viewAspect / videoAspect
    }
    val matrix = Matrix().apply {
        setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
    }
    textureView.setTransform(matrix)
}
