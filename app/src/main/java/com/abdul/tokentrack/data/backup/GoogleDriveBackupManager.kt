package com.abdul.tokentrack.data.backup

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

data class DriveBackupFile(
    val id: String,
    val name: String,
    val createdTime: String,
    val sizeBytes: Long?
)

/**
 * Minimal Drive REST client limited to the app-owned AppDataFolder.
 * Access tokens are supplied per operation and are never persisted by this class.
 */
@Singleton
class GoogleDriveBackupManager @Inject constructor() {
    suspend fun getGoogleAccountName(accessToken: String): String? = withContext(Dispatchers.IO) {
        val response = request(
            method = "GET",
            url = "https://www.googleapis.com/oauth2/v3/userinfo",
            accessToken = accessToken
        )
        JSONObject(response).optString("name").takeIf { it.isNotBlank() }
    }

    suspend fun listBackups(accessToken: String): List<DriveBackupFile> = withContext(Dispatchers.IO) {
        val query = URLEncoder.encode("'appDataFolder' in parents and trashed = false", "UTF-8")
        val fields = URLEncoder.encode("files(id,name,createdTime,size)", "UTF-8")
        val response = request(
            method = "GET",
            url = "$DRIVE_API/files?spaces=appDataFolder&q=$query&orderBy=createdTime%20desc&pageSize=100&fields=$fields",
            accessToken = accessToken
        )
        val files = JSONObject(response).optJSONArray("files") ?: JSONArray()
        (0 until files.length()).map { index ->
            val item = files.getJSONObject(index)
            DriveBackupFile(
                id = item.getString("id"),
                name = item.optString("name"),
                createdTime = item.optString("createdTime"),
                sizeBytes = item.optString("size").toLongOrNull()
            )
        }.sortedByDescending { it.createdTime }
    }

    suspend fun createBackup(accessToken: String, json: String): DriveBackupFile =
        withContext(Dispatchers.IO) {
            require(json.isNotBlank()) { "Data backup kosong." }
            val boundary = "TokenTrack-${UUID.randomUUID()}"
            val fileName = "tokentrack-backup-${System.currentTimeMillis()}.json"
            val metadata = JSONObject()
                .put("name", fileName)
                .put("parents", JSONArray().put("appDataFolder"))
            val body = buildString {
                append("--").append(boundary).append("\r\n")
                append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
                append(metadata.toString()).append("\r\n")
                append("--").append(boundary).append("\r\n")
                append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
                append(json).append("\r\n")
                append("--").append(boundary).append("--")
            }.toByteArray(Charsets.UTF_8)

            val response = request(
                method = "POST",
                url = "$UPLOAD_API/files?uploadType=multipart&fields=id,name,createdTime,size",
                accessToken = accessToken,
                contentType = "multipart/related; boundary=$boundary",
                body = body
            )
            val created = JSONObject(response)
            val backup = DriveBackupFile(
                id = created.getString("id"),
                name = created.optString("name", fileName),
                createdTime = created.optString("createdTime"),
                sizeBytes = created.optString("size").toLongOrNull()
            )

            // Keep the newest five. Prune only after the new backup is safely uploaded.
            listBackups(accessToken).drop(MAX_BACKUPS).forEach { old ->
                deleteBackupInternal(accessToken, old.id)
            }
            backup
        }

    suspend fun downloadBackup(accessToken: String, fileId: String): String =
        withContext(Dispatchers.IO) {
            require(fileId.isNotBlank()) { "ID backup tidak valid." }
            request(
                method = "GET",
                url = "$DRIVE_API/files/${encodePath(fileId)}?alt=media",
                accessToken = accessToken
            )
        }

    suspend fun deleteBackup(accessToken: String, fileId: String) = withContext(Dispatchers.IO) {
        deleteBackupInternal(accessToken, fileId)
    }

    private fun deleteBackupInternal(accessToken: String, fileId: String) {
        request(
            method = "DELETE",
            url = "$DRIVE_API/files/${encodePath(fileId)}",
            accessToken = accessToken,
            acceptedCodes = setOf(204)
        )
    }

    private fun request(
        method: String,
        url: String,
        accessToken: String,
        contentType: String? = null,
        body: ByteArray? = null,
        acceptedCodes: Set<Int> = setOf(200)
    ): String {
        require(accessToken.isNotBlank()) { "Otorisasi Google Drive belum tersedia." }
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 20_000
            readTimeout = 30_000
            setRequestProperty("Authorization", "Bearer $accessToken")
            if (contentType != null) setRequestProperty("Content-Type", contentType)
            if (body != null) {
                doOutput = true
                setFixedLengthStreamingMode(body.size)
            }
        }

        try {
            if (body != null) connection.outputStream.use { it.write(body) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in acceptedCodes) {
                val message = runCatching { JSONObject(response).optString("error") }.getOrNull()
                error("Google Drive gagal (HTTP $code)${message?.takeIf { it.isNotBlank() }?.let { ": $it" } ?: ""}")
            }
            return response
        } finally {
            connection.disconnect()
        }
    }

    private fun encodePath(value: String): String = URLEncoder.encode(value, "UTF-8")

    companion object {
        private const val DRIVE_API = "https://www.googleapis.com/drive/v3"
        private const val UPLOAD_API = "https://www.googleapis.com/upload/drive/v3"
        const val MAX_BACKUPS = 5
        const val APP_DATA_SCOPE = "https://www.googleapis.com/auth/drive.appdata"
        const val USERINFO_PROFILE_SCOPE = "https://www.googleapis.com/auth/userinfo.profile"
    }
}
