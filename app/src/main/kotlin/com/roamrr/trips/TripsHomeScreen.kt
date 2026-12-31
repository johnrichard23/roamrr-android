package com.roamrr.trips

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.WbCloudy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.roamrr.R
import com.roamrr.data.MockTrip
import com.roamrr.data.TripStatus
import com.roamrr.designsystem.MoneyFormatter
import com.roamrr.designsystem.RoamrrColors
import com.roamrr.designsystem.RoamrrSpacing

private val PillShape = RoundedCornerShape(percent = 50)
private val CardShape = RoundedCornerShape(16.dp)
private val ThumbShape = RoundedCornerShape(12.dp)

@Composable
fun TripsHomeScreen(
    trips: List<MockTrip>,
    onCreateTrip: () -> Unit,
    onJoinTrip: () -> Unit,
    onSeeAllPast: () -> Unit,
    onOpenTrip: (MockTrip) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTrip = remember(trips) { trips.firstOrNull { it.status == TripStatus.ACTIVE } }
    val upcomingTrips = remember(trips) { trips.filter { it.status == TripStatus.UPCOMING } }
    val pastTrips = remember(trips) { trips.filter { it.status == TripStatus.PAST } }
    var showAllUpcoming by rememberSaveable { mutableStateOf(false) }

    val displayedUpcoming = remember(upcomingTrips, showAllUpcoming) {
        if (showAllUpcoming) upcomingTrips else upcomingTrips.take(2)
    }
    val hiddenUpcomingCount = (upcomingTrips.size - 2).coerceAtLeast(0)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = RoamrrSpacing.PageMargin,
            end = RoamrrSpacing.PageMargin,
            top = RoamrrSpacing.PageMargin,
            bottom = RoamrrSpacing.BottomNavClearance
        ),
        verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md)
    ) {
        item(key = "top_bar") { TripsTopBar(onCreateTrip = onCreateTrip, onJoinTrip = onJoinTrip) }
        item(key = "heading") { TripsPageHeading() }

        if (activeTrip != null) {
            item(key = "active_trip") {
                ActiveTripSection(trip = activeTrip, onOpen = { onOpenTrip(activeTrip) })
            }
        }

        if (upcomingTrips.isNotEmpty()) {
            item(key = "upcoming_header") {
                UpcomingSectionHeader(totalCount = upcomingTrips.size)
            }
            items(displayedUpcoming, key = { it.id }) { trip ->
                UpcomingTripRow(trip = trip, onClick = { onOpenTrip(trip) })
            }
            if (hiddenUpcomingCount > 0) {
                item(key = "upcoming_toggle") {
                    UpcomingToggleButton(
                        expanded = showAllUpcoming,
                        hiddenCount = hiddenUpcomingCount,
                        onToggle = { showAllUpcoming = !showAllUpcoming }
                    )
                }
            }
        }

        if (pastTrips.isNotEmpty()) {
            item(key = "past_section") {
                PastTripsSection(
                    trips = pastTrips,
                    onSeeAll = onSeeAllPast,
                    onOpenTrip = onOpenTrip
                )
            }
        }
    }
}

@Composable
private fun TripsTopBar(
    onCreateTrip: () -> Unit,
    onJoinTrip: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = RoamrrSpacing.Sm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Explore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = stringResource(R.string.brand_wordmark),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        TripsTopBarActions(
            onJoinTrip = onJoinTrip,
            onCreateTrip = onCreateTrip
        )
    }
}

