package com.roamrr.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import com.roamrr.data.CreatedTripInvite
import com.roamrr.data.MockData
import com.roamrr.data.MockTrip
import com.roamrr.data.TripStatus
import com.roamrr.designsystem.RoamrrMotion
import com.roamrr.settings.SettingsScreen
import com.roamrr.trips.CreateTripScreen
import com.roamrr.trips.JoinTripScreen
import com.roamrr.trips.TripCreatedScreen
import com.roamrr.trips.TripsHomeScreen
import kotlinx.coroutines.launch
import java.security.SecureRandom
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

private data class ShellCallbacks(
    val onCreateTrip: () -> Unit,
    val onJoinTrip: () -> Unit,
    val onShowMessage: (String) -> Unit,
    val onSignOut: () -> Unit
)

@Composable
private fun SignedInShell(onSignOut: () -> Unit) {
    var selectedTab by rememberSaveable { mutableStateOf(RootTab.TRIPS) }
    var showCreateTrip by rememberSaveable { mutableStateOf(false) }
    var showJoinTrip by rememberSaveable { mutableStateOf(false) }
    var createdInvite by remember { mutableStateOf<CreatedTripInvite?>(null) }
    val trips = remember { mutableStateListOf<MockTrip>().apply { addAll(MockData.trips) } }
    val tripsSnapshot by remember { derivedStateOf { trips.toList() } }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val showSnackbar: (String) -> Unit = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
    val callbacks = remember(onSignOut) {
        ShellCallbacks({ showCreateTrip = true }, { showJoinTrip = true }, showSnackbar, onSignOut)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = { RoamrrBottomBar(selectedTab = selectedTab, onSelectTab = { selectedTab = it }) }
        ) { innerPadding ->
            SignedInTabContent(
                selectedTab = selectedTab,
                trips = tripsSnapshot,
                callbacks = callbacks,
                modifier = Modifier.padding(innerPadding)
            )
        }

        CreateTripModalOverlay(
            visible = showCreateTrip,
            createdInvite = createdInvite,
            onDismiss = {
                showCreateTrip = false
                createdInvite = null
            },
            onCreateTrip = { draft ->
                val newTrip = draft.toMockTrip()
                trips.add(0, newTrip)
                if (draft.isGroup) {
                    createdInvite = CreatedTripInvite(newTrip, generateMockInviteCode())
                } else {
                    showCreateTrip = false
                    showSnackbar(context.getString(R.string.create_trip_created_snackbar, draft.title))
                }
            }
        )

        ModalSheetOverlay(visible = showJoinTrip, onDismiss = { showJoinTrip = false }) {
            JoinTripScreen(
                onCancel = { showJoinTrip = false },
                onJoinTrip = { code ->
                    val title = context.getString(R.string.join_trip_preview_title)
                    trips.add(0, joinedMockTrip(title = title, code = code))
                    showJoinTrip = false
                    showSnackbar(context.getString(R.string.join_trip_joined_snackbar, title))
                }
            )
        }
    }
}

@Composable
private fun SignedInTabContent(
    selectedTab: RootTab,
    trips: List<MockTrip>,
    callbacks: ShellCallbacks,
    modifier: Modifier = Modifier
) {
    when (selectedTab) {
        RootTab.TRIPS -> TripsHomeScreen(
            trips = trips,
            onCreateTrip = callbacks.onCreateTrip,
            onJoinTrip = callbacks.onJoinTrip,
            onSeeAllPast = { callbacks.onShowMessage("Past trips list coming next") },
            onOpenTrip = { trip -> callbacks.onShowMessage("Opened ${trip.title}") },
            modifier = modifier
        )

        RootTab.SETTINGS -> SettingsScreen(
            me = MockData.me,
            tripCount = trips.size,
            appVersion = BuildConfig.VERSION_NAME,
            onActionClick = { item -> callbacks.onShowMessage("$item coming next") },
            onSignOut = callbacks.onSignOut,
            modifier = modifier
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
private fun ModalSheetOverlay(
    visible: Boolean,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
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
        content()
    }
}

@Composable
private fun CreateTripModalOverlay(
    visible: Boolean,
    createdInvite: CreatedTripInvite?,
    onDismiss: () -> Unit,
    onCreateTrip: (CreateTripDraft) -> Unit
) {
    ModalSheetOverlay(visible = visible, onDismiss = onDismiss) {
        AnimatedContent(
            targetState = createdInvite,
            transitionSpec = {
                fadeIn(tween(RoamrrMotion.SheetPresentMs, easing = RoamrrMotion.SheetPresentEasing))
                    .togetherWith(fadeOut(tween(RoamrrMotion.ReducedFadeMs)))
            },
            label = "createTripFlow"
        ) { ready ->
            if (ready == null) {
                CreateTripScreen(onCancel = onDismiss, onCreateTrip = onCreateTrip)
            } else {
                TripCreatedScreen(created = ready, onDone = onDismiss)
            }
        }
    }
}

private fun joinedMockTrip(title: String, code: String): MockTrip = MockTrip(
    id = "t-${UUID.randomUUID()}",
    title = title,
    subtitle = "Joined via $code · 4 travelers",
    status = TripStatus.UPCOMING,
    coverResId = R.drawable.sagada_mountain,
    currencyCode = "PHP",
    members = listOf(MockData.me)
)

private const val INVITE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
private const val INVITE_CODE_LENGTH = 8
private val InviteRandom = SecureRandom()

private fun generateMockInviteCode(): String =
    buildString(INVITE_CODE_LENGTH) {
        repeat(INVITE_CODE_LENGTH) {
            append(INVITE_ALPHABET[InviteRandom.nextInt(INVITE_ALPHABET.length)])
        }
    }

private fun CreateTripDraft.toMockTrip(): MockTrip {
    val datePart = dateLabel ?: "Dates not decided yet"
    val modePart = if (isGroup) "With friends" else "Just me"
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
