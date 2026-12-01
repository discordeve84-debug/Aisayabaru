package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.BuildConfig
import com.example.data.location.LocationHelper
import com.example.data.personality.PersonalityTrait
import com.example.data.settings.AppSettings
import com.example.data.settings.LocationMode
import com.example.ui.LocationUiState
import com.example.ui.RouterStatus
import com.example.ui.SettingsDraftState
import com.example.ui.components.DarkOutlinedPillButton
import com.example.ui.components.GothicAtmosphereBackdrop
import com.example.ui.components.HamburgerMenuButton
import com.example.ui.components.LiveConnectionIndicator
import com.example.ui.components.MagentaPillButton
import com.example.ui.components.TokenLimitBar
import com.example.ui.components.WingOrnamentMode
import com.example.ui.theme.MagentaAccentText
import com.example.ui.theme.MagentaBannerBg
import com.example.ui.theme.MagentaBg
import com.example.ui.theme.MagentaBorder
import com.example.ui.theme.MagentaCard
import com.example.ui.theme.MagentaInputBg
import com.example.ui.theme.MagentaOutlineButtonBorder
import com.example.ui.theme.MagentaPrimary
import com.example.ui.theme.MagentaPrimaryBright
import com.example.ui.theme.MagentaText
import com.example.ui.theme.MagentaTextMuted
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusGreen

