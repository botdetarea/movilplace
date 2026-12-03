package com.movilplace.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "movilplace_preferences")

class UserPreferences(private val context: Context) {
    companion object {
        val TOKEN_KEY = stringPreferencesKey("jwt_token")
        val USER_NAME_KEY = stringPreferencesKey("user_name")
        val USER_ROLE_KEY = stringPreferencesKey("user_role")
    }

    val userToken: Flow<String?> = context.dataStore.data.map { prefs -> prefs[TOKEN_KEY] }
    val userName: Flow<String?> = context.dataStore.data.map { prefs -> prefs[USER_NAME_KEY] }
    val userRole: Flow<String?> = context.dataStore.data.map { prefs -> prefs[USER_ROLE_KEY] }

    suspend fun saveSession(token: String, name: String, role: String) {
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
            prefs[USER_NAME_KEY] = name
            prefs[USER_ROLE_KEY] = role
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
