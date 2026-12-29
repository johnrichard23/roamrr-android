package com.roamrr.trips

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.roamrr.R
import com.roamrr.data.MockTrip
import com.roamrr.data.TripStatus
import com.roamrr.designsystem.RoamrrSpacing
import com.roamrr.designsystem.components.MemberAvatar
import com.roamrr.designsystem.components.MoneyText
import com.roamrr.designsystem.components.RoamrrButton
import com.roamrr.designsystem.components.RoamrrButtonKind
import com.roamrr.designsystem.components.RoamrrCard

@Composable
fun TripsHomeScreen(
    trips: List<MockTrip>,
    onCreateTrip: () -> Unit,
    onJoinTrip: () -> Unit,
    onOpenTrip: (MockTrip) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTrips = trips.filter { it.status != TripStatus.PAST }
    val pastTrips = trips.filter { it.status == TripStatus.PAST }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = RoamrrSpacing.PageMargin,
            end = RoamrrSpacing.PageMargin,
            top = RoamrrSpacing.Lg,
            bottom = RoamrrSpacing.BottomNavClearance
        ),
        verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md)
    ) {
        item {
            Text(
                text = stringResource(R.string.trips_greeting),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(RoamrrSpacing.Md))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm)
            ) {
                RoamrrButton(
                    text = stringResource(R.string.action_create_trip),
                    onClick = onCreateTrip,
                    fullWidth = false,
                    modifier = Modifier.weight(1f)
                )
                RoamrrButton(
                    text = stringResource(R.string.action_join_trip),
                    onClick = onJoinTrip,
                    kind = RoamrrButtonKind.Secondary,
                    fullWidth = false,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (activeTrips.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(RoamrrSpacing.Sm))
                Text(
                    text = stringResource(R.string.trips_upcoming),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(activeTrips, key = { it.id }) { trip ->
                TripSummaryCard(trip = trip, onClick = { onOpenTrip(trip) })
            }
        }

        if (pastTrips.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(RoamrrSpacing.Sm))
                Text(
                    text = stringResource(R.string.trips_past),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(pastTrips, key = { it.id }) { trip ->
                TripSummaryCard(trip = trip, onClick = { onOpenTrip(trip) })
            }
        }
    }
}

@Composable
private fun TripSummaryCard(
    trip: MockTrip,
    onClick: () -> Unit
) {
    val statusLabel = when (trip.status) {
        TripStatus.PLANNING -> stringResource(R.string.trips_status_planning)
        TripStatus.ACTIVE -> stringResource(R.string.trips_status_active)
        TripStatus.PAST -> stringResource(R.string.trips_status_past)
    }
    val balanceLabel = when {
        trip.myBalanceMinor > 0L -> stringResource(R.string.balance_owed_to_you)
        trip.myBalanceMinor < 0L -> stringResource(R.string.balance_you_owe)
        else -> stringResource(R.string.balance_settled_up)
    }
    val balanceLabelColor = if (trip.myBalanceMinor > 0L) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    RoamrrCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (trip.status == TripStatus.ACTIVE) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                Spacer(modifier = Modifier.height(RoamrrSpacing.Xs))
                Text(
                    text = trip.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = trip.dateLabel ?: stringResource(R.string.trips_dates_tbd),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                MoneyText(
                    amountMinor = trip.myBalanceMinor,
                    currencyCode = trip.currencyCode,
                    showSign = trip.myBalanceMinor != 0L,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = balanceLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = balanceLabelColor
                )
            }
        }
        Spacer(modifier = Modifier.height(RoamrrSpacing.Md))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                trip.members.take(4).forEach { member ->
                    MemberAvatar(
                        displayName = member.name,
                        colorIndex = member.colorIndex,
                        size = 32.dp
                    )
                }
            }
            Text(
                text = if (trip.isSolo) {
                    stringResource(R.string.trips_solo)
                } else {
                    stringResource(R.string.trips_traveler_count, trip.members.size)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
