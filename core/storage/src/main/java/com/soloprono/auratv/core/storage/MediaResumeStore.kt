package com.soloprono.auratv.core.storage

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class MediaSourceKind {
    LOCAL_USB,
    SMB_SHARE,
    SAF_URI
}

data class MediaResumeItem(
    val mediaKey: String,
    val title: String,
    val uriOrPath: String,
    val sourceKind: MediaSourceKind,
    val positionMs: Long,
    val durationMs: Long,
    val lastPlayedAt: Long,
    val smbShareId: String? = null,
    val smbRelativePath: String? = null
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}

data class SmbShareConfig(
    val id: String = UUID.randomUUID().toString(),
    val displayName: String,
    val host: String,
    val shareName: String,
    val port: Int = 445,
    val username: String = "",
    val password: String = "",
    val domain: String = ""
)

/**
 * Local-only persistence for Media Hub resume state ("Continue Watching") and
 * SMB2/3 NAS share definitions (with passwords stored in [SecureLocalVault]).
 */
class MediaResumeStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val secureVault = SecureLocalVault(context)

    companion object {
        private const val PREFS_NAME = "aura_media_hub_store"
        private const val KEY_RESUME_ITEMS = "resume_items_json"
        private const val KEY_SMB_SHARES = "smb_shares_json"
        private const val SMB_PASS_PREFIX = "smb_pwd_"
        private const val MAX_RESUME_ITEMS = 24
    }

    fun getResumeItems(): List<MediaResumeItem> {
        val raw = prefs.getString(KEY_RESUME_ITEMS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val kind = runCatching {
                        MediaSourceKind.valueOf(obj.optString("sourceKind", MediaSourceKind.LOCAL_USB.name))
                    }.getOrDefault(MediaSourceKind.LOCAL_USB)
                    add(
                        MediaResumeItem(
                            mediaKey = obj.getString("mediaKey"),
                            title = obj.optString("title", "Video"),
                            uriOrPath = obj.optString("uriOrPath", ""),
                            sourceKind = kind,
                            positionMs = obj.optLong("positionMs", 0L),
                            durationMs = obj.optLong("durationMs", 0L),
                            lastPlayedAt = obj.optLong("lastPlayedAt", 0L),
                            smbShareId = obj.optString("smbShareId", "").ifBlank { null },
                            smbRelativePath = obj.optString("smbRelativePath", "").ifBlank { null }
                        )
                    )
                }
            }.sortedByDescending { it.lastPlayedAt }
        }.getOrDefault(emptyList())
    }

    fun getPositionMs(mediaKey: String): Long {
        return getResumeItems().firstOrNull { it.mediaKey == mediaKey }?.positionMs ?: 0L
    }

    fun saveResumeItem(item: MediaResumeItem) {
        val filtered = getResumeItems().filterNot { it.mediaKey == item.mediaKey }
        val updated = (listOf(item) + filtered).take(MAX_RESUME_ITEMS)
        persistResumeItems(updated)
    }

    fun clearResumeItem(mediaKey: String) {
        val updated = getResumeItems().filterNot { it.mediaKey == mediaKey }
        persistResumeItems(updated)
    }

    private fun persistResumeItems(items: List<MediaResumeItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("mediaKey", item.mediaKey)
                    put("title", item.title)
                    put("uriOrPath", item.uriOrPath)
                    put("sourceKind", item.sourceKind.name)
                    put("positionMs", item.positionMs)
                    put("durationMs", item.durationMs)
                    put("lastPlayedAt", item.lastPlayedAt)
                    put("smbShareId", item.smbShareId ?: "")
                    put("smbRelativePath", item.smbRelativePath ?: "")
                }
            )
        }
        prefs.edit().putString(KEY_RESUME_ITEMS, arr.toString()).apply()
    }

    fun getSmbShares(): List<SmbShareConfig> {
        val raw = prefs.getString(KEY_SMB_SHARES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val id = obj.getString("id")
                    add(
                        SmbShareConfig(
                            id = id,
                            displayName = obj.optString("displayName", "NAS Share"),
                            host = obj.optString("host", ""),
                            shareName = obj.optString("shareName", ""),
                            port = obj.optInt("port", 445).coerceIn(1, 65535),
                            username = obj.optString("username", ""),
                            password = secureVault.getSecret(SMB_PASS_PREFIX + id),
                            domain = obj.optString("domain", "")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveSmbShare(config: SmbShareConfig) {
        val existing = getSmbShares().filterNot { it.id == config.id }
        val updated = existing + config
        secureVault.putSecret(SMB_PASS_PREFIX + config.id, config.password)
        persistSmbShares(updated)
    }

    fun deleteSmbShare(id: String) {
        val updated = getSmbShares().filterNot { it.id == id }
        secureVault.removeSecret(SMB_PASS_PREFIX + id)
        persistSmbShares(updated)
    }

    private fun persistSmbShares(shares: List<SmbShareConfig>) {
        val arr = JSONArray()
        shares.forEach { share ->
            arr.put(
                JSONObject().apply {
                    put("id", share.id)
                    put("displayName", share.displayName)
                    put("host", share.host)
                    put("shareName", share.shareName)
                    put("port", share.port)
                    put("username", share.username)
                    put("domain", share.domain)
                }
            )
        }
        prefs.edit().putString(KEY_SMB_SHARES, arr.toString()).apply()
    }
}
