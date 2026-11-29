package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.MatchFilters
import com.example.data.model.MatchScope
import com.example.data.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kindred_session")

class SessionPreferences(private val context: Context) {

    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val IS_ONBOARDED = booleanPreferencesKey("is_onboarded")
        val USER_ID = stringPreferencesKey("user_id")
        val PHONE_NUMBER = stringPreferencesKey("phone_number")
        val COUNTRY_CODE = stringPreferencesKey("country_code")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val AGE = intPreferencesKey("age")
        val PRONOUNS = stringPreferencesKey("pronouns")
        val CITY = stringPreferencesKey("city")
        val COUNTRY = stringPreferencesKey("country")
        val COUNTRY_FLAG = stringPreferencesKey("country_flag")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val BIO = stringPreferencesKey("bio")
        val INTERESTS = stringPreferencesKey("interests")
        val LANGUAGES = stringPreferencesKey("languages")
        val LOOKING_FOR = stringPreferencesKey("looking_for")
        val PHOTO_URI = stringPreferencesKey("photo_uri")
        val STRIKE_COUNT = intPreferencesKey("strike_count")
        val IS_BANNED = booleanPreferencesKey("is_banned")
        val BAN_REASON = stringPreferencesKey("ban_reason")

        val MATCH_SCOPE = stringPreferencesKey("match_scope")
        val MAX_DISTANCE_KM = floatPreferencesKey("max_distance_km")
        val MIN_AGE = intPreferencesKey("min_age")
        val MAX_AGE = intPreferencesKey("max_age")
        val VERIFIED_ONLY = booleanPreferencesKey("verified_only")
        val LANGUAGE_FILTER = stringPreferencesKey("language_filter")
    }

    val sessionFlow: Flow<UserSession> = context.dataStore.data.map { prefs ->
        UserSession(
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
            isOnboarded = prefs[Keys.IS_ONBOARDED] ?: false,
            userId = prefs[Keys.USER_ID] ?: "",
            phoneNumber = prefs[Keys.PHONE_NUMBER] ?: "",
            countryCode = prefs[Keys.COUNTRY_CODE] ?: "+1",
            displayName = prefs[Keys.DISPLAY_NAME] ?: "",
            age = prefs[Keys.AGE] ?: 25,
            pronouns = prefs[Keys.PRONOUNS] ?: "They/Them",
            city = prefs[Keys.CITY] ?: "San Francisco",
            country = prefs[Keys.COUNTRY] ?: "United States",
            countryFlag = prefs[Keys.COUNTRY_FLAG] ?: "🇺🇸",
            latitude = prefs[Keys.LATITUDE] ?: 37.7749,
            longitude = prefs[Keys.LONGITUDE] ?: -122.4194,
            bio = prefs[Keys.BIO] ?: "",
            interests = prefs[Keys.INTERESTS] ?: "Travel,Coffee,Music",
            languages = prefs[Keys.LANGUAGES] ?: "English",
            lookingFor = prefs[Keys.LOOKING_FOR] ?: "Meaningful Connection",
            photoUri = prefs[Keys.PHOTO_URI] ?: "",
            strikeCount = prefs[Keys.STRIKE_COUNT] ?: 0,
            isBanned = prefs[Keys.IS_BANNED] ?: false,
            banReason = prefs[Keys.BAN_REASON] ?: ""
        )
    }

    val filtersFlow: Flow<MatchFilters> = context.dataStore.data.map { prefs ->
        val scopeStr = prefs[Keys.MATCH_SCOPE] ?: MatchScope.GLOBAL.name
        val scope = MatchScope.entries.firstOrNull { it.name == scopeStr } ?: MatchScope.GLOBAL
        MatchFilters(
            scope = scope,
            maxDistanceKm = prefs[Keys.MAX_DISTANCE_KM] ?: 5000f,
            minAge = prefs[Keys.MIN_AGE] ?: 18,
            maxAge = prefs[Keys.MAX_AGE] ?: 60,
            verifiedOnly = prefs[Keys.VERIFIED_ONLY] ?: false,
            languageFilter = prefs[Keys.LANGUAGE_FILTER] ?: "All"
        )
    }

    suspend fun savePhoneLogin(
        userId: String,
        fullPhone: String,
        countryCode: String,
        city: String,
        country: String,
        flag: String,
        lat: Double,
        lon: Double
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = true
            prefs[Keys.USER_ID] = userId
            prefs[Keys.PHONE_NUMBER] = fullPhone
            prefs[Keys.COUNTRY_CODE] = countryCode
            prefs[Keys.CITY] = city
            prefs[Keys.COUNTRY] = country
            prefs[Keys.COUNTRY_FLAG] = flag
            prefs[Keys.LATITUDE] = lat
            prefs[Keys.LONGITUDE] = lon
            prefs[Keys.IS_BANNED] = false
            prefs[Keys.BAN_REASON] = ""
            prefs[Keys.STRIKE_COUNT] = 0
        }
    }

    suspend fun saveOnboardingProfile(
        displayName: String,
        age: Int,
        pronouns: String,
        city: String,
        country: String,
        bio: String,
        interests: String,
        languages: String,
        lookingFor: String,
        photoUri: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_ONBOARDED] = true
            prefs[Keys.DISPLAY_NAME] = displayName
            prefs[Keys.AGE] = age
            prefs[Keys.PRONOUNS] = pronouns
            prefs[Keys.CITY] = city
            prefs[Keys.COUNTRY] = country
            prefs[Keys.BIO] = bio
            prefs[Keys.INTERESTS] = interests
            prefs[Keys.LANGUAGES] = languages
            prefs[Keys.LOOKING_FOR] = lookingFor
            if (photoUri.isNotBlank()) prefs[Keys.PHOTO_URI] = photoUri
        }
    }

    suspend fun updatePhotoUri(uri: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PHOTO_URI] = uri
        }
    }

    suspend fun updateLocation(lat: Double, lon: Double, city: String?, country: String?) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LATITUDE] = lat
            prefs[Keys.LONGITUDE] = lon
            if (!city.isNullOrBlank()) prefs[Keys.CITY] = city
            if (!country.isNullOrBlank()) prefs[Keys.COUNTRY] = country
        }
    }

    suspend fun recordStrike(newStrikeCount: Int, banned: Boolean, banReason: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.STRIKE_COUNT] = newStrikeCount
            prefs[Keys.IS_BANNED] = banned
            prefs[Keys.BAN_REASON] = banReason
        }
    }

    suspend fun updateFilters(filters: MatchFilters) {
        context.dataStore.edit { prefs ->
            prefs[Keys.MATCH_SCOPE] = filters.scope.name
            prefs[Keys.MAX_DISTANCE_KM] = filters.maxDistanceKm
            prefs[Keys.MIN_AGE] = filters.minAge
            prefs[Keys.MAX_AGE] = filters.maxAge
            prefs[Keys.VERIFIED_ONLY] = filters.verifiedOnly
            prefs[Keys.LANGUAGE_FILTER] = filters.languageFilter
        }
    }

    suspend fun signOut() {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = false
            prefs[Keys.IS_ONBOARDED] = false
            prefs[Keys.USER_ID] = ""
            prefs[Keys.PHONE_NUMBER] = ""
            prefs[Keys.DISPLAY_NAME] = ""
            prefs[Keys.IS_BANNED] = false
            prefs[Keys.BAN_REASON] = ""
            prefs[Keys.STRIKE_COUNT] = 0
        }
    }
}
