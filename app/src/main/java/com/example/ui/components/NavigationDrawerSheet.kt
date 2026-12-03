package com.example.ui.components

import android.content.Context
import android.graphics.BlurMaskFilter
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.toPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import coil.imageLoader
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Size
import com.example.R
import com.example.Routes
import com.example.ui.theme.AppMotion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

enum class DrawerDestination(val key: String, val label: String) {
    HOME("home", "Home"),
    CHAT("chat", "Chat"),
    PERSONALITY("persona", "Persona"),
    STATS("statistik", "Statistik token"),
    SECURITY("security", "Security"),
    HERMES("file", "File Hermes"),
    DASHBOARD("router", "Dashboard 9Router"),
    OPENCODE("opencode", "OpenCode Web"),
    SETTINGS("pengaturan", "Pengaturan"),
}

data class DrawerHotspotSpec(
    val id: String,
    val label: String,
    val leftFraction: Float,
    val topFraction: Float,
    val widthFraction: Float,
    val heightFraction: Float,
    val isCircle: Boolean = false,
    val destination: DrawerDestination? = null,
)

object DrawerLayoutConfig {
    const val SOURCE_FULL_WIDTH_PX = 941f
    const val SOURCE_ART_WIDTH_PX = 784f
    const val SOURCE_ART_HEIGHT_PX = 1672f
    const val DRAWER_WIDTH_FRACTION = SOURCE_ART_WIDTH_PX / SOURCE_FULL_WIDTH_PX // ~0.8331562f (83.3%)
    const val DRAWER_IMAGE_ASPECT_RATIO = SOURCE_ART_WIDTH_PX / SOURCE_ART_HEIGHT_PX // 784 / 1672
    const val DRAWER_ANIMATION_DURATION_MS = 250
    val DrawerEasing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1.0f)

    val DrawerSheetBgColor = Color(0xFF12060F)
    val DrawerFillGradientTop = Color(0xFF0A0008).copy(alpha = 0.35f)
    val DrawerFillGradientBottom = Color(0xFF0A0008).copy(alpha = 0.92f)
    val DrawerScrimColor = Color.Black.copy(alpha = 0.60f)
    val HotspotPressHighlight = Color.White.copy(alpha = 0.12f)
    val LoveButtonPink = Color(0xFFFF3FB8)

    val hotspots: List<DrawerHotspotSpec> = listOf(
        DrawerHotspotSpec(
            id = "close",
            label = "Tutup",
            leftFraction = 0.8712f,
            topFraction = 0.0478f,
            widthFraction = 0.1148f,
            heightFraction = 0.0538f,
            isCircle = true,
            destination = null,
        ),
        DrawerHotspotSpec(
            id = "home",
            label = DrawerDestination.HOME.label,
            leftFraction = 0.0383f,
            topFraction = 0.3678f,
            widthFraction = 0.9273f,
            heightFraction = 0.0538f,
            destination = DrawerDestination.HOME,
        ),
        DrawerHotspotSpec(
            id = "chat",
            label = DrawerDestination.CHAT.label,
            leftFraction = 0.0383f,
            topFraction = 0.4246f,
            widthFraction = 0.9273f,
            heightFraction = 0.0520f,
            destination = DrawerDestination.CHAT,
        ),
        DrawerHotspotSpec(
            id = "persona",
            label = DrawerDestination.PERSONALITY.label,
            leftFraction = 0.0383f,
            topFraction = 0.4785f,
            widthFraction = 0.9273f,
            heightFraction = 0.0508f,
            destination = DrawerDestination.PERSONALITY,
        ),
        DrawerHotspotSpec(
            id = "statistik",
            label = DrawerDestination.STATS.label,
            leftFraction = 0.0383f,
            topFraction = 0.5311f,
            widthFraction = 0.9273f,
            heightFraction = 0.0502f,
            destination = DrawerDestination.STATS,
        ),
        DrawerHotspotSpec(
            id = "security",
            label = DrawerDestination.SECURITY.label,
            leftFraction = 0.0383f,
            topFraction = 0.5831f,
            widthFraction = 0.9273f,
            heightFraction = 0.0508f,
            destination = DrawerDestination.SECURITY,
        ),
        DrawerHotspotSpec(
            id = "file",
            label = DrawerDestination.HERMES.label,
            leftFraction = 0.0383f,
            topFraction = 0.6639f,
            widthFraction = 0.9273f,
            heightFraction = 0.0508f,
            destination = DrawerDestination.HERMES,
        ),
        DrawerHotspotSpec(
            id = "router",
            label = DrawerDestination.DASHBOARD.label,
            leftFraction = 0.0383f,
            topFraction = 0.7147f,
            widthFraction = 0.9273f,
            heightFraction = 0.0467f,
            destination = DrawerDestination.DASHBOARD,
        ),
        DrawerHotspotSpec(
            id = "opencode",
            label = DrawerDestination.OPENCODE.label,
            leftFraction = 0.0383f,
            topFraction = 0.7626f,
            widthFraction = 0.9273f,
            heightFraction = 0.0449f,
            destination = DrawerDestination.OPENCODE,
        ),
        DrawerHotspotSpec(
            id = "pengaturan",
            label = DrawerDestination.SETTINGS.label,
            leftFraction = 0.0536f,
            topFraction = 0.9228f,
            widthFraction = 0.8865f,
            heightFraction = 0.0562f,
            destination = DrawerDestination.SETTINGS,
        ),
    )

    fun computeDrawerWidthDp(screenWidthDp: Float): Float =
        screenWidthDp.coerceAtLeast(1f) * DRAWER_WIDTH_FRACTION

    fun computeArtworkHeightPx(drawerWidthPx: Int): Int =
        (drawerWidthPx.coerceAtLeast(1) * (SOURCE_ART_HEIGHT_PX / SOURCE_ART_WIDTH_PX)).roundToInt()

    fun computeBottomFillHeightPx(sheetHeightPx: Int, artworkHeightPx: Int): Int =
        if (sheetHeightPx > artworkHeightPx) (sheetHeightPx - artworkHeightPx + 1) else 0

    fun routeForDestination(destination: DrawerDestination): String? = when (destination) {
        DrawerDestination.HOME -> Routes.HOME
        DrawerDestination.CHAT -> Routes.CHAT
        DrawerDestination.PERSONALITY -> Routes.PERSONALITY
        DrawerDestination.STATS -> Routes.STATS
        DrawerDestination.SECURITY -> Routes.SECURITY
        DrawerDestination.SETTINGS -> Routes.SETTINGS
        DrawerDestination.HERMES,
        DrawerDestination.DASHBOARD,
        DrawerDestination.OPENCODE,
        -> null
    }
}