@Composable
private fun TripsTopBarActions(
    onJoinTrip: () -> Unit,
    onCreateTrip: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm)
    ) {
        Surface(
            onClick = onJoinTrip,
            shape = PillShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Text(
                text = stringResource(R.string.trips_join),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
            )
        }

        Surface(
            onClick = onCreateTrip,
            shape = PillShape,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(R.string.trips_new_trip),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun TripsPageHeading() {
    Column(
        modifier = Modifier.padding(bottom = RoamrrSpacing.Sm),
        verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xs)
    ) {
        Text(
            text = stringResource(R.string.trips_eyebrow),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = stringResource(R.string.trips_title),
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun ActiveTripSection(
    trip: MockTrip,
    onOpen: () -> Unit
) {
    Column(
        modifier = Modifier.padding(bottom = RoamrrSpacing.Sm),
        verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.trips_active_now),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            trip.dayProgressLabel?.let { progress ->
                Text(
                    text = progress,
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        ActiveTripHeroCard(trip = trip, onOpen = onOpen)
    }
}

@Composable
private fun ActiveTripHeroCard(
    trip: MockTrip,
    onOpen: () -> Unit
) {
    Surface(
        onClick = onOpen,
        shape = CardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            ActiveTripHeroImage(trip = trip)
            Column(
                modifier = Modifier.padding(RoamrrSpacing.Lg),
                verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md)
            ) {
                ActiveTripHeaderRow(trip = trip, onOpen = onOpen)
                if (trip.nextStopLabel != null) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    ActiveTripNextStopRow(
                        nextStopLabel = trip.nextStopLabel,
                        etaLabel = trip.nextStopEtaLabel
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveTripHeroImage(trip: MockTrip) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        AsyncImage(
            model = trip.coverResId,
            contentDescription = trip.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        trip.temperatureLabel?.let { temp ->
            Surface(
                shape = PillShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(RoamrrSpacing.Md)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WbCloudy,
                        contentDescription = null,
                        tint = RoamrrColors.Warning,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = temp,
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveTripHeaderRow(
    trip: MockTrip,
    onOpen: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = trip.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = trip.subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
        Spacer(modifier = Modifier.width(RoamrrSpacing.Md))
        Surface(
            onClick = onOpen,
            shape = PillShape,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Text(
                text = stringResource(R.string.trips_open),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
            )
        }
    }
}

@Composable
private fun ActiveTripNextStopRow(
    nextStopLabel: String,
    etaLabel: String?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.DirectionsWalk,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = nextStopLabel,
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        etaLabel?.let { eta ->
            Spacer(modifier = Modifier.width(RoamrrSpacing.Sm))
            Text(
                text = eta,
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun UpcomingSectionHeader(totalCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = RoamrrSpacing.Xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.trips_upcoming),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = stringResource(R.string.trips_planned_count, totalCount),
            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun UpcomingTripRow(
    trip: MockTrip,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(RoamrrSpacing.Md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md)
        ) {
            AsyncImage(
                model = trip.coverResId,
                contentDescription = trip.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(ThumbShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = trip.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = trip.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun UpcomingToggleButton(
    expanded: Boolean,
    hiddenCount: Int,
    onToggle: () -> Unit
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "upcomingChevron"
    )
    Surface(
        onClick = onToggle,
        shape = CardShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (expanded) {
                    stringResource(R.string.trips_show_fewer)
                } else {
                    stringResource(R.string.trips_show_more_upcoming, hiddenCount)
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Outlined.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(18.dp)
                    .rotate(chevronRotation)
            )
        }
    }
}

@Composable
private fun PastTripsSection(
    trips: List<MockTrip>,
    onSeeAll: () -> Unit,
    onOpenTrip: (MockTrip) -> Unit
) {
    Column(
        modifier = Modifier.padding(top = RoamrrSpacing.Sm),
        verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md)
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        Spacer(modifier = Modifier.height(RoamrrSpacing.Xs))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.trips_past),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.trips_see_all),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(PillShape)
                    .clickable(onClick = onSeeAll)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md)
        ) {
            trips.take(2).forEach { trip ->
                PastTripCard(
                    trip = trip,
                    onClick = { onOpenTrip(trip) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun PastTripCard(
    trip: MockTrip,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = trip.coverResId,
                contentDescription = trip.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(RoamrrSpacing.Md),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = trip.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = trip.subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(RoamrrSpacing.Sm))
                PastTripStatusBadge(
                    remainingBalanceMinor = trip.remainingBalanceMinor,
                    currencyCode = trip.currencyCode
                )
            }
        }
    }
}

@Composable
private fun PastTripStatusBadge(
    remainingBalanceMinor: Long,
    currencyCode: String
) {
    val settledColor = if (isSystemInDarkTheme()) RoamrrColors.SuccessDarkText else RoamrrColors.Success

    if (remainingBalanceMinor == 0L) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = settledColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = stringResource(R.string.trips_all_settled),
                style = MaterialTheme.typography.labelSmall,
                color = settledColor
            )
        }
    } else {
        val formatted = remember(remainingBalanceMinor, currencyCode) {
            MoneyFormatter.format(remainingBalanceMinor, currencyCode)
        }
        Text(
            text = stringResource(R.string.trips_amount_left, formatted),
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = RoamrrColors.Warning
        )
    }
}
