package com.example.railwaymobileapp.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenStorage @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
        private val ROLE_KEY = stringPreferencesKey("user_role")
        private val USER_LOGIN_KEY = stringPreferencesKey("user_login")
    }

    val tokenFlow: Flow<String?> = dataStore.data.map { it[TOKEN_KEY] }
    val roleFlow: Flow<String?> = dataStore.data.map { it[ROLE_KEY] }

    suspend fun getToken(): String? = dataStore.data.first()[TOKEN_KEY]
    suspend fun getRole(): String? = dataStore.data.first()[ROLE_KEY]
    suspend fun getLogin(): String? = dataStore.data.first()[USER_LOGIN_KEY]

    suspend fun saveSession(token: String, role: String?, login: String?) {
        dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
            role?.let { prefs[ROLE_KEY] = it }
            login?.let { prefs[USER_LOGIN_KEY] = it }
        }
    }

    suspend fun clear() {
        dataStore.edit { it.clear() }
    }
}