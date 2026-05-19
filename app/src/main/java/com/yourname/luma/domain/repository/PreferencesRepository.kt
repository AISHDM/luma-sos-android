package com.yourname.luma.domain.repository

import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    val isSmsAlertEnabled: Flow<Boolean>
    val smsMessage: Flow<String>
    val isLocationSharingEnabled: Flow<Boolean>
    val isOnboardingCompleted: Flow<Boolean>

    suspend fun setSmsAlertEnabled(enabled: Boolean)
    suspend fun setSmsMessage(message: String)
    suspend fun setLocationSharingEnabled(enabled: Boolean)
    suspend fun setOnboardingCompleted(completed: Boolean)
}
