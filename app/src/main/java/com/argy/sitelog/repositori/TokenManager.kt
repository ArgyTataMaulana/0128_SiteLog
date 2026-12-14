package com.argy.sitelog.repositori

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.argy.sitelog.modeldata.UserProfile
import com.argy.sitelog.modeldata.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sitelog_session"
)

class TokenManager(private val context: Context) {

    private val _sessionExpiredFlow = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sessionExpiredFlow: SharedFlow<Unit> = _sessionExpiredFlow.asSharedFlow()

    val sessionFlow: Flow<UserSession?> = context.sessionDataStore.data.map { prefs ->
        val access = prefs[KEY_ACCESS_TOKEN].orEmpty()
        val refresh = prefs[KEY_REFRESH_TOKEN].orEmpty()
        val id = prefs[KEY_USER_ID] ?: 0
        if (access.isBlank() || refresh.isBlank() || id <= 0) {
            null
        } else {
            UserSession(
                accessToken = access,
                refreshToken = refresh,
                user = UserProfile(
                    id = id,
                    name = prefs[KEY_USER_NAME].orEmpty(),
                    email = prefs[KEY_USER_EMAIL].orEmpty(),
                    role = prefs[KEY_USER_ROLE].orEmpty(),
                    specialization = prefs[KEY_USER_SPECIALIZATION].orEmpty()
                )
            )
        }
    }

    suspend fun saveSession(accessToken: String, refreshToken: String, user: UserProfile) {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = accessToken
            prefs[KEY_REFRESH_TOKEN] = refreshToken
            prefs[KEY_USER_ID] = user.id
            prefs[KEY_USER_NAME] = user.name
            prefs[KEY_USER_EMAIL] = user.email
            prefs[KEY_USER_ROLE] = user.role
            prefs[KEY_USER_SPECIALIZATION] = user.specialization
        }
    }

    suspend fun updateTokens(accessToken: String, refreshToken: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = accessToken
            prefs[KEY_REFRESH_TOKEN] = refreshToken
        }
    }

    fun updateTokensSync(accessToken: String, refreshToken: String) {
        runBlocking {
            updateTokens(accessToken, refreshToken)
        }
    }

    fun getAccessTokenSync(): String? {
        return runBlocking {
            context.sessionDataStore.data.first()[KEY_ACCESS_TOKEN]
        }
    }

    fun getRefreshTokenSync(): String? {
        return runBlocking {
            context.sessionDataStore.data.first()[KEY_REFRESH_TOKEN]
        }
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { prefs ->
            prefs.clear()
        }
    }

    fun clearSessionSync() {
        runBlocking {
            clearSession()
        }
    }

    fun notifySessionExpired() {
        _sessionExpiredFlow.tryEmit(Unit)
    }

    companion object {
        private val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val KEY_USER_ID = intPreferencesKey("user_id")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        private val KEY_USER_ROLE = stringPreferencesKey("user_role")
        private val KEY_USER_SPECIALIZATION = stringPreferencesKey("user_specialization")
    }
}
