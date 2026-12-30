package com.roamrr.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.roamrr.BuildConfig
import com.roamrr.R
import com.roamrr.auth.WelcomeScreen
import com.roamrr.core.AppEnvironment
import com.roamrr.data.CreateTripDraft
import com.roamrr.data.MockData
import com.roamrr.data.MockTrip
import com.roamrr.data.TripStatus
import com.roamrr.designsystem.RoamrrMotion
import com.roamrr.settings.SettingsScreen
import com.roamrr.trips.CreateTripScreen
import com.roamrr.trips.TripsHomeScreen
import kotlinx.coroutines.launch
import java.util.UUID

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
    var showCreateTrip by rememberSaveable { mutableStateOf(false) }
    val trips = remember { mutableStateListOf<MockTrip>().apply { addAll(MockData.trips) } }
    val tripsSnapshot by remember { derivedStateOf { trips.toList() } }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                RoamrrBottomBar(
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it }
                )
            }
        ) { innerPadding ->
            when (selectedTab) {
                RootTab.TRIPS -> TripsHomeScreen(
                    trips = tripsSnapshot,
                    onCreateTrip = { showCreateTrip = true },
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
                    tripCount = trips.size,
                    appVersion = BuildConfig.VERSION_NAME,
                    onActionClick = { item ->
                        scope.launch { snackbarHostState.showSnackbar("$item coming next") }
                    },
                    onSignOut = onSignOut,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }

        CreateTripModalOverlay(
            visible = showCreateTrip,
            onDismiss = { showCreateTrip = false },
            onCreateTrip = { draft ->
                trips.add(0, draft.toMockTrip())
                showCreateTrip = false
                val msg = context.getString(R.string.create_trip_created_snackbar, draft.title)
                scope.launch { snackbarHostState.showSnackbar(msg) }
            }
        )
    }
}

private val ModalScrimEnter = fadeIn(
    animationSpec = tween(
        durationMillis = RoamrrMotion.SheetPresentMs,
        easing = RoamrrMotion.SheetPresentEasing
    )
)
private val ModalScrimExit = fadeOut(
    animationSpec = tween(
        durationMillis = RoamrrMotion.SheetDismissMs,
        easing = RoamrrMotion.SheetDismissEasing
    )
)
private val ModalSheetEnter = slideInVertically(
    animationSpec = tween(
        durationMillis = RoamrrMotion.SheetPresentMs,
        easing = RoamrrMotion.SheetPresentEasing
    ),
    initialOffsetY = { fullHeight -> fullHeight }
) + fadeIn(
    animationSpec = tween(
        durationMillis = RoamrrMotion.SheetPresentMs / 2,
        easing = RoamrrMotion.SheetPresentEasing
    )
)
private val ModalSheetExit = slideOutVertically(
    animationSpec = tween(
        durationMillis = RoamrrMotion.SheetDismissMs,
        easing = RoamrrMotion.SheetDismissEasing
    ),
    targetOffsetY = { fullHeight -> fullHeight }
) + fadeOut(
    animationSpec = tween(
        durationMillis = RoamrrMotion.SheetDismissMs,
        easing = RoamrrMotion.SheetDismissEasing
    )
)

@Composable
private fun CreateTripModalOverlay(
    visible: Boolean,
    onDismiss: () -> Unit,
    onCreateTrip: (CreateTripDraft) -> Unit
) {
    BackHandler(enabled = visible, onBack = onDismiss)

    AnimatedVisibility(visible = visible, enter = ModalScrimEnter, exit = ModalScrimExit) {
        val scrimInteraction = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.25f))
                .clickable(
                    interactionSource = scrimInteraction,
                    indication = null,
                    onClick = {}
                )
        )
    }

    AnimatedVisibility(visible = visible, enter = ModalSheetEnter, exit = ModalSheetExit) {
        CreateTripScreen(
            onCancel = onDismiss,
            onCreateTrip = onCreateTrip
        )
    }
}

private fun CreateTripDraft.toMockTrip(): MockTrip {
    val datePart = dateLabel ?: "Dates not decided yet"
    val modePart = if (isGroup) "Group trip" else "Solo trip"
    return MockTrip(
        id = "t-${UUID.randomUUID()}",
        title = title,
        subtitle = "$datePart · $modePart",
        status = TripStatus.UPCOMING,
        coverResId = coverResId,
        currencyCode = currencyCode,
        members = listOf(MockData.me)
    )
}

@Composable
private fun RoamrrBottomBar(
    selectedTab: RootTab,
    onSelectTab: (RootTab) -> Unit
) {
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer
    )
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        NavigationBarItem(
            selected = selectedTab == RootTab.TRIPS,
            onClick = { onSelectTab(RootTab.TRIPS) },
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
            colors = itemColors
        )
        NavigationBarItem(
            selected = selectedTab == RootTab.SETTINGS,
            onClick = { onSelectTab(RootTab.SETTINGS) },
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
            colors = itemColors
        )
    }
}
