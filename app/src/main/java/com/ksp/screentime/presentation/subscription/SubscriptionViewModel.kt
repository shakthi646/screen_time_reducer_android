package com.ksp.screentime.presentation.subscription

import android.app.Activity
import androidx.lifecycle.ViewModel
import com.ksp.screentime.subscription.SubscriptionManager
import com.revenuecat.purchases.Package
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class SubscriptionUiState(
    val loading: Boolean = true,
    val packages: List<Package> = emptyList(),
    val purchasing: Boolean = false,
    val purchased: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class SubscriptionViewModel @Inject constructor(
    private val manager: SubscriptionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(SubscriptionUiState())
    val state: StateFlow<SubscriptionUiState> = _state.asStateFlow()

    init {
        loadOfferings()
    }

    fun loadOfferings() {
        _state.update { it.copy(loading = true, error = null) }
        manager.fetchCurrentOffering(
            onResult = { offering ->
                _state.update {
                    it.copy(loading = false, packages = offering?.availablePackages.orEmpty())
                }
            },
            onError = { msg -> _state.update { it.copy(loading = false, error = msg) } },
        )
    }

    fun purchase(activity: Activity, pkg: Package) {
        _state.update { it.copy(purchasing = true, error = null) }
        manager.purchase(
            activity = activity,
            pkg = pkg,
            onSuccess = { _state.update { it.copy(purchasing = false, purchased = true) } },
            onError = { msg -> _state.update { it.copy(purchasing = false, error = msg) } },
            onCancelled = { _state.update { it.copy(purchasing = false) } },
        )
    }

    fun restore() {
        _state.update { it.copy(purchasing = true, error = null) }
        manager.restore(
            onSuccess = { pro ->
                _state.update {
                    it.copy(
                        purchasing = false,
                        purchased = pro,
                        error = if (pro) null else "No active subscription found.",
                    )
                }
            },
            onError = { msg -> _state.update { it.copy(purchasing = false, error = msg) } },
        )
    }
}
