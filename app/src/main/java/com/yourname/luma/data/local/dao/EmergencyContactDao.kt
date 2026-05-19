package com.yourname.luma.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yourname.luma.data.local.database.EmergencyContactEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data-access object for emergency contacts.
 */
@Dao
interface EmergencyContactDao {

    /** Observe all contacts ordered by priority (ascending). */
    @Query("SELECT * FROM emergency_contacts ORDER BY priority ASC")
    fun getAllContacts(): Flow<List<EmergencyContactEntity>>

    /** One-shot read of all contacts ordered by priority. */
    @Query("SELECT * FROM emergency_contacts ORDER BY priority ASC")
    suspend fun getAllContactsOnce(): List<EmergencyContactEntity>

    /** Insert a single contact (replace on conflict). */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: EmergencyContactEntity)

    /** Insert multiple contacts in a single transaction (replace on conflict). */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContacts(contacts: List<EmergencyContactEntity>)

    /** Insert multiple contacts, ignoring any that conflict (no duplicates). */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertContactsAdditive(contacts: List<EmergencyContactEntity>)

    /** Delete a contact. */
    @Delete
    suspend fun deleteContact(contact: EmergencyContactEntity)

    /** Delete contacts by their phone numbers. */
    @Query("DELETE FROM emergency_contacts WHERE phoneNumber IN (:phoneNumbers)")
    suspend fun deleteByPhoneNumbers(phoneNumbers: List<String>)

    /** Update the priority of a specific contact. */
    @Query("UPDATE emergency_contacts SET priority = :newPriority WHERE id = :id")
    suspend fun updatePriority(id: Long, newPriority: Int)

    /** Delete all contacts (used when replacing the full selection). */
    @Query("DELETE FROM emergency_contacts")
    suspend fun deleteAll()
}
