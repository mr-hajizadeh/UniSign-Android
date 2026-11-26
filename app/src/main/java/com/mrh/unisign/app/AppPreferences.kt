package com.mrh.unisign.app

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.mrh.unisign.app.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton


private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
private val LOGGED_IN_KEY = booleanPreferencesKey("logged_in")
private val USER_INFO_KEY = stringPreferencesKey("user_info")

@Singleton
class AppPreferences @Inject constructor(
    private val context: Context,
) {
    private val Context.dataStore by preferencesDataStore("setting")

    @Volatile
    private var cachedToken: String? = null

    val userInfo : Flow<User?> =
        context.dataStore.data.map { preferences ->
            val userJson = preferences[USER_INFO_KEY]
            if (userJson != null)
                try {
                    Gson().fromJson(userJson, User::class.java)
                } catch (_: Exception) {
                    null
                }
            else null
        }

    suspend fun saveUserInfo(token: String, user: User) {
        cachedToken = token
        val gson = Gson()
        val userJson = gson.toJson(user)

        context.dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = token
            preferences[LOGGED_IN_KEY] = true
            preferences[USER_INFO_KEY] = userJson
        }
    }

    suspend fun clearToken() {
        cachedToken = null
        context.dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN_KEY)
            preferences.remove(LOGGED_IN_KEY)
            preferences.remove(USER_INFO_KEY)
        }
    }

    fun getCachedToken(): String? = cachedToken

    suspend fun getToken(): String? {
        cachedToken?.let { return it }
        return context.dataStore.data
            .map { preferences ->
                preferences[ACCESS_TOKEN_KEY]
            }
            .firstOrNull()?.also { cachedToken = it }
    }

    suspend fun getLoggedInStatus(): Boolean? =
        context.dataStore.data.map { preferences ->
            preferences[LOGGED_IN_KEY]
        }.firstOrNull()


}