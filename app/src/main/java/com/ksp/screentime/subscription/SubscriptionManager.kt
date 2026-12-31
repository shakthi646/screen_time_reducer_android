package com.ksp.screentime.subscription

import android.util.Log
import com.billingsdk.core.BillingSDK
import com.billingsdk.domain.BillingRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Singleton

/**
 * App-facing seam over the billing SDK: exposes the user's "pro" status as a
 * [StateFlow] so view models never talk to billing directly.
 *
 * [isPro] starts as `null` (unknown) and stays there until Google Play has been
 * queried at least once on this device, so callers can distinguish "still
 * loading" from "definitely not pro" — the trial gate depends on that
 * difference to avoid locking out a paying user on a cold, slow start.
 */
@Singleton
class SubscriptionManager @Inject constructor(
    private val billing: BillingRepository,
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val isPro: StateFlow<Boolean?> = billing.observePremiumStatus()
        .map { status ->
            when {
                status.isPremium -> true
                // Cache default before the first successful Play sync — a stored
                // `false` here means "never checked", not "not subscribed".
                status.lastSyncedMillis == 0L -> null
                else -> false
            }
        }
        .stateIn(scope, SharingStarted.Eagerly, null)

    /** Re-queries Google Play; silently skipped when the device is offline. */
    fun refresh() = BillingSDK.refreshPremiumStatusIfOnline()

    /**
     * Asks Google Play even when Android has not validated the network, which some
     * VPNs and restricted networks never pass. [refresh] skips those, and that would
     * leave [isPro] unknown forever. A failed query keeps the cached status.
     */
    suspend fun checkNow() {
        try {
            billing.syncPremiumFromPlay()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Subscription check failed", e)
        }
    }

    private companion object {
        const val TAG = "SubscriptionManager"
    }
}
