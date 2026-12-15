package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "bharatiya_shiksha_session"
)

data class StoredSession(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val userId: String? = null,
    val email: String? = null,
    val deviceId: String = "",
) {
    val isAuthenticated: Boolean
        get() = !accessToken.isNullOrBlank() && !userId.isNullOrBlank()
}

class SessionStore(private val context: Context) {
    private object Keys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val USER_ID = stringPreferencesKey("user_id")
        val EMAIL = stringPreferencesKey("email")
        val DEVICE_ID = stringPreferencesKey("device_id")
        val DARK_MODE = stringPreferencesKey("dark_mode_preference")
        val POLICY_ACCEPTED_AT = stringPreferencesKey("policy_accepted_at")
    }

    @Volatile
    var cachedAccessToken: String? = null
        private set

    val sessionFlow: Flow<StoredSession> = context.sessionDataStore.data.map { prefs ->
        val token = prefs[Keys.ACCESS_TOKEN]
        cachedAccessToken = token
        StoredSession(
            accessToken = token,
            refreshToken = prefs[Keys.REFRESH_TOKEN],
            userId = prefs[Keys.USER_ID],
            email = prefs[Keys.EMAIL],
            deviceId = prefs[Keys.DEVICE_ID] ?: "",
        )
    }

    val darkModeFlow: Flow<Boolean?> = context.sessionDataStore.data.map { prefs ->
        when (prefs[Keys.DARK_MODE]) {
            "dark" -> true
            "light" -> false
            else -> null
        }
    }

    val policyAcceptedAtFlow: Flow<String?> = context.sessionDataStore.data.map { prefs ->
        prefs[Keys.POLICY_ACCEPTED_AT]
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = if (enabled) "dark" else "light"
        }
    }

    suspend fun setPolicyAcceptedAt(timestamp: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.POLICY_ACCEPTED_AT] = timestamp
        }
    }

    suspend fun getSession(): StoredSession {
        val session = sessionFlow.first()
        if (session.deviceId.isBlank()) {
            val generated = UUID.randomUUID().toString()
            context.sessionDataStore.edit { it[Keys.DEVICE_ID] = generated }
            return session.copy(deviceId = generated)
        }
        return session
    }

    suspend fun saveSession(
        accessToken: String,
        refreshToken: String?,
        userId: String,
        email: String?,
    ) {
        cachedAccessToken = accessToken
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.ACCESS_TOKEN] = accessToken
            if (!refreshToken.isNullOrBlank()) {
                prefs[Keys.REFRESH_TOKEN] = refreshToken
            }
            prefs[Keys.USER_ID] = userId
            if (!email.isNullOrBlank()) {
                prefs[Keys.EMAIL] = email
            }
            if (prefs[Keys.DEVICE_ID].isNullOrBlank()) {
                prefs[Keys.DEVICE_ID] = UUID.randomUUID().toString()
            }
        }
    }

    suspend fun clearSession() {
        cachedAccessToken = null
        context.sessionDataStore.edit { prefs ->
            prefs.remove(Keys.ACCESS_TOKEN)
            prefs.remove(Keys.REFRESH_TOKEN)
            prefs.remove(Keys.USER_ID)
            prefs.remove(Keys.EMAIL)
        }
    }
}
