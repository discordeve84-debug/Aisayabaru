package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.files.HermesFileCategory
import com.example.data.files.HermesFileItem
import com.example.data.files.HermesFileRepository
import com.example.ui.FolderBreadcrumb
import com.example.ui.RouterStatus
import com.example.ui.theme.AppMotion
import com.example.ui.theme.MagentaAccentText
import com.example.ui.theme.MagentaBannerBg
import com.example.ui.theme.MagentaBg
import com.example.ui.theme.MagentaBorder
import com.example.ui.theme.MagentaCard
import com.example.ui.theme.MagentaChipBg
import com.example.ui.theme.MagentaInputBg
import com.example.ui.theme.MagentaOutlineButtonBorder
import com.example.ui.theme.MagentaPrimary
import com.example.ui.theme.MagentaPrimaryBright
import com.example.ui.theme.MagentaPrimaryDeep
import com.example.ui.theme.MagentaText
import com.example.ui.theme.MagentaTextMuted
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusWarning

enum class WingOrnamentMode {
    BOTH,
    SUBTLE_BOTH,
    TOP_RIGHT_ONLY,
}

@Composable
fun MagentaPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    testTag: String? = null,
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !isLoading) 0.975f else 1f,
        animationSpec = AppMotion.tweenSpec(context, AppMotion.PRESS_DURATION_MS),
        label = "magenta_pill_scale",
    )

    val gradient = if (enabled) {
        Brush.verticalGradient(
            colors = listOf(MagentaPrimaryBright, MagentaPrimary, MagentaPrimaryDeep),
        )
    } else {
        Brush.horizontalGradient(
            colors = listOf(MagentaBorder, MagentaBorder),
        )
    }

    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        interactionSource = interactionSource,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = MagentaText,
            disabledContentColor = MagentaTextMuted,
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .heightIn(min = 50.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(CircleShape)
            .background(gradient)
            .border(
                width = 1.2.dp,
                color = if (enabled) MagentaPrimaryBright.copy(alpha = 0.78f) else MagentaBorder,
                shape = CircleShape,
            )
            .let { if (testTag != null) it.testTag(testTag) else it },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = MagentaText,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
        }
    }
}

@Composable
fun DarkOutlinedPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    testTag: String? = null,
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.975f else 1f,
        animationSpec = AppMotion.tweenSpec(context, AppMotion.PRESS_DURATION_MS),
        label = "dark_outlined_pill_scale",
    )

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = CircleShape,
        border = BorderStroke(1.1.dp, MagentaOutlineButtonBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MagentaInputBg.copy(alpha = 0.92f),
            contentColor = MagentaText,
            disabledContentColor = MagentaTextMuted,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .let { if (testTag != null) it.testTag(testTag) else it },
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MagentaAccentText,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun GothicStarEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = this.size.minDimension / 2f

        // Outer neon pink halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(MagentaPrimaryBright.copy(alpha = 0.60f), Color.Transparent),
                center = Offset(cx, cy),
                radius = r,
            ),
            radius = r,
            center = Offset(cx, cy),
        )

        // Inner gothic ring
        drawCircle(
            color = MagentaPrimaryBright.copy(alpha = 0.85f),
            radius = r * 0.44f,
            center = Offset(cx, cy),
            style = Stroke(width = r * 0.08f),
        )

        // Diagonal star rays
        val diag = r * 0.56f
        val diagStar = Path().apply {
            moveTo(cx - diag, cy - diag)
            lineTo(cx, cy - r * 0.14f)
            lineTo(cx + diag, cy - diag)
            lineTo(cx + r * 0.14f, cy)
            lineTo(cx + diag, cy + diag)
            lineTo(cx, cy + r * 0.14f)
            lineTo(cx - diag, cy + diag)
            lineTo(cx - r * 0.14f, cy)
            close()
        }
        drawPath(diagStar, color = MagentaPrimary.copy(alpha = 0.8f))

        // Main 4-pointed gothic star
        val starPath = Path().apply {
            moveTo(cx, cy - r * 0.94f)
            lineTo(cx + r * 0.18f, cy - r * 0.18f)
            lineTo(cx + r * 0.94f, cy)
            lineTo(cx + r * 0.18f, cy + r * 0.18f)
            lineTo(cx, cy + r * 0.94f)
            lineTo(cx - r * 0.18f, cy + r * 0.18f)
            lineTo(cx - r * 0.94f, cy)
            lineTo(cx - r * 0.18f, cy - r * 0.18f)
            close()
        }
        drawPath(
            path = starPath,
            brush = Brush.verticalGradient(
                colors = listOf(MagentaText, MagentaPrimaryBright, MagentaPrimary),
            ),
        )
    }
}

