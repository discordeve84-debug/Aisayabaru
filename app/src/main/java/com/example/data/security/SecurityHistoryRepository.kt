package com.example.data.security

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.securityHistoryDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ai_saya_security_history",
)

class SecurityHistoryRepository(private val context: Context) {

    private object Keys {
        val SCAN_HISTORY_JSON = stringPreferencesKey("scan_history_json")
    }

    val historyFlow: Flow<List<SecurityScanRecord>> = context.securityHistoryDataStore.data.map { prefs ->
        decodeHistory(prefs[Keys.SCAN_HISTORY_JSON].orEmpty())
    }

    suspend fun saveScanRecord(record: SecurityScanRecord) {
        context.securityHistoryDataStore.edit { prefs ->
            val current = decodeHistory(prefs[Keys.SCAN_HISTORY_JSON].orEmpty())
            val updated = (listOf(record) + current).take(MAX_HISTORY_COUNT)
            prefs[Keys.SCAN_HISTORY_JSON] = encodeHistory(updated)
        }
    }

    companion object {
        const val MAX_HISTORY_COUNT = 20

        fun encodeHistory(records: List<SecurityScanRecord>): String {
            val arr = JSONArray()
            records.take(MAX_HISTORY_COUNT).forEach { rec ->
                val obj = JSONObject().apply {
                    put("timestampMs", rec.timestampMs)
                    put("overallSeverity", rec.overallSeverity.name)
                    put("overallTitle", rec.overallTitle)
                    put("summaryLine", rec.summaryLine)
                    val itemsArr = JSONArray()
                    rec.items.forEach { item ->
                        itemsArr.put(
                            JSONObject().apply {
                                put("checkId", item.checkId.id)
                                put("severity", item.severity.name)
                                put("statusBadge", item.statusBadge)
                                put("cardSubtitle", item.cardSubtitle)
                                put("detailExplanation", item.detailExplanation)
                                if (item.adviceProblem != null) put("adviceProblem", item.adviceProblem)
                                if (item.adviceFix != null) put("adviceFix", item.adviceFix)
                            },
                        )
                    }
                    put("items", itemsArr)
                }
                arr.put(obj)
            }
            return arr.toString()
        }

        fun decodeHistory(rawJson: String): List<SecurityScanRecord> {
            if (rawJson.isBlank()) return emptyList()
            return try {
                val arr = JSONArray(rawJson)
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val severityName = obj.optString("overallSeverity")
                        val overallSeverity = SecuritySeverity.entries.firstOrNull {
                            it.name == severityName
                        } ?: SecuritySeverity.WASPADA
                        val itemsArr = obj.optJSONArray("items") ?: JSONArray()
                        val items = buildList {
                            for (j in 0 until itemsArr.length()) {
                                val itemObj = itemsArr.optJSONObject(j) ?: continue
                                val checkIdStr = itemObj.optString("checkId")
                                val checkId = SecurityCheckId.entries.firstOrNull {
                                    it.id == checkIdStr
                                } ?: continue
                                val itemSev = SecuritySeverity.entries.firstOrNull {
                                    it.name == itemObj.optString("severity")
                                } ?: SecuritySeverity.TIDAK_BISA_DIPERIKSA
                                add(
                                    SecurityCheckResult(
                                        checkId = checkId,
                                        severity = itemSev,
                                        statusBadge = itemObj.optString("statusBadge", itemSev.label),
                                        cardSubtitle = itemObj.optString("cardSubtitle"),
                                        detailExplanation = itemObj.optString("detailExplanation"),
                                        adviceProblem = itemObj.optString("adviceProblem").takeIf { it.isNotBlank() },
                                        adviceFix = itemObj.optString("adviceFix").takeIf { it.isNotBlank() },
                                    ),
                                )
                            }
                        }
                        add(
                            SecurityScanRecord(
                                timestampMs = obj.optLong("timestampMs", 0L),
                                overallSeverity = overallSeverity,
                                overallTitle = obj.optString("overallTitle"),
                                summaryLine = obj.optString("summaryLine"),
                                items = items,
                            ),
                        )
                    }
                }
            } catch (_: Throwable) {
                emptyList()
            }
        }
    }
}
