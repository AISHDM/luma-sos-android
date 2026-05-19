package com.yourname.luma.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.luma.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    val isSmsAlertEnabled: StateFlow<Boolean> = preferencesRepository.isSmsAlertEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val smsMessage: StateFlow<String> = preferencesRepository.smsMessage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val isLocationSharingEnabled: StateFlow<Boolean> = preferencesRepository.isLocationSharingEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun toggleSmsAlert(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setSmsAlertEnabled(enabled)
        }
    }

    fun updateSmsMessage(message: String) {
        viewModelScope.launch {
            preferencesRepository.setSmsMessage(message)
        }
    }

    fun toggleLocationSharing(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setLocationSharingEnabled(enabled)
        }
    }
}
