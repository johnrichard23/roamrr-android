package com.roamrr.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Luggage
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.roamrr.R
import com.roamrr.auth.WelcomeScreen
import com.roamrr.core.AppEnvironment
import com.roamrr.data.MockData
import com.roamrr.settings.SettingsScreen
import com.roamrr.trips.TripsHomeScreen
import kotlinx.coroutines.launch

private enum class RootTab {
    TRIPS,
    SETTINGS
}

@Composable
fun RoamrrApp(environment: AppEnvironment) {
    var isSignedIn by rememberSaveable { mutableStateOf(false) }

    if (!isSignedIn) {
        WelcomeScreen(
            environment = environment,
            onContinueWithGoogle = { isSignedIn = true },
            onContinueWithFacebook = { isSignedIn = true },
            onContinueWithApple = { isSignedIn = true }
        )
    } else {
        SignedInShell(onSignOut = { isSignedIn = false })
    }
}

@Composable
private fun SignedInShell(onSignOut: () -> Unit) {
    var selectedTab by rememberSaveable { mutableStateOf(RootTab.TRIPS) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                NavigationBarItem(
                    selected = selectedTab == RootTab.TRIPS,
                    onClick = { selectedTab = RootTab.TRIPS },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == RootTab.TRIPS) {
                                Icons.Filled.Luggage
                            } else {
                                Icons.Outlined.Luggage
                            },
                            contentDescription = stringResource(R.string.nav_trips)
                        )
                    },
                    label = { Text(stringResource(R.string.nav_trips)) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == RootTab.SETTINGS,
                    onClick = { selectedTab = RootTab.SETTINGS },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == RootTab.SETTINGS) {
                                Icons.Filled.Tune
                            } else {
                                Icons.Outlined.Tune
                            },
                            contentDescription = stringResource(R.string.nav_settings)
                        )
                    },
                    label = { Text(stringResource(R.string.nav_settings)) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            RootTab.TRIPS -> TripsHomeScreen(
                trips = MockData.trips,
                onCreateTrip = {
                    scope.launch { snackbarHostState.showSnackbar("New trip coming next") }
                },
                onSeeAllPast = {
                    scope.launch { snackbarHostState.showSnackbar("Past trips list coming next") }
                },
                onOpenTrip = { trip ->
                    scope.launch { snackbarHostState.showSnackbar("Opened ${trip.title}") }
                },
                modifier = Modifier.padding(innerPadding)
            )

            RootTab.SETTINGS -> SettingsScreen(
                me = MockData.me,
                onSignOut = onSignOut,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
