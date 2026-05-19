package com.yourname.luma.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.luma.domain.repository.ContactRepository
import com.yourname.luma.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class LumaViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val contactRepository: ContactRepository
) : ViewModel() {

    val startDestination: StateFlow<String?> = combine(
        preferencesRepository.isOnboardingCompleted,
        contactRepository.getAllContacts()
    ) { onboardingCompleted, contacts ->
        when {
            !onboardingCompleted -> "onboarding"
            contacts.isEmpty() -> "permissions" // Or contact_setup
            else -> "sos_home"
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )
}
