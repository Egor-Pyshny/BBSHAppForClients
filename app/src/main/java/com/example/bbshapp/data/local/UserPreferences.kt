package com.example.bbshapp.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.bbshapp.dataStore
import com.example.bbshapp.domain.models.MenuItem
import com.example.bbshapp.ui.bucket.domain.BucketUiState
import com.example.bbshapp.ui.bucket.domain.DishWithQuantity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json


class UserPreferences(
    private val context: Context,
) {

    private companion object {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val USER_PHONE = stringPreferencesKey("user_phone_number")
        val USER_BUCKET = stringPreferencesKey("user_bucket")
    }

    fun isLoggedIn(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[IS_LOGGED_IN] ?: false
        }
    }

    suspend fun setIsLoggedIn(isLoggedIn: Boolean) {
        withContext(Dispatchers.IO) {
            context.dataStore.edit {preferences ->
                preferences[IS_LOGGED_IN] = isLoggedIn
            }
        }
    }

    fun userPhone(): Flow<String> {
        return context.dataStore.data.map { preferences ->
            preferences[USER_PHONE] ?: "undefined"
        }
    }

    suspend fun setUserPhone(phone: String) {
        withContext(Dispatchers.IO) {
            context.dataStore.edit {preferences ->
                preferences[USER_PHONE] = phone
            }
        }
    }

    fun userBucket(): Flow<List<DishWithQuantity>> {
        return context.dataStore.data.map { preferences ->
            preferences[USER_BUCKET]?.let { json ->
                try {
                    Json.decodeFromString<List<DishWithQuantity>>(json)
                } catch (e: Exception) {
                    emptyList()
                }
            } ?: emptyList()
        }
    }

    suspend fun setUserBucket(bucket: List<DishWithQuantity>) {
        val json = Json.encodeToString(bucket)
        withContext(Dispatchers.IO) {
            context.dataStore.edit {preferences ->
                preferences[USER_BUCKET] = json
            }
        }
    }
}