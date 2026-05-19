package com.yourname.luma.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.luma.data.local.database.EmergencyContactEntity
import com.yourname.luma.domain.repository.ContactRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SosHomeViewModel @Inject constructor(
    private val contactRepository: ContactRepository
) : ViewModel() {

    val emergencyContacts: StateFlow<List<EmergencyContactEntity>> =
        contactRepository.getAllContacts()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    fun updateContactOrder(reorderedList: List<EmergencyContactEntity>) {
        viewModelScope.launch {
            val updatedList = reorderedList.mapIndexed { index, contact ->
                contact.copy(priority = index + 1)
            }
            contactRepository.replaceAllContacts(updatedList)
        }
    }
}
