package com.yourname.luma.domain.model

/**
 * Lightweight representation of a device contact.
 * Only holds the data Luma needs: display name + primary phone number.
 */
data class DeviceContact(
    val id: Long,
    val name: String,
    val phoneNumber: String,
    val photoUri: String? = null
)
