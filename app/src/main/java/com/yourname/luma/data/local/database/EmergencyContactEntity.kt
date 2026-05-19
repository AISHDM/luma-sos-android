package com.yourname.luma.data.local.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing an emergency contact stored locally.
 */
@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val phoneNumber: String,
    val priority: Int,
    val photoUri: String? = null
)
