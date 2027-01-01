package com.roamrr.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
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
import com.roamrr.designsystem.MoneyFormatter
import com.roamrr.designsystem.RoamrrMotion
import com.roamrr.money.AddExpenseFlow
import com.roamrr.money.BalancesScreen
import com.roamrr.money.BalancesScreenActions
import com.roamrr.money.ExpensesScreen
import com.roamrr.money.ExpensesScreenActions
import com.roamrr.money.MockSettlementTransfer
import com.roamrr.money.RecordPaymentRequest
import com.roamrr.money.RecordPaymentScreen
import com.roamrr.money.RecordedPaymentDraft
import com.roamrr.money.mockTransfersForCurrency
import com.roamrr.settings.SettingsScreen
import com.roamrr.trips.CreateTripScreen
import com.roamrr.trips.JoinTripScreen
import com.roamrr.trips.PlanScreen
import com.roamrr.trips.PlanScreenActions
import com.roamrr.trips.TripCreatedScreen
import com.roamrr.trips.TripDetailActions
import com.roamrr.trips.TripDetailScreen
import com.roamrr.trips.TripSection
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
    val onOpenTrip: (MockTrip) -> Unit,
    val onShowMessage: (String) -> Unit,
    val onSignOut: () -> Unit
)

private class SignedInShellState(
    val trips: MutableList<MockTrip>,
    val showSnackbar: (String) -> Unit
) {
    var showCreateTrip by mutableStateOf(false)
    var showJoinTrip by mutableStateOf(false)
    var showAddExpense by mutableStateOf(false)
    var createdInvite by mutableStateOf<CreatedTripInvite?>(null)
    var selectedTrip by mutableStateOf<MockTrip?>(null)
    var activeSection by mutableStateOf<TripSection?>(null)
    var showBalances by mutableStateOf(false)
    var pendingPayment by mutableStateOf<MockSettlementTransfer?>(null)
    val recordedPayments = mutableStateListOf<RecordedPaymentDraft>()
}

@Composable
private fun SignedInShell(onSignOut: () -> Unit) {
    var selectedTab by rememberSaveable { mutableStateOf(RootTab.TRIPS) }
    val trips = remember { mutableStateListOf<MockTrip>().apply { addAll(MockData.trips) } }
    val tripsSnapshot by remember { derivedStateOf { trips.toList() } }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showSnackbar: (String) -> Unit = remember(scope, snackbarHostState) {
        { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
    }
    val shellState = remember(trips, showSnackbar) { SignedInShellState(trips, showSnackbar) }
    val callbacks = remember(onSignOut, shellState) {
        ShellCallbacks(
            onCreateTrip = { shellState.showCreateTrip = true },
            onJoinTrip = { shellState.showJoinTrip = true },
            onOpenTrip = { trip -> shellState.selectedTrip = trip },
            onShowMessage = showSnackbar,
            onSignOut = onSignOut
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = { RoamrrBottomBar(selectedTab = selectedTab, onSelectTab = { selectedTab = it }) }
        ) { innerPadding ->
            SignedInTabContent(
                selectedTab = selectedTab,
                trips = tripsSnapshot,
                callbacks = callbacks,
                modifier = Modifier.padding(innerPadding)
            )
        }
        SignedInOverlays(shellState = shellState)
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 84.dp)
        )
    }
}

