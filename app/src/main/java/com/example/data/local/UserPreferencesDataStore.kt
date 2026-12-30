package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.BiologicalSex
import com.example.data.StomachState
import com.example.data.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pegelDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pegel_preferences"
)

class UserPreferencesDataStore(private val context: Context) {

    private object Keys {
        val WEIGHT_KG = doublePreferencesKey("weight_kg")
        val HEIGHT_CM = intPreferencesKey("height_cm")
        val SEX = stringPreferencesKey("sex")
        val AGE_YEARS = intPreferencesKey("age_years")
        val DEFAULT_STOMACH = stringPreferencesKey("default_stomach")
        val ELIMINATION_RATE = doublePreferencesKey("elimination_rate")
        val NOTIFY_05 = booleanPreferencesKey("notify_05")
        val NOTIFY_00 = booleanPreferencesKey("notify_00")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    }

    val userProfile: Flow<UserProfile> = context.pegelDataStore.data.map { prefs ->
        val sexName = prefs[Keys.SEX]
        val stomachName = prefs[Keys.DEFAULT_STOMACH]
        UserProfile(
            weightKg = (prefs[Keys.WEIGHT_KG] ?: 75.0).coerceIn(35.0, 220.0),
            heightCm = (prefs[Keys.HEIGHT_CM] ?: 176).coerceIn(120, 230),
            sex = BiologicalSex.entries.find { it.name == sexName } ?: BiologicalSex.MALE,
            ageYears = (prefs[Keys.AGE_YEARS] ?: 26).coerceIn(16, 100),
            defaultStomachState = StomachState.entries.find { it.name == stomachName }
                ?: StomachState.NORMAL,
            eliminationRatePerHour = (prefs[Keys.ELIMINATION_RATE] ?: 0.12).coerceIn(0.08, 0.20),
            notifyAt05 = prefs[Keys.NOTIFY_05] ?: false,
            notifyAt00 = prefs[Keys.NOTIFY_00] ?: false,
            onboardingDone = prefs[Keys.ONBOARDING_DONE] ?: false
        )
    }

    suspend fun updateProfile(transform: (UserProfile) -> UserProfile) {
        context.pegelDataStore.edit { prefs ->
            val current = UserProfile(
                weightKg = prefs[Keys.WEIGHT_KG] ?: 75.0,
                heightCm = prefs[Keys.HEIGHT_CM] ?: 176,
                sex = BiologicalSex.entries.find { it.name == prefs[Keys.SEX] }
                    ?: BiologicalSex.MALE,
                ageYears = prefs[Keys.AGE_YEARS] ?: 26,
                defaultStomachState = StomachState.entries.find { it.name == prefs[Keys.DEFAULT_STOMACH] }
                    ?: StomachState.NORMAL,
                eliminationRatePerHour = prefs[Keys.ELIMINATION_RATE] ?: 0.12,
                notifyAt05 = prefs[Keys.NOTIFY_05] ?: false,
                notifyAt00 = prefs[Keys.NOTIFY_00] ?: false,
                onboardingDone = prefs[Keys.ONBOARDING_DONE] ?: false
            )
            val updated = transform(current)
            prefs[Keys.WEIGHT_KG] = updated.weightKg.coerceIn(35.0, 220.0)
            prefs[Keys.HEIGHT_CM] = updated.heightCm.coerceIn(120, 230)
            prefs[Keys.SEX] = updated.sex.name
            prefs[Keys.AGE_YEARS] = updated.ageYears.coerceIn(16, 100)
            prefs[Keys.DEFAULT_STOMACH] = updated.defaultStomachState.name
            prefs[Keys.ELIMINATION_RATE] = updated.eliminationRatePerHour.coerceIn(0.08, 0.20)
            prefs[Keys.NOTIFY_05] = updated.notifyAt05
            prefs[Keys.NOTIFY_00] = updated.notifyAt00
            prefs[Keys.ONBOARDING_DONE] = updated.onboardingDone
        }
    }
}