@Composable
fun GothicAtmosphereBackdrop(
    modifier: Modifier = Modifier,
    wingMode: WingOrnamentMode = WingOrnamentMode.BOTH,
) {
    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    MagentaBg,
                    Color(0xFF1C0E1B),
                    MagentaBannerBg.copy(alpha = 0.36f),
                    MagentaBg,
                ),
            ),
        )

        // Top ambient magenta bloom
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(MagentaBannerBg.copy(alpha = 0.50f), Color.Transparent),
                center = Offset(size.width * 0.5f, size.height * 0.10f),
                radius = size.width * 0.80f,
            ),
            radius = size.width * 0.80f,
            center = Offset(size.width * 0.5f, size.height * 0.10f),
        )

        val wingAlpha = when (wingMode) {
            WingOrnamentMode.BOTH -> 0.55f
            WingOrnamentMode.SUBTLE_BOTH -> 0.32f
            WingOrnamentMode.TOP_RIGHT_ONLY -> 0.42f
        }
        val wingFill = MagentaBannerBg.copy(alpha = wingAlpha)
        val wingEdge = MagentaPrimaryBright.copy(alpha = wingAlpha * 0.45f)

        if (wingMode == WingOrnamentMode.BOTH || wingMode == WingOrnamentMode.SUBTLE_BOTH) {
            val leftWing = Path().apply {
                moveTo(0f, size.height * 0.03f)
                quadraticTo(size.width * 0.14f, size.height * 0.045f, size.width * 0.25f, size.height * 0.105f)
                quadraticTo(size.width * 0.18f, size.height * 0.095f, size.width * 0.17f, size.height * 0.145f)
                quadraticTo(size.width * 0.11f, size.height * 0.115f, size.width * 0.09f, size.height * 0.165f)
                quadraticTo(size.width * 0.045f, size.height * 0.125f, 0f, size.height * 0.155f)
                close()
            }
            drawPath(leftWing, color = wingFill)
            drawPath(leftWing, color = wingEdge, style = Stroke(width = 1.4f))
        }

        val rightWing = Path().apply {
            moveTo(size.width, size.height * 0.03f)
            quadraticTo(size.width * 0.86f, size.height * 0.045f, size.width * 0.75f, size.height * 0.105f)
            quadraticTo(size.width * 0.82f, size.height * 0.095f, size.width * 0.83f, size.height * 0.145f)
            quadraticTo(size.width * 0.89f, size.height * 0.115f, size.width * 0.91f, size.height * 0.165f)
            quadraticTo(size.width * 0.955f, size.height * 0.125f, size.width, size.height * 0.155f)
            close()
        }
        drawPath(rightWing, color = wingFill)
        drawPath(rightWing, color = wingEdge, style = Stroke(width = 1.4f))

        // Subtle starlight sparkles in upper backdrop
        val sparkles = listOf(
            Offset(size.width * 0.18f, size.height * 0.06f),
            Offset(size.width * 0.82f, size.height * 0.06f),
            Offset(size.width * 0.12f, size.height * 0.22f),
            Offset(size.width * 0.88f, size.height * 0.22f),
        )
        sparkles.forEach { pt ->
            drawCircle(
                color = MagentaPrimaryBright.copy(alpha = 0.35f),
                radius = 2.6f,
                center = pt,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HermesFilePickerSheet(
    files: List<HermesFileItem>,
    breadcrumbs: List<FolderBreadcrumb>,
    searchQuery: String,
    isLoading: Boolean,
    errorMessage: String?,
    hasFolderConfigured: Boolean,
    onSearchChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onBreadcrumbClick: (Int) -> Unit,
    onFileClick: (HermesFileItem) -> Unit,
    onPickFolderClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MagentaCard,
        contentColor = MagentaText,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Outlined.FolderOpen,
                    contentDescription = null,
                    tint = MagentaAccentText,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "File Folder Hermes",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = "Ketuk file untuk melampirkan ke Chat",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("hermes_refresh_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Muat ulang daftar file",
                        tint = MagentaAccentText,
                    )
                }
                IconButton(onClick = onPickFolderClick) {
                    Icon(
                        imageVector = Icons.Outlined.Folder,
                        contentDescription = "Ganti Folder Hermes",
                        tint = MagentaTextMuted,
                    )
                }
            }

            if (breadcrumbs.size > 1) {
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    itemsIndexed(breadcrumbs) { index, crumb ->
                        if (index > 0) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MagentaTextMuted,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (index == breadcrumbs.lastIndex) MagentaBannerBg else MagentaChipBg,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onBreadcrumbClick(index) },
                        ) {
                            Text(
                                text = crumb.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (index == breadcrumbs.lastIndex) MagentaText else MagentaAccentText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Cari nama file…", color = MagentaTextMuted) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MagentaTextMuted,
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Hapus pencarian",
                                tint = MagentaTextMuted,
                            )
                        }
                    }
                },
                singleLine = true,
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MagentaInputBg,
                    unfocusedContainerColor = MagentaInputBg,
                    focusedBorderColor = MagentaPrimary,
                    unfocusedBorderColor = MagentaBorder,
                    focusedTextColor = MagentaText,
                    unfocusedTextColor = MagentaText,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hermes_search_input"),
            )

            Spacer(modifier = Modifier.height(12.dp))

            val filtered = if (searchQuery.isBlank()) {
                files
            } else {
                files.filter { it.name.contains(searchQuery, ignoreCase = true) }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp, max = 380.dp),
            ) {
                when {
                    !hasFolderConfigured -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FolderOpen,
                                contentDescription = null,
                                tint = MagentaAccentText,
                                modifier = Modifier.size(44.dp),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Folder Hermes belum dipilih",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Pilih folder Hermes di penyimpanan internal Anda.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            MagentaPillButton(
                                text = "Pilih Folder Hermes",
                                onClick = onPickFolderClick,
                                icon = Icons.Outlined.FolderOpen,
                                testTag = "sheet_pick_hermes_button",
                            )
                        }
                    }

                    isLoading -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                        ) {
                            CircularProgressIndicator(color = MagentaPrimaryBright)
                        }
                    }

                    errorMessage != null -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                        ) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MagentaAccentText,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            DarkOutlinedPillButton(
                                text = "Pilih Ulang Folder",
                                onClick = onPickFolderClick,
                                icon = Icons.Outlined.FolderOpen,
                            )
                        }
                    }

                    filtered.isEmpty() -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                        ) {
                            Text(
                                text = if (searchQuery.isBlank()) {
                                    "Folder ini kosong"
                                } else {
                                    "Tidak ada file yang cocok dengan \"$searchQuery\""
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MagentaTextMuted,
                            )
                        }
                    }

                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(filtered, key = { it.documentId }) { item ->
                                HermesFileRow(item = item, onClick = { onFileClick(item) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HermesFileRow(
    item: HermesFileItem,
    onClick: () -> Unit,
) {
    val icon = when (item.category) {
        HermesFileCategory.FOLDER -> Icons.Outlined.Folder
        HermesFileCategory.TEXT -> Icons.Outlined.Description
        HermesFileCategory.IMAGE -> Icons.Outlined.Image
        HermesFileCategory.PDF -> Icons.Outlined.PictureAsPdf
        HermesFileCategory.UNSUPPORTED -> Icons.Outlined.InsertDriveFile
    }
    val typeLabel = when (item.category) {
        HermesFileCategory.FOLDER -> "Folder"
        HermesFileCategory.TEXT -> "Teks"
        HermesFileCategory.IMAGE -> "Gambar"
        HermesFileCategory.PDF -> "PDF"
        HermesFileCategory.UNSUPPORTED -> "Belum didukung"
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MagentaInputBg,
        border = BorderStroke(1.dp, MagentaBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("hermes_file_item"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (item.category == HermesFileCategory.UNSUPPORTED) {
                            MagentaBorder.copy(alpha = 0.5f)
                        } else {
                            MagentaBannerBg.copy(alpha = 0.7f)
                        },
                    ),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (item.category == HermesFileCategory.UNSUPPORTED) MagentaTextMuted else MagentaAccentText,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = if (item.category == HermesFileCategory.UNSUPPORTED) MagentaTextMuted else MagentaText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val meta = if (item.isDirectory) {
                    typeLabel
                } else {
                    "$typeLabel • ${HermesFileRepository.formatFileSize(item.sizeBytes)}"
                }
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelSmall,
                    color = MagentaTextMuted,
                )
            }
            if (item.isDirectory) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Buka folder",
                    tint = MagentaTextMuted,
                )
            }
        }
    }
}