@Composable
private fun SignedInOverlays(shellState: SignedInShellState) {
    val context = LocalContext.current
    TripDetailOverlay(shellState = shellState)
    TripSectionOverlays(shellState = shellState)
    CreateTripModalOverlay(
        visible = shellState.showCreateTrip,
        createdInvite = shellState.createdInvite,
        onDismiss = {
            shellState.showCreateTrip = false
            shellState.createdInvite = null
        },
        onCreateTrip = { draft ->
            val newTrip = draft.toMockTrip()
            shellState.trips.add(0, newTrip)
            if (draft.isGroup) {
                shellState.createdInvite = CreatedTripInvite(newTrip, generateMockInviteCode())
            } else {
                shellState.showCreateTrip = false
                shellState.showSnackbar(context.getString(R.string.create_trip_created_snackbar, draft.title))
            }
        }
    )
    ModalSheetOverlay(visible = shellState.showJoinTrip, onDismiss = { shellState.showJoinTrip = false }) {
        JoinTripScreen(
            onCancel = { shellState.showJoinTrip = false },
            onJoinTrip = { code ->
                val title = context.getString(R.string.join_trip_preview_title)
                shellState.trips.add(0, joinedMockTrip(title = title, code = code))
                shellState.showJoinTrip = false
                shellState.showSnackbar(context.getString(R.string.join_trip_joined_snackbar, title))
            }
        )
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
            onOpenTrip = callbacks.onOpenTrip,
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

private val DetailEnter = slideInHorizontally(
    animationSpec = tween(
        durationMillis = RoamrrMotion.SheetPresentMs,
        easing = RoamrrMotion.SheetPresentEasing
    ),
    initialOffsetX = { fullWidth -> fullWidth }
) + fadeIn(
    animationSpec = tween(
        durationMillis = RoamrrMotion.SheetPresentMs / 2,
        easing = RoamrrMotion.SheetPresentEasing
    )
)
private val DetailExit = slideOutHorizontally(
    animationSpec = tween(
        durationMillis = RoamrrMotion.SheetDismissMs,
        easing = RoamrrMotion.SheetDismissEasing
    ),
    targetOffsetX = { fullWidth -> fullWidth }
) + fadeOut(
    animationSpec = tween(
        durationMillis = RoamrrMotion.SheetDismissMs,
        easing = RoamrrMotion.SheetDismissEasing
    )
)

@Composable
private fun TripDetailOverlay(shellState: SignedInShellState) {
    val trip = shellState.selectedTrip
    var displayedTrip by remember { mutableStateOf(trip) }
    if (trip != null) {
        displayedTrip = trip
    }
    val onBack = remember(shellState) {
        {
            shellState.activeSection = null
            shellState.showBalances = false
            shellState.showAddExpense = false
            shellState.pendingPayment = null
            shellState.selectedTrip = null
        }
    }
    val actions = remember(shellState, onBack) {
        TripDetailActions(
            onBack = onBack,
            onOpenFullMap = { shellState.showSnackbar("Full map coming next") },
            onOpenSettings = { shellState.showSnackbar("Trip settings coming next") },
            onDirections = { shellState.showSnackbar("Directions coming next") },
            onMeetHere = { shellState.showSnackbar("Meet here pin coming next") },
            onOpenBalances = { shellState.showBalances = true },
            onOpenSection = { section ->
                when (section) {
                    TripSection.PLAN, TripSection.EXPENSES -> shellState.activeSection = section
                    else -> shellState.showSnackbar("${section.label()} coming next")
                }
            },
            onAddExpense = { shellState.showAddExpense = true }
        )
    }

    BackHandler(enabled = trip != null, onBack = onBack)

    AnimatedVisibility(visible = trip != null, enter = DetailEnter, exit = DetailExit) {
        displayedTrip?.let { current ->
            TripDetailScreen(trip = current, actions = actions)
        }
    }
}

@Composable
private fun TripSectionOverlays(shellState: SignedInShellState) {
    val context = LocalContext.current
    PlanScreenOverlay(
        trip = shellState.selectedTrip,
        visible = shellState.selectedTrip != null && shellState.activeSection == TripSection.PLAN,
        onBack = { shellState.activeSection = null },
        onShowMessage = shellState.showSnackbar
    )
    ExpensesScreenOverlay(
        trip = shellState.selectedTrip,
        visible = shellState.selectedTrip != null && shellState.activeSection == TripSection.EXPENSES,
        onBack = { shellState.activeSection = null },
        onAddExpense = { shellState.showAddExpense = true },
        onShowMessage = shellState.showSnackbar
    )
    BalancesScreenOverlay(
        shellState = shellState
    )
    RecordPaymentOverlay(
        trip = shellState.selectedTrip,
        transfer = shellState.pendingPayment,
        onDismiss = { shellState.pendingPayment = null },
        onRecorded = { draft ->
            if (shellState.pendingPayment != null) {
                shellState.recordedPayments.add(0, draft)
                shellState.pendingPayment = null
                val formatted = MoneyFormatter.format(draft.amountMinor, draft.currencyCode)
                shellState.showSnackbar(
                    context.getString(
                        R.string.record_payment_recorded_snackbar,
                        draft.fromName,
                        draft.toName,
                        formatted,
                        draft.method
                    )
                )
            }
        }
    )
    ModalSheetOverlay(
        visible = shellState.selectedTrip != null && shellState.showAddExpense,
        onDismiss = { shellState.showAddExpense = false }
    ) {
        shellState.selectedTrip?.let { activeTrip ->
            AddExpenseFlow(
                trip = activeTrip,
                onClose = { shellState.showAddExpense = false },
                onSaveExpense = { draft ->
                    val formatted = MoneyFormatter.format(draft.amountMinor, draft.currencyCode)
                    shellState.showAddExpense = false
                    shellState.showSnackbar(
                        context.getString(R.string.add_expense_saved_snackbar, draft.description, formatted)
                    )
                }
            )
        }
    }
}

@Composable
private fun PlanScreenOverlay(
    trip: MockTrip?,
    visible: Boolean,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    var displayedTrip by remember { mutableStateOf(trip) }
    if (trip != null) {
        displayedTrip = trip
    }
    val actions = remember(onBack, onShowMessage) {
        PlanScreenActions(
            onBack = onBack,
            onAddIdea = { onShowMessage("Add idea coming next") },
            onSeeAllIdeas = { onShowMessage("All ideas list coming next") },
            onInvite = { onShowMessage("Invite crew coming next") },
            onAddActivity = { onShowMessage("Add activity coming next") },
            onFinaliseItinerary = { onShowMessage("Itinerary finalised") }
        )
    }

    BackHandler(enabled = visible, onBack = onBack)

    AnimatedVisibility(visible = visible, enter = DetailEnter, exit = DetailExit) {
        displayedTrip?.let { current ->
            PlanScreen(trip = current, actions = actions)
        }
    }
}

@Composable
private fun ExpensesScreenOverlay(
    trip: MockTrip?,
    visible: Boolean,
    onBack: () -> Unit,
    onAddExpense: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    var displayedTrip by remember { mutableStateOf(trip) }
    if (trip != null) {
        displayedTrip = trip
    }
    val actions = remember(onBack, onAddExpense, onShowMessage) {
        ExpensesScreenActions(
            onBack = onBack,
            onOpenExpense = { expense -> onShowMessage("${expense.title} receipt coming next") },
            onAddExpense = onAddExpense
        )
    }

    BackHandler(enabled = visible, onBack = onBack)

    AnimatedVisibility(visible = visible, enter = DetailEnter, exit = DetailExit) {
        displayedTrip?.let { current ->
            ExpensesScreen(trip = current, actions = actions)
        }
    }
}

@Composable
private fun BalancesScreenOverlay(shellState: SignedInShellState) {
    val trip = shellState.selectedTrip
    val visible = trip != null && shellState.showBalances
    var displayedTrip by remember { mutableStateOf(trip) }
    if (trip != null) {
        displayedTrip = trip
    }
    val tripPayments by remember(shellState, displayedTrip?.id) {
        derivedStateOf {
            val id = displayedTrip?.id
            if (id == null) emptyList() else shellState.recordedPayments.filter { it.tripId == id }
        }
    }
    val onBack = remember(shellState) { { shellState.showBalances = false } }
    val actions = remember(shellState, displayedTrip?.currencyCode, tripPayments) {
        val currency = displayedTrip?.currencyCode ?: "PHP"
        val settledPairs = tripPayments.map { it.fromName to it.toName }.toSet()
        val nextTransfer = mockTransfersForCurrency(currency)
            .firstOrNull { (it.fromName to it.toName) !in settledPairs }
        BalancesScreenActions(
            onBack = onBack,
            onSettle = { nextTransfer?.let { shellState.pendingPayment = it } },
            onRecordTransfer = { transfer -> shellState.pendingPayment = transfer },
            onSeeAllRecorded = { shellState.showSnackbar("All recorded payments coming next") }
        )
    }

    BackHandler(enabled = visible, onBack = onBack)

    AnimatedVisibility(visible = visible, enter = DetailEnter, exit = DetailExit) {
        displayedTrip?.let { current ->
            BalancesScreen(trip = current, recordedPayments = tripPayments, actions = actions)
        }
    }
}

@Composable
private fun RecordPaymentOverlay(
    trip: MockTrip?,
    transfer: MockSettlementTransfer?,
    onDismiss: () -> Unit,
    onRecorded: (RecordedPaymentDraft) -> Unit
) {
    var displayedTransfer by remember { mutableStateOf(transfer) }
    if (transfer != null) {
        displayedTransfer = transfer
    }
    val isActive = trip != null && transfer != null
    ModalSheetOverlay(visible = isActive, onDismiss = onDismiss) {
        val currentTransfer = displayedTransfer
        if (trip != null && currentTransfer != null) {
            RecordPaymentScreen(
                request = RecordPaymentRequest(
                    tripId = trip.id,
                    transfer = currentTransfer,
                    currencyCode = trip.currencyCode,
                    isDismissing = !isActive
                ),
                onCancel = onDismiss,
                onMarkAsPaid = { draft ->
                    if (isActive) onRecorded(draft)
                }
            )
        }
    }
}

private fun TripSection.label(): String = when (this) {
    TripSection.PLAN -> "Plan"
    TripSection.EXPENSES -> "Expenses"
    TripSection.BOOKINGS -> "Bookings"
    TripSection.PEOPLE -> "People"
    TripSection.DOCS -> "My docs"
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
