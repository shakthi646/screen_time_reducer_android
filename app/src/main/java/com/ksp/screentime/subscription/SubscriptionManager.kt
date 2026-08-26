package com.ksp.screentime.subscription

import android.app.Activity
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.Offering
import com.revenuecat.purchases.Package
import com.revenuecat.purchases.PurchaseParams
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.getCustomerInfoWith
import com.revenuecat.purchases.getOfferingsWith
import com.revenuecat.purchases.interfaces.UpdatedCustomerInfoListener
import com.revenuecat.purchases.purchaseWith
import com.revenuecat.purchases.restorePurchasesWith
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Thin wrapper around the RevenueCat SDK that exposes the user's "pro" status
 * as a [StateFlow] and offers purchase / restore helpers.
 *
 * Pro status is derived from active entitlements; any active entitlement grants
 * full access. [isPro] starts as `null` (unknown) until the first CustomerInfo
 * arrives, so callers can distinguish "still loading" from "definitely not pro".
 */
@Singleton
class SubscriptionManager @Inject constructor() {

    private val _isPro = MutableStateFlow<Boolean?>(null)
    val isPro: StateFlow<Boolean?> = _isPro.asStateFlow()

    init {
        if (Purchases.isConfigured) {
            Purchases.sharedInstance.updatedCustomerInfoListener =
                UpdatedCustomerInfoListener { info -> _isPro.value = info.isPro() }
            refresh()
        } else {
            // Purchases never configured (no API key) — treat as not pro so the
            // trial gate still works rather than hanging on "loading" forever.
            _isPro.value = false
        }
    }

    fun refresh() {
        if (!Purchases.isConfigured) return
        Purchases.sharedInstance.getCustomerInfoWith(
            onError = { /* keep previous value */ },
            onSuccess = { info -> _isPro.value = info.isPro() },
        )
    }

    fun fetchCurrentOffering(
        onResult: (Offering?) -> Unit,
        onError: (String) -> Unit,
    ) {
        if (!Purchases.isConfigured) {
            onError("Purchases are not available right now.")
            return
        }
        Purchases.sharedInstance.getOfferingsWith(
            onError = { onError(it.message) },
            onSuccess = { offerings -> onResult(offerings.current) },
        )
    }

    fun purchase(
        activity: Activity,
        pkg: Package,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
        onCancelled: () -> Unit,
    ) {
        if (!Purchases.isConfigured) {
            onError("Purchases are not available right now.")
            return
        }
        Purchases.sharedInstance.purchaseWith(
            PurchaseParams.Builder(activity, pkg).build(),
            onError = { error, userCancelled ->
                if (userCancelled) onCancelled() else onError(error.message)
            },
            onSuccess = { _, info ->
                _isPro.value = info.isPro()
                onSuccess()
            },
        )
    }

    fun restore(
        onSuccess: (Boolean) -> Unit,
        onError: (String) -> Unit,
    ) {
        if (!Purchases.isConfigured) {
            onError("Purchases are not available right now.")
            return
        }
        Purchases.sharedInstance.restorePurchasesWith(
            onError = { onError(it.message) },
            onSuccess = { info ->
                val pro = info.isPro()
                _isPro.value = pro
                onSuccess(pro)
            },
        )
    }

    private fun CustomerInfo.isPro(): Boolean = entitlements.active.isNotEmpty()
}
