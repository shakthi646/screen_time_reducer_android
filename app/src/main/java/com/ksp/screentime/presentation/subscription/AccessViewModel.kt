package com.ksp.screentime.presentation.subscription

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksp.screentime.domain.repository.PreferencesRepository
import com.ksp.screentime.subscription.SubscriptionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 * Decides whether the user may use the app. New installs need an active plan (a
 * Google Play free trial counts as one); users from before that rule keep the 3-day
 * in-app trial. See [resolveAccess] for the rules.
 */
@HiltViewModel
class AccessViewModel @Inject constructor(
    private val prefs: PreferencesRepository,
    private val subscription: SubscriptionManager,
) : ViewModel() {

    init {
        // Stamp the trial start on first use; no-op afterwards and for new installs.
        viewModelScope.launch { prefs.ensureTrialStarted() }
        if (subscription.isPro.value == null) checkSubscription()
    }

    // Re-evaluates periodically so the gate flips when the trial elapses live.
    private val clock = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(TimeUnit.SECONDS.toMillis(30))
        }
    }

    private val checkAttempt = MutableStateFlow(0)

    // Each attempt gets its own window before we stop showing a spinner.
    private val checkTimedOut = checkAttempt.flatMapLatest {
        flow {
            emit(false)
            delay(CHECK_TIMEOUT_MS)
            emit(true)
        }
    }

    val access: StateFlow<AccessState> = combine(
        prefs.preferences,
        subscription.isPro,
        clock,
        checkTimedOut,
    ) { preferences, isPro, now, timedOut ->
        resolveAccess(
            isPro = isPro,
            subscriptionRequired = preferences.subscriptionRequired,
            trialStartMillis = preferences.trialStartMillis,
            now = now,
            checkTimedOut = timedOut,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccessState.LOADING)

    /** Asks Google Play again after [AccessState.UNVERIFIED]. */
    fun retryCheck() {
        checkAttempt.update { it + 1 }
        checkSubscription()
    }

    private fun checkSubscription() {
        viewModelScope.launch { subscription.checkNow() }
    }

    private companion object {
        val CHECK_TIMEOUT_MS: Long = TimeUnit.SECONDS.toMillis(8)
    }
}
