package com.abdul.tokentrack.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""CREATE TABLE IF NOT EXISTS `meter_readings` (`id` TEXT NOT NULL, `meterId` TEXT NOT NULL, `recordedAtEpochMillis` INTEGER NOT NULL, `remainingMilliKwh` INTEGER NOT NULL, `readingType` TEXT NOT NULL, `source` TEXT NOT NULL, `ocrRawText` TEXT, `ocrConfidence` REAL, `photoReference` TEXT, `notes` TEXT, `createdAtEpochMillis` INTEGER NOT NULL, `updatedAtEpochMillis` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`meterId`) REFERENCES `meters`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_meter_readings_meterId_recordedAtEpochMillis` ON `meter_readings` (`meterId`, `recordedAtEpochMillis`)")
        db.execSQL("""CREATE TABLE IF NOT EXISTS `token_purchases` (`id` TEXT NOT NULL, `meterId` TEXT NOT NULL, `purchasedAtEpochMillis` INTEGER NOT NULL, `purchaseAmountRupiah` INTEGER NOT NULL, `receivedMilliKwh` INTEGER NOT NULL, `promoDescription` TEXT, `notes` TEXT, `createdAtEpochMillis` INTEGER NOT NULL, `updatedAtEpochMillis` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`meterId`) REFERENCES `meters`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_token_purchases_meterId_purchasedAtEpochMillis` ON `token_purchases` (`meterId`, `purchasedAtEpochMillis`)")
        db.execSQL("""CREATE TABLE IF NOT EXISTS `electricity_tariffs` (`id` TEXT NOT NULL, `meterId` TEXT NOT NULL, `tariffPerKwhScaled` INTEGER NOT NULL, `effectiveFromEpochMillis` INTEGER NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`meterId`) REFERENCES `meters`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_electricity_tariffs_meterId_effectiveFromEpochMillis` ON `electricity_tariffs` (`meterId`, `effectiveFromEpochMillis`)")
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `meter_readings` ADD COLUMN `deletedAtEpochMillis` INTEGER")
        db.execSQL("ALTER TABLE `token_purchases` ADD COLUMN `deletedAtEpochMillis` INTEGER")
    }
}