object DrawerImagePreloader {
    private fun computeDefaultArtWidthPx(context: Context): Int {
        val screenPx = context.resources.displayMetrics.widthPixels.coerceAtLeast(360)
        return (screenPx * DrawerLayoutConfig.DRAWER_WIDTH_FRACTION).roundToInt().coerceIn(300, 1440)
    }

    fun preload(context: Context, targetDrawerWidthPx: Int = computeDefaultArtWidthPx(context)) {
        val safeWidth = targetDrawerWidthPx.coerceIn(300, 1440)
        val artHeight = DrawerLayoutConfig.computeArtworkHeightPx(safeWidth)
        val loader = context.imageLoader

        loader.enqueue(
            ImageRequest.Builder(context)
                .data(R.drawable.drawer_baru)
                .size(Size(safeWidth, artHeight))
                .dispatcher(Dispatchers.IO)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .build(),
        )
        loader.enqueue(
            ImageRequest.Builder(context)
                .data(R.drawable.drawer_isi_bawah)
                .size(Size(safeWidth, 16))
                .dispatcher(Dispatchers.IO)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .build(),
        )
    }

    suspend fun decodeBitmaps(
        context: Context,
        targetDrawerWidthPx: Int,
    ): Pair<ImageBitmap?, ImageBitmap?> = withContext(Dispatchers.IO) {
        val safeWidth = targetDrawerWidthPx.coerceIn(300, 1440)
        val artHeight = DrawerLayoutConfig.computeArtworkHeightPx(safeWidth)
        val loader = context.imageLoader

        val artRequest = ImageRequest.Builder(context)
            .data(R.drawable.drawer_baru)
            .size(Size(safeWidth, artHeight))
            .dispatcher(Dispatchers.IO)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .build()
        val fillRequest = ImageRequest.Builder(context)
            .data(R.drawable.drawer_isi_bawah)
            .size(Size(safeWidth, 16))
            .dispatcher(Dispatchers.IO)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .build()

        val artBitmap = (loader.execute(artRequest).drawable as? BitmapDrawable)?.bitmap?.asImageBitmap()
        val fillBitmap = (loader.execute(fillRequest).drawable as? BitmapDrawable)?.bitmap?.asImageBitmap()
        artBitmap to fillBitmap
    }
}

private const val HEART_SVG_PATH =
    "M12 20.5s-7.5-4.6-9.3-9.3C1.6 8 3.4 5 6.6 5c2 0 3.5 1.1 5.4 3.2C13.9 6.1 15.4 5 17.4 5c3.2 0 5 3 3.9 6.2-1.8 4.7-9.3 9.3-9.3 9.3z"

private val parsedHeartNodes by lazy {
    PathParser().parsePathString(HEART_SVG_PATH).toNodes()
}

