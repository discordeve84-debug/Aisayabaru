package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.agent.AgentProfile
import com.example.data.files.HermesFileCategory
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatRepository
import com.example.data.local.ChatSessionEntity
import com.example.data.local.MessageAttachmentBadge
import com.example.data.model.KafkaModelSheet
import com.example.data.personality.PersonalityTrait
import com.example.data.personality.SpeechStyle
import com.example.ui.PendingAttachmentUi
import com.example.ui.RouterStatus
import com.example.ui.components.DarkOutlinedPillButton
import com.example.ui.components.GothicAtmosphereBackdrop
import com.example.ui.components.HamburgerMenuButton
import com.example.ui.components.LiveConnectionIndicator
import com.example.ui.components.MagentaPillButton
import com.example.ui.components.WingOrnamentMode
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    modelName: String,
    kafkaExpressionId: String,
    personalityTrait: PersonalityTrait,
    speechStyle: SpeechStyle,
    routerStatus: RouterStatus,
    messages: List<ChatMessageEntity>,
    sessions: List<ChatSessionEntity>,
    activeSessionId: Long,
    inputText: String,
    pendingAttachments: List<PendingAttachmentUi>,
    isSending: Boolean,
    sendingStatusText: String,
    isWebSearchEnabled: Boolean,
    activeAgentDocumentId: String?,
    activeAgentName: String?,
    agents: List<AgentProfile>,
    agentsLoading: Boolean,
    agentsError: String?,
    agentsEmptyReason: String?,
    agentsSkippedTooLarge: List<String>,
    agentSearchQuery: String,
    hasHermesFolderConfigured: Boolean,
    isPreparingFile: Boolean,
    isDailyLimitExhausted: Boolean,
    onCheckStatus: () -> Unit,
    onMenuClick: () -> Unit,
    onOpenPersonality: () -> Unit,
    onNewChat: () -> Unit,
    onSelectSession: (Long) -> Unit,
    onDeleteSession: (Long) -> Unit,
    onInputChange: (String) -> Unit,
    onToggleWebSearch: () -> Unit,
    onOpenAgentPicker: () -> Unit,
    onAgentSearchChange: (String) -> Unit,
    onReloadAgents: () -> Unit,
    onSelectAgent: (AgentProfile?) -> Unit,
    onPickHermesFolder: () -> Unit,
    onOpenFilePicker: () -> Unit,
    onRemoveAttachment: (String) -> Unit,
    onSend: () -> Unit,
    onCancelSend: () -> Unit,
    onOpenSourceUrl: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val clipboard = LocalClipboardManager.current
    var showHistorySheet by remember { mutableStateOf(false) }
    var showAgentSheet by remember { mutableStateOf(false) }
    var showLimitConfirmDialog by remember { mutableStateOf(false) }
    val avatarRes = KafkaModelSheet.expressionDrawable(kafkaExpressionId)

    LaunchedEffect(messages.size, isSending) {
        val total = messages.size + if (isSending) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MagentaBg)
            .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars)),
    ) {
        GothicAtmosphereBackdrop(
            wingMode = WingOrnamentMode.SUBTLE_BOTH,
            modifier = Modifier.fillMaxSize(),
        )

        // Faded portrait watermark matching UI mockup middle panel
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.chat_latar),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 64.dp)
                    .alpha(0.36f),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MagentaBg.copy(alpha = 0.90f),
                                MagentaBg.copy(alpha = 0.25f),
                                MagentaBg.copy(alpha = 0.92f),
                            ),
                        ),
                    ),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.Center),
        ) {
            // Top Chat Header matching mockup
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                HamburgerMenuButton(
                    onClick = onMenuClick,
                    testTag = "chat_menu_button",
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenPersonality)
                        .testTag("chat_personality_button"),
                ) {
                    Image(
                        painter = painterResource(id = avatarRes),
                        contentDescription = "Avatar Kafka, buka Persona (${personalityTrait.displayName})",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(38.dp)
                            .align(Alignment.TopStart)
                            .clip(CircleShape)
                            .border(1.5.dp, MagentaPrimaryBright, CircleShape),
                    )
                    val traitIcon = personalityTrait.iconRes
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(24.dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(MagentaCard)
                            .border(
                                width = 1.dp,
                                color = if (traitIcon != null) MagentaPrimaryBright else MagentaBorder,
                                shape = CircleShape,
                            ),
                    ) {
                        if (traitIcon != null) {
                            Image(
                                painter = painterResource(id = traitIcon),
                                contentDescription = personalityTrait.displayName,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Persona Normal",
                                tint = MagentaTextMuted,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Chat",
                            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 20.sp),
                            color = MagentaText,
                        )
                        LiveConnectionIndicator(
                            status = routerStatus,
                            compact = true,
                            onClick = onCheckStatus,
                            testTag = "chat_status_indicator",
                        )
                    }
                    if (personalityTrait == PersonalityTrait.NORMAL) {
                        Text(
                            text = "${KafkaModelSheet.CHARACTER_NAME} • $modelName",
                            style = MaterialTheme.typography.bodySmall,
                            color = MagentaTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "${personalityTrait.displayName} • ${speechStyle.label}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MagentaAccentText,
                                maxLines = 1,
                                modifier = Modifier.testTag("chat_active_personality_label"),
                            )
                            Text(
                                text = " • $modelName",
                                style = MaterialTheme.typography.bodySmall,
                                color = MagentaTextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { showHistorySheet = true },
                    modifier = Modifier.testTag("chat_history_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = "Riwayat chat",
                        tint = MagentaAccentText,
                    )
                }

                // + Chat baru pill matching mockup
                Surface(
                    shape = CircleShape,
                    color = MagentaInputBg.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, MagentaOutlineButtonBorder),
                    modifier = Modifier
                        .height(38.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onNewChat)
                        .testTag("chat_new_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(MagentaPrimaryBright),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = MagentaText,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Chat baru",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MagentaText,
                        )
                    }
                }
            }

            // Messages List
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                if (messages.isEmpty() && !isSending) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 28.dp),
                    ) {
                        Image(
                            painter = painterResource(id = avatarRes),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .border(2.dp, MagentaPrimaryBright, CircleShape),
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Mulai percakapan baru",
                            style = MaterialTheme.typography.titleMedium,
                            color = MagentaText,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Ketik pesan di bawah atau lampirkan file dari Folder Hermes untuk dianalisis.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MagentaTextMuted,
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            when (msg.role) {
                                "user" -> UserChatBubble(message = msg)
                                "error" -> ErrorChatBubble(
                                    message = msg,
                                    avatarRes = avatarRes,
                                    onCopy = {
                                        clipboard.setText(AnnotatedString(msg.content))
                                        onShowMessage("Pesan error disalin")
                                    },
                                )
                                else -> AssistantChatBubble(
                                    message = msg,
                                    avatarRes = avatarRes,
                                    onOpenSourceUrl = onOpenSourceUrl,
                                    onCopy = {
                                        clipboard.setText(AnnotatedString(msg.content))
                                        onShowMessage("Teks disalin")
                                    },
                                )
                            }
                        }

                        if (isSending) {
                            item(key = "loading_indicator") {
                                AssistantLoadingBubble(
                                    avatarRes = avatarRes,
                                    statusText = sendingStatusText,
                                    onCancel = onCancelSend,
                                )
                            }
                        }
                    }
                }
            }

            // Pending Attachments + Web Search Toggle Chip Row + Unified Mockup Input Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                ) {
                    item(key = "web_search_chip") {
                        WebSearchToggleChip(
                            enabled = isWebSearchEnabled,
                            onClick = onToggleWebSearch,
                        )
                    }

                    item(key = "agent_chip") {
                        AgentSelectorChip(
                            activeAgentName = activeAgentName,
                            onClick = {
                                onOpenAgentPicker()
                                showAgentSheet = true
                            },
                        )
                    }

                    if (isPreparingFile) {
                        item(key = "preparing_file_chip") {
                            Surface(
                                shape = CircleShape,
                                color = MagentaCard,
                                border = BorderStroke(1.dp, MagentaBorder),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                ) {
                                    CircularProgressIndicator(
                                        color = MagentaAccentText,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Memproses file…",
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                            }
                        }
                    }

                    items(pendingAttachments, key = { it.file.documentId }) { att ->
                        PendingAttachmentChip(
                            item = att,
                            onRemove = { onRemoveAttachment(att.file.documentId) },
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    // + File pill matching mockup
                    Surface(
                        shape = CircleShape,
                        color = MagentaInputBg.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, MagentaOutlineButtonBorder),
                        modifier = Modifier
                            .height(50.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOpenFilePicker)
                            .testTag("chat_add_file_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = MagentaText,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "File",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                color = MagentaText,
                            )
                        }
                    }

                    // Unified Input Pill containing text field + Kirim pill matching mockup
                    val canSend = (inputText.isNotBlank() || pendingAttachments.isNotEmpty()) && !isSending
                    val sendGradient = if (canSend) {
                        Brush.verticalGradient(listOf(Color(0xFFF35B9D), MagentaPrimary, MagentaPrimaryDeep))
                    } else {
                        Brush.horizontalGradient(listOf(MagentaBorder, MagentaBorder))
                    }

                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = MagentaCard.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, MagentaBorder),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 5.dp, top = 4.dp, bottom = 4.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.CenterStart,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 8.dp),
                            ) {
                                if (inputText.isEmpty()) {
                                    Text(
                                        text = "Tulis pesan…",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MagentaTextMuted,
                                    )
                                }
                                BasicTextField(
                                    value = inputText,
                                    onValueChange = onInputChange,
                                    maxLines = 4,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = MagentaText),
                                    cursorBrush = SolidColor(MagentaPrimaryBright),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("chat_message_input"),
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                shape = CircleShape,
                                color = Color.Transparent,
                                modifier = Modifier
                                    .height(40.dp)
                                    .clip(CircleShape)
                                    .background(sendGradient)
                                    .clickable(enabled = canSend) {
                                        if (isDailyLimitExhausted) {
                                            showLimitConfirmDialog = true
                                        } else {
                                            onSend()
                                        }
                                    }
                                    .testTag("chat_send_button"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = "Kirim pesan",
                                        tint = if (canSend) MagentaText else MagentaTextMuted,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Kirim",
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                        color = if (canSend) MagentaText else MagentaTextMuted,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLimitConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLimitConfirmDialog = false },
            containerColor = MagentaCard,
            titleContentColor = MagentaText,
            textContentColor = MagentaText,
            title = {
                Text(
                    text = "Limit Harian Habis",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            },
            text = {
                Text(
                    text = "Limit harian habis. Tetap kirim?",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLimitConfirmDialog = false
                        onSend()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MagentaPrimaryBright),
                    modifier = Modifier.testTag("chat_limit_confirm_send"),
                ) {
                    Text("Tetap kirim")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLimitConfirmDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = MagentaTextMuted),
                    modifier = Modifier.testTag("chat_limit_cancel_send"),
                ) {
                    Text("Batal")
                }
            },
        )
    }

    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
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
                    text = "Riwayat Chat Lokal",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (sessions.isEmpty()) {
                    Text(
                        text = "Belum ada riwayat chat.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 16.dp),
                    )
                } else {
                    val formatter = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(sessions, key = { it.id }) { session ->
                            val isCurrent = session.id == activeSessionId
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isCurrent) MagentaBannerBg.copy(alpha = 0.5f) else MagentaInputBg,
                                border = BorderStroke(
                                    1.dp,
                                    if (isCurrent) MagentaPrimary else MagentaBorder,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        onSelectSession(session.id)
                                        showHistorySheet = false
                                    },
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = session.title,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${session.modelName} • ${formatter.format(Date(session.updatedAt))}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MagentaTextMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    IconButton(onClick = { onDeleteSession(session.id) }) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = "Hapus riwayat",
                                            tint = MagentaTextMuted,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAgentSheet) {
        AgentPickerBottomSheet(
            agents = agents,
            activeAgentDocumentId = activeAgentDocumentId,
            searchQuery = agentSearchQuery,
            isLoading = agentsLoading,
            errorMessage = agentsError,
            emptyReason = agentsEmptyReason,
            skippedTooLargeNames = agentsSkippedTooLarge,
            hasFolderConfigured = hasHermesFolderConfigured,
            onSearchChange = onAgentSearchChange,
            onReload = onReloadAgents,
            onSelectAgent = { selected ->
                onSelectAgent(selected)
                showAgentSheet = false
            },
            onPickFolderClick = {
                showAgentSheet = false
                onPickHermesFolder()
            },
            onDismiss = { showAgentSheet = false },
        )
    }
}