private val SettingsFieldShape = RoundedCornerShape(14.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    draft: SettingsDraftState,
    todayUsedTokens: Long,
    routerStatus: RouterStatus,
    locationUiState: LocationUiState,
    isLocationPermissionGranted: (LocationMode) -> Boolean,
    onLocationSettingsVisible: () -> Unit,
    onSelectOffLocation: () -> Unit,
    onSelectGrantedLocationMode: (LocationMode) -> Unit,
    onLocationPermissionResult: (LocationMode, Map<String, Boolean>, Boolean) -> Unit,
    onRefreshLocationOnce: () -> Unit,
    onOpenAppSettingsForLocation: () -> Unit,
    onCheckStatus: () -> Unit,
    onMenuClick: () -> Unit,
    onDailyTokenLimitChange: (String) -> Unit,
    onOpenTokenStats: () -> Unit,
    onServerUrlChange: (String) -> Unit,
    onApiKeyChange: (String) -> Unit,
    onModelNameChange: (String) -> Unit,
    onFetchModels: () -> Unit,
    onSelectModel: (String) -> Unit,
    onDismissModelsSheet: () -> Unit,
    onPickHermesFolder: () -> Unit,
    onAutoStopOnCloseChange: (Boolean) -> Unit,
    onSaveAndTest: () -> Unit,
    onOpenDashboard: () -> Unit,
    onOpenOpenCodeWeb: () -> Unit,
    onOpenDebugLogs: () -> Unit,
    onOpenPersonality: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var apiKeyVisible by remember { mutableStateOf(false) }
    var pendingRationaleMode by rememberSaveable { mutableStateOf<LocationMode?>(null) }
    var pendingLauncherMode by rememberSaveable { mutableStateOf<LocationMode?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        val requested = pendingLauncherMode ?: LocationMode.APPROXIMATE
        pendingLauncherMode = null
        val activity = context as? Activity
        val anyGranted = grants.values.any { it } || isLocationPermissionGranted(LocationMode.APPROXIMATE)
        val permanentlyDenied = !anyGranted && activity != null &&
            LocationHelper.requiredPermissionsFor(requested).any { perm ->
                !ActivityCompat.shouldShowRequestPermissionRationale(activity, perm)
            }
        onLocationPermissionResult(requested, grants, permanentlyDenied)
    }

    LaunchedEffect(Unit) {
        onLocationSettingsVisible()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                onLocationSettingsVisible()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MagentaBg),
    ) {
        GothicAtmosphereBackdrop(
            wingMode = WingOrnamentMode.TOP_RIGHT_ONLY,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            // Header with hamburger menu
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                HamburgerMenuButton(
                    onClick = onMenuClick,
                    testTag = "settings_menu_button",
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Pengaturan",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MagentaText,
                    modifier = Modifier.weight(1f),
                )
                LiveConnectionIndicator(
                    status = routerStatus,
                    compact = true,
                    onClick = onCheckStatus,
                    testTag = "settings_status_indicator",
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bar limit token harian (bagian atas)
            TokenLimitBar(
                usedTokens = todayUsedTokens,
                dailyLimit = settings.dailyTokenLimit,
            )

            Spacer(modifier = Modifier.height(10.dp))

            SettingsLabel("Limit token per hari")
            Spacer(modifier = Modifier.height(6.dp))
            SettingsTextField(
                value = draft.dailyLimitInput,
                onValueChange = onDailyTokenLimitChange,
                placeholder = AppSettings.DEFAULT_DAILY_TOKEN_LIMIT.toString(),
                keyboardType = KeyboardType.Number,
                testTag = "settings_daily_limit_input",
            )

            Spacer(modifier = Modifier.height(10.dp))

            DarkOutlinedPillButton(
                text = "Statistik pemakaian",
                onClick = onOpenTokenStats,
                icon = Icons.Rounded.QueryStats,
                testTag = "settings_stats_button",
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Personality
            Surface(
                shape = SettingsFieldShape,
                color = MagentaCard.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, MagentaBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(SettingsFieldShape)
                    .clickable(onClick = onOpenPersonality)
                    .testTag("settings_personality_button"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    val activeTrait = settings.personalityTrait
                    val activeIcon = activeTrait.iconRes
                    if (activeIcon != null) {
                        Image(
                            painter = painterResource(id = activeIcon),
                            contentDescription = activeTrait.displayName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(36.dp),
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MagentaBannerBg.copy(alpha = 0.65f))
                                .border(1.dp, MagentaBorder, CircleShape),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MagentaAccentText,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Persona",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MagentaText,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val summary = if (activeTrait == PersonalityTrait.NORMAL) {
                            "Netral (tanpa sifat)"
                        } else {
                            "${activeTrait.displayName} • ${settings.personalitySpeechStyle.label}"
                        }
                        Text(
                            text = summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MagentaAccentText,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Buka menu Persona",
                        tint = MagentaTextMuted,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Alamat 9Router
            SettingsLabel("Alamat 9Router")
            Spacer(modifier = Modifier.height(6.dp))
            SettingsTextField(
                value = draft.serverUrl,
                onValueChange = onServerUrlChange,
                placeholder = AppSettings.DEFAULT_SERVER_URL,
                keyboardType = KeyboardType.Uri,
                testTag = "settings_url_input",
            )

            Spacer(modifier = Modifier.height(12.dp))

            // API key
            SettingsLabel("API key")
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = draft.apiKey,
                onValueChange = onApiKeyChange,
                placeholder = { Text("Masukkan API key 9Router", color = MagentaTextMuted) },
                singleLine = true,
                visualTransformation = if (apiKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { apiKeyVisible = !apiKeyVisible }) {
                        Icon(
                            imageVector = if (apiKeyVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (apiKeyVisible) "Sembunyikan API key" else "Tampilkan API key",
                            tint = MagentaTextMuted,
                        )
                    }
                },
                shape = SettingsFieldShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MagentaCard.copy(alpha = 0.92f),
                    unfocusedContainerColor = MagentaCard.copy(alpha = 0.92f),
                    focusedBorderColor = MagentaPrimary,
                    unfocusedBorderColor = MagentaBorder,
                    focusedTextColor = MagentaText,
                    unfocusedTextColor = MagentaText,
                    cursorColor = MagentaPrimaryBright,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_apikey_input"),
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Nama model + ambil daftar model
            SettingsLabel("Nama model")
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = draft.modelName,
                onValueChange = onModelNameChange,
                placeholder = { Text(AppSettings.DEFAULT_MODEL_NAME, color = MagentaTextMuted) },
                singleLine = true,
                trailingIcon = {
                    IconButton(
                        onClick = onFetchModels,
                        enabled = !draft.isFetchingModels,
                        modifier = Modifier.testTag("settings_fetch_models_button"),
                    ) {
                        if (draft.isFetchingModels) {
                            CircularProgressIndicator(
                                color = MagentaAccentText,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.CloudDownload,
                                contentDescription = "Ambil daftar model",
                                tint = MagentaAccentText,
                            )
                        }
                    }
                },
                shape = SettingsFieldShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MagentaCard.copy(alpha = 0.92f),
                    unfocusedContainerColor = MagentaCard.copy(alpha = 0.92f),
                    focusedBorderColor = MagentaPrimary,
                    unfocusedBorderColor = MagentaBorder,
                    focusedTextColor = MagentaText,
                    unfocusedTextColor = MagentaText,
                    cursorColor = MagentaPrimaryBright,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_model_input"),
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Folder Hermes
            SettingsLabel("Folder Hermes")
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    shape = SettingsFieldShape,
                    color = MagentaCard.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, MagentaBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier.padding(horizontal = 14.dp),
                    ) {
                        Text(
                            text = settings.hermesFolderLabel.ifBlank { "Belum dipilih" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (settings.hermesFolderLabel.isBlank()) MagentaTextMuted else MagentaText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                OutlinedButton(
                    onClick = onPickHermesFolder,
                    shape = SettingsFieldShape,
                    border = BorderStroke(1.dp, MagentaOutlineButtonBorder),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("settings_pick_hermes_button"),
                ) {
                    Text(
                        text = if (settings.hermesTreeUri.isNullOrBlank()) "Pilih" else "Ganti",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        color = MagentaText,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Opsi matikan 9Router saat keluar (hemat baterai & resource)
            Surface(
                shape = SettingsFieldShape,
                color = MagentaCard.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, MagentaBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(SettingsFieldShape)
                    .clickable { onAutoStopOnCloseChange(!settings.autoStopOnClose) },
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MagentaBannerBg.copy(alpha = 0.65f)),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PowerSettingsNew,
                            contentDescription = null,
                            tint = if (settings.autoStopOnClose) MagentaPrimaryBright else MagentaAccentText,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Matikan 9Router saat keluar",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MagentaText,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (settings.autoStopOnClose) {
                                "Server 9Router dimatikan otomatis saat aplikasi ditutup untuk menghemat baterai & RAM."
                            } else {
                                "Server tetap aktif di latar belakang dengan pembaruan status persisten di bar notifikasi."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MagentaTextMuted,
                        )
                    }
                    Switch(
                        checked = settings.autoStopOnClose,
                        onCheckedChange = onAutoStopOnCloseChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MagentaText,
                            checkedTrackColor = MagentaPrimary,
                            checkedBorderColor = MagentaPrimaryBright,
                            uncheckedThumbColor = MagentaTextMuted,
                            uncheckedTrackColor = MagentaInputBg,
                            uncheckedBorderColor = MagentaBorder,
                        ),
                        modifier = Modifier.testTag("settings_autostop_switch"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bagian Lokasi
            LocationSettingsSection(
                selectedMode = settings.locationMode,
                locationUiState = locationUiState,
                onSelectMode = { targetMode ->
                    when {
                        targetMode == LocationMode.OFF -> onSelectOffLocation()
                        isLocationPermissionGranted(targetMode) -> {
                            onSelectGrantedLocationMode(targetMode)
                        }
                        else -> {
                            pendingRationaleMode = targetMode
                        }
                    }
                },
                onCheckLocation = onRefreshLocationOnce,
                onOpenAppSettings = onOpenAppSettingsForLocation,
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Simpan & tes koneksi
            MagentaPillButton(
                text = "Simpan & tes koneksi",
                onClick = onSaveAndTest,
                icon = Icons.Rounded.Check,
                isLoading = draft.isTestingConnection,
                testTag = "settings_save_test_button",
                modifier = Modifier.fillMaxWidth(),
            )

            if (draft.testFeedback != null) {
                Spacer(modifier = Modifier.height(10.dp))
                val isOk = draft.testSuccess == true
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isOk) StatusGreen.copy(alpha = 0.12f) else StatusError.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, if (isOk) StatusGreen else StatusError),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = draft.testFeedback,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isOk) StatusGreen else MagentaText,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // WebView Shortcuts matching mockup
            DarkOutlinedPillButton(
                text = "Dashboard 9Router",
                onClick = onOpenDashboard,
                icon = Icons.Rounded.BarChart,
                testTag = "settings_dashboard_button",
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(10.dp))

            DarkOutlinedPillButton(
                text = "OpenCode Web",
                onClick = onOpenOpenCodeWeb,
                icon = Icons.Rounded.Code,
                testTag = "settings_opencode_button",
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(10.dp))

            DarkOutlinedPillButton(
                text = "Log Debug Termux",
                onClick = onOpenDebugLogs,
                icon = Icons.Rounded.Terminal,
                testTag = "settings_debug_button",
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Versi ${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.labelMedium,
                color = MagentaTextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .testTag("settings_version_text"),
            )
        }
    }

    if (draft.showModelsSheet) {
        ModalBottomSheet(
            onDismissRequest = onDismissModelsSheet,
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
                Text(
                    text = "Pilih Model 9Router",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${draft.fetchedModels.size} model tersedia",
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 360.dp),
                ) {
                    items(draft.fetchedModels) { model ->
                        val selected = model == draft.modelName
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MagentaBannerBg.copy(alpha = 0.55f) else MagentaInputBg,
                            border = BorderStroke(1.dp, if (selected) MagentaPrimary else MagentaBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectModel(model) },
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            ) {
                                Text(
                                    text = model,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MagentaText,
                                    modifier = Modifier.weight(1f),
                                )
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Aktif",
                                        tint = MagentaAccentText,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingRationaleMode?.let { modeToRequest ->
        AlertDialog(
            onDismissRequest = { pendingRationaleMode = null },
            containerColor = MagentaCard,
            titleContentColor = MagentaText,
            textContentColor = MagentaText,
            title = {
                Text(
                    text = "Izin lokasi",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            },
            text = {
                Text(
                    text = "Lokasi hanya dipakai di HP ini untuk mengetahui posisimu. Tidak dikirim ke mana pun.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MagentaText,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingRationaleMode = null
                        pendingLauncherMode = modeToRequest
                        locationPermissionLauncher.launch(
                            LocationHelper.requiredPermissionsFor(modeToRequest),
                        )
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MagentaPrimaryBright),
                    modifier = Modifier.testTag("location_rationale_confirm"),
                ) {
                    Text("Lanjutkan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingRationaleMode = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = MagentaTextMuted),
                    modifier = Modifier.testTag("location_rationale_cancel"),
                ) {
                    Text("Batal")
                }
            },
        )
    }
}

@Composable
private fun LocationSettingsSection(
    selectedMode: LocationMode,
    locationUiState: LocationUiState,
    onSelectMode: (LocationMode) -> Unit,
    onCheckLocation: () -> Unit,
    onOpenAppSettings: () -> Unit,
) {
    SettingsLabel("Lokasi")
    Spacer(modifier = Modifier.height(6.dp))
    Surface(
        shape = SettingsFieldShape,
        color = MagentaCard.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, MagentaBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_location_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
        ) {
            val options = listOf(
                LocationMode.OFF to "aplikasi tidak memakai lokasi dan tidak meminta izin.",
                LocationMode.APPROXIMATE to "sekitar kota. Lebih privat dan hemat baterai.",
                LocationMode.PRECISE to "titik yang tepat (memakai GPS). Lebih boros baterai.",
            )

            options.forEachIndexed { index, (mode, description) ->
                val isSelected = selectedMode == mode
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectMode(mode) }
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                        .testTag("settings_location_mode_${mode.id}"),
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { onSelectMode(mode) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = MagentaPrimaryBright,
                            unselectedColor = MagentaTextMuted,
                        ),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MagentaText,
                        )
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MagentaTextMuted,
                        )
                    }
                }
                if (index < options.lastIndex) {
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val statusText = when {
                selectedMode == LocationMode.OFF && locationUiState.isPermanentlyDenied ->
                    "Diblokir, buka pengaturan HP"
                selectedMode == LocationMode.OFF ->
                    "Belum diizinkan"
                else ->
                    "Aktif"
            }
            val statusColor = when {
                selectedMode == LocationMode.OFF && locationUiState.isPermanentlyDenied -> StatusError
                selectedMode == LocationMode.OFF -> MagentaTextMuted
                else -> StatusGreen
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = statusColor,
                    modifier = Modifier.testTag("settings_location_status_text"),
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            val placeLine = if (locationUiState.isFetching) {
                "Lokasi: mencari…"
            } else {
                "Lokasi: ${locationUiState.placeDisplay ?: "belum diketahui"}"
            }
            Text(
                text = placeLine,
                style = MaterialTheme.typography.bodySmall,
                color = MagentaText,
                modifier = Modifier.testTag("settings_location_place_text"),
            )

            val notice = locationUiState.noticeMessage
            if (!notice.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = notice,
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusError,
                    modifier = Modifier.testTag("settings_location_notice_text"),
                )
            }

            if (selectedMode == LocationMode.OFF && locationUiState.isPermanentlyDenied) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onOpenAppSettings,
                    shape = SettingsFieldShape,
                    border = BorderStroke(1.dp, MagentaOutlineButtonBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_location_open_app_settings_button"),
                ) {
                    Text(
                        text = "Buka pengaturan HP",
                        style = MaterialTheme.typography.labelLarge,
                        color = MagentaAccentText,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onCheckLocation,
                enabled = selectedMode != LocationMode.OFF && !locationUiState.isFetching,
                shape = SettingsFieldShape,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (selectedMode != LocationMode.OFF) {
                        MagentaOutlineButtonBorder
                    } else {
                        MagentaBorder.copy(alpha = 0.5f)
                    },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("settings_location_check_button"),
            ) {
                if (locationUiState.isFetching) {
                    CircularProgressIndicator(
                        color = MagentaAccentText,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = "Cek lokasi",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selectedMode != LocationMode.OFF) MagentaText else MagentaTextMuted,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Lokasi hanya dipakai di HP ini dan tidak dikirim ke mana pun.",
                style = MaterialTheme.typography.labelSmall,
                color = MagentaTextMuted,
            )
        }
    }
}

@Composable
private fun SettingsLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        ),
        color = MagentaTextMuted,
    )
}

@Composable
private fun SettingsTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    testTag: String? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = MagentaTextMuted) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = SettingsFieldShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MagentaCard.copy(alpha = 0.92f),
            unfocusedContainerColor = MagentaCard.copy(alpha = 0.92f),
            focusedBorderColor = MagentaPrimary,
            unfocusedBorderColor = MagentaBorder,
            focusedTextColor = MagentaText,
            unfocusedTextColor = MagentaText,
            cursorColor = MagentaPrimaryBright,
        ),
        modifier = modifier
            .fillMaxWidth()
            .let { if (testTag != null) it.testTag(testTag) else it },
    )
}
