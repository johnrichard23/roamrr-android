package com.roamrr.money

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.roamrr.R
import com.roamrr.data.MockTrip
import com.roamrr.designsystem.MoneyFormatter
import com.roamrr.designsystem.RoamrrColors
import com.roamrr.designsystem.RoamrrShapes
import com.roamrr.designsystem.RoamrrSpacing
import kotlin.math.abs

private val NameColumnWidth = 44.dp
private val AmountColumnWidth = 72.dp
private val ChartRowHeight = 36.dp
private const val AXIS_MAX_UNITS = 600L

@Immutable
data class MockMemberBalance(
    val name: String,
    val netMinor: Long
)

@Immutable
data class MockSettlementTransfer(
    val fromName: String,
    val toName: String,
    val amountMinor: Long,
    val isPrimary: Boolean
)

@Immutable
data class BalancesScreenActions(
    val onBack: () -> Unit,
    val onSettle: () -> Unit,
    val onRecordTransfer: (MockSettlementTransfer) -> Unit,
    val onSeeAllRecorded: () -> Unit
)

private fun mockBalancesForCurrency(currencyCode: String): List<MockMemberBalance> {
    val scale = MoneyFormatter.minorUnitScale(currencyCode)
    return listOf(
        MockMemberBalance("You", 560L * scale),
        MockMemberBalance("Bea", 240L * scale),
        MockMemberBalance("Sam", 0L),
        MockMemberBalance("Leo", -240L * scale),
        MockMemberBalance("Mia", -560L * scale)
    )
}

internal fun mockTransfersForCurrency(currencyCode: String): List<MockSettlementTransfer> {
    val scale = MoneyFormatter.minorUnitScale(currencyCode)
    return listOf(
        MockSettlementTransfer("Mia", "You", 560L * scale, isPrimary = true),
        MockSettlementTransfer("Leo", "Bea", 240L * scale, isPrimary = false)
    )
}

private fun applyRecordedPaymentsToBalances(
    base: List<MockMemberBalance>,
    recorded: List<RecordedPaymentDraft>
): List<MockMemberBalance> {
    if (recorded.isEmpty()) return base
    return base.map { member ->
        val delta = recorded.sumOf { payment ->
            when (member.name) {
                payment.fromName -> payment.amountMinor
                payment.toName -> -payment.amountMinor
                else -> 0L
            }
        }
        member.copy(netMinor = member.netMinor + delta)
    }
}

private fun filterRemainingTransfers(
    base: List<MockSettlementTransfer>,
    recorded: List<RecordedPaymentDraft>
): List<MockSettlementTransfer> {
    if (recorded.isEmpty()) return base
    val settledPairs = recorded.map { it.fromName to it.toName }.toSet()
    return base.filterNot { (it.fromName to it.toName) in settledPairs }
}

@Immutable
private data class BalanceChartSpec(
    val balances: List<MockMemberBalance>,
    val axisMaxMinor: Long,
    val currencyCode: String,
    val successColor: Color
)

@Immutable
private data class BarTrackColors(
    val bar: Color,
    val guide: Color,
    val spine: Color,
    val surface: Color
)

@Composable
fun BalancesScreen(
    trip: MockTrip,
    recordedPayments: List<RecordedPaymentDraft>,
    actions: BalancesScreenActions,
    modifier: Modifier = Modifier
) {
    val currency = trip.currencyCode
    val scale = MoneyFormatter.minorUnitScale(currency)
    val balances = remember(currency, recordedPayments) {
        applyRecordedPaymentsToBalances(mockBalancesForCurrency(currency), recordedPayments)
    }
    val transfers = remember(currency, recordedPayments) {
        filterRemainingTransfers(mockTransfersForCurrency(currency), recordedPayments)
    }
    val successColor = if (isSystemInDarkTheme()) RoamrrColors.SuccessDarkText else RoamrrColors.Success
    val userNetMinor = balances.first().netMinor
    val userNetFormatted = remember(userNetMinor, currency) {
        MoneyFormatter.format(userNetMinor, currency, showSign = userNetMinor != 0L)
    }
    val chartSpec = remember(balances, scale, currency, successColor) {
        BalanceChartSpec(balances, AXIS_MAX_UNITS * scale, currency, successColor)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        BalancesTopBar(canSettle = transfers.isNotEmpty(), onBack = actions.onBack, onSettle = actions.onSettle)
        Column(
            verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xl),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = RoamrrSpacing.PageMargin, vertical = RoamrrSpacing.Lg)
                .navigationBarsPadding()
        ) {
            HeroBalanceSummary(transfers.size, userNetMinor, userNetFormatted, successColor)
            DivergingBalanceChartCard(
                spec = chartSpec,
                primaryTransfer = transfers.firstOrNull(),
                onSettlePrimary = { transfers.firstOrNull()?.let(actions.onRecordTransfer) }
            )
            if (transfers.isNotEmpty()) {
                FastestWayToSettleSection(transfers, currency, actions.onRecordTransfer)
            }
            RecordedPaymentsSection(
                recordedPayments = recordedPayments,
                fallbackAmountFormatted = MoneyFormatter.format(1200L * scale, currency),
                successColor = successColor,
                onSeeAll = actions.onSeeAllRecorded
            )
        }
    }
}