@Composable
private fun UserChatBubble(message: ChatMessageEntity) {
    val badges = remember(message.attachmentsJson) {
        ChatRepository.decodeAttachments(message.attachmentsJson)
    }

    Row(
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.weight(1f, fill = false),
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp, 18.dp, 6.dp, 18.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .widthIn(max = 270.dp)
                    .clip(RoundedCornerShape(18.dp, 18.dp, 6.dp, 18.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF9C1E57), MagentaPrimary),
                        ),
                    ),
            ) {
                SelectionContainer {
                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MagentaText,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }
            if (badges.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                badges.forEach { badge ->
                    AttachmentBadgePill(badge = badge)
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(MagentaCard)
                .border(1.dp, MagentaBorder, CircleShape),
        ) {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = null,
                tint = MagentaAccentText,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun AssistantChatBubble(
    message: ChatMessageEntity,
    avatarRes: Int,
    onOpenSourceUrl: (String) -> Unit,
    onCopy: () -> Unit,
) {
    val webSources = remember(message.attachmentsJson) {
        ChatRepository.decodeAttachments(message.attachmentsJson)
            .filter { it.type == ChatRepository.TYPE_WEB_SOURCE && !it.note.isNullOrBlank() }
    }

    Row(
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Image(
            painter = painterResource(id = avatarRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .border(1.dp, MagentaPrimaryBright, CircleShape),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(18.dp, 18.dp, 18.dp, 6.dp),
            color = MagentaCard.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, MagentaBorder),
            modifier = Modifier.widthIn(max = 288.dp),
        ) {
            Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 6.dp)) {
                SelectionContainer {
                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MagentaText,
                    )
                }
                if (webSources.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Sumber web:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MagentaAccentText,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        webSources.forEachIndexed { idx, source ->
                            val url = source.note.orEmpty()
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MagentaInputBg.copy(alpha = 0.92f),
                                border = BorderStroke(1.dp, MagentaBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onOpenSourceUrl(url) }
                                    .testTag("chat_web_source_${idx + 1}"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                ) {
                                    Text(
                                        text = "[${idx + 1}]",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MagentaPrimaryBright,
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = source.name.ifBlank { url },
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                            color = MagentaText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = url,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MagentaTextMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Outlined.OpenInNew,
                                        contentDescription = "Buka sumber di Chrome",
                                        tint = MagentaAccentText,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    TextButton(
                        onClick = onCopy,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = "Salin jawaban",
                            tint = MagentaAccentText,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Salin",
                            style = MaterialTheme.typography.labelSmall,
                            color = MagentaAccentText,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorChatBubble(
    message: ChatMessageEntity,
    avatarRes: Int,
    onCopy: () -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Image(
            painter = painterResource(id = avatarRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .border(1.dp, StatusError, CircleShape),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF331422),
            border = BorderStroke(1.dp, StatusError.copy(alpha = 0.7f)),
            modifier = Modifier.widthIn(max = 280.dp),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Error dari server",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = StatusError,
                )
                Spacer(modifier = Modifier.height(4.dp))
                SelectionContainer {
                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodySmall,
                        color = MagentaText,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    TextButton(
                        onClick = onCopy,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp),
                    ) {
                        Text(
                            text = "Salin",
                            style = MaterialTheme.typography.labelSmall,
                            color = MagentaAccentText,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AssistantLoadingBubble(
    avatarRes: Int,
    statusText: String,
    onCancel: () -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Image(
            painter = painterResource(id = avatarRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .border(1.dp, MagentaPrimaryBright, CircleShape),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MagentaCard,
            border = BorderStroke(1.dp, MagentaBorder),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                CircularProgressIndicator(
                    color = MagentaPrimaryBright,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = statusText.ifBlank { "Menunggu jawaban…" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MagentaText,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Surface(
                    shape = CircleShape,
                    color = MagentaInputBg,
                    border = BorderStroke(1.dp, MagentaOutlineButtonBorder),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onCancel)
                        .testTag("chat_cancel_button"),
                ) {
                    Text(
                        text = "Batal",
                        style = MaterialTheme.typography.labelMedium,
                        color = MagentaAccentText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun WebSearchToggleChip(
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = if (enabled) MagentaBannerBg.copy(alpha = 0.88f) else MagentaInputBg.copy(alpha = 0.92f),
        border = BorderStroke(
            width = if (enabled) 1.3.dp else 1.dp,
            color = if (enabled) MagentaPrimaryBright else MagentaBorder,
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("chat_web_toggle_chip"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Language,
                contentDescription = if (enabled) "Pencarian Web aktif" else "Pencarian Web nonaktif",
                tint = if (enabled) MagentaPrimaryBright else MagentaTextMuted,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Web",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (enabled) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (enabled) MagentaText else MagentaTextMuted,
            )
            if (enabled) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(MagentaPrimaryBright),
                )
            }
        }
    }
}

@Composable
private fun AgentSelectorChip(
    activeAgentName: String?,
    onClick: () -> Unit,
) {
    val hasActiveAgent = !activeAgentName.isNullOrBlank()
    Surface(
        shape = CircleShape,
        color = if (hasActiveAgent) MagentaBannerBg.copy(alpha = 0.88f) else MagentaInputBg.copy(alpha = 0.92f),
        border = BorderStroke(
            width = if (hasActiveAgent) 1.3.dp else 1.dp,
            color = if (hasActiveAgent) MagentaPrimaryBright else MagentaBorder,
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("chat_agent_chip"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Psychology,
                contentDescription = if (hasActiveAgent) "Agent aktif: $activeAgentName" else "Pilih Agent",
                tint = if (hasActiveAgent) MagentaPrimaryBright else MagentaTextMuted,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (hasActiveAgent) activeAgentName.orEmpty() else "Agent",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (hasActiveAgent) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (hasActiveAgent) MagentaText else MagentaTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 148.dp),
            )
            if (hasActiveAgent) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(MagentaPrimaryBright),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AgentPickerBottomSheet(
    agents: List<AgentProfile>,
    activeAgentDocumentId: String?,
    searchQuery: String,
    isLoading: Boolean,
    errorMessage: String?,
    emptyReason: String?,
    skippedTooLargeNames: List<String>,
    hasFolderConfigured: Boolean,
    onSearchChange: (String) -> Unit,
    onReload: () -> Unit,
    onSelectAgent: (AgentProfile?) -> Unit,
    onPickFolderClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val filteredAgents = remember(agents, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            agents
        } else {
            agents.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.description.contains(q, ignoreCase = true) ||
                    it.fileName.contains(q, ignoreCase = true)
            }
        }
    }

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
                    imageVector = Icons.Outlined.Psychology,
                    contentDescription = null,
                    tint = MagentaAccentText,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pilih Agent",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = "Baca file .md dari subfolder agents di Folder Hermes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MagentaTextMuted,
                    )
                }
                IconButton(
                    onClick = onReload,
                    modifier = Modifier.testTag("agent_reload_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Muat ulang daftar agent",
                        tint = MagentaAccentText,
                    )
                }
                IconButton(
                    onClick = onPickFolderClick,
                    modifier = Modifier.testTag("agent_header_pick_folder_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Folder,
                        contentDescription = "Pilih Folder Hermes",
                        tint = MagentaTextMuted,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Cari agent…", color = MagentaTextMuted) },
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
                    .testTag("agent_search_input"),
            )

            if (skippedTooLargeNames.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MagentaInputBg.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, MagentaBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Dilewati (> 60 KB): ${skippedTooLargeNames.joinToString(", ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MagentaAccentText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Option "Tanpa agent"
            val isNoneSelected = activeAgentDocumentId.isNullOrBlank()
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isNoneSelected) MagentaBannerBg.copy(alpha = 0.55f) else MagentaInputBg,
                border = BorderStroke(1.dp, if (isNoneSelected) MagentaPrimaryBright else MagentaBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelectAgent(null) }
                    .testTag("agent_none_option"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tanpa agent",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MagentaText,
                        )
                        Text(
                            text = "Gunakan mode chat standar tanpa instruksi keahlian khusus",
                            style = MaterialTheme.typography.labelSmall,
                            color = MagentaTextMuted,
                        )
                    }
                    if (isNoneSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Aktif",
                            tint = MagentaPrimaryBright,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp, max = 360.dp),
            ) {
                when {
                    isLoading -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                        ) {
                            CircularProgressIndicator(color = MagentaPrimaryBright)
                        }
                    }

                    !hasFolderConfigured || emptyReason != null -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp, horizontal = 8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FolderOpen,
                                contentDescription = null,
                                tint = MagentaAccentText,
                                modifier = Modifier.size(40.dp),
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = emptyReason
                                    ?: "Folder Hermes belum dipilih. Pilih folder yang berisi subfolder agents.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MagentaTextMuted,
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            MagentaPillButton(
                                text = "Pilih Folder Hermes",
                                onClick = onPickFolderClick,
                                icon = Icons.Outlined.FolderOpen,
                                testTag = "agent_pick_folder_button",
                            )
                        }
                    }

                    errorMessage != null -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                        ) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusError,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                DarkOutlinedPillButton(
                                    text = "Muat ulang",
                                    onClick = onReload,
                                    icon = Icons.Rounded.Refresh,
                                )
                                DarkOutlinedPillButton(
                                    text = "Pilih Folder",
                                    onClick = onPickFolderClick,
                                    icon = Icons.Outlined.FolderOpen,
                                )
                            }
                        }
                    }

                    filteredAgents.isEmpty() -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                        ) {
                            Text(
                                text = "Tidak ada agent yang cocok dengan \"$searchQuery\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MagentaTextMuted,
                            )
                        }
                    }

                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(filteredAgents, key = { it.documentId }) { agent ->
                                val selected = agent.documentId == activeAgentDocumentId
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) MagentaBannerBg.copy(alpha = 0.55f) else MagentaInputBg,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MagentaPrimaryBright else MagentaBorder,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onSelectAgent(agent) }
                                        .testTag("agent_list_item"),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = agent.name,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                ),
                                                color = MagentaText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            if (agent.description.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = agent.description,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MagentaTextMuted,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            } else {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = agent.fileName,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MagentaTextMuted,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                        if (selected) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Aktif",
                                                tint = MagentaPrimaryBright,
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
        }
    }
}

@Composable
private fun PendingAttachmentChip(
    item: PendingAttachmentUi,
    onRemove: () -> Unit,
) {
    val icon = when (item.file.category) {
        HermesFileCategory.IMAGE -> Icons.Outlined.Image
        HermesFileCategory.PDF -> Icons.Outlined.PictureAsPdf
        else -> Icons.Outlined.Description
    }
    Surface(
        shape = CircleShape,
        color = MagentaChipBg,
        border = BorderStroke(1.dp, MagentaOutlineButtonBorder),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MagentaAccentText,
                modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = item.file.name,
                style = MaterialTheme.typography.labelMedium,
                color = MagentaText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 160.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Hapus lampiran ${item.file.name}",
                tint = MagentaTextMuted,
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onRemove)
                    .padding(2.dp),
            )
        }
    }
}

@Composable
private fun AttachmentBadgePill(badge: MessageAttachmentBadge) {
    val icon = when (badge.type) {
        "image" -> Icons.Outlined.Image
        "pdf" -> Icons.Outlined.PictureAsPdf
        else -> Icons.Outlined.Description
    }
    Surface(
        shape = CircleShape,
        color = MagentaCard.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, MagentaBorder),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MagentaPrimaryBright,
                modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = badge.name,
                style = MaterialTheme.typography.labelMedium,
                color = MagentaText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
