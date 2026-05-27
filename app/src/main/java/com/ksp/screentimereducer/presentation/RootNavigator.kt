package com.ksp.screentimereducer.presentation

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
import com.ksp.screentimereducer.presentation.main.MainShell
import com.ksp.screentimereducer.presentation.navigation.Routes
import com.ksp.screentimereducer.presentation.onboarding.OnboardingScreen
import com.ksp.screentimereducer.presentation.onboarding.OnboardingViewModel
import com.ksp.screentimereducer.presentation.subscription.AccessState
import com.ksp.screentimereducer.presentation.subscription.AccessViewModel
import com.ksp.screentimereducer.presentation.subscription.SubscriptionScreen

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
 * Gates the main app behind the trial / subscription check. When the free trial
 * has ended and there is no active subscription, the mandatory paywall is shown
 * in place of the app. A successful purchase flips access and reveals the shell.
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
        AccessState.BLOCKED -> SubscriptionScreen(mandatory = true, onDismiss = {})
        AccessState.GRANTED -> MainShell()
    }
}