@Composable
fun LoveMenuButton(
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val heartColor = DrawerLayoutConfig.LoveButtonPink
    val basePath = remember {
        Path().apply { parsedHeartNodes.toPath(this) }
    }
    IconButton(
        onClick = onClick,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .semantics { contentDescription = "Buka menu" }
            .testTag(testTag),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(heartColor.copy(alpha = 0.12f)),
        ) {
            Canvas(modifier = Modifier.size(22.dp)) {
                val sx = size.width / 24f
                val sy = size.height / 24f
                drawIntoCanvas { canvas ->
                    canvas.save()
                    canvas.scale(sx, sy)
                    val strokePx = (2.dp.toPx() / sx).coerceAtLeast(1.6f)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val glowPaint = Paint().apply {
                            isAntiAlias = true
                            style = PaintingStyle.Stroke
                            strokeWidth = strokePx * 1.45f
                            strokeCap = StrokeCap.Round
                            strokeJoin = StrokeJoin.Round
                            color = heartColor.copy(alpha = 0.65f)
                            asFrameworkPaint().maskFilter = BlurMaskFilter(
                                (4.dp.toPx() / sx).coerceAtLeast(1.5f),
                                BlurMaskFilter.Blur.NORMAL,
                            )
                        }
                        canvas.drawPath(basePath, glowPaint)
                    } else {
                        drawPath(
                            path = basePath,
                            color = heartColor.copy(alpha = 0.30f),
                            style = Stroke(
                                width = strokePx * 2.1f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                            ),
                        )
                    }
                    drawPath(
                        path = basePath,
                        color = heartColor,
                        style = Stroke(
                            width = strokePx,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )
                    canvas.restore()
                }
            }
        }
    }
}

