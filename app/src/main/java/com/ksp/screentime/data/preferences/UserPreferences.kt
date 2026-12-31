package com.ksp.screentime.data.preferences

/**
 * Snapshot of the user's persisted preferences. Held in memory by the
 * preferences repository and streamed from DataStore.
 */
data class UserPreferences(
    val onboardingComplete: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColors: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val defaultDelaySeconds: Int = 5,
    val focusStreak: Int = 0,
    val totalXp: Int = 0,
    val lastFocusCompletedDate: Long = 0L,
    /** Epoch millis when the free trial began (0 = not started yet). */
    val trialStartMillis: Long = 0L,
    /**
     * True for installs that finished onboarding after the up-front paywall shipped:
     * they need a plan (or a Google Play free trial) to enter the app. Existing users
     * keep `false` and stay on the in-app trial.
     */
    val subscriptionRequired: Boolean = false,
)

enum class ThemeMode { LIGHT, DARK, SYSTEM }
