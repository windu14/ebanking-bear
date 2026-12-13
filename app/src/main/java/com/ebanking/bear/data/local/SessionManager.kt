// File: app/src/main/java/com/ebanking/bear/data/local/SessionManager.kt
package com.ebanking.bear.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.bearBankDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ebanking_bear_session"
)

class SessionManager(private val context: Context) {

    private object Keys {
        val ACCOUNT_NUMBER = stringPreferencesKey("active_account_number")
        val BALANCE_HIDDEN = booleanPreferencesKey("balance_hidden")
    }

    val activeAccountNumberFlow: Flow<String?> = context.bearBankDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[Keys.ACCOUNT_NUMBER]?.takeIf { it.isNotBlank() }
        }

    val balanceHiddenFlow: Flow<Boolean> = context.bearBankDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[Keys.BALANCE_HIDDEN] ?: false
        }

    suspend fun saveSession(accountNumber: String) {
        context.bearBankDataStore.edit { preferences ->
            preferences[Keys.ACCOUNT_NUMBER] = accountNumber
        }
    }

    suspend fun setBalanceHidden(hidden: Boolean) {
        context.bearBankDataStore.edit { preferences ->
            preferences[Keys.BALANCE_HIDDEN] = hidden
        }
    }

    suspend fun clearSession() {
        context.bearBankDataStore.edit { preferences ->
            preferences.remove(Keys.ACCOUNT_NUMBER)
        }
    }
}
