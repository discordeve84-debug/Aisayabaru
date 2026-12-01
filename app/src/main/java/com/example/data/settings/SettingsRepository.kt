package com.example.data.settings

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.personality.PersonalityTrait
import com.example.data.personality.SpeechStyle
import com.example.data.security.CryptoManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "ai_saya_settings")

enum class HomeImageMode {
    DEFAULT,
    CHIBI,
    SHEET,
    CUSTOM,
}

enum class ApiKeyStorageAudit {
    EMPTY,
    ENCRYPTED_V1,
    PLAINTEXT,
}

enum class LocationMode(val id: String, val label: String) {
    OFF("off", "Mati"),
    APPROXIMATE("approximate", "Perkiraan"),
    PRECISE("precise", "Akurat"),
    ;

    companion object {
        fun fromId(raw: String?): LocationMode =
            entries.firstOrNull { it.id == raw } ?: OFF
    }
}

data class CountdownItemConfig(
    val name: String,
    val month: Int,
    val day: Int,
    val hour: Int,
    val minute: Int,
    val isCustomEdited: Boolean,
)

data class AppSettings(
    val serverUrl: String = DEFAULT_SERVER_URL,
    val apiKey: String = "",
    val modelName: String = DEFAULT_MODEL_NAME,
    val hermesTreeUri: String? = null,
    val hermesRootDocumentId: String? = null,
    val hermesFolderLabel: String = "",
    val homeImageMode: HomeImageMode = HomeImageMode.DEFAULT,
    val customHomeImagePath: String? = null,
    val kafkaExpressionId: String = "calm",
    val activeSessionId: Long = -1L,
    val dailyTokenLimit: Long = DEFAULT_DAILY_TOKEN_LIMIT,
    val autoStopOnClose: Boolean = false,
    val personalityTrait: PersonalityTrait = PersonalityTrait.NORMAL,
    val personalitySpeechStyle: SpeechStyle = SpeechStyle.MANUSIA,
    val activeAgentDocumentId: String? = null,
    val activeAgentName: String = "",
    val countdown1: CountdownItemConfig = DEFAULT_COUNTDOWN_1,
    val countdown2: CountdownItemConfig = DEFAULT_COUNTDOWN_2,
    val locationMode: LocationMode = LocationMode.OFF,
) {
    companion object {
        const val DEFAULT_SERVER_URL = "http://127.0.0.1:20128/v1"
        const val DEFAULT_MODEL_NAME = "gemini/gemini-4-hydrogen"
        const val DASHBOARD_URL = "http://127.0.0.1:20128/dashboard"
        const val OPENCODE_URL = "http://127.0.0.1:4096"
        const val DEFAULT_DAILY_TOKEN_LIMIT = 100_000L

        val DEFAULT_COUNTDOWN_1 = CountdownItemConfig(
            name = "Ulang tahun",
            month = 2,
            day = 14,
            hour = 0,
            minute = 0,
            isCustomEdited = false,
        )

        val DEFAULT_COUNTDOWN_2 = CountdownItemConfig(
            name = "Tahun baru",
            month = 1,
            day = 1,
            hour = 0,
            minute = 0,
            isCustomEdited = true,
        )
    }
}

