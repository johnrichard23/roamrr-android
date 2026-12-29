package com.roamrr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.roamrr.core.AppEnvironment
import com.roamrr.designsystem.RoamrrSpacing
import com.roamrr.designsystem.RoamrrTheme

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
            text = "Roamrr",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Roam together.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = RoamrrSpacing.Sm)
        )
        if (environment != AppEnvironment.PROD) {
            Text(
                text = "${environment.rawValue.uppercase()} build",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = RoamrrSpacing.Lg)
            )
        }
    }
}
