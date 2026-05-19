package com.yourname.luma.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Room database for Luma.
 *
 * Singleton instance is provided via Hilt in [com.yourname.luma.di.DatabaseModule].
 */
@Database(
    entities = [EmergencyContactEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LumaDatabase : RoomDatabase() {
    abstract fun emergencyContactDao(): com.yourname.luma.data.local.dao.EmergencyContactDao
}
