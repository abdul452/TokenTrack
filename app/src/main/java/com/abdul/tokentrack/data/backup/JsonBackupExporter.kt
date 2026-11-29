package com.abdul.tokentrack.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.abdul.tokentrack.data.local.TokenTrackDatabase
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JsonBackupExporter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: TokenTrackDatabase
) {
    suspend fun exportToJson(): Result<String> = runCatching {
        val snapshot = database.withTransaction {
            val meters = database.meterDao().getAllForBackup()
            val readings = database.meterReadingDao().getAllForBackup()
            val purchases = database.tokenPurchaseDao().getAllForBackup()
            val tariffs = database.electricityTariffDao().getAllForBackup()

            JSONObject()
                .put("format", FORMAT_NAME)
                .put("formatVersion", FORMAT_VERSION)
                .put("app", "TokenTrack")
                .put("exportedAtEpochMillis", System.currentTimeMillis())
                .put("databaseVersion", DATABASE_VERSION)
                .put("meters", JSONArray().apply {
                    meters.forEach { item ->
                        put(JSONObject()
                            .put("id", item.id)
                            .put("name", item.name)
                            .putNullable("location", item.location)
                            .putNullable("powerCapacityVa", item.powerCapacityVa)
                            .put("isActive", item.isActive)
                            .put("createdAtEpochMillis", item.createdAtEpochMillis)
                            .put("updatedAtEpochMillis", item.updatedAtEpochMillis))
                    }
                })
                .put("meterReadings", JSONArray().apply {
                    readings.forEach { item ->
                        put(JSONObject()
                            .put("id", item.id)
                            .put("meterId", item.meterId)
                            .put("recordedAtEpochMillis", item.recordedAtEpochMillis)
                            .put("remainingMilliKwh", item.remainingMilliKwh)
                            .put("readingType", item.readingType)
                            .put("source", item.source)
                            .putNullable("ocrRawText", item.ocrRawText)
                            .putNullable("ocrConfidence", item.ocrConfidence)
                            .putNullable("photoReference", item.photoReference)
                            .putNullable("notes", item.notes)
                            .put("createdAtEpochMillis", item.createdAtEpochMillis)
                            .put("updatedAtEpochMillis", item.updatedAtEpochMillis)
                            .putNullable("deletedAtEpochMillis", item.deletedAtEpochMillis))
                    }
                })
                .put("tokenPurchases", JSONArray().apply {
                    purchases.forEach { item ->
                        put(JSONObject()
                            .put("id", item.id)
                            .put("meterId", item.meterId)
                            .put("purchasedAtEpochMillis", item.purchasedAtEpochMillis)
                            .put("purchaseAmountRupiah", item.purchaseAmountRupiah)
                            .put("receivedMilliKwh", item.receivedMilliKwh)
                            .putNullable("promoDescription", item.promoDescription)
                            .putNullable("notes", item.notes)
                            .put("createdAtEpochMillis", item.createdAtEpochMillis)
                            .put("updatedAtEpochMillis", item.updatedAtEpochMillis)
                            .putNullable("deletedAtEpochMillis", item.deletedAtEpochMillis))
                    }
                })
                .put("electricityTariffs", JSONArray().apply {
                    tariffs.forEach { item ->
                        put(JSONObject()
                            .put("id", item.id)
                            .put("meterId", item.meterId)
                            .put("tariffPerKwhScaled", item.tariffPerKwhScaled)
                            .put("effectiveFromEpochMillis", item.effectiveFromEpochMillis)
                            .put("createdAtEpochMillis", item.createdAtEpochMillis))
                    }
                })
        }

        snapshot.toString(2)
    }

    suspend fun export(uri: Uri): Result<Int> = exportToJson().mapCatching { json ->
        val output = context.contentResolver.openOutputStream(uri, "wt")
            ?: error("File tujuan tidak dapat dibuka.")
        OutputStreamWriter(output, StandardCharsets.UTF_8).use { writer ->
            writer.write(json)
        }
        val snapshot = JSONObject(json)
        snapshot.getJSONArray("meters").length() +
            snapshot.getJSONArray("meterReadings").length() +
            snapshot.getJSONArray("tokenPurchases").length() +
            snapshot.getJSONArray("electricityTariffs").length()
    }

    private fun JSONObject.putNullable(key: String, value: Any?): JSONObject =
        put(key, value ?: JSONObject.NULL)

    companion object {
        const val FORMAT_NAME = "tokentrack-backup"
        const val FORMAT_VERSION = 1
        const val DATABASE_VERSION = 3
    }
}
