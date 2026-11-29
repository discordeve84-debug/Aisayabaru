package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.files.HermesFileCategory
import com.example.data.files.HermesFileItem
import com.example.data.files.HermesFileRepository
import com.example.data.files.PrepareAttachmentOutcome
import com.example.data.files.PreparedAttachment
import com.example.data.local.AppDatabase
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatRepository
import com.example.data.local.ChatSessionEntity
import com.example.data.local.MessageAttachmentBadge
import com.example.data.network.NineRouterApiClient
import com.example.data.network.OutgoingChatMessage
import com.example.data.settings.AppSettings
import com.example.data.settings.HomeImageMode
import com.example.data.settings.SettingsRepository
import com.example.service.TermuxAiService
import com.example.service.TermuxServiceState
import com.example.termux.TermuxController
import com.example.termux.TermuxLogEntry
import com.example.termux.TermuxLogger
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed class RouterStatus {
    data object Checking : RouterStatus()
    data object Starting : RouterStatus()
    data class Connected(val modelCount: Int) : RouterStatus()
    data class Disconnected(val reason: String) : RouterStatus()
}

data class FolderBreadcrumb(
    val documentId: String?,
    val title: String,
)

data class PendingAttachmentUi(
    val file: HermesFileItem,
    val prepared: PreparedAttachment,
    val isAutoAttached: Boolean = false,
)

