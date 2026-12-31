package com.roamrr.trips

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.roamrr.R
import com.roamrr.data.MockTrip
import com.roamrr.data.TripStatus
import com.roamrr.designsystem.MoneyFormatter
import com.roamrr.designsystem.RoamrrColors
import com.roamrr.designsystem.RoamrrShapes
import com.roamrr.designsystem.RoamrrSpacing

private val MapVisibleHeight = 296.dp
private val SheetOverlap = 24.dp
private val SheetTopShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
private val FooterClearance = 104.dp

private const val ROUTE_VIEWPORT_W = 390f
private const val ROUTE_VIEWPORT_H = 296f
private const val MOCK_SPENT_MINOR = 1_248_000L
private const val MOCK_OWED_MINOR = 56_000L
private const val MOCK_SPENT_JPY = 12_480L
private const val MOCK_OWED_JPY = 560L

enum class TripSection {
    PLAN,
    EXPENSES,
    BOOKINGS,
    PEOPLE,
    DOCS
}

@Immutable
data class TripDetailActions(
    val onBack: () -> Unit,
    val onOpenFullMap: () -> Unit,
    val onOpenSettings: () -> Unit,
    val onDirections: () -> Unit,
    val onMeetHere: () -> Unit,
    val onOpenBalances: () -> Unit,
    val onOpenSection: (TripSection) -> Unit,
    val onAddExpense: () -> Unit
)

@Immutable
private data class TripDetailDisplay(
    val stopTitle: String,
    val stopLocation: String,
    val stopTime: String,
    val stopEta: String,
    val spentFormatted: String,
    val owedFormatted: String,
    val liveCount: Int,
    val memberCount: Int
)

@Composable
fun TripDetailScreen(
    trip: MockTrip,
    actions: TripDetailActions,
    modifier: Modifier = Modifier
) {
    val display = rememberTripDetailDisplay(trip)
    val isDark = isSystemInDarkTheme()
    val successText = if (isDark) RoamrrColors.SuccessDarkText else RoamrrColors.Success

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            TripMapHeader(
                stopTitle = display.stopTitle,
                liveCount = display.liveCount,
                successColor = successText,
                isDark = isDark,
                actions = actions
            )
            TripDetailSheet(
                trip = trip,
                display = display,
                successColor = successText,
                actions = actions
            )
        }

        PinnedAddExpenseFooter(
            onAddExpense = actions.onAddExpense,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun rememberTripDetailDisplay(trip: MockTrip): TripDetailDisplay {
    val defaultStop = stringResource(R.string.trip_detail_default_stop)
    val defaultLocation = stringResource(R.string.trip_detail_default_location)
    val defaultTime = stringResource(R.string.trip_detail_default_time)
    val defaultEta = stringResource(R.string.trip_detail_default_eta)
    return remember(trip.id, trip.currencyCode, trip.members.size) {
        val parsedStop = parseStopTitle(trip.nextStopLabel, defaultStop)
        val location = if (trip.id == "t-kyoto") "Fushimi Ward, Kyoto" else defaultLocation
        val isZeroExponent = trip.currencyCode.equals("JPY", ignoreCase = true)
        val spentMinor = if (isZeroExponent) MOCK_SPENT_JPY else MOCK_SPENT_MINOR
        val owedMinor = when {
            trip.remainingBalanceMinor != 0L -> trip.remainingBalanceMinor
            isZeroExponent -> MOCK_OWED_JPY
            else -> MOCK_OWED_MINOR
        }
        val memberCount = trip.members.size.coerceAtLeast(1)
        TripDetailDisplay(
            stopTitle = parsedStop,
            stopLocation = location,
            stopTime = defaultTime,
            stopEta = trip.nextStopEtaLabel?.uppercase() ?: defaultEta,
            spentFormatted = MoneyFormatter.format(spentMinor, trip.currencyCode),
            owedFormatted = MoneyFormatter.format(owedMinor, trip.currencyCode, showSign = true),
            liveCount = memberCount.coerceAtMost(3),
            memberCount = memberCount
        )
    }
}

private fun parseStopTitle(rawNextStop: String?, fallback: String): String {
    if (rawNextStop.isNullOrBlank()) return fallback
    return rawNextStop
        .removePrefix("Next:")
        .substringBefore("·")
        .trim()
        .ifEmpty { fallback }
}

@Composable
private fun TripMapHeader(
    stopTitle: String,
    liveCount: Int,
    successColor: Color,
    isDark: Boolean,
    actions: TripDetailActions
) {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(statusBarTop + MapVisibleHeight + SheetOverlap)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        AsyncImage(
            model = R.drawable.siargao_light_map,
            contentDescription = stringResource(R.string.trip_detail_map_desc),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (isDark) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.22f))
            )
        }

        val headerWidth = maxWidth
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = statusBarTop)
                .height(MapVisibleHeight)
        ) {
            WalkingRouteOverlay(
                routeColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxSize()
            )
            MapPinsOverlay(
                maxWidth = headerWidth,
                stopTitle = stopTitle
            )
            MapFloatingTopBar(
                liveCount = liveCount,
                successColor = successColor,
                onBack = actions.onBack,
                onOpenFullMap = actions.onOpenFullMap,
                onOpenSettings = actions.onOpenSettings
            )
        }
    }
}

