package dev.nexuscommerce.android.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "nexus_auth_prefs")

class TokenManager(private val context: Context) {
    companion object {
        private val TOKEN_KEY = stringPreferencesKey("access_token")
        private val EMAIL_KEY = stringPreferencesKey("user_email")
        private val NAME_KEY = stringPreferencesKey("user_name")
    }

    val tokenFlow: Flow<String?> = context.dataStore.data.map { it[TOKEN_KEY] }
    val userNameFlow: Flow<String?> = context.dataStore.data.map { it[NAME_KEY] }
    val userEmailFlow: Flow<String?> = context.dataStore.data.map { it[EMAIL_KEY] }

    suspend fun getToken(): String? = tokenFlow.first()
    suspend fun getUserName(): String? = userNameFlow.first()
    suspend fun getUserEmail(): String? = userEmailFlow.first()

    suspend fun saveAuth(token: String, email: String, fullName: String) {
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
            prefs[EMAIL_KEY] = email
            prefs[NAME_KEY] = fullName
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
