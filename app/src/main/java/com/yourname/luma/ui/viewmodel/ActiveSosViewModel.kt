package com.yourname.luma.ui.viewmodel

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.luma.data.local.database.EmergencyContactEntity
import com.yourname.luma.domain.repository.ContactRepository
import android.telephony.SmsManager
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.yourname.luma.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import com.yourname.luma.service.SosTimerService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ActiveSosViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val contactRepository: ContactRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _secondsRemaining = MutableStateFlow(20)
    val secondsRemaining: StateFlow<Int> = _secondsRemaining.asStateFlow()

    private val _currentContactIndex = MutableStateFlow(0)
    private val _contacts = MutableStateFlow<List<EmergencyContactEntity>>(emptyList())
    
    private val _uiState = MutableStateFlow<ActiveSosUiState>(ActiveSosUiState.Idle)
    val uiState: StateFlow<ActiveSosUiState> = _uiState.asStateFlow()

    val isLocationSharingEnabled: StateFlow<Boolean> = preferencesRepository.isLocationSharingEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val timerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                SosTimerService.ACTION_TIMER_TICK -> {
                    _secondsRemaining.value = intent.getIntExtra(SosTimerService.EXTRA_SECONDS_REMAINING, 20)
                }
                SosTimerService.ACTION_TIMER_FINISHED -> {
                    _secondsRemaining.value = 0
                    _uiState.value = ActiveSosUiState.WaitingForResponse(
                        contactName = getCurrentContact()?.name ?: "Contact"
                    )
                }
            }
        }
    }

    init {
        val filter = IntentFilter().apply {
            addAction(SosTimerService.ACTION_TIMER_TICK)
            addAction(SosTimerService.ACTION_TIMER_FINISHED)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(timerReceiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            context.registerReceiver(timerReceiver, filter)
        }
        
        loadContacts()
    }

    private fun loadContacts() {
        viewModelScope.launch {
            contactRepository.getAllContacts().collect { list ->
                if (_contacts.value.isEmpty() && list.isNotEmpty()) {
                    _contacts.value = list
                    if (_uiState.value == ActiveSosUiState.Idle) {
                        startSosSequence()
                    }
                }
            }
        }
    }

    private fun startSosSequence() {
        val contact = getCurrentContact() ?: return
        
        // Open Dialer
        makeCall(contact.phoneNumber)

        _uiState.value = ActiveSosUiState.CountingDown(
            currentContact = contact,
            nextContactName = getNextContactName()
        )
        _secondsRemaining.value = 20
        
        val intent = Intent(context, SosTimerService::class.java).apply {
            action = SosTimerService.ACTION_START_TIMER
            putExtra(SosTimerService.EXTRA_CONTACT_NAME, contact.name)
            putExtra(SosTimerService.EXTRA_DURATION_MS, 20000L)
        }
        context.startForegroundService(intent)
    }

    private fun updateSosSequence() {
        val contact = getCurrentContact() ?: return
        
        // Open Dialer
        makeCall(contact.phoneNumber)

        _uiState.value = ActiveSosUiState.CountingDown(
            currentContact = contact,
            nextContactName = getNextContactName()
        )
        _secondsRemaining.value = 20
        
        // Just update notification and restart timer
        val intent = Intent(context, SosTimerService::class.java).apply {
            action = SosTimerService.ACTION_START_TIMER // Re-starting timer
            putExtra(SosTimerService.EXTRA_CONTACT_NAME, contact.name)
            putExtra(SosTimerService.EXTRA_DURATION_MS, 20000L)
        }
        context.startForegroundService(intent)
    }

    private fun makeCall(phoneNumber: String) {
        try {
            val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$phoneNumber")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Error making call: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun cancelSos() {
        stopService()
        _uiState.value = ActiveSosUiState.Cancelled
    }

    fun onContactAnswered() {
        stopService()
        _uiState.value = ActiveSosUiState.Finished
    }

    fun onContactNotAnswered() {
        _currentContactIndex.value += 1
        if (_currentContactIndex.value < _contacts.value.size) {
            updateSosSequence()
        } else {
            stopService()
            _uiState.value = ActiveSosUiState.NoMoreContacts
        }
    }

    private fun stopService() {
        val intent = Intent(context, SosTimerService::class.java).apply {
            action = SosTimerService.ACTION_STOP_TIMER
        }
        context.startService(intent)
    }

    fun getCurrentContact(): EmergencyContactEntity? {
        val list = _contacts.value
        val index = _currentContactIndex.value
        return if (index in list.indices) list[index] else null
    }

    fun getNextContactName(): String? {
        val list = _contacts.value
        val nextIndex = _currentContactIndex.value + 1
        return if (nextIndex in list.indices) list[nextIndex].name else null
    }

    fun makeBackupCall(number: String) {
        makeCall(number)
    }

    fun checkAndShowSmsConfirmation() {
        viewModelScope.launch {
            val enabled = preferencesRepository.isSmsAlertEnabled.first()
            if (enabled) {
                val message = preferencesRepository.smsMessage.first()
                val contacts = _contacts.value
                if (contacts.isNotEmpty()) {
                    _uiState.value = ActiveSosUiState.ConfirmSms(contacts.size, message)
                }
            }
        }
    }

    fun sendSmsAlerts() {
        viewModelScope.launch {
            val baseMessage = preferencesRepository.smsMessage.first()
            val isLocationEnabled = preferencesRepository.isLocationSharingEnabled.first()
            
            val message = if (isLocationEnabled) {
                try {
                    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
                    // Check for permissions (redundant but safe)
                    val location = fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).await()
                    if (location != null) {
                        "$baseMessage\n\nMy location: https://maps.google.com/?q=${location.latitude},${location.longitude}"
                    } else {
                        baseMessage
                    }
                } catch (e: Exception) {
                    baseMessage
                }
            } else {
                baseMessage
            }

            val contacts = _contacts.value
            var successCount = 0

            contacts.forEach { contact ->
                try {
                    val smsManager = context.getSystemService(SmsManager::class.java)
                    smsManager.sendTextMessage(contact.phoneNumber, null, message, null, null)
                    successCount++
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            _uiState.value = ActiveSosUiState.SmsSentStatus(successCount, contacts.size)
        }
    }

    fun onSmsStatusDismissed() {
        updateSosSequence()
    }

    override fun onCleared() {
        super.onCleared()
        try {
            context.unregisterReceiver(timerReceiver)
        } catch (e: Exception) {
            // Already unregistered
        }
    }
}

sealed class ActiveSosUiState {
    object Idle : ActiveSosUiState()
    data class CountingDown(
        val currentContact: EmergencyContactEntity,
        val nextContactName: String?
    ) : ActiveSosUiState()
    data class WaitingForResponse(val contactName: String) : ActiveSosUiState()
    object Cancelled : ActiveSosUiState()
    object Finished : ActiveSosUiState()
    object NoMoreContacts : ActiveSosUiState()
    data class ConfirmSms(val contactCount: Int, val message: String) : ActiveSosUiState()
    data class SmsSentStatus(val successCount: Int, val totalCount: Int) : ActiveSosUiState()
}