@Composable
private fun WalkingRouteOverlay(
    routeColor: Color,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val dashEffect = remember(density) {
        with(density) { PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 6.dp.toPx()), 0f) }
    }
    val routePath = remember { Path() }
    val strokeWidthPx = with(density) { 3.dp.toPx() }
    val userRingWidthPx = with(density) { 2.5.dp.toPx() }
    val userHaloRadiusPx = with(density) { 10.dp.toPx() }
    val userDotRadiusPx = with(density) { 5.dp.toPx() }

    Canvas(modifier = modifier) {
        val sx = size.width / ROUTE_VIEWPORT_W
        val sy = size.height / ROUTE_VIEWPORT_H
        routePath.reset()
        routePath.moveTo(102f * sx, 232f * sy)
        routePath.cubicTo(142f * sx, 210f * sy, 178f * sx, 182f * sy, 224f * sx, 158f * sy)
        routePath.cubicTo(254f * sx, 142f * sy, 274f * sx, 126f * sy, 294f * sx, 110f * sy)
        drawPath(
            path = routePath,
            color = routeColor,
            style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round, pathEffect = dashEffect)
        )
        val origin = Offset(102f * sx, 232f * sy)
        drawCircle(color = routeColor.copy(alpha = 0.2f), radius = userHaloRadiusPx, center = origin)
        drawCircle(color = Color.White, radius = userDotRadiusPx, center = origin)
        drawCircle(
            color = routeColor,
            radius = userDotRadiusPx,
            center = origin,
            style = Stroke(width = userRingWidthPx)
        )
    }
}

@Composable
private fun BoxScope.MapPinsOverlay(
    maxWidth: androidx.compose.ui.unit.Dp,
    stopTitle: String
) {
    val borderCol = MaterialTheme.colorScheme.surface
    FriendMapPin(
        initial = "M",
        containerColor = MaterialTheme.colorScheme.onSurface,
        contentColor = MaterialTheme.colorScheme.surface,
        borderColor = borderCol,
        modifier = Modifier.offset(x = maxWidth * 0.35f, y = 176.dp)
    )
    FriendMapPin(
        initial = "A",
        containerColor = RoamrrColors.Success,
        contentColor = Color.White,
        borderColor = borderCol,
        modifier = Modifier.offset(x = maxWidth * 0.52f, y = 136.dp)
    )
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shadowElevation = 4.dp,
        modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(top = 80.dp, end = RoamrrSpacing.PageMargin)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.WbTwilight,
                contentDescription = null,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = stopTitle,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FriendMapPin(
    initial: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(32.dp)
            .shadow(2.dp, CircleShape)
            .clip(CircleShape)
            .background(containerColor)
            .border(2.dp, borderColor, CircleShape)
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor
        )
    }
}

@Composable
private fun MapFloatingTopBar(
    liveCount: Int,
    successColor: Color,
    onBack: () -> Unit,
    onOpenFullMap: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = RoamrrSpacing.PageMargin, vertical = RoamrrSpacing.Md)
    ) {
        MapCircleIconButton(
            icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = stringResource(R.string.trip_detail_back_desc),
            onClick = onBack
        )
        Surface(
            onClick = onOpenFullMap,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shadowElevation = 2.dp,
            modifier = Modifier.heightIn(min = 44.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(successColor)
                )
                Text(
                    text = stringResource(R.string.trip_detail_live_full_map, liveCount),
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        MapCircleIconButton(
            icon = Icons.Rounded.MoreHoriz,
            contentDescription = stringResource(R.string.trip_detail_settings_desc),
            onClick = onOpenSettings
        )
    }
}

@Composable
private fun MapCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp,
        modifier = Modifier.size(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun TripDetailSheet(
    trip: MockTrip,
    display: TripDetailDisplay,
    successColor: Color,
    actions: TripDetailActions
) {
    Surface(
        shape = SheetTopShape,
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = -SheetOverlap)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Lg),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = RoamrrSpacing.Md, bottom = FooterClearance)
                .navigationBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant)
                    .align(Alignment.CenterHorizontally)
            )
            TripSheetHeader(
                trip = trip,
                memberCount = display.memberCount,
                owedFormatted = display.owedFormatted,
                successColor = successColor,
                modifier = Modifier.padding(horizontal = RoamrrSpacing.PageMargin)
            )
            NextUpCard(
                display = display,
                onDirections = actions.onDirections,
                onMeetHere = actions.onMeetHere,
                modifier = Modifier.padding(horizontal = RoamrrSpacing.PageMargin)
            )
            MoneyLedgerRow(
                spentFormatted = display.spentFormatted,
                owedFormatted = display.owedFormatted,
                successColor = successColor,
                onOpenBalances = actions.onOpenBalances,
                modifier = Modifier.padding(horizontal = RoamrrSpacing.PageMargin)
            )
            TripSectionPillRail(
                memberCount = display.memberCount,
                onOpenSection = actions.onOpenSection
            )
        }
    }
}

