package com.abdul.tokentrack.data.backup

import androidx.room.withTransaction
import com.abdul.tokentrack.data.local.TokenTrackDatabase
import com.abdul.tokentrack.data.local.entity.ElectricityTariffEntity
import com.abdul.tokentrack.data.local.entity.MeterEntity
import com.abdul.tokentrack.data.local.entity.MeterReadingEntity
import com.abdul.tokentrack.data.local.entity.TokenPurchaseEntity
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

data class BackupRestoreSummary(
    val meterCount: Int,
    val readingCount: Int,
    val purchaseCount: Int,
    val tariffCount: Int,
    val exportedAtEpochMillis: Long
) {
    val totalRecords: Int
        get() = meterCount + readingCount + purchaseCount + tariffCount
}

/**
 * Validates a TokenTrack JSON backup before replacing local Room data.
 *
 * Parsing and relationship checks happen before the database transaction.
 * The actual replacement is atomic: if any insert fails, Room rolls it back.
 */
@Singleton
class JsonBackupImporter @Inject constructor(
    private val database: TokenTrackDatabase
) {
    suspend fun restore(json: String): Result<BackupRestoreSummary> = runCatching {
        require(json.isNotBlank()) { "File backup kosong." }

        val backup = JSONObject(json)
        require(backup.getString("format") == JsonBackupExporter.FORMAT_NAME) {
            "File bukan backup TokenTrack."
        }
        require(backup.getInt("formatVersion") == JsonBackupExporter.FORMAT_VERSION) {
            "Versi format backup tidak didukung."
        }
        require(backup.getString("app") == "TokenTrack") {
            "Backup berasal dari aplikasi yang berbeda."
        }
        val databaseVersion = backup.getInt("databaseVersion")
        require(databaseVersion in 1..JsonBackupExporter.DATABASE_VERSION) {
            "Versi database backup lebih baru dan belum didukung aplikasi ini."
        }

        val meters = backup.getJSONArray("meters").toObjects { item ->
            MeterEntity(
                id = item.requiredString("id"),
                name = item.requiredString("name"),
                location = item.nullableString("location"),
                powerCapacityVa = item.nullableInt("powerCapacityVa"),
                isActive = item.getBoolean("isActive"),
                createdAtEpochMillis = item.getLong("createdAtEpochMillis"),
                updatedAtEpochMillis = item.getLong("updatedAtEpochMillis")
            )
        }
        val readings = backup.getJSONArray("meterReadings").toObjects { item ->
            MeterReadingEntity(
                id = item.requiredString("id"),
                meterId = item.requiredString("meterId"),
                recordedAtEpochMillis = item.getLong("recordedAtEpochMillis"),
                remainingMilliKwh = item.getLong("remainingMilliKwh"),
                readingType = item.requiredString("readingType"),
                source = item.requiredString("source"),
                ocrRawText = item.nullableString("ocrRawText"),
                ocrConfidence = item.nullableFloat("ocrConfidence"),
                photoReference = item.nullableString("photoReference"),
                notes = item.nullableString("notes"),
                createdAtEpochMillis = item.getLong("createdAtEpochMillis"),
                updatedAtEpochMillis = item.getLong("updatedAtEpochMillis"),
                deletedAtEpochMillis = item.nullableLong("deletedAtEpochMillis")
            )
        }
        val purchases = backup.getJSONArray("tokenPurchases").toObjects { item ->
            TokenPurchaseEntity(
                id = item.requiredString("id"),
                meterId = item.requiredString("meterId"),
                purchasedAtEpochMillis = item.getLong("purchasedAtEpochMillis"),
                purchaseAmountRupiah = item.getLong("purchaseAmountRupiah"),
                receivedMilliKwh = item.getLong("receivedMilliKwh"),
                promoDescription = item.nullableString("promoDescription"),
                notes = item.nullableString("notes"),
                createdAtEpochMillis = item.getLong("createdAtEpochMillis"),
                updatedAtEpochMillis = item.getLong("updatedAtEpochMillis"),
                deletedAtEpochMillis = item.nullableLong("deletedAtEpochMillis")
            )
        }
        val tariffs = backup.getJSONArray("electricityTariffs").toObjects { item ->
            ElectricityTariffEntity(
                id = item.requiredString("id"),
                meterId = item.requiredString("meterId"),
                tariffPerKwhScaled = item.getLong("tariffPerKwhScaled"),
                effectiveFromEpochMillis = item.getLong("effectiveFromEpochMillis"),
                createdAtEpochMillis = item.getLong("createdAtEpochMillis")
            )
        }

        validateUniqueIds("meter", meters.map { it.id })
        validateUniqueIds("pembacaan meter", readings.map { it.id })
        validateUniqueIds("pembelian token", purchases.map { it.id })
        validateUniqueIds("tarif listrik", tariffs.map { it.id })

        val meterIds = meters.map { it.id }.toSet()
        require(readings.all { it.meterId in meterIds }) {
            "Backup tidak valid: ada pembacaan yang merujuk meter yang tidak tersedia."
        }
        require(purchases.all { it.meterId in meterIds }) {
            "Backup tidak valid: ada pembelian yang merujuk meter yang tidak tersedia."
        }
        require(tariffs.all { it.meterId in meterIds }) {
            "Backup tidak valid: ada tarif yang merujuk meter yang tidak tersedia."
        }
        require(meters.all { it.name.isNotBlank() }) {
            "Backup tidak valid: nama meter tidak boleh kosong."
        }
        require(readings.all { it.remainingMilliKwh >= 0L }) {
            "Backup tidak valid: saldo pembacaan tidak boleh negatif."
        }
        require(purchases.all {
            it.purchaseAmountRupiah >= 0L && it.receivedMilliKwh >= 0L
        }) {
            "Backup tidak valid: nominal pembelian atau kWh tidak boleh negatif."
        }
        require(tariffs.all { it.tariffPerKwhScaled >= 0L }) {
            "Backup tidak valid: tarif listrik tidak boleh negatif."
        }

        val exportedAt = backup.getLong("exportedAtEpochMillis")

        database.withTransaction {
            database.clearAllTables()
            database.meterDao().insertAllForRestore(meters)
            database.meterReadingDao().insertAllForRestore(readings)
            database.tokenPurchaseDao().insertAllForRestore(purchases)
            database.electricityTariffDao().insertAllForRestore(tariffs)
        }

        BackupRestoreSummary(
            meterCount = meters.size,
            readingCount = readings.size,
            purchaseCount = purchases.size,
            tariffCount = tariffs.size,
            exportedAtEpochMillis = exportedAt
        )
    }

    private fun validateUniqueIds(type: String, ids: List<String>) {
        require(ids.all { it.isNotBlank() } && ids.toSet().size == ids.size) {
            "Backup tidak valid: ID $type kosong atau duplikat."
        }
    }

    private inline fun <T> JSONArray.toObjects(mapper: (JSONObject) -> T): List<T> =
        (0 until length()).map { index ->
            val value = get(index)
            require(value is JSONObject) { "Format backup tidak valid pada data ke-$index." }
            mapper(value)
        }

    private fun JSONObject.requiredString(key: String): String {
        val value = get(key)
        require(value is String && value.isNotBlank()) {
            "Field '$key' tidak valid atau kosong."
        }
        return value
    }

    private fun JSONObject.nullableString(key: String): String? =
        if (isNull(key)) null else getString(key)

    private fun JSONObject.nullableLong(key: String): Long? =
        if (isNull(key)) null else getLong(key)

    private fun JSONObject.nullableInt(key: String): Int? =
        if (isNull(key)) null else getInt(key)

    private fun JSONObject.nullableFloat(key: String): Float? =
        if (isNull(key)) null else getDouble(key).toFloat()
}
