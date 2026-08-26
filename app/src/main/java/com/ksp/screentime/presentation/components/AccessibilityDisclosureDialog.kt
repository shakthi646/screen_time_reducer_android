package com.ksp.screentime.presentation.components

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.ksp.screentime.R

/**
 * Prominent disclosure for the accessibility service.
 *
 * The Play Accessibility API policy requires this to be shown *in normal app
 * usage, immediately before* the user is sent to Android's Accessibility
 * settings — it must spell out what the service accesses, what it is used for,
 * and that the data is not transmitted, and it must be dismissed by a
 * deliberate tap. Hence [DialogProperties] disables both the scrim tap and the
 * back press: an accidental dismissal would not count as informed consent.
 *
 * Do not route any UI to [Settings.ACTION_ACCESSIBILITY_SETTINGS] without
 * going through this dialog first.
 */
@Composable
fun AccessibilityDisclosureDialog(
    onDismiss: () -> Unit,
    onAccepted: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
        title = { Text(stringResource(R.string.accessibility_disclosure_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.accessibility_disclosure_intro),
                    style = MaterialTheme.typography.bodyMedium,
                )
                DisclosureSection(
                    title = R.string.accessibility_disclosure_reads_title,
                    body = R.string.accessibility_disclosure_reads_body,
                )
                DisclosureSection(
                    title = R.string.accessibility_disclosure_never_title,
                    body = R.string.accessibility_disclosure_never_body,
                )
                DisclosureSection(
                    title = R.string.accessibility_disclosure_use_title,
                    body = R.string.accessibility_disclosure_use_body,
                )
                DisclosureSection(
                    title = R.string.accessibility_disclosure_storage_title,
                    body = R.string.accessibility_disclosure_storage_body,
                )
                Text(
                    text = stringResource(R.string.accessibility_disclosure_revoke),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(onClick = onAccepted) {
                Text(stringResource(R.string.accessibility_disclosure_accept))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.accessibility_disclosure_decline))
            }
        },
    )
}

@Composable
private fun DisclosureSection(title: Int, body: Int) {
    Column {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = stringResource(body),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

/** Opens Android's Accessibility settings. Call only after the user accepted the disclosure. */
fun openAccessibilitySettings(context: android.content.Context) {
    context.startActivity(
        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
}
