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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.roamrr.R
import com.roamrr.designsystem.MoneyFormatter
import com.roamrr.designsystem.RoamrrColors
import com.roamrr.designsystem.RoamrrShapes
import com.roamrr.designsystem.RoamrrSpacing
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val PaymentMethods = listOf("GCash", "Cash", "Bank transfer", "E-wallet")
private val VoucherDateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US)

@Immutable
data class RecordedPaymentDraft(
    val tripId: String,
    val fromName: String,
    val toName: String,
    val amountMinor: Long,
    val currencyCode: String,
    val method: String,
    val dateLabel: String,
    val note: String
)

@Immutable
private data class VoucherState(
    val transfer: MockSettlementTransfer,
    val amountFormatted: String,
    val method: String,
    val dateLabel: String,
    val note: String,
    val successColor: Color
)

@Immutable
data class RecordPaymentRequest(
    val tripId: String,
    val transfer: MockSettlementTransfer,
    val currencyCode: String,
    val isDismissing: Boolean = false
)

@Composable
fun RecordPaymentScreen(
    request: RecordPaymentRequest,
    onCancel: () -> Unit,
    onMarkAsPaid: (RecordedPaymentDraft) -> Unit,
    modifier: Modifier = Modifier
) {
    val transfer = request.transfer
    val currencyCode = request.currencyCode
    var methodIndex by remember(transfer) { mutableIntStateOf(0) }
    var note by remember(transfer) { mutableStateOf("") }
    var hasSubmitted by remember(transfer) { mutableStateOf(false) }
    val dateLabel = remember(transfer) { LocalDate.now().format(VoucherDateFormatter) }
    val amountFormatted = remember(transfer.amountMinor, currencyCode) {
        MoneyFormatter.format(transfer.amountMinor, currencyCode)
    }
    val successColor = if (isSystemInDarkTheme()) RoamrrColors.SuccessDarkText else RoamrrColors.Success
    val currentMethod = PaymentMethods[methodIndex]
    val voucherState = VoucherState(transfer, amountFormatted, currentMethod, dateLabel, note, successColor)
    val canSubmit = !hasSubmitted && !request.isDismissing

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        RecordPaymentTopBar(onCancel = onCancel)

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = RoamrrSpacing.PageMargin, vertical = RoamrrSpacing.Md)
        ) {
            SettlementVoucherCard(
                state = voucherState,
                onCycleMethod = { methodIndex = (methodIndex + 1) % PaymentMethods.size },
                onNoteChange = { note = it }
            )
        }

        RecordPaymentFooter(
            enabled = canSubmit,
            onMarkAsPaid = {
                if (!hasSubmitted && !request.isDismissing) {
                    hasSubmitted = true
                    onMarkAsPaid(
                        RecordedPaymentDraft(
                            tripId = request.tripId,
                            fromName = transfer.fromName,
                            toName = transfer.toName,
                            amountMinor = transfer.amountMinor,
                            currencyCode = currencyCode,
                            method = currentMethod,
                            dateLabel = dateLabel,
                            note = note.trim()
                        )
                    )
                }
            }
        )
    }
}

@Composable
private fun RecordPaymentTopBar(onCancel: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(
                start = RoamrrSpacing.PageMargin,
                end = RoamrrSpacing.PageMargin,
                top = RoamrrSpacing.Md,
                bottom = RoamrrSpacing.Sm
            )
    ) {
        Text(
            text = stringResource(R.string.action_cancel),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onCancel)
                .padding(vertical = 8.dp, horizontal = 4.dp)
        )
        Text(
            text = stringResource(R.string.record_payment_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.width(56.dp))
    }
}

@Composable
private fun SettlementVoucherCard(
    state: VoucherState,
    onCycleMethod: () -> Unit,
    onNoteChange: (String) -> Unit
) {
    Surface(
        shape = RoamrrShapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = if (isSystemInDarkTheme()) 0.dp else 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            VoucherUpperStub(
                transfer = state.transfer,
                amountFormatted = state.amountFormatted,
                successColor = state.successColor
            )
            VoucherPerforationDivider()
            VoucherLowerStub(
                method = state.method,
                dateLabel = state.dateLabel,
                note = state.note,
                onCycleMethod = onCycleMethod,
                onNoteChange = onNoteChange
            )
        }
    }
}

