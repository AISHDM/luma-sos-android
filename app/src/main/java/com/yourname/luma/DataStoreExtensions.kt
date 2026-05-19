package com.yourname.luma

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

/**
 * Single DataStore instance for user preferences, scoped to the application.
 * Access via `context.dataStore`.
 */
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "luma_preferences")
