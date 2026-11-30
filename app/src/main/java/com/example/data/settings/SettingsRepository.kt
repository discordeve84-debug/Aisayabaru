package com.example.data.settings

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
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
) {
    companion object {
        const val DEFAULT_SERVER_URL = "http://127.0.0.1:20128/v1"
        const val DEFAULT_MODEL_NAME = "gemini/gemini-4-hydrogen"
        const val DASHBOARD_URL = "http://127.0.0.1:20128/dashboard"
        const val OPENCODE_URL = "http://127.0.0.1:4096"
        const val DEFAULT_DAILY_TOKEN_LIMIT = 100_000L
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
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        val encryptedKey = prefs[Keys.ENCRYPTED_API_KEY].orEmpty()
        val decryptedKey = if (encryptedKey.isNotEmpty()) cryptoManager.decrypt(encryptedKey) else ""
        val modeStr = prefs[Keys.HOME_IMAGE_MODE].orEmpty()
        val mode = HomeImageMode.entries.firstOrNull { it.name == modeStr } ?: HomeImageMode.DEFAULT
        val storedLimit = prefs[Keys.DAILY_TOKEN_LIMIT]
            ?.takeIf { it > 0L }
            ?: AppSettings.DEFAULT_DAILY_TOKEN_LIMIT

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
        fun classifyRawApiKey(rawStored: String): ApiKeyStorageAudit {
            return when {
                rawStored.isBlank() -> ApiKeyStorageAudit.EMPTY
                rawStored.startsWith("v1:") -> ApiKeyStorageAudit.ENCRYPTED_V1
                else -> ApiKeyStorageAudit.PLAINTEXT
            }
        }
    }
}
