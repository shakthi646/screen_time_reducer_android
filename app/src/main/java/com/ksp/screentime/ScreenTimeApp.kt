package com.ksp.screentime

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.billingsdk.core.BillingSDK
import com.billingsdk.model.PaywallCustomization
import com.ksp.screentime.core.notification.NotificationChannels
import com.ksp.screentime.core.work.WorkScheduler
import com.ksp.screentime.ui.theme.DeepIndigoBright
import com.ksp.screentime.ui.theme.InkBlack
import com.ksp.screentime.ui.theme.MidnightBlueDeep
import com.ksp.screentime.ui.theme.SoftPurple
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Application entry point.
 *
 * - Bootstraps Hilt.
 * - Provides the WorkManager configuration so workers can use injected dependencies.
 * - Initialises the in-house billing SDK (Google Play Billing) for subscriptions.
 * - Creates persistent notification channels.
 * - Schedules recurring background work (daily rollover, usage aggregation, etc.).
 */
@HiltAndroidApp
class ScreenTimeApp : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var workScheduler: WorkScheduler

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(android.util.Log.INFO)
            .build()

    override fun onCreate() {
        // Must run before super.onCreate() so the Hilt singletons created during
        // component initialisation can resolve BillingSdkConfig from the holder.
        setupBilling()
        super.onCreate()
        setupNotificationChannels()
        workScheduler.scheduleRecurringJobs()
    }

    private fun setupNotificationChannels() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel(
                NotificationChannels.FOCUS,
                getString(R.string.notif_channel_focus),
                NotificationManager.IMPORTANCE_LOW
            ).apply { setShowBadge(false) }
        )
        nm.createNotificationChannel(
            NotificationChannel(
                NotificationChannels.REMINDERS,
                getString(R.string.notif_channel_reminders),
                NotificationManager.IMPORTANCE_DEFAULT
            )
        )
    }

    /**
     * Product ids come from [com.billingsdk.model.BillingSdkConfig.default] — the
     * subscription product `premium_plan` and the one-time product `lifetime_premium`.
     * The SDK discovers the base plans (monthly / yearly) under the subscription
     * product dynamically, so adding a plan in Play Console needs no app change.
     */
    private fun setupBilling() {
        BillingSDK.initialize(
            context = this,
            // Only used by optional host-side receipt verification; BillingClient
            // itself does not need it.
            publicKeyBase64 = "",
            enableLogging = BuildConfig.DEBUG,
            paywallCustomization = PaywallCustomization.Default.copy(
                appName = getString(R.string.app_name),
                premiumTitle = "Unlock Premium",
                subtitle = "Build healthier screen habits with every feature unlocked. " +
                    "Subscriptions renew automatically until cancelled in Google Play.",
                featureLines = listOf(
                    "Unlimited focus modes & sessions",
                    "Detailed usage analytics & trends",
                    "Custom challenges and streaks",
                    "Home screen widgets",
                    "All future premium features",
                ),
                gradientStart = MidnightBlueDeep,
                gradientEnd = DeepIndigoBright,
                accent = SoftPurple,
                onAccent = InkBlack,
                appIconResId = R.mipmap.ic_launcher,
            ),
        )
    }
}
