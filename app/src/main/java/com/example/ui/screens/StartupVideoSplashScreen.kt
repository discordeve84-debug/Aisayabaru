package com.example.ui.screens

import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.ui.RouterStatus
import com.example.ui.components.SharedRouterStatusPill
import com.example.ui.components.TokenBarMath
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.roundToInt

private val SplashBg = Color(0xFF180815)
private val SplashPinkAccent = Color(0xFFFF5CAB)
private val SplashVideoBg = Color(0xFF210B1C)
private val SplashCaptionText = Color(0xFFE5C8D7)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun StartupVideoSplashScreen(
    routerStatus: RouterStatus,
    onCheckStatus: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestOnFinished by rememberUpdatedState(onFinished)

    var videoAspectRatio by remember { mutableFloatStateOf(16f / 9f) }
    var videoProgress by remember { mutableFloatStateOf(0f) }
    var isVideoPrepared by remember { mutableStateOf(false) }
    var hasCompleted by remember { mutableStateOf(false) }
    var useFallbackTimer by remember { mutableStateOf(false) }

    val mediaPlayerHolder = remember { mutableStateOf<MediaPlayer?>(null) }
    val surfaceHolder = remember { mutableStateOf<Surface?>(null) }

    val animatedProgress by animateFloatAsState(
        targetValue = videoProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 90, easing = LinearEasing),
        label = "startup_loading_bar_progress",
    )

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            val player = mediaPlayerHolder.value ?: return@LifecycleEventObserver
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    try {
                        if (player.isPlaying) {
                            player.pause()
                        }
                    } catch (_: Throwable) {
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    try {
                        if (isVideoPrepared && !hasCompleted && !player.isPlaying) {
                            player.start()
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
            try {
                surfaceHolder.value?.release()
            } catch (_: Throwable) {
            }
            surfaceHolder.value = null
        }
    }

    // Track MediaPlayer progress while video plays
    LaunchedEffect(isVideoPrepared, hasCompleted) {
        if (isVideoPrepared && !hasCompleted) {
            while (isActive && !hasCompleted) {
                val player = mediaPlayerHolder.value
                if (player != null) {
                    try {
                        val duration = player.duration
                        val position = player.currentPosition
                        if (duration > 0) {
                            videoProgress = (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
                        }
                    } catch (_: Throwable) {
                    }
                }
                delay(33L)
            }
        }
    }

    // Safety fallback if MediaPlayer fails to prepare within timeout
    LaunchedEffect(isVideoPrepared, useFallbackTimer, hasCompleted) {
        if (!isVideoPrepared && !useFallbackTimer && !hasCompleted) {
            delay(3_500L)
            if (!isVideoPrepared && !hasCompleted) {
                useFallbackTimer = true
            }
        }
    }

    // Fallback progress animation if video codec/surface fails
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
            hasCompleted = true
        }
    }

    // Complete transition to Home after video finishes
    LaunchedEffect(hasCompleted) {
        if (hasCompleted) {
            videoProgress = 1f
            delay(320L)
            latestOnFinished()
        }
    }

    val videoCd = stringResource(R.string.startup_video_cd)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(SplashBg)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x66D6246E),
                            Color(0x225A1238),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.46f),
                        radius = size.width * 0.85f,
                    ),
                    radius = size.width * 0.85f,
                    center = Offset(size.width * 0.5f, size.height * 0.46f),
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("startup_video_splash_screen"),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            // 1. Above the video: 9Router status pill (transitions to Home top-right)
            SharedRouterStatusPill(
                status = routerStatus,
                showFullStatusText = true,
                onClick = onCheckStatus,
                testTag = "startup_router_status_pill",
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope,
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Middle: Auto-playing Kafka intro video
            val cardShape = RoundedCornerShape(20.dp)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(videoAspectRatio)
                    .shadow(
                        elevation = 18.dp,
                        shape = cardShape,
                        ambientColor = SplashPinkAccent,
                        spotColor = SplashPinkAccent,
                    )
                    .clip(cardShape)
                    .background(SplashVideoBg)
                    .border(1.5.dp, SplashPinkAccent, cardShape)
                    .semantics { contentDescription = videoCd }
                    .testTag("startup_intro_video"),
            ) {
                AndroidView(
                    factory = { ctx ->
                        TextureView(ctx).apply {
                            isOpaque = false
                            surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                                override fun onSurfaceTextureAvailable(
                                    surfaceTexture: SurfaceTexture,
                                    width: Int,
                                    height: Int,
                                ) {
                                    if (hasCompleted || useFallbackTimer) return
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
                                        mp.setSurface(renderSurface)
                                        val afd = context.resources.openRawResourceFd(R.raw.kafka_intro)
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
                                        mp.setOnPreparedListener { preparedPlayer ->
                                            val vw = preparedPlayer.videoWidth
                                            val vh = preparedPlayer.videoHeight
                                            if (vw > 0 && vh > 0) {
                                                videoAspectRatio = (vw.toFloat() / vh.toFloat())
                                                    .coerceIn(0.6f, 2.4f)
                                            }
                                            isVideoPrepared = true
                                            preparedPlayer.start()
                                        }
                                        mp.setOnCompletionListener {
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
                                ) = Unit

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

                androidx.compose.animation.AnimatedVisibility(
                    visible = !isVideoPrepared && !useFallbackTimer,
                    enter = fadeIn(tween(150)),
                    exit = fadeOut(tween(220)),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(SplashVideoBg),
                    ) {
                        CircularProgressIndicator(
                            color = SplashPinkAccent,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 3. Below the video: Gothic 3-layer loading bar
            StartupGothicLoadingBar(
                progress = animatedProgress,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(6.dp))

            val percent = (animatedProgress * 100f).roundToInt().coerceIn(0, 100)
            val progressText = if (percent >= 100) {
                stringResource(R.string.startup_loading_ready)
            } else {
                stringResource(R.string.startup_loading_progress, percent)
            }
            Text(
                text = progressText,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    fontFeatureSettings = "tnum",
                ),
                color = SplashCaptionText,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("startup_loading_percent_text"),
            )
        }
    }
}

@Composable
private fun StartupGothicLoadingBar(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(4f)
            .testTag("startup_loading_bar"),
    ) {
        Image(
            painter = painterResource(id = R.drawable.bar_layer_latar),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )
        Image(
            painter = painterResource(id = R.drawable.bar_layer_isi),
            contentDescription = "Progres loading aplikasi",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    val rightRatio = TokenBarMath.computeVisibleRightRatio(clamped)
                    val clipRight = (size.width * rightRatio).coerceIn(0f, size.width)
                    clipRect(
                        left = 0f,
                        top = 0f,
                        right = clipRight,
                        bottom = size.height,
                    ) {
                        this@drawWithContent.drawContent()
                    }
                },
        )
        Image(
            painter = painterResource(id = R.drawable.bar_layer_bingkai),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