data class SettingsDraftState(
    val serverUrl: String = AppSettings.DEFAULT_SERVER_URL,
    val apiKey: String = "",
    val modelName: String = AppSettings.DEFAULT_MODEL_NAME,
    val isTestingConnection: Boolean = false,
    val isFetchingModels: Boolean = false,
    val fetchedModels: List<String> = emptyList(),
    val showModelsSheet: Boolean = false,
    val testFeedback: String? = null,
    val testSuccess: Boolean? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class AiSayaViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)
    private val chatRepository = ChatRepository(AppDatabase.getInstance(application).chatDao())
    private val hermesRepository = HermesFileRepository(application)
    private val apiClient = NineRouterApiClient()

    val settings: StateFlow<AppSettings> = settingsRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val sessions: StateFlow<List<ChatSessionEntity>> = chatRepository.sessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeSessionId = MutableStateFlow(-1L)
    val activeSessionId: StateFlow<Long> = _activeSessionId.asStateFlow()

    val messages: StateFlow<List<ChatMessageEntity>> = _activeSessionId
        .flatMapLatest { id ->
            if (id > 0L) chatRepository.observeMessages(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _routerStatus = MutableStateFlow<RouterStatus>(RouterStatus.Checking)
    val routerStatus: StateFlow<RouterStatus> = _routerStatus.asStateFlow()

    private val _chatInput = MutableStateFlow("")
    val chatInput: StateFlow<String> = _chatInput.asStateFlow()

    private val _pendingAttachments = MutableStateFlow<List<PendingAttachmentUi>>(emptyList())
    val pendingAttachments: StateFlow<List<PendingAttachmentUi>> = _pendingAttachments.asStateFlow()

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    private val _isPreparingFile = MutableStateFlow(false)
    val isPreparingFile: StateFlow<Boolean> = _isPreparingFile.asStateFlow()

    // Hermes picker state
    private val _hermesFiles = MutableStateFlow<List<HermesFileItem>>(emptyList())
    val hermesFiles: StateFlow<List<HermesFileItem>> = _hermesFiles.asStateFlow()

    private val _hermesLoading = MutableStateFlow(false)
    val hermesLoading: StateFlow<Boolean> = _hermesLoading.asStateFlow()

    private val _hermesError = MutableStateFlow<String?>(null)
    val hermesError: StateFlow<String?> = _hermesError.asStateFlow()

    private val _hermesSearch = MutableStateFlow("")
    val hermesSearch: StateFlow<String> = _hermesSearch.asStateFlow()

    private val _folderStack = MutableStateFlow<List<FolderBreadcrumb>>(
        listOf(FolderBreadcrumb(null, "Hermes")),
    )
    val folderStack: StateFlow<List<FolderBreadcrumb>> = _folderStack.asStateFlow()

    private val _settingsDraft = MutableStateFlow(SettingsDraftState())
    val settingsDraft: StateFlow<SettingsDraftState> = _settingsDraft.asStateFlow()

    private val _termuxPermissionDenied = MutableStateFlow(false)
    val termuxPermissionDenied: StateFlow<Boolean> = _termuxPermissionDenied.asStateFlow()

    private val _termuxErrorMessage = MutableStateFlow<String?>(null)
    val termuxErrorMessage: StateFlow<String?> = _termuxErrorMessage.asStateFlow()

    private val _isWatchdogActive = MutableStateFlow(false)
    val isWatchdogActive: StateFlow<Boolean> = _isWatchdogActive.asStateFlow()

    val termuxLogs: StateFlow<List<TermuxLogEntry>> = TermuxLogger.logs
    val isServiceRunning: StateFlow<Boolean> = TermuxServiceState.isRunning

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private var indexedFilesCache: List<HermesFileItem> = emptyList()
    private val dismissedAutoFileIds = mutableSetOf<String>()
    private val warnedUnsupportedAutoNames = mutableSetOf<String>()
    private var activeSendJob: Job? = null
    private var autoMatchJob: Job? = null
    private var statusPollingJob: Job? = null
    private var isAppInForeground: Boolean = true
    private var stoppedByUser: Boolean = false
    private var lastStartCommandAtMs: Long = 0L

    init {
        viewModelScope.launch {
            TermuxServiceState.stopEvents.collect {
                stoppedByUser = true
                statusPollingJob?.cancel()
                statusPollingJob = null
                _isWatchdogActive.value = false
                _routerStatus.value = RouterStatus.Disconnected("Layanan AI dimatikan")
            }
        }
        viewModelScope.launch {
            val initial = settingsRepository.settingsFlow.first()
            _settingsDraft.update {
                it.copy(
                    serverUrl = initial.serverUrl,
                    apiKey = initial.apiKey,
                    modelName = initial.modelName,
                )
            }
            val sessionId = if (initial.activeSessionId > 0L) {
                initial.activeSessionId
            } else {
                chatRepository.getOrCreateLatestSession(initial.modelName)
            }
            _activeSessionId.value = sessionId
            settingsRepository.saveActiveSessionId(sessionId)

            if (!initial.hermesTreeUri.isNullOrBlank()) {
                refreshHermesIndex(initial.hermesTreeUri)
            }
        }
    }

    fun onAppForegrounded() {
        val appContext = getApplication<Application>()
        isAppInForeground = true
        stoppedByUser = false
        _termuxPermissionDenied.value = false
        _termuxErrorMessage.value = null

        TermuxLogger.info("App", "Aplikasi di depan; menyalakan layanan 9Router via Termux.")
        when (val result = TermuxController.sendStartCommand(appContext)) {
            TermuxController.CommandResult.Sent -> {
                lastStartCommandAtMs = System.currentTimeMillis()
                TermuxAiService.start(appContext)
                startPeriodicWatchdog()
            }
            TermuxController.CommandResult.TermuxNotInstalled -> {
                onTermuxNotInstalled()
            }
            TermuxController.CommandResult.PermissionDenied -> {
                onRunCommandPermissionDenied()
            }
            is TermuxController.CommandResult.Failed -> {
                _termuxErrorMessage.value = result.message
                checkRouterStatus()
            }
        }
    }

    fun onAppBackgrounded() {
        isAppInForeground = false
        statusPollingJob?.cancel()
        statusPollingJob = null
        _isWatchdogActive.value = false
        TermuxLogger.info("App", "Aplikasi pindah ke latar belakang; layanan AI tetap aktif.")
    }

    fun onRunCommandPermissionDenied() {
        statusPollingJob?.cancel()
        statusPollingJob = null
        _isWatchdogActive.value = false
        _termuxPermissionDenied.value = true
        _termuxErrorMessage.value = null
        TermuxLogger.warn("Izin", "Menampilkan panduan Info Aplikasi karena RUN_COMMAND ditolak.")
        checkRouterStatus()
    }

    fun onTermuxNotInstalled() {
        statusPollingJob?.cancel()
        statusPollingJob = null
        _isWatchdogActive.value = false
        _termuxPermissionDenied.value = false
        _termuxErrorMessage.value = "Termux (com.termux) belum terpasang di perangkat"
        checkRouterStatus()
    }

    fun clearTermuxLogs() {
        TermuxLogger.clear()
        TermuxLogger.info("Debug", "Log debug dibersihkan.")
    }

    fun triggerManualRestart() {
        val appContext = getApplication<Application>()
        stoppedByUser = false
        if (!TermuxController.isTermuxInstalled(appContext)) {
            onTermuxNotInstalled()
            return
        }
        if (!TermuxController.hasRunCommandPermission(appContext)) {
            onRunCommandPermissionDenied()
            return
        }
        TermuxLogger.info("Debug", "Restart manual dipicu dari layar Debug.")
        onAppForegrounded()
    }

    private fun startPeriodicWatchdog() {
        statusPollingJob?.cancel()
        val appContext = getApplication<Application>()
        _isWatchdogActive.value = true

        statusPollingJob = viewModelScope.launch {
            try {
                while (isActive && isAppInForeground && !stoppedByUser) {
                    val current = settings.value
                    val previousStatus = _routerStatus.value
                    val result = apiClient.fetchModels(current.serverUrl, current.apiKey)

                    if (result.isSuccess) {
                        val models = result.getOrDefault(emptyList())
                        if (previousStatus !is RouterStatus.Connected) {
                            TermuxLogger.success(
                                "9Router",
                                "Terhubung ke 9Router (${models.size} model tersedia).",
                            )
                        }
                        _routerStatus.value = RouterStatus.Connected(models.size)

                        if (
                            TermuxController.isTermuxInstalled(appContext) &&
                            TermuxController.hasRunCommandPermission(appContext) &&
                            !TermuxServiceState.isRunning.value
                        ) {
                            TermuxLogger.warn(
                                "Watchdog",
                                "Foreground service terdeteksi berhenti saat aplikasi terbuka; memulai ulang.",
                            )
                            TermuxAiService.start(appContext)
                        }
                        delay(15_000L)
                    } else {
                        val errReason = result.exceptionOrNull()?.message ?: "Tidak ada respons"
                        val now = System.currentTimeMillis()
                        if (previousStatus is RouterStatus.Connected) {
                            TermuxLogger.error(
                                "Watchdog",
                                "Server 9Router tiba-tiba mati ($errReason) saat aplikasi terbuka.",
                            )
                        }

                        val cooldownElapsed = (now - lastStartCommandAtMs) >= 15_000L
                        val shouldRestart = (previousStatus is RouterStatus.Connected || cooldownElapsed) &&
                            TermuxController.isTermuxInstalled(appContext) &&
                            TermuxController.hasRunCommandPermission(appContext)

                        if (shouldRestart && (previousStatus is RouterStatus.Connected || !TermuxServiceState.isRunning.value || cooldownElapsed)) {
                            if (previousStatus is RouterStatus.Connected) {
                                TermuxLogger.info(
                                    "Watchdog",
                                    "Melakukan restart otomatis Termux AI (perintah 2) dan foreground service.",
                                )
                            } else {
                                TermuxLogger.info(
                                    "Watchdog",
                                    "9Router belum merespons ($errReason); mengirim ulang perintah menyalakan (2).",
                                )
                            }
                            lastStartCommandAtMs = now
                            TermuxAiService.start(appContext)
                            TermuxController.sendStartCommand(appContext)
                        } else {
                            TermuxLogger.info(
                                "9Router",
                                "Menunggu 9Router siap ($errReason); cek ulang dalam 5 detik.",
                            )
                        }

                        _routerStatus.value = RouterStatus.Starting
                        delay(5_000L)
                    }
                }
            } finally {
                _isWatchdogActive.value = false
            }
        }
    }

    fun checkRouterStatus(
        customUrl: String? = null,
        customKey: String? = null,
    ) {
        viewModelScope.launch {
            val current = settings.value
            val url = customUrl ?: current.serverUrl
            val key = customKey ?: current.apiKey
            val wasPolling = statusPollingJob?.isActive == true
            if (!wasPolling) {
                _routerStatus.value = RouterStatus.Checking
            }
            val result = apiClient.fetchModels(url, key)
            result.fold(
                onSuccess = { models ->
                    TermuxLogger.success("9Router", "Cek manual berhasil (${models.size} model).")
                    _routerStatus.value = RouterStatus.Connected(models.size)
                },
                onFailure = { err ->
                    val msg = err.message ?: "Tidak dapat terhubung ke 9Router"
                    TermuxLogger.warn("9Router", "Cek manual gagal: $msg")
                    if (!wasPolling) {
                        _routerStatus.value = RouterStatus.Disconnected(msg)
                    }
                },
            )
        }
    }

    fun refreshHermesIndex(treeUriString: String? = settings.value.hermesTreeUri) {
        if (treeUriString.isNullOrBlank()) {
            indexedFilesCache = emptyList()
            return
        }
        viewModelScope.launch {
            indexedFilesCache = hermesRepository.indexAllReadableFiles(treeUriString)
        }
    }

    fun openHermesFolderListing() {
        val label = settings.value.hermesFolderLabel.ifBlank { "Hermes" }
        _folderStack.value = listOf(FolderBreadcrumb(null, label))
        _hermesSearch.value = ""
        reloadCurrentHermesDirectory()
    }

    fun reloadCurrentHermesDirectory() {
        val treeUri = settings.value.hermesTreeUri
        if (treeUri.isNullOrBlank()) {
            _hermesFiles.value = emptyList()
            _hermesError.value = "Folder Hermes belum dipilih. Pilih folder di Pengaturan atau tekan Pilih Folder."
            return
        }
        val currentFolder = _folderStack.value.lastOrNull()?.documentId
        viewModelScope.launch {
            _hermesLoading.value = true
            _hermesError.value = null
            val res = hermesRepository.listChildren(treeUri, currentFolder)
            res.fold(
                onSuccess = { list ->
                    _hermesFiles.value = list
                    if (currentFolder == null) {
                        // Also refresh flat index in background for auto-mentions
                        indexedFilesCache = hermesRepository.indexAllReadableFiles(treeUri)
                    }
                },
                onFailure = { err ->
                    _hermesFiles.value = emptyList()
                    _hermesError.value = err.message ?: "Gagal membaca Folder Hermes"
                },
            )
            _hermesLoading.value = false
        }
    }

    fun enterSubfolder(folder: HermesFileItem) {
        _folderStack.update { it + FolderBreadcrumb(folder.documentId, folder.name) }
        _hermesSearch.value = ""
        reloadCurrentHermesDirectory()
    }

    fun navigateBreadcrumb(index: Int) {
        _folderStack.update { stack ->
            if (index in stack.indices) stack.take(index + 1) else stack
        }
        _hermesSearch.value = ""
        reloadCurrentHermesDirectory()
    }

    fun updateHermesSearch(query: String) {
        _hermesSearch.value = query
    }

    fun onHermesFolderSelected(uri: Uri) {
        val label = HermesFileRepository.extractFolderLabel(uri)
        viewModelScope.launch {
            settingsRepository.saveHermesFolder(uri.toString(), label)
            _folderStack.value = listOf(FolderBreadcrumb(null, label))
            reloadCurrentHermesDirectory()
            refreshHermesIndex(uri.toString())
            _snackbarEvents.tryEmit("Folder Hermes dipilih: $label")
        }
    }

    fun attachHermesFile(item: HermesFileItem, onAttached: (() -> Unit)? = null) {
        if (item.isDirectory) {
            enterSubfolder(item)
            return
        }
        if (item.category == HermesFileCategory.UNSUPPORTED) {
            _snackbarEvents.tryEmit("Jenis file belum didukung")
            return
        }
        if (_pendingAttachments.value.any { it.file.documentId == item.documentId }) {
            onAttached?.invoke()
            return
        }
        viewModelScope.launch {
            _isPreparingFile.value = true
            when (val outcome = hermesRepository.prepareAttachment(item)) {
                is PrepareAttachmentOutcome.Success -> {
                    _pendingAttachments.update { list ->
                        if (list.any { it.file.documentId == item.documentId }) list
                        else list + PendingAttachmentUi(item, outcome.attachment, isAutoAttached = false)
                    }
                    outcome.attachment.notice?.let { _snackbarEvents.tryEmit(it) }
                    onAttached?.invoke()
                }
                is PrepareAttachmentOutcome.Unsupported -> {
                    _snackbarEvents.tryEmit(outcome.message)
                }
                is PrepareAttachmentOutcome.Error -> {
                    _snackbarEvents.tryEmit(outcome.message)
                }
            }
            _isPreparingFile.value = false
        }
    }

    fun removePendingAttachment(documentId: String) {
        val removed = _pendingAttachments.value.firstOrNull { it.file.documentId == documentId }
        if (removed?.isAutoAttached == true) {
            dismissedAutoFileIds.add(documentId)
        }
        _pendingAttachments.update { list -> list.filterNot { it.file.documentId == documentId } }
    }

    fun updateChatInput(newText: String) {
        _chatInput.value = newText
        if (newText.isBlank()) {
            dismissedAutoFileIds.clear()
            warnedUnsupportedAutoNames.clear()
        }
        scheduleAutoAttachCheck(newText)
    }

    private fun scheduleAutoAttachCheck(text: String) {
        val treeUri = settings.value.hermesTreeUri
        if (treeUri.isNullOrBlank() || text.isBlank()) return

        autoMatchJob?.cancel()
        autoMatchJob = viewModelScope.launch {
            if (indexedFilesCache.isEmpty()) {
                indexedFilesCache = hermesRepository.indexAllReadableFiles(treeUri)
            }
            detectAndAttachMentionedFiles(text)
        }
    }

    private suspend fun detectAndAttachMentionedFiles(text: String) {
        if (indexedFilesCache.isEmpty() || text.isBlank()) return
        val candidates = indexedFilesCache
            .filter { !it.isDirectory }
            .sortedByDescending { it.name.length }

        for (file in candidates) {
            if (file.documentId in dismissedAutoFileIds) continue
            if (_pendingAttachments.value.any { it.file.documentId == file.documentId }) continue

            val pattern = Regex(
                "(?<![A-Za-z0-9_.-])${Regex.escape(file.name)}(?![A-Za-z0-9_.-])",
                RegexOption.IGNORE_CASE,
            )
            if (pattern.containsMatchIn(text)) {
                if (file.category == HermesFileCategory.UNSUPPORTED) {
                    if (warnedUnsupportedAutoNames.add(file.name.lowercase())) {
                        _snackbarEvents.tryEmit("${file.name}: Jenis file belum didukung")
                    }
                    continue
                }
                when (val outcome = hermesRepository.prepareAttachment(file)) {
                    is PrepareAttachmentOutcome.Success -> {
                        _pendingAttachments.update { current ->
                            if (current.any { it.file.documentId == file.documentId }) current
                            else current + PendingAttachmentUi(file, outcome.attachment, isAutoAttached = true)
                        }
                        outcome.attachment.notice?.let { _snackbarEvents.tryEmit(it) }
                    }
                    is PrepareAttachmentOutcome.Unsupported -> {
                        if (warnedUnsupportedAutoNames.add(file.name.lowercase())) {
                            _snackbarEvents.tryEmit(outcome.message)
                        }
                    }
                    is PrepareAttachmentOutcome.Error -> {
                        _snackbarEvents.tryEmit(outcome.message)
                    }
                }
            }
        }
    }

    fun sendMessage() {
        val rawText = _chatInput.value.trim()
        val currentAttachments = _pendingAttachments.value
        if (rawText.isBlank() && currentAttachments.isEmpty()) return
        if (_isSending.value) return

        activeSendJob = viewModelScope.launch {
            _isSending.value = true
            try {
                // Ensure any mentioned file in the message is attached before sending
                val treeUri = settings.value.hermesTreeUri
                if (!treeUri.isNullOrBlank() && rawText.isNotBlank()) {
                    if (indexedFilesCache.isEmpty()) {
                        indexedFilesCache = hermesRepository.indexAllReadableFiles(treeUri)
                    }
                    detectAndAttachMentionedFiles(rawText)
                }

                val finalAttachments = _pendingAttachments.value
                val currentSettings = settings.value
                var sessionId = _activeSessionId.value
                if (sessionId <= 0L) {
                    sessionId = chatRepository.createSession(modelName = currentSettings.modelName)
                    _activeSessionId.value = sessionId
                    settingsRepository.saveActiveSessionId(sessionId)
                }

                val existingMessages = chatRepository.getMessagesForSession(sessionId)
                val isFirstUserMessage = existingMessages.none { it.role == "user" }

                val badges = finalAttachments.map { att ->
                    val type = when (att.file.category) {
                        HermesFileCategory.IMAGE -> "image"
                        HermesFileCategory.PDF -> "pdf"
                        else -> "text"
                    }
                    MessageAttachmentBadge(
                        name = att.file.name,
                        type = type,
                        note = att.prepared.notice,
                    )
                }

                val displayUserText = rawText.ifBlank {
                    "Mengirim ${finalAttachments.size} lampiran"
                }

                // Clear input and pending chips immediately once accepted
                _chatInput.value = ""
                _pendingAttachments.value = emptyList()
                dismissedAutoFileIds.clear()
                warnedUnsupportedAutoNames.clear()

                chatRepository.addMessage(
                    sessionId = sessionId,
                    role = "user",
                    content = displayUserText,
                    attachments = badges,
                    modelName = currentSettings.modelName,
                    updateTitleIfFirst = isFirstUserMessage,
                )

                // Build OpenAI message history (exclude previous error bubbles)
                val historyOutgoing = existingMessages
                    .filter { it.role == "user" || it.role == "assistant" }
                    .map { entity ->
                        OutgoingChatMessage(role = entity.role, text = entity.content)
                    }
                val outgoingMessages = historyOutgoing + OutgoingChatMessage(
                    role = "user",
                    text = rawText,
                    attachments = finalAttachments.map { it.prepared },
                )

                val result = apiClient.sendChatCompletion(
                    baseUrl = currentSettings.serverUrl,
                    apiKey = currentSettings.apiKey,
                    model = currentSettings.modelName,
                    messages = outgoingMessages,
                )

                result.fold(
                    onSuccess = { reply ->
                        chatRepository.addMessage(
                            sessionId = sessionId,
                            role = "assistant",
                            content = reply.trim(),
                            modelName = currentSettings.modelName,
                        )
                    },
                    onFailure = { error ->
                        if (error is NineRouterApiClient.CancellationSignalException) {
                            _snackbarEvents.tryEmit("Pengiriman dibatalkan")
                        } else {
                            val errMsg = error.message ?: "Gagal mendapat jawaban dari server"
                            chatRepository.addMessage(
                                sessionId = sessionId,
                                role = "error",
                                content = errMsg,
                                modelName = currentSettings.modelName,
                            )
                        }
                    },
                )
            } finally {
                _isSending.value = false
                activeSendJob = null
            }
        }
    }

    fun cancelSending() {
        apiClient.cancelActiveChat()
        activeSendJob?.cancel()
        activeSendJob = null
        _isSending.value = false
    }

    fun startNewChat() {
        if (_isSending.value) cancelSending()
        viewModelScope.launch {
            val newId = chatRepository.createSession(modelName = settings.value.modelName)
            _activeSessionId.value = newId
            settingsRepository.saveActiveSessionId(newId)
            _pendingAttachments.value = emptyList()
            _chatInput.value = ""
        }
    }

    fun selectSession(sessionId: Long) {
        if (_isSending.value) cancelSending()
        viewModelScope.launch {
            _activeSessionId.value = sessionId
            settingsRepository.saveActiveSessionId(sessionId)
            _pendingAttachments.value = emptyList()
        }
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            chatRepository.deleteSession(sessionId)
            if (_activeSessionId.value == sessionId) {
                val nextId = chatRepository.getOrCreateLatestSession(settings.value.modelName)
                _activeSessionId.value = nextId
                settingsRepository.saveActiveSessionId(nextId)
            }
        }
    }

    // Settings actions
    fun syncSettingsDraftFromStored() {
        val current = settings.value
        _settingsDraft.update {
            it.copy(
                serverUrl = current.serverUrl,
                apiKey = current.apiKey,
                modelName = current.modelName,
                testFeedback = null,
                testSuccess = null,
            )
        }
    }

    fun updateDraftServerUrl(value: String) {
        _settingsDraft.update { it.copy(serverUrl = value, testFeedback = null) }
    }

    fun updateDraftApiKey(value: String) {
        _settingsDraft.update { it.copy(apiKey = value, testFeedback = null) }
    }

    fun updateDraftModelName(value: String) {
        _settingsDraft.update { it.copy(modelName = value, testFeedback = null) }
    }

    fun fetchModelsForSettings() {
        val draft = _settingsDraft.value
        viewModelScope.launch {
            _settingsDraft.update { it.copy(isFetchingModels = true, testFeedback = null) }
            val result = apiClient.fetchModels(draft.serverUrl, draft.apiKey)
            result.fold(
                onSuccess = { models ->
                    if (models.isEmpty()) {
                        _settingsDraft.update {
                            it.copy(
                                isFetchingModels = false,
                                testSuccess = false,
                                testFeedback = "Server terhubung, tetapi daftar model kosong.",
                            )
                        }
                    } else {
                        _settingsDraft.update {
                            it.copy(
                                isFetchingModels = false,
                                fetchedModels = models,
                                showModelsSheet = true,
                            )
                        }
                    }
                },
                onFailure = { err ->
                    _settingsDraft.update {
                        it.copy(
                            isFetchingModels = false,
                            testSuccess = false,
                            testFeedback = err.message ?: "Gagal mengambil daftar model",
                        )
                    }
                },
            )
        }
    }

    fun dismissModelsSheet() {
        _settingsDraft.update { it.copy(showModelsSheet = false) }
    }

    fun selectModelFromSheet(model: String) {
        _settingsDraft.update { it.copy(modelName = model, showModelsSheet = false) }
        viewModelScope.launch {
            settingsRepository.saveModelName(model)
        }
    }

    fun saveAndTestSettings() {
        val draft = _settingsDraft.value
        viewModelScope.launch {
            _settingsDraft.update { it.copy(isTestingConnection = true, testFeedback = null) }
            settingsRepository.saveConnectionSettings(
                serverUrl = draft.serverUrl,
                apiKey = draft.apiKey,
                modelName = draft.modelName,
            )

            val result = apiClient.fetchModels(draft.serverUrl, draft.apiKey)
            result.fold(
                onSuccess = { models ->
                    _routerStatus.value = RouterStatus.Connected(models.size)
                    _settingsDraft.update {
                        it.copy(
                            isTestingConnection = false,
                            fetchedModels = models,
                            testSuccess = true,
                            testFeedback = "Terhubung ke 9Router (${models.size} model tersedia).",
                        )
                    }
                },
                onFailure = { err ->
                    val msg = err.message ?: "Tidak dapat terhubung ke 9Router"
                    _routerStatus.value = RouterStatus.Disconnected(msg)
                    _settingsDraft.update {
                        it.copy(
                            isTestingConnection = false,
                            testSuccess = false,
                            testFeedback = "$msg\nBuka Termux, ketik ai, pilih 1 atau 2.",
                        )
                    }
                },
            )
        }
    }

    fun setHomeImagePreset(mode: HomeImageMode) {
        viewModelScope.launch {
            settingsRepository.setHomeImagePreset(mode)
        }
    }

    fun setKafkaExpression(expressionId: String) {
        viewModelScope.launch {
            settingsRepository.setKafkaExpression(expressionId)
            _snackbarEvents.tryEmit("Ekspresi avatar Kafka diperbarui")
        }
    }

    fun setCustomHomeImage(uri: Uri) {
        viewModelScope.launch {
            val savedPath = settingsRepository.saveCustomHomeImageFromUri(uri)
            if (savedPath != null) {
                _snackbarEvents.tryEmit("Gambar karakter diperbarui")
            } else {
                _snackbarEvents.tryEmit("Gagal memuat gambar dari galeri")
            }
        }
    }
}
