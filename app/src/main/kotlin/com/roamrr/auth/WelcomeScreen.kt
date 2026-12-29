package com.roamrr.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.roamrr.R
import com.roamrr.core.AppEnvironment
import com.roamrr.designsystem.RoamrrSpacing
import com.roamrr.designsystem.components.RoamrrButton
import com.roamrr.designsystem.components.RoamrrButtonKind

@Composable
fun WelcomeScreen(
    environment: AppEnvironment,
    onContinueWithGoogle: () -> Unit,
    onContinueWithFacebook: () -> Unit,
    onContinueWithApple: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = RoamrrSpacing.PageMargin, vertical = RoamrrSpacing.Xl),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (environment != AppEnvironment.PROD) {
            Text(
                text = stringResource(R.string.env_build_badge, environment.rawValue.uppercase()),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.brand_wordmark),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(RoamrrSpacing.Sm))
            Text(
                text = stringResource(R.string.brand_tagline),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(RoamrrSpacing.Lg))
            Text(
                text = stringResource(R.string.auth_privacy_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        RoamrrButton(
            text = stringResource(R.string.auth_continue_google),
            onClick = onContinueWithGoogle,
            kind = RoamrrButtonKind.Primary
        )
        Spacer(modifier = Modifier.height(RoamrrSpacing.Sm))
        RoamrrButton(
            text = stringResource(R.string.auth_continue_facebook),
            onClick = onContinueWithFacebook,
            kind = RoamrrButtonKind.Secondary
        )
        Spacer(modifier = Modifier.height(RoamrrSpacing.Sm))
        RoamrrButton(
            text = stringResource(R.string.auth_continue_apple),
            onClick = onContinueWithApple,
            kind = RoamrrButtonKind.Secondary
        )
    }
}
