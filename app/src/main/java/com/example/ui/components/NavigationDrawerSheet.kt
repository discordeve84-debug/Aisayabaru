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
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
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

data class HotspotBoundsPx(
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
)

object DrawerLayoutConfig {
    const val SOURCE_FULL_WIDTH_PX = 1080f
    const val SOURCE_ART_WIDTH_PX = 900f
    const val SOURCE_ART_HEIGHT_PX = 2400f
    const val DRAWER_WIDTH_FRACTION = SOURCE_ART_WIDTH_PX / SOURCE_FULL_WIDTH_PX // 0.8333333f (83.33%)
    const val DRAWER_IMAGE_ASPECT_RATIO = SOURCE_ART_WIDTH_PX / SOURCE_ART_HEIGHT_PX // 3:8 (0.375f)
    const val DRAWER_ANIMATION_DURATION_MS = 250
    val DrawerEasing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1.0f)

    val DrawerSheetBgColor = Color(0xFF12060F)
    val DrawerScrimColor = Color.Black.copy(alpha = 0.60f)
    val HotspotPressHighlight = Color.White.copy(alpha = 0.12f)
    val LoveButtonPink = Color(0xFFFF3FB8)

    val hotspots: List<DrawerHotspotSpec> = listOf(
        DrawerHotspotSpec(
            id = "close",
            label = "Tutup",
            leftFraction = 0.8712f,
            topFraction = 0.0382f,
            widthFraction = 0.1148f,
            heightFraction = 0.0430f,
            isCircle = true,
            destination = null,
        ),
        DrawerHotspotSpec(
            id = "home",
            label = DrawerDestination.HOME.label,
            leftFraction = 0.0383f,
            topFraction = 0.2920f,
            widthFraction = 0.9273f,
            heightFraction = 0.0530f,
            destination = DrawerDestination.HOME,
        ),
        DrawerHotspotSpec(
            id = "chat",
            label = DrawerDestination.CHAT.label,
            leftFraction = 0.0383f,
            topFraction = 0.3491f,
            widthFraction = 0.9273f,
            heightFraction = 0.0566f,
            destination = DrawerDestination.CHAT,
        ),
        DrawerHotspotSpec(
            id = "persona",
            label = DrawerDestination.PERSONALITY.label,
            leftFraction = 0.0383f,
            topFraction = 0.4107f,
            widthFraction = 0.9273f,
            heightFraction = 0.0538f,
            destination = DrawerDestination.PERSONALITY,
        ),
        DrawerHotspotSpec(
            id = "statistik",
            label = DrawerDestination.STATS.label,
            leftFraction = 0.0383f,
            topFraction = 0.4686f,
            widthFraction = 0.9273f,
            heightFraction = 0.0533f,
            destination = DrawerDestination.STATS,
        ),
        DrawerHotspotSpec(
            id = "security",
            label = DrawerDestination.SECURITY.label,
            leftFraction = 0.0383f,
            topFraction = 0.5274f,
            widthFraction = 0.9273f,
            heightFraction = 0.0542f,
            destination = DrawerDestination.SECURITY,
        ),
        DrawerHotspotSpec(
            id = "file",
            label = DrawerDestination.HERMES.label,
            leftFraction = 0.0383f,
            topFraction = 0.6220f,
            widthFraction = 0.9273f,
            heightFraction = 0.0562f,
            destination = DrawerDestination.HERMES,
        ),
        DrawerHotspotSpec(
            id = "router",
            label = DrawerDestination.DASHBOARD.label,
            leftFraction = 0.0383f,
            topFraction = 0.6837f,
            widthFraction = 0.9273f,
            heightFraction = 0.0495f,
            destination = DrawerDestination.DASHBOARD,
        ),
        DrawerHotspotSpec(
            id = "opencode",
            label = DrawerDestination.OPENCODE.label,
            leftFraction = 0.0383f,
            topFraction = 0.7387f,
            widthFraction = 0.9273f,
            heightFraction = 0.0495f,
            destination = DrawerDestination.OPENCODE,
        ),
        DrawerHotspotSpec(
            id = "pengaturan",
            label = DrawerDestination.SETTINGS.label,
            leftFraction = 0.0536f,
            topFraction = 0.8969f,
            widthFraction = 0.8865f,
            heightFraction = 0.0529f,
            destination = DrawerDestination.SETTINGS,
        ),
    )

    fun computeDrawerWidthDp(screenWidthDp: Float): Float =
        screenWidthDp.coerceAtLeast(1f) * DRAWER_WIDTH_FRACTION

    fun computeArtworkHeightPx(drawerWidthPx: Int): Int =
        (drawerWidthPx.coerceAtLeast(1) * (SOURCE_ART_HEIGHT_PX / SOURCE_ART_WIDTH_PX)).roundToInt()

    /**
     * Artwork aligns to BottomStart inside the full-height sheet:
     * - On 9:20 (e.g. 1080x2400): offset = 0 (exact fit, zero top or bottom gap)
     * - On shorter screens (e.g. 9:19.5): offset < 0 (clips slightly at very top, menus remain intact)
     * - On taller screens (> 9:20): offset > 0 (top gap filled with #12060F)
     */
    fun computeArtworkTopOffsetPx(sheetHeightPx: Int, artworkHeightPx: Int): Int =
        sheetHeightPx - artworkHeightPx

    fun computeTopFillHeightPx(sheetHeightPx: Int, artworkHeightPx: Int): Int =
        (sheetHeightPx - artworkHeightPx).coerceAtLeast(0)

    /**
     * Computes pixel bounds for each hotspot inside the artwork box, expanding touch height
     * symmetrically up to [minTouchPx] (48dp) without overlapping adjacent menu rows.
     */
    fun computeHotspotBoundsPx(
        boxWidthPx: Int,
        boxHeightPx: Int,
        minTouchPx: Int,
    ): List<HotspotBoundsPx> {
        val wF = boxWidthPx.toFloat()
        val hF = boxHeightPx.toFloat()
        val menuSpots = hotspots.filter { it.destination != null }.sortedBy { it.topFraction }
        return hotspots.map { spot ->
            val rawW = (wF * spot.widthFraction).roundToInt().coerceAtLeast(1)
            val rawH = (hF * spot.heightFraction).roundToInt().coerceAtLeast(1)
            val rawX = (wF * spot.leftFraction).roundToInt()
            val rawY = (hF * spot.topFraction).roundToInt()

            if (spot.isCircle) {
                val targetW = maxOf(rawW, minTouchPx).coerceAtMost(boxWidthPx)
                val targetH = maxOf(rawH, minTouchPx).coerceAtMost(boxHeightPx)
                val x = (rawX - (targetW - rawW) / 2).coerceIn(0, (boxWidthPx - targetW).coerceAtLeast(0))
                val y = (rawY - (targetH - rawH) / 2).coerceIn(0, (boxHeightPx - targetH).coerceAtLeast(0))
                HotspotBoundsPx(x = x, y = y, width = targetW, height = targetH)
            } else {
                val menuIndex = menuSpots.indexOf(spot)
                val minAllowedY = if (menuIndex > 0) {
                    val prev = menuSpots[menuIndex - 1]
                    val prevBottom = prev.topFraction + prev.heightFraction
                    (hF * ((prevBottom + spot.topFraction) * 0.5f)).roundToInt()
                } else {
                    0
                }
                val maxAllowedBottom = if (menuIndex in 0 until menuSpots.lastIndex) {
                    val next = menuSpots[menuIndex + 1]
                    val curBottom = spot.topFraction + spot.heightFraction
                    (hF * ((curBottom + next.topFraction) * 0.5f)).roundToInt()
                } else {
                    boxHeightPx
                }

                val needed = (minTouchPx - rawH).coerceAtLeast(0)
                val maxGrowUp = (rawY - minAllowedY).coerceAtLeast(0)
                val maxGrowDown = (maxAllowedBottom - (rawY + rawH)).coerceAtLeast(0)
                var growUp = minOf(needed / 2, maxGrowUp)
                var growDown = minOf(needed - growUp, maxGrowDown)
                if (growUp + growDown < needed) {
                    val extraUp = minOf(needed - growUp - growDown, (maxGrowUp - growUp).coerceAtLeast(0))
                    growUp += extraUp
                }
                val finalY = (rawY - growUp).coerceAtLeast(0)
                val finalH = (rawH + growUp + growDown).coerceAtMost(boxHeightPx - finalY)
                HotspotBoundsPx(
                    x = rawX.coerceIn(0, (boxWidthPx - rawW).coerceAtLeast(0)),
                    y = finalY,
                    width = rawW,
                    height = finalH,
                )
            }
        }
    }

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
        context.imageLoader.enqueue(
            ImageRequest.Builder(context)
                .data(R.drawable.drawer_baru_900x2400)
                .size(Size(safeWidth, artHeight))
                .dispatcher(Dispatchers.IO)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .build(),
        )
    }

    suspend fun decodeArtBitmap(
        context: Context,
        targetDrawerWidthPx: Int,
    ): ImageBitmap? = withContext(Dispatchers.IO) {
        val safeWidth = targetDrawerWidthPx.coerceIn(300, 1440)
        val artHeight = DrawerLayoutConfig.computeArtworkHeightPx(safeWidth)
        val request = ImageRequest.Builder(context)
            .data(R.drawable.drawer_baru_900x2400)
            .size(Size(safeWidth, artHeight))
            .dispatcher(Dispatchers.IO)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .build()
        (context.imageLoader.execute(request).drawable as? BitmapDrawable)?.bitmap?.asImageBitmap()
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

    LaunchedEffect(allowPreload, drawerWidthPxInt) {
        if (allowPreload) {
            val decodedArt = DrawerImagePreloader.decodeArtBitmap(
                context = context,
                targetDrawerWidthPx = drawerWidthPxInt,
            )
            if (decodedArt != null) artBitmap = decodedArt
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

            // Edge-to-edge drawer container: y = 0..bottom, width = 83.33% screen, artwork aligned BottomStart.
            Layout(
                content = {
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
                                painter = painterResource(id = R.drawable.drawer_baru_900x2400),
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
                val topOffsetY = DrawerLayoutConfig.computeArtworkTopOffsetPx(
                    sheetHeightPx = sheetHeight,
                    artworkHeightPx = artHeight,
                )
                layout(width, sheetHeight) {
                    artPlaceable.placeRelative(0, topOffsetY)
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
            val minTouchPx = 48.dp.roundToPx()
            val boundsList = DrawerLayoutConfig.computeHotspotBoundsPx(
                boxWidthPx = constraints.maxWidth,
                boxHeightPx = constraints.maxHeight,
                minTouchPx = minTouchPx,
            )
            val measured = measurables.mapIndexed { index, measurable ->
                val bounds = boundsList[index]
                measurable.measure(Constraints.fixed(bounds.width, bounds.height)) to bounds
            }
            layout(constraints.maxWidth, constraints.maxHeight) {
                measured.forEach { (placeable, bounds) ->
                    placeable.placeRelative(x = bounds.x, y = bounds.y)
                }
            }
        }
    }
}