@Composable
private fun BalancesTopBar(
    canSettle: Boolean,
    onBack: () -> Unit,
    onSettle: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = RoamrrSpacing.PageMargin, vertical = RoamrrSpacing.Md)
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.balances_back_desc),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Text(
            text = stringResource(R.string.balances_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Surface(
            onClick = onSettle,
            enabled = canSettle,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.heightIn(min = 40.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = stringResource(R.string.balances_settle),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (canSettle) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@Composable
private fun HeroBalanceSummary(
    paymentsLeft: Int,
    userNetMinor: Long,
    userNetFormatted: String,
    successColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm)) {
        Text(
            text = stringResource(R.string.balances_eyebrow),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = if (paymentsLeft == 0) {
                stringResource(R.string.balances_all_squared_up)
            } else {
                stringResource(R.string.balances_payments_left, paymentsLeft)
            },
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(successColor)
                )
                Text(
                    text = if (userNetMinor == 0L) {
                        stringResource(R.string.balances_you_are_settled)
                    } else {
                        stringResource(R.string.balances_you_are_owed, userNetFormatted)
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                    color = successColor
                )
            }
        }
    }
}

@Composable
private fun DivergingBalanceChartCard(
    spec: BalanceChartSpec,
    primaryTransfer: MockSettlementTransfer?,
    onSettlePrimary: () -> Unit
) {
    Surface(
        shape = RoamrrShapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Lg),
            modifier = Modifier.padding(RoamrrSpacing.Lg)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm)) {
                DivergingBalanceRows(spec = spec)
                BalanceAxisFooter(axisMaxMinor = spec.axisMaxMinor, currencyCode = spec.currencyCode)
            }
            if (primaryTransfer != null) {
                val primaryAmount = remember(primaryTransfer.amountMinor, spec.currencyCode) {
                    MoneyFormatter.format(primaryTransfer.amountMinor, spec.currencyCode)
                }
                Button(
                    onClick = onSettlePrimary,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text(
                        text = stringResource(
                            R.string.balances_settle_cta,
                            primaryTransfer.fromName,
                            primaryTransfer.toName,
                            primaryAmount
                        ),
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum")
                    )
                }
            }
        }
    }
}

@Composable
private fun DivergingBalanceRows(spec: BalanceChartSpec) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceColor = MaterialTheme.colorScheme.surface
    val guideColor = MaterialTheme.colorScheme.surfaceVariant
    val spineColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)

    Column(modifier = Modifier.fillMaxWidth()) {
        spec.balances.forEach { member ->
            val fraction = (abs(member.netMinor).toFloat() / spec.axisMaxMinor.coerceAtLeast(1L).toFloat())
                .coerceIn(0f, 1f)
            val amountLabel = remember(member.netMinor, spec.currencyCode) {
                MoneyFormatter.format(member.netMinor, spec.currencyCode, showSign = member.netMinor != 0L)
            }
            val amountColor = when {
                member.netMinor > 0L -> spec.successColor
                member.netMinor < 0L -> primaryColor
                else -> mutedColor
            }
            val trackColors = BarTrackColors(amountColor, guideColor, spineColor, surfaceColor)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ChartRowHeight)
            ) {
                Text(
                    text = member.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (member.netMinor == 0L) mutedColor else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(NameColumnWidth)
                )
                DivergingBarTrack(
                    netMinor = member.netMinor,
                    fraction = fraction,
                    colors = trackColors,
                    modifier = Modifier
                        .weight(1f)
                        .height(ChartRowHeight)
                )
                Text(
                    text = amountLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                    color = amountColor,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    modifier = Modifier.width(AmountColumnWidth)
                )
            }
        }
    }
}

