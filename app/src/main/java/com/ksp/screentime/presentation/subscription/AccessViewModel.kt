package com.ksp.screentime.presentation.subscription

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksp.screentime.domain.repository.PreferencesRepository
import com.ksp.screentime.subscription.SubscriptionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

enum class AccessState { LOADING, GRANTED, BLOCKED }

/**
 * Decides whether the user may use the app. Access is granted while a subscription
 * is active or while the 3-day free trial is still running; otherwise it is blocked
 * and the mandatory paywall is shown.
 */
@HiltViewModel
class AccessViewModel @Inject constructor(
    private val prefs: PreferencesRepository,
    private val subscription: SubscriptionManager,
) : ViewModel() {

    init {
        // Stamp the trial start on first use; no-op afterwards.
        viewModelScope.launch { prefs.ensureTrialStarted() }
    }

    // Re-evaluates periodically so the gate flips when the trial elapses live.
    private val clock = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(TimeUnit.SECONDS.toMillis(30))
        }
    }

    val access: StateFlow<AccessState> = combine(
        prefs.preferences,
        subscription.isPro,
        clock,
    ) { preferences, isPro, now ->
        val trialStart = preferences.trialStartMillis
        when {
            isPro == true -> AccessState.GRANTED
            trialStart == 0L -> AccessState.GRANTED // trial stamp still being written
            now < trialStart + TRIAL_DURATION_MS -> AccessState.GRANTED
            isPro == null -> AccessState.LOADING // trial over, subscription status unknown
            else -> AccessState.BLOCKED
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccessState.LOADING)

    companion object {
        val TRIAL_DURATION_MS: Long = TimeUnit.DAYS.toMillis(3)
    }
}
