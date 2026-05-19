package com.yourname.luma.data.repository

import com.yourname.luma.data.local.dao.EmergencyContactDao
import com.yourname.luma.data.local.database.EmergencyContactEntity
import com.yourname.luma.domain.model.DeviceContact
import com.yourname.luma.domain.repository.ContactRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Concrete implementation of [ContactRepository] backed by Room.
 */
@Singleton
class ContactRepositoryImpl @Inject constructor(
    private val dao: EmergencyContactDao
) : ContactRepository {

    override fun getAllContacts(): Flow<List<EmergencyContactEntity>> =
        dao.getAllContacts()

    override suspend fun getAllContactsOnce(): List<EmergencyContactEntity> =
        dao.getAllContactsOnce()

    override suspend fun insertContact(contact: EmergencyContactEntity) =
        dao.insertContact(contact)

    override suspend fun insertContacts(contacts: List<EmergencyContactEntity>) =
        dao.insertContacts(contacts)

    override suspend fun deleteContact(contact: EmergencyContactEntity) =
        dao.deleteContact(contact)

    override suspend fun updatePriority(id: Long, newPriority: Int) =
        dao.updatePriority(id, newPriority)

    override suspend fun replaceAllContacts(contacts: List<EmergencyContactEntity>) {
        dao.deleteAll()
        dao.insertContacts(contacts)
    }

    override suspend fun syncContacts(selectedContacts: List<DeviceContact>) {
        val currentlySaved = dao.getAllContactsOnce()

        // Normalise phone numbers for comparison
        fun normalise(phone: String) = phone.filter { it.isDigit() || it == '+' }

        val savedPhoneNumbers = currentlySaved.map { normalise(it.phoneNumber) }.toSet()
        val selectedPhoneNumbers = selectedContacts.map { normalise(it.phoneNumber) }.toSet()

        // Contacts to add: selected but not in DB
        val toAdd = selectedContacts.filter { normalise(it.phoneNumber) !in savedPhoneNumbers }

        // Contacts to remove: in DB but no longer selected
        val toRemovePhones = currentlySaved
            .filter { normalise(it.phoneNumber) !in selectedPhoneNumbers }
            .map { it.phoneNumber }

        // Delete removed contacts
        if (toRemovePhones.isNotEmpty()) {
            dao.deleteByPhoneNumbers(toRemovePhones)
        }

        // Calculate next priority: start after existing contacts that are kept
        val keptCount = currentlySaved.size - toRemovePhones.size

        // Insert new contacts with sequential priorities after existing ones
        if (toAdd.isNotEmpty()) {
            val newEntities = toAdd.mapIndexed { index, contact ->
                EmergencyContactEntity(
                    name = contact.name,
                    phoneNumber = contact.phoneNumber,
                    priority = keptCount + index + 1
                )
            }
            dao.insertContacts(newEntities)
        }

        // Re-number all priorities sequentially (1, 2, 3, ...)
        val allAfterSync = dao.getAllContactsOnce()
        allAfterSync.forEachIndexed { index, contact ->
            if (contact.priority != index + 1) {
                dao.updatePriority(contact.id, index + 1)
            }
        }
    }
}
