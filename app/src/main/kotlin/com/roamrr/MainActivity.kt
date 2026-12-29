package com.roamrr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.roamrr.core.AppEnvironment
import com.roamrr.designsystem.RoamrrSpacing
import com.roamrr.designsystem.RoamrrTheme
import com.roamrr.designsystem.components.MoneyText
import com.roamrr.designsystem.components.RoamrrButton
import com.roamrr.designsystem.components.RoamrrButtonKind
import com.roamrr.designsystem.components.RoamrrCard

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val environment = (application as RoamrrApplication).container.environment
        setContent {
            RoamrrTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RoamrrShell(environment = environment)
                }
            }
        }
    }
}

@Composable
private fun RoamrrShell(environment: AppEnvironment) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(RoamrrSpacing.PageMargin),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.brand_wordmark),
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = stringResource(R.string.brand_tagline),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = RoamrrSpacing.Sm)
        )
        Spacer(modifier = Modifier.height(RoamrrSpacing.Xl))
        RoamrrCard(modifier = Modifier.fillMaxWidth()) {
            MoneyText(
                amountMinor = 56_000L,
                currencyCode = "PHP",
                showSign = true,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.balance_owed_to_you),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.height(RoamrrSpacing.Lg))
        RoamrrButton(
            text = stringResource(R.string.action_create_trip),
            onClick = {}
        )
        Spacer(modifier = Modifier.height(RoamrrSpacing.Sm))
        RoamrrButton(
            text = stringResource(R.string.action_join_trip),
            onClick = {},
            kind = RoamrrButtonKind.Secondary
        )
        if (environment != AppEnvironment.PROD) {
            Text(
                text = stringResource(R.string.env_build_badge, environment.rawValue.uppercase()),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = RoamrrSpacing.Lg)
            )
        }
    }
}