@Composable
private fun DivergingBarTrack(
    netMinor: Long,
    fraction: Float,
    colors: BarTrackColors,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val midX = size.width / 2f
        val midY = size.height / 2f
        val lineW = 1.dp.toPx()
        val barH = 14.dp.toPx()
        val barCorner = CornerRadius(3.dp.toPx(), 3.dp.toPx())

        drawLine(colors.guide, Offset(0f, 0f), Offset(0f, size.height), strokeWidth = lineW)
        drawLine(colors.guide, Offset(size.width, 0f), Offset(size.width, size.height), strokeWidth = lineW)
        drawLine(colors.spine, Offset(midX, 0f), Offset(midX, size.height), strokeWidth = lineW)

        when {
            netMinor > 0L -> {
                val barW = (midX * fraction).coerceAtLeast(4.dp.toPx())
                drawRoundRect(
                    color = colors.bar,
                    topLeft = Offset(midX, midY - barH / 2f),
                    size = Size(barW, barH),
                    cornerRadius = barCorner
                )
            }
            netMinor < 0L -> {
                val barW = (midX * fraction).coerceAtLeast(4.dp.toPx())
                drawRoundRect(
                    color = colors.bar,
                    topLeft = Offset(midX - barW, midY - barH / 2f),
                    size = Size(barW, barH),
                    cornerRadius = barCorner
                )
            }
            else -> {
                drawCircle(color = colors.surface, radius = 6.dp.toPx(), center = Offset(midX, midY))
                drawCircle(color = colors.bar, radius = 4.dp.toPx(), center = Offset(midX, midY))
            }
        }
    }
}

@Composable
private fun BalanceAxisFooter(
    axisMaxMinor: Long,
    currencyCode: String
) {
    val negAxis = remember(axisMaxMinor, currencyCode) {
        MoneyFormatter.format(-axisMaxMinor, currencyCode, showSign = true)
    }
    val zeroAxis = remember(currencyCode) { MoneyFormatter.format(0L, currencyCode) }
    val posAxis = remember(axisMaxMinor, currencyCode) {
        MoneyFormatter.format(axisMaxMinor, currencyCode, showSign = true)
    }
    Column(verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xs)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = NameColumnWidth + RoamrrSpacing.Sm, end = AmountColumnWidth + RoamrrSpacing.Sm)
        ) {
            Text(
                text = stringResource(R.string.balances_axis_owes, negAxis),
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = zeroAxis,
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.balances_axis_is_owed, posAxis),
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FastestWayToSettleSection(
    transfers: List<MockSettlementTransfer>,
    currencyCode: String,
    onRecordTransfer: (MockSettlementTransfer) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm)) {
        Text(
            text = stringResource(R.string.balances_fastest_way),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Surface(
            shape = RoamrrShapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                transfers.forEachIndexed { index, transfer ->
                    if (index > 0) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    }
                    val amountText = remember(transfer.amountMinor, currencyCode) {
                        MoneyFormatter.format(transfer.amountMinor, currencyCode)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) { onRecordTransfer(transfer) }
                            .padding(horizontal = RoamrrSpacing.Lg, vertical = RoamrrSpacing.Md)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.balances_transfer_row,
                                transfer.fromName,
                                transfer.toName,
                                amountText
                            ),
                            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(RoamrrSpacing.Md))
                        Text(
                            text = stringResource(R.string.balances_record),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (transfer.isPrimary) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordedPaymentsSection(
    recordedPayments: List<RecordedPaymentDraft>,
    fallbackAmountFormatted: String,
    successColor: Color,
    onSeeAll: () -> Unit
) {
    val latest = recordedPayments.firstOrNull()
    val entryLabel = if (latest != null) {
        stringResource(R.string.balances_recorded_entry, latest.fromName, latest.toName, latest.method)
    } else {
        stringResource(R.string.balances_recorded_entry, "Sam", "You", "GCash")
    }
    val entryAmount = if (latest != null) {
        MoneyFormatter.format(latest.amountMinor, latest.currencyCode)
    } else {
        fallbackAmountFormatted
    }
    Column(verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.balances_recorded_payments),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onSeeAll)
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                Text(
                    text = stringResource(R.string.balances_recorded_count, 3 + recordedPayments.size),
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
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
        RecordedPaymentCard(
            entryLabel = entryLabel,
            note = latest?.note.orEmpty(),
            amountFormatted = entryAmount,
            successColor = successColor
        )
    }
}

@Composable
private fun RecordedPaymentCard(
    entryLabel: String,
    note: String,
    amountFormatted: String,
    successColor: Color
) {
    Surface(
        shape = RoamrrShapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = RoamrrSpacing.Lg, vertical = RoamrrSpacing.Md)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = successColor,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = entryLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (note.isNotBlank()) {
                        Text(
                            text = note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(RoamrrSpacing.Md))
            Text(
                text = amountFormatted,
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                color = successColor
            )
        }
    }
}
