package com.vihaan.portfolio.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.portfolioDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "vihaan_portfolio_prefs"
)

data class UserPreferences(
    val openingAnimationEnabled: Boolean = true,
    val includeLabelInSharedQr: Boolean = true
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val OPENING_ANIMATION_ENABLED = booleanPreferencesKey("opening_animation_enabled")
        val INCLUDE_LABEL_IN_SHARED_QR = booleanPreferencesKey("include_label_in_shared_qr")
    }

    val preferences: Flow<UserPreferences> = context.portfolioDataStore.data.map { prefs ->
        UserPreferences(
            openingAnimationEnabled = prefs[Keys.OPENING_ANIMATION_ENABLED] ?: true,
            includeLabelInSharedQr = prefs[Keys.INCLUDE_LABEL_IN_SHARED_QR] ?: true
        )
    }

    suspend fun setOpeningAnimationEnabled(enabled: Boolean) {
        context.portfolioDataStore.edit { prefs ->
            prefs[Keys.OPENING_ANIMATION_ENABLED] = enabled
        }
    }

    suspend fun setIncludeLabelInSharedQr(enabled: Boolean) {
        context.portfolioDataStore.edit { prefs ->
            prefs[Keys.INCLUDE_LABEL_IN_SHARED_QR] = enabled
        }
    }
}
