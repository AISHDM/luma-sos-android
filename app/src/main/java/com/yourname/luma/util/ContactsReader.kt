package com.yourname.luma.util

import android.content.ContentResolver
import android.provider.ContactsContract
import android.util.Log
import com.yourname.luma.domain.model.DeviceContact

/**
 * Reads contacts from the device's Contacts provider.
 *
 * All methods are blocking — invoke from a coroutine dispatcher (e.g. Dispatchers.IO).
 * Photo URIs are intentionally NOT loaded to avoid memory issues on large contact lists.
 */
object ContactsReader {

    private const val TAG = "ContactsReader"
    const val PAGE_SIZE = 50

    /**
     * Lightweight projection: only text fields, NO photo URI.
     * This dramatically reduces memory usage vs loading photo bitmaps.
     */
    private val PROJECTION = arrayOf(
        ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
        ContactsContract.CommonDataKinds.Phone.NUMBER
    )

    private const val SORT_ORDER =
        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"

    /**
     * Returns a paginated, de-duplicated batch of contacts.
     *
     * @param contentResolver the ContentResolver to query
     * @param offset number of unique contacts to skip (after deduplication)
     * @param limit maximum number of unique contacts to return
     * @return a pair of (contacts, hasMore) — hasMore is true if there are more to load
     */
    fun readContactsPaged(
        contentResolver: ContentResolver,
        offset: Int = 0,
        limit: Int = PAGE_SIZE
    ): Pair<List<DeviceContact>, Boolean> {
        val contacts = mutableListOf<DeviceContact>()
        val seen = mutableSetOf<String>() // dedupe by normalised phone
        var skipped = 0
        var hasMore = false

        try {
            val cursor = contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                PROJECTION,
                null,
                null,
                SORT_ORDER
            )

            cursor?.use { c ->
                val idIndex = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
                val nameIndex = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numberIndex = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

                while (c.moveToNext()) {
                    val name = c.getString(nameIndex) ?: continue
                    val number = c.getString(numberIndex) ?: continue
                    val normalisedNumber = number.filter { ch -> ch.isDigit() || ch == '+' }

                    // Skip duplicates
                    if (normalisedNumber in seen) continue
                    seen.add(normalisedNumber)

                    // Skip contacts before offset
                    if (skipped < offset) {
                        skipped++
                        continue
                    }

                    // Check if we've already collected enough
                    if (contacts.size >= limit) {
                        hasMore = true
                        break
                    }

                    val id = c.getLong(idIndex)
                    contacts.add(
                        DeviceContact(
                            id = id,
                            name = name.trim(),
                            phoneNumber = number.trim()
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error reading contacts (offset=$offset, limit=$limit)", e)
        }

        return contacts to hasMore
    }

    /**
     * Returns ALL de-duplicated, alphabetically sorted contacts.
     * Use [readContactsPaged] for paginated access.
     *
     * @deprecated Prefer [readContactsPaged] to avoid loading all contacts into memory.
     */
    @Deprecated("Use readContactsPaged for better memory efficiency")
    fun readContacts(contentResolver: ContentResolver): List<DeviceContact> {
        val allContacts = mutableListOf<DeviceContact>()
        var offset = 0
        var hasMore = true

        while (hasMore) {
            val (batch, more) = readContactsPaged(contentResolver, offset, PAGE_SIZE)
            allContacts.addAll(batch)
            offset += batch.size
            hasMore = more
        }

        return allContacts
    }
}