@Composable
private fun TripSheetHeader(
    trip: MockTrip,
    memberCount: Int,
    owedFormatted: String,
    successColor: Color,
    modifier: Modifier = Modifier
) {
    val statusLine = when (trip.status) {
        TripStatus.ACTIVE -> stringResource(
            R.string.trip_detail_status_active,
            trip.dayProgressLabel ?: "Day 1",
            memberCount
        )
        TripStatus.UPCOMING -> stringResource(R.string.trip_detail_status_upcoming, memberCount)
        TripStatus.PAST -> stringResource(R.string.trip_detail_status_past, memberCount)
    }
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = trip.title,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = statusLine,
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(RoamrrSpacing.Md))
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.padding(top = 4.dp)
        ) {
            Text(
                text = owedFormatted,
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                color = successColor,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun NextUpCard(
    display: TripDetailDisplay,
    onDirections: () -> Unit,
    onMeetHere: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoamrrShapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md),
            modifier = Modifier.padding(RoamrrSpacing.Lg)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xs)) {
                Text(
                    text = stringResource(
                        R.string.trip_detail_next_up_eyebrow,
                        display.stopTime,
                        display.stopEta
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = display.stopTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = display.stopLocation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            NextUpActionsRow(onDirections = onDirections, onMeetHere = onMeetHere)
        }
    }
}

@Composable
private fun NextUpActionsRow(
    onDirections: () -> Unit,
    onMeetHere: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm),
        modifier = Modifier.fillMaxWidth()
    ) {
        Button(
            onClick = onDirections,
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.NorthEast,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.trip_detail_directions),
                style = MaterialTheme.typography.labelLarge
            )
        }
        OutlinedButton(
            onClick = onMeetHere,
            shape = CircleShape,
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Flag,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.trip_detail_meet_here),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun MoneyLedgerRow(
    spentFormatted: String,
    owedFormatted: String,
    successColor: Color,
    onOpenBalances: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoamrrShapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoamrrShapes.large)
            .clickable(role = Role.Button, onClick = onOpenBalances)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(horizontal = RoamrrSpacing.Lg, vertical = RoamrrSpacing.Md)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = stringResource(R.string.trip_detail_spent, spentFormatted),
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(16.dp)
                        .background(MaterialTheme.colorScheme.outline)
                )
                Text(
                    text = stringResource(R.string.trip_detail_owed, owedFormatted),
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                    color = successColor,
                    maxLines = 1
                )
            }
            BalancesChevronLabel()
        }
    }
}

@Composable
private fun BalancesChevronLabel() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = stringResource(R.string.trip_detail_balances),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun TripSectionPillRail(
    memberCount: Int,
    onOpenSection: (TripSection) -> Unit
) {
    val primaryTint = MaterialTheme.colorScheme.primary
    val mutedTint = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm),
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = RoamrrSpacing.PageMargin)
    ) {
        TripSectionPill(
            label = stringResource(R.string.trip_detail_tab_plan),
            icon = Icons.AutoMirrored.Outlined.EventNote,
            iconTint = primaryTint,
            onClick = { onOpenSection(TripSection.PLAN) }
        )
        TripSectionPill(
            label = stringResource(R.string.trip_detail_tab_expenses),
            icon = Icons.AutoMirrored.Outlined.ReceiptLong,
            iconTint = mutedTint,
            onClick = { onOpenSection(TripSection.EXPENSES) }
        )
        TripSectionPill(
            label = stringResource(R.string.trip_detail_tab_bookings),
            icon = Icons.Outlined.ConfirmationNumber,
            iconTint = mutedTint,
            onClick = { onOpenSection(TripSection.BOOKINGS) }
        )
        TripSectionPill(
            label = stringResource(R.string.trip_detail_tab_people, memberCount),
            icon = Icons.Outlined.Group,
            iconTint = mutedTint,
            onClick = { onOpenSection(TripSection.PEOPLE) }
        )
        TripSectionPill(
            label = stringResource(R.string.trip_detail_tab_docs),
            icon = Icons.Outlined.FolderOpen,
            iconTint = mutedTint,
            onClick = { onOpenSection(TripSection.DOCS) }
        )
    }
}

@Composable
private fun TripSectionPill(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.heightIn(min = 44.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun PinnedAddExpenseFooter(
    onAddExpense: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.96f))
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    start = RoamrrSpacing.PageMargin,
                    end = RoamrrSpacing.PageMargin,
                    top = RoamrrSpacing.Md,
                    bottom = RoamrrSpacing.Lg
                )
        ) {
            Button(
                onClick = onAddExpense,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onSurface,
                    contentColor = MaterialTheme.colorScheme.surface
                ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_add_expense),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
