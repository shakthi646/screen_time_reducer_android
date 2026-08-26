package com.ksp.screentime.presentation.subscription

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ksp.screentime.presentation.components.GradientCard
import com.ksp.screentime.ui.theme.AppGradients
import com.ksp.screentime.ui.theme.SoftPurpleLight
import com.revenuecat.purchases.Package
import com.revenuecat.purchases.PackageType

private val PREMIUM_BENEFITS = listOf(
    "Unlimited focus modes & sessions",
    "Detailed usage analytics & trends",
    "Custom challenges and streaks",
    "Home screen widgets",
    "All future premium features",
)

/**
 * Custom subscription / paywall screen.
 *
 * @param mandatory when true the trial has ended and access is gated — the close
 * button and "maybe later" affordances are hidden so the user must subscribe.
 * @param onDismiss invoked when the user closes the screen or finishes a purchase.
 */
@Composable
fun SubscriptionScreen(
    mandatory: Boolean,
    onDismiss: () -> Unit,
) {
    val vm: SubscriptionViewModel = hiltViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val activity = LocalContext.current.findActivity()
    var selected by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.purchased) {
        if (state.purchased) onDismiss()
    }

    val plans = remember(state.packages) { state.packages.sortedBy { it.sortOrder() } }

    LaunchedEffect(plans) {
        if (selected == null) {
            // Default to the annual plan (best value) when available.
            selected = (plans.firstOrNull { it.packageType == PackageType.ANNUAL } ?: plans.firstOrNull())
                ?.identifier
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
        ) {
            if (!mandatory) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
            } else {
                Spacer(Modifier.height(8.dp))
            }

            GradientCard(
                brush = AppGradients.Hero,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = 24.dp,
            ) {
                Column {
                    Text(
                        "ScreenTimeReducer",
                        color = SoftPurpleLight,
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Premium",
                        color = Color.White,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        if (mandatory) {
                            "Your free trial has ended. Subscribe to keep building healthier screen habits."
                        } else {
                            "Unlock everything ScreenTimeReducer has to offer."
                        },
                        color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            PREMIUM_BENEFITS.forEach { benefit ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        benefit,
                        modifier = Modifier.padding(start = 12.dp),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            when {
                state.loading -> Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator() }

                state.error != null && state.packages.isEmpty() -> {
                    Text(
                        state.error ?: "Something went wrong.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = vm::loadOfferings) { Text("Retry") }
                }

                state.packages.isEmpty() -> Text(
                    "No subscription plans are available right now. Please try again later.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                else -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    plans.forEach { pkg ->
                        PlanCard(
                            pkg = pkg,
                            selected = pkg.identifier == selected,
                            onClick = { selected = pkg.identifier },
                        )
                    }
                }
            }

            if (state.error != null && state.packages.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    state.error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {
                    val pkg = state.packages.firstOrNull { it.identifier == selected }
                    if (pkg != null && activity != null) vm.purchase(activity, pkg)
                },
                enabled = !state.purchasing && selected != null && activity != null,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(if (state.purchasing) "Processing…" else "Subscribe")
            }

            Spacer(Modifier.height(8.dp))

            TextButton(
                onClick = vm::restore,
                enabled = !state.purchasing,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Restore purchases")
            }

            Spacer(Modifier.height(8.dp))
            Text(
                "Subscription auto-renews until cancelled. Manage or cancel anytime in Google Play.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PlanCard(pkg: Package, selected: Boolean, onClick: () -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    val borderColor = if (selected) primary else MaterialTheme.colorScheme.outlineVariant
    val containerColor =
        if (selected) primary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(containerColor)
            .border(if (selected) 2.dp else 1.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SelectionTick(selected)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        pkg.planTitle(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    pkg.badgeLabel()?.let { label ->
                        Spacer(Modifier.width(8.dp))
                        BadgePill(label)
                    }
                }
                pkg.planSubtitle()?.let { subtitle ->
                    Spacer(Modifier.height(2.dp))
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                pkg.product.price.formatted,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun SelectionTick(selected: Boolean) {
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(if (selected) primary else Color.Transparent)
            .border(
                width = 2.dp,
                color = if (selected) primary else MaterialTheme.colorScheme.outline,
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(
                Icons.Rounded.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun BadgePill(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.Bold,
        )
    }
}

private fun Package.sortOrder(): Int = when (packageType) {
    PackageType.MONTHLY -> 0
    PackageType.ANNUAL -> 1
    PackageType.LIFETIME -> 2
    else -> 3
}

private fun Package.planTitle(): String = when (packageType) {
    PackageType.WEEKLY -> "Weekly"
    PackageType.MONTHLY -> "Monthly"
    PackageType.ANNUAL -> "Yearly"
    PackageType.LIFETIME -> "Lifetime"
    else -> product.title.substringBefore(" (").ifBlank { "Premium" }
}

private fun Package.planSubtitle(): String? = when (packageType) {
    PackageType.WEEKLY -> "Billed weekly"
    PackageType.MONTHLY -> "Billed monthly"
    PackageType.ANNUAL -> "Billed yearly"
    PackageType.LIFETIME -> "One-time payment"
    else -> null
}

private fun Package.badgeLabel(): String? = when (packageType) {
    PackageType.ANNUAL -> "BEST VALUE"
    PackageType.LIFETIME -> "BEST DEAL"
    else -> null
}

private fun Context.findActivity(): Activity? {
    var c: Context? = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}
