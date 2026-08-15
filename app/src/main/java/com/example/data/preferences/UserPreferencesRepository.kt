package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DarkModeConfig
import com.example.model.ThemePreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "remindershi_preferences")

class UserPreferencesRepository(private val context: Context) {

    private val dataStore = context.dataStore

    val isOnboardingCompleted: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_ONBOARDING_COMPLETED] ?: false
    }

    val themePreset: Flow<ThemePreset> = dataStore.data.map { prefs ->
        val name = prefs[KEY_THEME_PRESET] ?: ThemePreset.NATURAL_TONES.name
        runCatching { ThemePreset.valueOf(name) }.getOrDefault(ThemePreset.NATURAL_TONES)
    }

    val darkModeConfig: Flow<DarkModeConfig> = dataStore.data.map { prefs ->
        val name = prefs[KEY_DARK_MODE] ?: DarkModeConfig.SYSTEM.name
        runCatching { DarkModeConfig.valueOf(name) }.getOrDefault(DarkModeConfig.SYSTEM)
    }

    val emergencyPin: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_EMERGENCY_PIN] ?: "1234"
    }

    val isBiometricEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_BIOMETRIC_ENABLED] ?: false
    }

    val isCommitmentLockEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_COMMITMENT_LOCK] ?: false
    }

    val defaultGracePeriodMinutes: Flow<Int> = dataStore.data.map { prefs ->
        prefs[KEY_GRACE_PERIOD_MINUTES] ?: 5
    }

    val isEscalatingNudgesEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_ESCALATING_NUDGES] ?: true
    }

    val isSoundHapticEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_SOUND_HAPTIC] ?: true
    }

    val blockedPackages: Flow<Set<String>> = dataStore.data.map { prefs ->
        prefs[KEY_BLOCKED_PACKAGES] ?: defaultDistractingPackages
    }

    val activeFocusTaskId: Flow<Long> = dataStore.data.map { prefs ->
        prefs[KEY_ACTIVE_FOCUS_TASK_ID] ?: -1L
    }

    val activeFocusStartTime: Flow<Long> = dataStore.data.map { prefs ->
        prefs[KEY_ACTIVE_FOCUS_START_TIME] ?: 0L
    }

    val activeFocusDurationMinutes: Flow<Int> = dataStore.data.map { prefs ->
        prefs[KEY_ACTIVE_FOCUS_DURATION_MINUTES] ?: 25
    }

    val currentStreak: Flow<Int> = dataStore.data.map { prefs ->
        prefs[KEY_CURRENT_STREAK] ?: 0
    }

    val bestStreak: Flow<Int> = dataStore.data.map { prefs ->
        prefs[KEY_BEST_STREAK] ?: 0
    }

    // Detailed User Profile Customization
    val userName: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_USER_NAME] ?: "RS"
    }

    val userEmail: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_USER_EMAIL] ?: "hello@focus.app"
    }

    val userBio: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_USER_BIO] ?: "Locking distractions & staying accountable."
    }

    val userProfilePhotoUri: Flow<String?> = dataStore.data.map { prefs ->
        prefs[KEY_USER_PHOTO_URI]
    }

    val userDailyGoalMinutes: Flow<Int> = dataStore.data.map { prefs ->
        prefs[KEY_USER_DAILY_GOAL_MINUTES] ?: 120
    }

    val userEmergencyContactName: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_USER_EMERGENCY_CONTACT_NAME] ?: "Accountability Partner"
    }

    val userEmergencyContactInfo: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_USER_EMERGENCY_CONTACT_INFO] ?: ""
    }

    val userCommitmentLevel: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_USER_COMMITMENT_LEVEL] ?: "Strict Lockdown"
    }

    suspend fun setUserProfile(
        name: String,
        email: String,
        bio: String,
        photoUri: String?,
        dailyGoalMinutes: Int,
        emergencyContactName: String,
        emergencyContactInfo: String,
        commitmentLevel: String
    ) {
        dataStore.edit { prefs ->
            prefs[KEY_USER_NAME] = name
            prefs[KEY_USER_EMAIL] = email
            prefs[KEY_USER_BIO] = bio
            if (photoUri != null) {
                prefs[KEY_USER_PHOTO_URI] = photoUri
            } else {
                prefs.remove(KEY_USER_PHOTO_URI)
            }
            prefs[KEY_USER_DAILY_GOAL_MINUTES] = dailyGoalMinutes
            prefs[KEY_USER_EMERGENCY_CONTACT_NAME] = emergencyContactName
            prefs[KEY_USER_EMERGENCY_CONTACT_INFO] = emergencyContactInfo
            prefs[KEY_USER_COMMITMENT_LEVEL] = commitmentLevel
        }
    }

    suspend fun setUserPhotoUri(photoUri: String?) {
        dataStore.edit { prefs ->
            if (photoUri != null) {
                prefs[KEY_USER_PHOTO_URI] = photoUri
            } else {
                prefs.remove(KEY_USER_PHOTO_URI)
            }
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[KEY_ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setThemePreset(preset: ThemePreset) {
        dataStore.edit { it[KEY_THEME_PRESET] = preset.name }
    }

    suspend fun setDarkModeConfig(config: DarkModeConfig) {
        dataStore.edit { it[KEY_DARK_MODE] = config.name }
    }

    suspend fun setEmergencyPin(pin: String) {
        dataStore.edit { it[KEY_EMERGENCY_PIN] = pin }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_BIOMETRIC_ENABLED] = enabled }
    }

    suspend fun setCommitmentLock(enabled: Boolean) {
        dataStore.edit { it[KEY_COMMITMENT_LOCK] = enabled }
    }

    suspend fun setGracePeriodMinutes(minutes: Int) {
        dataStore.edit { it[KEY_GRACE_PERIOD_MINUTES] = minutes }
    }

    suspend fun setEscalatingNudges(enabled: Boolean) {
        dataStore.edit { it[KEY_ESCALATING_NUDGES] = enabled }
    }

    suspend fun setSoundHaptic(enabled: Boolean) {
        dataStore.edit { it[KEY_SOUND_HAPTIC] = enabled }
    }

    suspend fun setBlockedPackages(packages: Set<String>) {
        dataStore.edit { it[KEY_BLOCKED_PACKAGES] = packages }
    }

    suspend fun toggleBlockedPackage(packageName: String) {
        dataStore.edit { prefs ->
            val current = (prefs[KEY_BLOCKED_PACKAGES] ?: defaultDistractingPackages).toMutableSet()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                current.add(packageName)
            }
            prefs[KEY_BLOCKED_PACKAGES] = current
        }
    }

    suspend fun setActiveFocusSession(taskId: Long, startTime: Long, durationMinutes: Int) {
        dataStore.edit { prefs ->
            prefs[KEY_ACTIVE_FOCUS_TASK_ID] = taskId
            prefs[KEY_ACTIVE_FOCUS_START_TIME] = startTime
            prefs[KEY_ACTIVE_FOCUS_DURATION_MINUTES] = durationMinutes
        }
    }

    suspend fun clearActiveFocusSession() {
        dataStore.edit { prefs ->
            prefs[KEY_ACTIVE_FOCUS_TASK_ID] = -1L
            prefs[KEY_ACTIVE_FOCUS_START_TIME] = 0L
            prefs[KEY_ACTIVE_FOCUS_DURATION_MINUTES] = 0
        }
    }

    suspend fun updateStreakOnTaskCompletion(): Int {
        val todayEpochDay = System.currentTimeMillis() / (1000 * 60 * 60 * 24)
        var newStreak = 1
        dataStore.edit { prefs ->
            val lastDay = prefs[KEY_LAST_COMPLETED_EPOCH_DAY] ?: 0L
            val current = prefs[KEY_CURRENT_STREAK] ?: 0
            val best = prefs[KEY_BEST_STREAK] ?: 0
            val freezeDay = prefs[KEY_STREAK_FREEZE_USED_DAY] ?: 0L

            when {
                lastDay == todayEpochDay -> {
                    // Already completed a task today, keep streak
                    newStreak = current
                }
                lastDay == todayEpochDay - 1 -> {
                    // Consecutive day
                    newStreak = current + 1
                }
                lastDay == todayEpochDay - 2 && freezeDay != todayEpochDay - 1 -> {
                    // One day missed: Use streak freeze!
                    prefs[KEY_STREAK_FREEZE_USED_DAY] = todayEpochDay - 1
                    newStreak = current + 1
                }
                else -> {
                    // Streak reset
                    newStreak = 1
                }
            }

            prefs[KEY_CURRENT_STREAK] = newStreak
            prefs[KEY_LAST_COMPLETED_EPOCH_DAY] = todayEpochDay
            if (newStreak > best) {
                prefs[KEY_BEST_STREAK] = newStreak
            }
        }
        return newStreak
    }

    suspend fun getBlockedPackagesDirect(): Set<String> {
        return dataStore.data.first()[KEY_BLOCKED_PACKAGES] ?: defaultDistractingPackages
    }

    suspend fun getActiveFocusTaskIdDirect(): Long {
        return dataStore.data.first()[KEY_ACTIVE_FOCUS_TASK_ID] ?: -1L
    }

    suspend fun getEmergencyPinDirect(): String {
        return dataStore.data.first()[KEY_EMERGENCY_PIN] ?: "1234"
    }

    companion object {
        val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val KEY_THEME_PRESET = stringPreferencesKey("theme_preset")
        val KEY_DARK_MODE = stringPreferencesKey("dark_mode")
        val KEY_EMERGENCY_PIN = stringPreferencesKey("emergency_pin")
        val KEY_BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val KEY_COMMITMENT_LOCK = booleanPreferencesKey("commitment_lock") // Device Admin
        val KEY_GRACE_PERIOD_MINUTES = intPreferencesKey("grace_period_minutes")
        val KEY_ESCALATING_NUDGES = booleanPreferencesKey("escalating_nudges")
        val KEY_SOUND_HAPTIC = booleanPreferencesKey("sound_haptic")
        val KEY_BLOCKED_PACKAGES = stringSetPreferencesKey("blocked_packages")
        val KEY_ACTIVE_FOCUS_TASK_ID = longPreferencesKey("active_focus_task_id")
        val KEY_ACTIVE_FOCUS_START_TIME = longPreferencesKey("active_focus_start_time")
        val KEY_ACTIVE_FOCUS_DURATION_MINUTES = intPreferencesKey("active_focus_duration_minutes")
        val KEY_CURRENT_STREAK = intPreferencesKey("current_streak")
        val KEY_BEST_STREAK = intPreferencesKey("best_streak")
        val KEY_LAST_COMPLETED_EPOCH_DAY = longPreferencesKey("last_completed_epoch_day")
        val KEY_STREAK_FREEZE_USED_DAY = longPreferencesKey("streak_freeze_used_day")
        val KEY_USER_NAME = stringPreferencesKey("user_name")
        val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        val KEY_USER_BIO = stringPreferencesKey("user_bio")
        val KEY_USER_PHOTO_URI = stringPreferencesKey("user_photo_uri")
        val KEY_USER_DAILY_GOAL_MINUTES = intPreferencesKey("user_daily_goal_minutes")
        val KEY_USER_EMERGENCY_CONTACT_NAME = stringPreferencesKey("user_emergency_contact_name")
        val KEY_USER_EMERGENCY_CONTACT_INFO = stringPreferencesKey("user_emergency_contact_info")
        val KEY_USER_COMMITMENT_LEVEL = stringPreferencesKey("user_commitment_level")

        val defaultDistractingPackages = setOf(
            "com.instagram.android",
            "com.zhiliaoapp.musically",
            "com.ss.android.ugc.trill",
            "com.facebook.katana",
            "com.twitter.android",
            "com.reddit.frontpage",
            "com.snapchat.android",
            "com.google.android.youtube",
            "com.netflix.mediaclient",
            "tv.twitch.android.app",
            "com.pinterest",
            "com.tinder",
            "com.discord"
        )
    }

    suspend fun clearAll() {
        dataStore.edit { it.clear() }
    }
}