class SettingsRepository(
    private val context: Context,
    private val cryptoManager: CryptoManager = CryptoManager(),
) {
    private object Keys {
        val SERVER_URL = stringPreferencesKey("server_url")
        val ENCRYPTED_API_KEY = stringPreferencesKey("encrypted_api_key")
        val MODEL_NAME = stringPreferencesKey("model_name")
        val HERMES_TREE_URI = stringPreferencesKey("hermes_tree_uri")
        val HERMES_ROOT_DOC_ID = stringPreferencesKey("hermes_root_doc_id")
        val HERMES_FOLDER_LABEL = stringPreferencesKey("hermes_folder_label")
        val HOME_IMAGE_MODE = stringPreferencesKey("home_image_mode")
        val CUSTOM_HOME_IMAGE_PATH = stringPreferencesKey("custom_home_image_path")
        val KAFKA_EXPRESSION_ID = stringPreferencesKey("kafka_expression_id")
        val ACTIVE_SESSION_ID = longPreferencesKey("active_session_id")
        val DAILY_TOKEN_LIMIT = longPreferencesKey("daily_token_limit")
        val AUTO_STOP_ON_CLOSE = booleanPreferencesKey("auto_stop_on_close")
        val PERSONALITY_TRAIT = stringPreferencesKey("personality_trait")
        val PERSONALITY_SPEECH_STYLE = stringPreferencesKey("personality_speech_style")
        val ACTIVE_AGENT_DOC_ID = stringPreferencesKey("active_agent_doc_id")
        val ACTIVE_AGENT_NAME = stringPreferencesKey("active_agent_name")
        val COUNTDOWN1_NAME = stringPreferencesKey("countdown1_name")
        val COUNTDOWN1_MONTH = intPreferencesKey("countdown1_month")
        val COUNTDOWN1_DAY = intPreferencesKey("countdown1_day")
        val COUNTDOWN1_HOUR = intPreferencesKey("countdown1_hour")
        val COUNTDOWN1_MINUTE = intPreferencesKey("countdown1_minute")
        val COUNTDOWN1_EDITED = booleanPreferencesKey("countdown1_edited")
        val COUNTDOWN2_NAME = stringPreferencesKey("countdown2_name")
        val COUNTDOWN2_MONTH = intPreferencesKey("countdown2_month")
        val COUNTDOWN2_DAY = intPreferencesKey("countdown2_day")
        val COUNTDOWN2_HOUR = intPreferencesKey("countdown2_hour")
        val COUNTDOWN2_MINUTE = intPreferencesKey("countdown2_minute")
        val COUNTDOWN2_EDITED = booleanPreferencesKey("countdown2_edited")
        val COUNTDOWN_V19_MIGRATED = booleanPreferencesKey("countdown_v19_migrated")
        val LOCATION_MODE = stringPreferencesKey("location_mode")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        val encryptedKey = prefs[Keys.ENCRYPTED_API_KEY].orEmpty()
        val decryptedKey = if (encryptedKey.isNotEmpty()) cryptoManager.decrypt(encryptedKey) else ""
        val modeStr = prefs[Keys.HOME_IMAGE_MODE].orEmpty()
        val mode = HomeImageMode.entries.firstOrNull { it.name == modeStr } ?: HomeImageMode.DEFAULT
        val storedLimit = prefs[Keys.DAILY_TOKEN_LIMIT]
            ?.takeIf { it > 0L }
            ?: AppSettings.DEFAULT_DAILY_TOKEN_LIMIT

        val countdown1 = CountdownItemConfig(
            name = prefs[Keys.COUNTDOWN1_NAME]?.takeIf { it.isNotBlank() } ?: AppSettings.DEFAULT_COUNTDOWN_1.name,
            month = (prefs[Keys.COUNTDOWN1_MONTH] ?: AppSettings.DEFAULT_COUNTDOWN_1.month).coerceIn(1, 12),
            day = (prefs[Keys.COUNTDOWN1_DAY] ?: AppSettings.DEFAULT_COUNTDOWN_1.day).coerceIn(1, 31),
            hour = (prefs[Keys.COUNTDOWN1_HOUR] ?: AppSettings.DEFAULT_COUNTDOWN_1.hour).coerceIn(0, 23),
            minute = (prefs[Keys.COUNTDOWN1_MINUTE] ?: AppSettings.DEFAULT_COUNTDOWN_1.minute).coerceIn(0, 59),
            isCustomEdited = prefs[Keys.COUNTDOWN1_EDITED] ?: AppSettings.DEFAULT_COUNTDOWN_1.isCustomEdited,
        )

        val migrated = prefs[Keys.COUNTDOWN_V19_MIGRATED] == true
        val rawC2Name = prefs[Keys.COUNTDOWN2_NAME]?.takeIf { it.isNotBlank() } ?: AppSettings.DEFAULT_COUNTDOWN_2.name
        val rawC2Month = prefs[Keys.COUNTDOWN2_MONTH]
        val needsNewYearReset = !migrated && shouldResetCorruptedNewYear(rawC2Name, rawC2Month)

        val countdown2 = if (needsNewYearReset) {
            AppSettings.DEFAULT_COUNTDOWN_2
        } else {
            CountdownItemConfig(
                name = rawC2Name,
                month = (rawC2Month ?: AppSettings.DEFAULT_COUNTDOWN_2.month).coerceIn(1, 12),
                day = (prefs[Keys.COUNTDOWN2_DAY] ?: AppSettings.DEFAULT_COUNTDOWN_2.day).coerceIn(1, 31),
                hour = (prefs[Keys.COUNTDOWN2_HOUR] ?: AppSettings.DEFAULT_COUNTDOWN_2.hour).coerceIn(0, 23),
                minute = (prefs[Keys.COUNTDOWN2_MINUTE] ?: AppSettings.DEFAULT_COUNTDOWN_2.minute).coerceIn(0, 59),
                isCustomEdited = prefs[Keys.COUNTDOWN2_EDITED] ?: AppSettings.DEFAULT_COUNTDOWN_2.isCustomEdited,
            )
        }

        AppSettings(
            serverUrl = prefs[Keys.SERVER_URL]?.takeIf { it.isNotBlank() } ?: AppSettings.DEFAULT_SERVER_URL,
            apiKey = decryptedKey,
            modelName = prefs[Keys.MODEL_NAME]?.takeIf { it.isNotBlank() } ?: AppSettings.DEFAULT_MODEL_NAME,
            hermesTreeUri = prefs[Keys.HERMES_TREE_URI],
            hermesRootDocumentId = prefs[Keys.HERMES_ROOT_DOC_ID]?.takeIf { it.isNotBlank() },
            hermesFolderLabel = prefs[Keys.HERMES_FOLDER_LABEL].orEmpty(),
            homeImageMode = mode,
            customHomeImagePath = prefs[Keys.CUSTOM_HOME_IMAGE_PATH],
            kafkaExpressionId = prefs[Keys.KAFKA_EXPRESSION_ID]?.takeIf { it.isNotBlank() } ?: "calm",
            activeSessionId = prefs[Keys.ACTIVE_SESSION_ID] ?: -1L,
            dailyTokenLimit = storedLimit,
            autoStopOnClose = prefs[Keys.AUTO_STOP_ON_CLOSE] ?: false,
            personalityTrait = PersonalityTrait.fromId(prefs[Keys.PERSONALITY_TRAIT]),
            personalitySpeechStyle = SpeechStyle.fromId(prefs[Keys.PERSONALITY_SPEECH_STYLE]),
            activeAgentDocumentId = prefs[Keys.ACTIVE_AGENT_DOC_ID]?.takeIf { it.isNotBlank() },
            activeAgentName = prefs[Keys.ACTIVE_AGENT_NAME].orEmpty(),
            countdown1 = countdown1,
            countdown2 = countdown2,
            locationMode = LocationMode.fromId(prefs[Keys.LOCATION_MODE]),
        )
    }

    suspend fun inspectRawApiKeyStorageState(): ApiKeyStorageAudit {
        val rawStored = context.settingsDataStore.data.first()[Keys.ENCRYPTED_API_KEY].orEmpty()
        return classifyRawApiKey(rawStored)
    }

    suspend fun saveConnectionSettings(
        serverUrl: String,
        apiKey: String,
        modelName: String,
    ) {
        val cleanUrl = serverUrl.trim().ifBlank { AppSettings.DEFAULT_SERVER_URL }
        val cleanModel = modelName.trim().ifBlank { AppSettings.DEFAULT_MODEL_NAME }
        val encrypted = if (apiKey.isNotEmpty()) cryptoManager.encrypt(apiKey) else ""

        context.settingsDataStore.edit { prefs ->
            prefs[Keys.SERVER_URL] = cleanUrl
            prefs[Keys.ENCRYPTED_API_KEY] = encrypted
            prefs[Keys.MODEL_NAME] = cleanModel
        }
    }

    suspend fun saveDailyTokenLimit(limit: Long) {
        val cleanLimit = limit.coerceAtLeast(1L)
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.DAILY_TOKEN_LIMIT] = cleanLimit
        }
    }

    suspend fun setAutoStopOnClose(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.AUTO_STOP_ON_CLOSE] = enabled
        }
    }

    suspend fun saveModelName(modelName: String) {
        val cleanModel = modelName.trim().ifBlank { AppSettings.DEFAULT_MODEL_NAME }
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.MODEL_NAME] = cleanModel
        }
    }

    suspend fun saveHermesFolder(
        treeUri: String,
        label: String,
        rootDocumentId: String? = null,
    ) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.HERMES_TREE_URI] = treeUri
            prefs[Keys.HERMES_FOLDER_LABEL] = label
            if (rootDocumentId.isNullOrBlank()) {
                prefs.remove(Keys.HERMES_ROOT_DOC_ID)
            } else {
                prefs[Keys.HERMES_ROOT_DOC_ID] = rootDocumentId
            }
        }
    }

    suspend fun saveActiveSessionId(sessionId: Long) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_SESSION_ID] = sessionId
        }
    }

    suspend fun setHomeImagePreset(mode: HomeImageMode) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.HOME_IMAGE_MODE] = mode.name
        }
    }

    suspend fun setKafkaExpression(expressionId: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.KAFKA_EXPRESSION_ID] = expressionId
        }
    }

    suspend fun savePersonality(
        trait: PersonalityTrait,
        speechStyle: SpeechStyle,
    ) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.PERSONALITY_TRAIT] = trait.id
            prefs[Keys.PERSONALITY_SPEECH_STYLE] = speechStyle.id
        }
    }

    suspend fun saveActiveAgent(
        documentId: String?,
        name: String?,
    ) {
        context.settingsDataStore.edit { prefs ->
            if (documentId.isNullOrBlank()) {
                prefs.remove(Keys.ACTIVE_AGENT_DOC_ID)
                prefs.remove(Keys.ACTIVE_AGENT_NAME)
            } else {
                prefs[Keys.ACTIVE_AGENT_DOC_ID] = documentId
                prefs[Keys.ACTIVE_AGENT_NAME] = name.orEmpty()
            }
        }
    }

    suspend fun saveCountdown(
        cardIndex: Int,
        name: String,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
    ) {
        val defaultConfig = if (cardIndex == 0) {
            AppSettings.DEFAULT_COUNTDOWN_1
        } else {
            AppSettings.DEFAULT_COUNTDOWN_2
        }
        val cleanName = name.trim().ifBlank { defaultConfig.name }
        val cleanMonth = month.coerceIn(1, 12)
        val cleanDay = day.coerceIn(1, 31)
        val cleanHour = hour.coerceIn(0, 23)
        val cleanMinute = minute.coerceIn(0, 59)

        context.settingsDataStore.edit { prefs ->
            if (cardIndex == 0) {
                prefs[Keys.COUNTDOWN1_NAME] = cleanName
                prefs[Keys.COUNTDOWN1_MONTH] = cleanMonth
                prefs[Keys.COUNTDOWN1_DAY] = cleanDay
                prefs[Keys.COUNTDOWN1_HOUR] = cleanHour
                prefs[Keys.COUNTDOWN1_MINUTE] = cleanMinute
                prefs[Keys.COUNTDOWN1_EDITED] = true
            } else {
                prefs[Keys.COUNTDOWN2_NAME] = cleanName
                prefs[Keys.COUNTDOWN2_MONTH] = cleanMonth
                prefs[Keys.COUNTDOWN2_DAY] = cleanDay
                prefs[Keys.COUNTDOWN2_HOUR] = cleanHour
                prefs[Keys.COUNTDOWN2_MINUTE] = cleanMinute
                prefs[Keys.COUNTDOWN2_EDITED] = true
            }
            prefs[Keys.COUNTDOWN_V19_MIGRATED] = true
        }
    }

    suspend fun migrateCountdownsOnceIfNeeded() {
        context.settingsDataStore.edit { prefs ->
            if (prefs[Keys.COUNTDOWN_V19_MIGRATED] == true) return@edit

            val rawC2Name = prefs[Keys.COUNTDOWN2_NAME]
            val rawC2Month = prefs[Keys.COUNTDOWN2_MONTH]
            if (shouldResetCorruptedNewYear(rawC2Name, rawC2Month)) {
                prefs[Keys.COUNTDOWN2_NAME] = AppSettings.DEFAULT_COUNTDOWN_2.name
                prefs[Keys.COUNTDOWN2_MONTH] = AppSettings.DEFAULT_COUNTDOWN_2.month
                prefs[Keys.COUNTDOWN2_DAY] = AppSettings.DEFAULT_COUNTDOWN_2.day
                prefs[Keys.COUNTDOWN2_HOUR] = AppSettings.DEFAULT_COUNTDOWN_2.hour
                prefs[Keys.COUNTDOWN2_MINUTE] = AppSettings.DEFAULT_COUNTDOWN_2.minute
                prefs[Keys.COUNTDOWN2_EDITED] = AppSettings.DEFAULT_COUNTDOWN_2.isCustomEdited
            }

            val rawC1Month = prefs[Keys.COUNTDOWN1_MONTH]
            if (rawC1Month != null && rawC1Month !in 1..12) {
                prefs[Keys.COUNTDOWN1_MONTH] = rawC1Month.coerceIn(1, 12)
            }

            prefs[Keys.COUNTDOWN_V19_MIGRATED] = true
        }
    }

    suspend fun saveLocationMode(mode: LocationMode) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.LOCATION_MODE] = mode.id
        }
    }

    suspend fun saveCustomHomeImageFromUri(sourceUri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val destFile = File(context.filesDir, "custom_home_model.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null

            val path = destFile.absolutePath
            context.settingsDataStore.edit { prefs ->
                prefs[Keys.CUSTOM_HOME_IMAGE_PATH] = path
                prefs[Keys.HOME_IMAGE_MODE] = HomeImageMode.CUSTOM.name
            }
            path
        } catch (_: Throwable) {
            null
        }
    }

    companion object {
        fun shouldResetCorruptedNewYear(name: String?, month: Int?): Boolean {
            if (month == null) return false
            val cleanName = name?.trim().orEmpty()
            val isNewYearTitle = cleanName.isEmpty() || cleanName.equals("Tahun baru", ignoreCase = true)
            return isNewYearTitle && month != AppSettings.DEFAULT_COUNTDOWN_2.month
        }

        fun classifyRawApiKey(rawStored: String): ApiKeyStorageAudit {
            return when {
                rawStored.isBlank() -> ApiKeyStorageAudit.EMPTY
                rawStored.startsWith("v1:") -> ApiKeyStorageAudit.ENCRYPTED_V1
                else -> ApiKeyStorageAudit.PLAINTEXT
            }
        }
    }
}