@Composable
private fun VoucherUpperStub(
    transfer: MockSettlementTransfer,
    amountFormatted: String,
    successColor: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md),
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = RoamrrSpacing.Xl,
                end = RoamrrSpacing.Xl,
                top = RoamrrSpacing.Xl,
                bottom = RoamrrSpacing.Lg
            )
    ) {
        Text(
            text = stringResource(R.string.record_payment_eyebrow),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = amountFormatted,
            style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurface
        )
        VoucherAvatarFlowRow(fromName = transfer.fromName, toName = transfer.toName)
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, successColor.copy(alpha = 0.35f))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = successColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(R.string.record_payment_clears_balance, transfer.fromName),
                    style = MaterialTheme.typography.labelLarge,
                    color = successColor
                )
            }
        }
    }
}

@Composable
private fun VoucherAvatarFlowRow(fromName: String, toName: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm)
    ) {
        VoucherPersonChip(
            name = fromName,
            containerColor = MaterialTheme.colorScheme.onSurface,
            contentColor = MaterialTheme.colorScheme.surface
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        VoucherPersonChip(
            name = toName,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    }
}

@Composable
private fun VoucherPersonChip(
    name: String,
    containerColor: Color,
    contentColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(containerColor)
        ) {
            Text(
                text = name.trim().firstOrNull()?.uppercase() ?: "?",
                style = MaterialTheme.typography.labelSmall,
                color = contentColor
            )
        }
        Text(
            text = name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun VoucherPerforationDivider() {
    val canvasColor = MaterialTheme.colorScheme.background
    val outlineColor = MaterialTheme.colorScheme.outline
    val dashColor = MaterialTheme.colorScheme.outlineVariant
    val density = LocalDensity.current
    val dashEffect = remember(density) {
        with(density) { PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()), 0f) }
    }
    val strokePx = with(density) { 1.dp.toPx() }
    val notchRadiusPx = with(density) { 8.dp.toPx() }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(16.dp)
            .background(MaterialTheme.colorScheme.surface)
    ) {
        val midY = size.height / 2f
        drawLine(
            color = dashColor,
            start = Offset(notchRadiusPx, midY),
            end = Offset(size.width - notchRadiusPx, midY),
            strokeWidth = strokePx,
            pathEffect = dashEffect
        )
        drawCircle(color = canvasColor, radius = notchRadiusPx, center = Offset(0f, midY))
        drawCircle(
            color = outlineColor,
            radius = notchRadiusPx,
            center = Offset(0f, midY),
            style = Stroke(width = strokePx)
        )
        drawCircle(color = canvasColor, radius = notchRadiusPx, center = Offset(size.width, midY))
        drawCircle(
            color = outlineColor,
            radius = notchRadiusPx,
            center = Offset(size.width, midY),
            style = Stroke(width = strokePx)
        )
    }
}

@Composable
private fun VoucherLowerStub(
    method: String,
    dateLabel: String,
    note: String,
    onCycleMethod: () -> Unit,
    onNoteChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = RoamrrSpacing.Lg, vertical = RoamrrSpacing.Xs)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onCycleMethod)
                .padding(vertical = 14.dp)
        ) {
            Text(
                text = stringResource(R.string.record_payment_method),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = method,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector = Icons.Outlined.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp)
        ) {
            Text(
                text = stringResource(R.string.record_payment_date),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        VoucherNoteRow(note = note, onNoteChange = onNoteChange)
    }
}

@Composable
private fun VoucherNoteRow(
    note: String,
    onNoteChange: (String) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp)
    ) {
        Text(
            text = stringResource(R.string.record_payment_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Box(
            contentAlignment = Alignment.CenterEnd,
            modifier = Modifier.weight(1f)
        ) {
            if (note.isEmpty()) {
                Text(
                    text = stringResource(R.string.record_payment_note_placeholder),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End
                )
            }
            BasicTextField(
                value = note,
                onValueChange = onNoteChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun RecordPaymentFooter(
    enabled: Boolean,
    onMarkAsPaid: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md),
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .padding(
                start = RoamrrSpacing.PageMargin,
                end = RoamrrSpacing.PageMargin,
                top = RoamrrSpacing.Sm,
                bottom = RoamrrSpacing.Xl
            )
    ) {
        Text(
            text = stringResource(R.string.record_payment_trust_line),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = RoamrrSpacing.Sm)
        )
        Button(
            onClick = onMarkAsPaid,
            enabled = enabled,
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
        ) {
            Text(
                text = stringResource(R.string.record_payment_mark_paid),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
