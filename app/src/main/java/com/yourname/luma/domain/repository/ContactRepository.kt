package com.yourname.luma.domain.repository

import com.yourname.luma.data.local.database.EmergencyContactEntity
import com.yourname.luma.domain.model.DeviceContact
import kotlinx.coroutines.flow.Flow

/**
 * Repository contract for emergency contacts.
 * The implementation lives in the data layer; the domain layer depends only on this interface.
 */
interface ContactRepository {

    /** Observe all saved emergency contacts, ordered by priority. */
    fun getAllContacts(): Flow<List<EmergencyContactEntity>>

    /** One-shot read of all saved emergency contacts. */
    suspend fun getAllContactsOnce(): List<EmergencyContactEntity>

    /** Insert a single contact. */
    suspend fun insertContact(contact: EmergencyContactEntity)

    /** Insert multiple contacts in one transaction. */
    suspend fun insertContacts(contacts: List<EmergencyContactEntity>)

    /** Delete a contact. */
    suspend fun deleteContact(contact: EmergencyContactEntity)

    /** Update the priority of a specific contact. */
    suspend fun updatePriority(id: Long, newPriority: Int)

    /** Replace the entire contact list (delete all, then insert). */
    suspend fun replaceAllContacts(contacts: List<EmergencyContactEntity>)

    /**
     * Sync the contact list with the user's current selection.
     *
     * - Adds newly-selected contacts that are not already in the database.
     * - Removes contacts that were deselected.
     * - Re-numbers priorities sequentially (1, 2, 3, ...).
     * - Prevents duplicate phone numbers.
     *
     * @param selectedContacts the full list of device contacts the user currently has selected
     */
    suspend fun syncContacts(selectedContacts: List<DeviceContact>)
}
