package com.yourname.luma.ui.viewmodel

import android.content.ContentResolver
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.luma.data.local.database.EmergencyContactEntity
import com.yourname.luma.domain.model.DeviceContact
import com.yourname.luma.domain.repository.ContactRepository
import com.yourname.luma.util.ContactsReader
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class ContactSetupViewModel @Inject constructor(
    private val contactRepository: ContactRepository
) : ViewModel() {

    companion object {
        private const val TAG = "ContactSetupVM"
    }

    // ── Saved contacts from database ────────────────────────────────────────

    val savedContacts: StateFlow<List<EmergencyContactEntity>> =
        contactRepository.getAllContacts()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    // ── Device contacts pagination state ────────────────────────────────────

    private val _deviceContacts = MutableStateFlow<List<DeviceContact>>(emptyList())
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val deviceContacts: StateFlow<List<DeviceContact>> = combine(
        _deviceContacts,
        _searchQuery
    ) { contacts, query ->
        if (query.isBlank()) {
            contacts
        } else {
            val lowerQuery = query.lowercase()
            contacts.filter { 
                it.name.lowercase().contains(lowerQuery) || 
                it.phoneNumber.contains(lowerQuery) 
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _isLoadingContacts = MutableStateFlow(false)
    val isLoadingContacts: StateFlow<Boolean> = _isLoadingContacts.asStateFlow()

    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore: StateFlow<Boolean> = _isLoadingMore.asStateFlow()

    private val _hasMoreContacts = MutableStateFlow(true)
    val hasMoreContacts: StateFlow<Boolean> = _hasMoreContacts.asStateFlow()

    private var currentOffset = 0

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    /**
     * Loads the first batch of contacts from the device.
     * Must be called from a context with READ_CONTACTS permission.
     *
     * All reading happens on [Dispatchers.IO].
     */
    fun loadInitialContacts(contentResolver: ContentResolver) {
        if (_isLoadingContacts.value) return // Prevent double-loading

        viewModelScope.launch {
            _isLoadingContacts.value = true
            currentOffset = 0

            try {
                val (batch, hasMore) = withContext(Dispatchers.IO) {
                    ContactsReader.readContactsPaged(contentResolver, 0, ContactsReader.PAGE_SIZE)
                }
                _deviceContacts.value = batch
                currentOffset = batch.size
                _hasMoreContacts.value = hasMore
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load initial contacts", e)
                _deviceContacts.value = emptyList()
                _hasMoreContacts.value = false
            } finally {
                _isLoadingContacts.value = false
            }
        }
    }

    /**
     * Loads the next batch of contacts (pagination).
     * No-op if already loading or no more contacts available.
     */
    fun loadMoreContacts(contentResolver: ContentResolver) {
        if (_isLoadingMore.value || !_hasMoreContacts.value) return

        viewModelScope.launch {
            _isLoadingMore.value = true

            try {
                val (batch, hasMore) = withContext(Dispatchers.IO) {
                    ContactsReader.readContactsPaged(
                        contentResolver,
                        currentOffset,
                        ContactsReader.PAGE_SIZE
                    )
                }
                _deviceContacts.value = _deviceContacts.value + batch
                currentOffset += batch.size
                _hasMoreContacts.value = hasMore
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load more contacts", e)
            } finally {
                _isLoadingMore.value = false
            }
        }
    }

    // ── Save / Sync contacts ────────────────────────────────────────────────

    /**
     * Syncs the user's selection with the database:
     * - Newly-selected contacts are ADDED (not replacing existing ones)
     * - Deselected contacts are REMOVED
     * - Priorities are re-numbered sequentially
     * - No duplicate phone numbers
     */
    fun syncContacts(selectedContacts: List<DeviceContact>) {
        viewModelScope.launch {
            try {
                contactRepository.syncContacts(selectedContacts)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to sync contacts", e)
            }
        }
    }

    /**
     * Legacy method kept for compatibility — replaces all contacts.
     * Prefer [syncContacts] for additive behavior.
     */
    fun saveContacts(selectedContacts: List<DeviceContact>) {
        viewModelScope.launch {
            try {
                val entities = selectedContacts.mapIndexed { index, contact ->
                    EmergencyContactEntity(
                        name = contact.name,
                        phoneNumber = contact.phoneNumber,
                        priority = index + 1
                    )
                }
                contactRepository.replaceAllContacts(entities)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save contacts", e)
            }
        }
    }
}
