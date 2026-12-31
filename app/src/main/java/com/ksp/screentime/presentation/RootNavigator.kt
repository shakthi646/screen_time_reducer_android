package com.ksp.screentime.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ksp.screentime.presentation.main.MainShell
import com.ksp.screentime.presentation.navigation.Routes
import com.ksp.screentime.presentation.onboarding.OnboardingScreen
import com.ksp.screentime.presentation.onboarding.OnboardingViewModel
import com.ksp.screentime.presentation.subscription.AccessState
import com.ksp.screentime.presentation.subscription.AccessViewModel
import com.ksp.screentime.presentation.subscription.ConnectionRequiredScreen
import com.ksp.screentime.presentation.subscription.PaywallGateScreen

@Composable
fun RootNavigator() {
    val navController: NavHostController = rememberNavController()
    val gateViewModel: OnboardingViewModel = hiltViewModel()
    val state by gateViewModel.state.collectAsStateWithLifecycle()

    val startDestination = when {
        state.loading -> null
        state.onboardingComplete -> Routes.ROOT
        else -> Routes.ONBOARDING
    }

    // We render an empty surface while the preferences flow has yet to
    // emit; this is typically a single frame and prevents a flash of the
    // wrong start destination.
    if (startDestination == null) return

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onFinished = {
                    navController.navigate(Routes.ROOT) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.ROOT) { AccessGate() }
    }
}

/**
 * Gates the main app behind the subscription check. New installs without a plan, and
 * existing users whose in-app trial has ended, see the mandatory paywall in place of
 * the app. A successful purchase flips access and reveals the shell.
 */
@Composable
private fun AccessGate() {
    val accessViewModel: AccessViewModel = hiltViewModel()
    val access by accessViewModel.access.collectAsStateWithLifecycle()

    when (access) {
        AccessState.LOADING -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) { CircularProgressIndicator() }
        AccessState.SUBSCRIPTION_REQUIRED -> PaywallGateScreen(trialEnded = false)
        AccessState.TRIAL_ENDED -> PaywallGateScreen(trialEnded = true)
        AccessState.UNVERIFIED -> ConnectionRequiredScreen(onRetry = accessViewModel::retryCheck)
        AccessState.GRANTED -> MainShell()
    }
}