@Composable
fun LiveConnectionIndicator(
    status: RouterStatus,
    compact: Boolean = false,
    onClick: (() -> Unit)? = null,
    testTag: String = "live_connection_indicator",
    modifier: Modifier = Modifier,
) {
    val targetColor = when (status) {
        is RouterStatus.Connected -> StatusGreen
        is RouterStatus.Starting -> StatusWarning
        RouterStatus.Checking -> MagentaPrimaryBright
        is RouterStatus.Disconnected -> StatusError
    }
    val animatedColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(durationMillis = 350),
        label = "status_dot_color",
    )

    val label = when {
        status is RouterStatus.Connected && compact -> "Aktif"
        status is RouterStatus.Connected -> "9Router terhubung"
        status is RouterStatus.Starting && compact -> "Menyalakan"
        status is RouterStatus.Starting -> "Menyalakan..."
        status is RouterStatus.Checking && compact -> "Cek…"
        status is RouterStatus.Checking -> "Memeriksa 9Router…"
        compact -> "Terputus"
        else -> "Tidak terhubung"
    }

    val isAnimated = status is RouterStatus.Connected ||
        status is RouterStatus.Starting ||
        status is RouterStatus.Checking

    val pulseTransition = rememberInfiniteTransition(label = "status_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )

    val borderColor by animateColorAsState(
        targetValue = when (status) {
            is RouterStatus.Connected -> StatusGreen.copy(alpha = 0.45f)
            is RouterStatus.Starting -> StatusWarning.copy(alpha = 0.55f)
            RouterStatus.Checking -> MagentaPrimaryBright.copy(alpha = 0.50f)
            is RouterStatus.Disconnected -> MagentaBorder
        },
        animationSpec = tween(durationMillis = 350),
        label = "status_border_color",
    )

    Surface(
        shape = CircleShape,
        color = MagentaInputBg.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .then(if (onClick != null) Modifier.minimumInteractiveComponentSize() else Modifier)
            .clip(CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .testTag(testTag),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(
                horizontal = if (compact) 10.dp else 16.dp,
                vertical = if (compact) 5.dp else 8.dp,
            ),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(if (compact) 12.dp else 14.dp),
            ) {
                if (isAnimated) {
                    Box(
                        modifier = Modifier
                            .size(if (compact) 12.dp else 14.dp)
                            .graphicsLayer { alpha = pulseAlpha * 0.38f }
                            .clip(CircleShape)
                            .background(animatedColor),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(if (compact) 7.dp else 9.dp)
                        .clip(CircleShape)
                        .background(animatedColor),
                )
            }
            Spacer(modifier = Modifier.width(if (compact) 6.dp else 8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = if (compact) 11.sp else 13.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = if (compact) animatedColor else MagentaText,
                maxLines = 1,
            )
        }
    }
}