@Composable
fun EdgeToEdgeDrawerHost(
    isOpen: Boolean,
    allowPreload: Boolean,
    onCloseDrawer: () -> Unit,
    onSelectDestination: (DrawerDestination) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current

    val drawerWidth = remember(configuration.screenWidthDp) {
        DrawerLayoutConfig.computeDrawerWidthDp(configuration.screenWidthDp.toFloat()).dp
    }
    val drawerWidthPx = with(density) { drawerWidth.toPx() }
    val drawerWidthPxInt = drawerWidthPx.roundToInt().coerceAtLeast(1)

    var artBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var fillBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(allowPreload, drawerWidthPxInt) {
        if (allowPreload) {
            val (decodedArt, decodedFill) = DrawerImagePreloader.decodeBitmaps(
                context = context,
                targetDrawerWidthPx = drawerWidthPxInt,
            )
            if (decodedArt != null) artBitmap = decodedArt
            if (decodedFill != null) fillBitmap = decodedFill
        }
    }

    val durationMs = AppMotion.durationMs(context, DrawerLayoutConfig.DRAWER_ANIMATION_DURATION_MS)
    val drawerProgress by animateFloatAsState(
        targetValue = if (isOpen) 1f else 0f,
        animationSpec = tween(
            durationMillis = durationMs,
            easing = DrawerLayoutConfig.DrawerEasing,
        ),
        label = "drawer_progress",
    )

    Box(modifier = modifier.fillMaxSize()) {
        content()

        if (isOpen || drawerProgress > 0.001f) {
            // 60% dark scrim behind drawer; tapping anywhere outside closes drawer.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = drawerProgress }
                    .background(DrawerLayoutConfig.DrawerScrimColor)
                    .pointerInput(isOpen) {
                        detectTapGestures {
                            if (isOpen) onCloseDrawer()
                        }
                    }
                    .testTag("drawer_scrim"),
            )

            // Edge-to-edge drawer container: starts at y = 0, spans full height, width = 83.3% screen.
            Layout(
                content = {
                    // Child 0: Original 784:1672 artwork box (never stretched) + percentage hotspots
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(DrawerLayoutConfig.DRAWER_IMAGE_ASPECT_RATIO),
                    ) {
                        val absorbModifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    // Swallow taps on non-button artwork (character/token card)
                                }
                            }
                        if (artBitmap != null) {
                            Image(
                                bitmap = artBitmap!!,
                                contentDescription = null,
                                contentScale = ContentScale.FillBounds,
                                modifier = absorbModifier,
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.drawer_baru),
                                contentDescription = null,
                                contentScale = ContentScale.FillBounds,
                                modifier = absorbModifier,
                            )
                        }

                        DrawerHotspotsOverlay(
                            enabled = isOpen,
                            onCloseDrawer = onCloseDrawer,
                            onSelectDestination = onSelectDestination,
                        )
                    }

                    // Child 1: Bottom fill strip + dark vertical gradient for screens taller than 9:16
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures { }
                            },
                    ) {
                        if (fillBitmap != null) {
                            Image(
                                bitmap = fillBitmap!!,
                                contentDescription = null,
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.drawer_isi_bawah),
                                contentDescription = null,
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0f to DrawerLayoutConfig.DrawerFillGradientTop,
                                        1f to DrawerLayoutConfig.DrawerFillGradientBottom,
                                    ),
                                ),
                        )
                    }
                },
                modifier = Modifier
                    .width(drawerWidth)
                    .fillMaxHeight()
                    .graphicsLayer {
                        translationX = -drawerWidthPx * (1f - drawerProgress)
                    }
                    .background(DrawerLayoutConfig.DrawerSheetBgColor)
                    .clipToBounds()
                    .testTag("neon_drawer_sheet"),
            ) { measurables, constraints ->
                val width = constraints.maxWidth
                val sheetHeight = constraints.maxHeight
                val artHeight = DrawerLayoutConfig.computeArtworkHeightPx(width)
                val artPlaceable = measurables[0].measure(
                    Constraints.fixed(width = width, height = artHeight),
                )
                val fillHeight = DrawerLayoutConfig.computeBottomFillHeightPx(sheetHeight, artHeight)
                val fillPlaceable = if (fillHeight > 0 && measurables.size > 1) {
                    measurables[1].measure(Constraints.fixed(width = width, height = fillHeight))
                } else {
                    null
                }
                layout(width, sheetHeight) {
                    artPlaceable.placeRelative(0, 0)
                    if (fillPlaceable != null) {
                        fillPlaceable.placeRelative(0, (artHeight - 1).coerceAtLeast(0))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DrawerHotspotsOverlay(
    enabled: Boolean,
    onCloseDrawer: () -> Unit,
    onSelectDestination: (DrawerDestination) -> Unit,
) {
    val hotspots = DrawerLayoutConfig.hotspots
    val whiteCapsuleRippleConfig = remember {
        RippleConfiguration(
            color = Color.White,
            rippleAlpha = RippleAlpha(
                draggedAlpha = 0.12f,
                focusedAlpha = 0.12f,
                hoveredAlpha = 0.12f,
                pressedAlpha = 0.12f,
            ),
        )
    }

    CompositionLocalProvider(LocalRippleConfiguration provides whiteCapsuleRippleConfig) {
        Layout(
            content = {
                hotspots.forEach { spot ->
                    val interactionSource = remember(spot.id) { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()
                    val pressBg by animateColorAsState(
                        targetValue = if (isPressed) DrawerLayoutConfig.HotspotPressHighlight else Color.Transparent,
                        animationSpec = tween(durationMillis = 90),
                        label = "hotspot_press_${spot.id}",
                    )
                    val shape = if (spot.isCircle) CircleShape else RoundedCornerShape(percent = 50)
                    Box(
                        modifier = Modifier
                            .clip(shape)
                            .background(pressBg)
                            .clickable(
                                enabled = enabled,
                                interactionSource = interactionSource,
                                indication = ripple(bounded = true, color = Color.White),
                                onClick = {
                                    if (spot.destination != null) {
                                        onSelectDestination(spot.destination)
                                    } else {
                                        onCloseDrawer()
                                    }
                                },
                            )
                            .semantics {
                                role = Role.Button
                                contentDescription = spot.label
                            }
                            .testTag(if (spot.isCircle) "drawer_close_button" else "drawer_item_${spot.id}"),
                    )
                }
            },
            modifier = Modifier.fillMaxSize(),
        ) { measurables, constraints ->
            val boxW = constraints.maxWidth.toFloat()
            val boxH = constraints.maxHeight.toFloat()
            val minCloseTouchPx = 48.dp.roundToPx()
            val measured = measurables.mapIndexed { index, measurable ->
                val spot = hotspots[index]
                val w = (boxW * spot.widthFraction).roundToInt().coerceAtLeast(1)
                val h = (boxH * spot.heightFraction).roundToInt().coerceAtLeast(1)
                val finalW = if (spot.isCircle) maxOf(w, minCloseTouchPx) else w
                val finalH = if (spot.isCircle) maxOf(h, minCloseTouchPx) else h
                Triple(measurable.measure(Constraints.fixed(finalW, finalH)), spot, Pair(finalW - w, finalH - h))
            }
            layout(constraints.maxWidth, constraints.maxHeight) {
                measured.forEach { (placeable, spot, extra) ->
                    val x = (boxW * spot.leftFraction).roundToInt() - (extra.first / 2)
                    val y = (boxH * spot.topFraction).roundToInt() - (extra.second / 2)
                    placeable.placeRelative(
                        x = x.coerceIn(0, (constraints.maxWidth - placeable.width).coerceAtLeast(0)),
                        y = y.coerceIn(0, (constraints.maxHeight - placeable.height).coerceAtLeast(0)),
                    )
                }
            }
        }
    }
}
