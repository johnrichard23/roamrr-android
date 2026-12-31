package com.roamrr.money

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.roamrr.R
import com.roamrr.data.MockTrip
import com.roamrr.designsystem.MoneyFormatter
import com.roamrr.designsystem.RoamrrMotion
import com.roamrr.designsystem.RoamrrShapes
import com.roamrr.designsystem.RoamrrSpacing
import java.math.BigDecimal

private val SupportedCurrencies = listOf("PHP", "JPY", "USD", "EUR")
private val DefaultPayers = listOf("You", "Mia", "Leo", "Bea")
private const val MAX_INPUT_DIGITS = 8

enum class AddExpenseStep(val number: Int) {
    AMOUNT(1),
    WHO_PAID(2),
    SPLIT(3),
    DETAILS(4)
}

enum class SplitMethod(val label: String) {
    EQUAL("Equal"),
    EXACT("Exact"),
    PERCENT("%"),
    SHARES("Shares")
}

@Immutable
data class SavedExpenseDraft(
    val description: String,
    val amountMinor: Long,
    val currencyCode: String,
    val payerName: String,
    val splitMethod: SplitMethod,
    val categoryLabel: String
)

private class AddExpenseWizardState(
    initialCurrency: String,
    val defaultDescription: String
) {
    var step by mutableStateOf(AddExpenseStep.AMOUNT)
    var currencyCode by mutableStateOf(initialCurrency)
    var amountInput by mutableStateOf("2240")
    var selectedPayer by mutableStateOf(DefaultPayers.first())
    var splitMethod by mutableStateOf(SplitMethod.EQUAL)
    var description by mutableStateOf(defaultDescription)
    var selectedCategory by mutableStateOf("Food")
    var note by mutableStateOf("")

    fun stepBack(onClose: () -> Unit) {
        when (step) {
            AddExpenseStep.AMOUNT -> onClose()
            AddExpenseStep.WHO_PAID -> step = AddExpenseStep.AMOUNT
            AddExpenseStep.SPLIT -> step = AddExpenseStep.WHO_PAID
            AddExpenseStep.DETAILS -> step = AddExpenseStep.SPLIT
        }
    }

    fun stepForward(amountMinor: Long, onSave: (SavedExpenseDraft) -> Unit) {
        when (step) {
            AddExpenseStep.AMOUNT -> step = AddExpenseStep.WHO_PAID
            AddExpenseStep.WHO_PAID -> step = AddExpenseStep.SPLIT
            AddExpenseStep.SPLIT -> step = AddExpenseStep.DETAILS
            AddExpenseStep.DETAILS -> onSave(
                SavedExpenseDraft(
                    description = description.trim().ifEmpty { defaultDescription },
                    amountMinor = amountMinor,
                    currencyCode = currencyCode,
                    payerName = selectedPayer,
                    splitMethod = splitMethod,
                    categoryLabel = selectedCategory
                )
            )
        }
    }
}

@Composable
fun AddExpenseFlow(
    trip: MockTrip,
    onClose: () -> Unit,
    onSaveExpense: (SavedExpenseDraft) -> Unit,
    modifier: Modifier = Modifier
) {
    val defaultDesc = stringResource(R.string.add_expense_description_default)
    val state = remember(trip.id, defaultDesc) { AddExpenseWizardState(trip.currencyCode, defaultDesc) }
    val amountMinor = remember(state.amountInput, state.currencyCode) {
        parseInputToMinor(state.amountInput, state.currencyCode)
    }
    val formattedAmount = remember(amountMinor, state.currencyCode) {
        MoneyFormatter.format(amountMinor, state.currencyCode)
    }
    val handleBack: () -> Unit = { state.stepBack(onClose) }

    BackHandler(onBack = handleBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AddExpenseTopChrome(step = state.step, onBack = handleBack, onClose = onClose)
        Box(modifier = Modifier.weight(1f)) {
            AddExpenseStepBody(
                state = state,
                amountMinor = amountMinor,
                formattedAmount = formattedAmount
            )
        }
        AddExpenseBottomBar(
            step = state.step,
            enabled = amountMinor > 0L,
            onPrimaryClick = { state.stepForward(amountMinor, onSaveExpense) }
        )
    }
}

@Composable
private fun AddExpenseStepBody(
    state: AddExpenseWizardState,
    amountMinor: Long,
    formattedAmount: String
) {
    AnimatedContent(
        targetState = state.step,
        transitionSpec = {
            fadeIn(tween(RoamrrMotion.SheetPresentMs, easing = RoamrrMotion.SheetPresentEasing))
                .togetherWith(fadeOut(tween(RoamrrMotion.ReducedFadeMs)))
        },
        label = "addExpenseStep"
    ) { currentStep ->
        when (currentStep) {
            AddExpenseStep.AMOUNT -> AmountStepContent(
                amountFormatted = formattedAmount,
                currencyCode = state.currencyCode,
                onCycleCurrency = { state.currencyCode = nextCurrency(state.currencyCode) },
                onKeyPress = { key ->
                    state.amountInput = applyKeypadKey(state.amountInput, key, state.currencyCode)
                }
            )
            AddExpenseStep.WHO_PAID -> WhoPaidStepContent(
                amountFormatted = formattedAmount,
                payers = DefaultPayers,
                selectedPayer = state.selectedPayer,
                onSelectPayer = { state.selectedPayer = it }
            )
            AddExpenseStep.SPLIT -> SplitStepContent(
                amountMinor = amountMinor,
                currencyCode = state.currencyCode,
                payers = DefaultPayers,
                selectedMethod = state.splitMethod,
                onSelectMethod = { state.splitMethod = it }
            )
            AddExpenseStep.DETAILS -> DetailsStepContent(
                summaryState = DetailsSummaryState(
                    amountFormatted = formattedAmount,
                    payerName = state.selectedPayer,
                    splitMethod = state.splitMethod,
                    memberCount = DefaultPayers.size
                ),
                formState = DetailsFormState(
                    description = state.description,
                    selectedCategory = state.selectedCategory,
                    note = state.note,
                    onDescriptionChange = { state.description = it },
                    onSelectCategory = { state.selectedCategory = it },
                    onNoteChange = { state.note = it }
                )
            )
        }
    }
}

@Composable
private fun AddExpenseTopChrome(
    step: AddExpenseStep,
    onBack: () -> Unit,
    onClose: () -> Unit
) {
    val stepTitle = stringResource(
        when (step) {
            AddExpenseStep.AMOUNT -> R.string.add_expense_step1_title
            AddExpenseStep.WHO_PAID -> R.string.add_expense_step2_title
            AddExpenseStep.SPLIT -> R.string.add_expense_step3_title
            AddExpenseStep.DETAILS -> R.string.add_expense_step4_title
        }
    )
    Column(
        verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md),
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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            WizardCircleButton(
                onClick = onBack,
                contentDescription = stringResource(R.string.add_expense_back_desc),
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft
            )
            Text(
                text = stringResource(R.string.add_expense_step_label, step.number, stepTitle),
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.primary
            )
            WizardCircleButton(
                onClick = onClose,
                contentDescription = stringResource(R.string.add_expense_close_desc),
                icon = Icons.Rounded.Close
            )
        }
        WizardProgressSegments(currentStep = step.number)
    }
}

@Composable
private fun WizardProgressSegments(currentStep: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xs),
        modifier = Modifier.fillMaxWidth()
    ) {
        repeat(4) { index ->
            val filled = index < currentStep
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(
                        if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
            )
        }
    }
}

@Composable
private fun WizardCircleButton(
    onClick: () -> Unit,
    contentDescription: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
private fun AmountStepContent(
    amountFormatted: String,
    currencyCode: String,
    onCycleCurrency: () -> Unit,
    onKeyPress: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = RoamrrSpacing.PageMargin, vertical = RoamrrSpacing.Lg)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = RoamrrSpacing.Lg)
        ) {
            Text(
                text = stringResource(R.string.add_expense_how_much),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = amountFormatted,
                style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                onClick = onCycleCurrency,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Text(
                    text = stringResource(R.string.add_expense_currency_auto, currencyCode),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
        AmountKeypad(onKeyPress = onKeyPress)
    }
}

@Composable
private fun AmountKeypad(onKeyPress: (String) -> Unit) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(".", "0", "backspace")
    )
    Column(verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm)) {
        rows.forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm),
                modifier = Modifier.fillMaxWidth()
            ) {
                row.forEach { key ->
                    KeypadButton(
                        key = key,
                        onClick = { onKeyPress(key) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun KeypadButton(
    key: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoamrrShapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.heightIn(min = 54.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (key == "backspace") {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Backspace,
                    contentDescription = stringResource(R.string.add_expense_delete_digit_desc),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = key,
                    style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun AddExpenseBottomBar(
    step: AddExpenseStep,
    enabled: Boolean,
    onPrimaryClick: () -> Unit
) {
    val isFinal = step == AddExpenseStep.DETAILS
    val labelRes = when (step) {
        AddExpenseStep.AMOUNT -> R.string.add_expense_next_who_paid
        AddExpenseStep.WHO_PAID -> R.string.add_expense_next_split
        AddExpenseStep.SPLIT -> R.string.add_expense_next_details
        AddExpenseStep.DETAILS -> R.string.add_expense_save
    }
    val colors = if (isFinal) {
        ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    } else {
        ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.onSurface,
            contentColor = MaterialTheme.colorScheme.surface
        )
    }
    Column(
        modifier = Modifier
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
                onClick = onPrimaryClick,
                enabled = enabled,
                shape = CircleShape,
                colors = colors,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
            ) {
                Text(
                    text = stringResource(labelRes),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

private fun nextCurrency(current: String): String {
    val idx = SupportedCurrencies.indexOf(current.uppercase())
    return SupportedCurrencies[(idx + 1) % SupportedCurrencies.size]
}

private fun applyKeypadKey(current: String, key: String, currencyCode: String): String {
    val isZeroExponent = currencyCode.equals("JPY", ignoreCase = true)
    return when (key) {
        "backspace" -> if (current.length <= 1) "0" else current.dropLast(1)
        "." -> if (isZeroExponent || current.contains('.')) current else "$current."
        else -> {
            val decimalPart = current.substringAfter('.', "")
            val hasDecimal = current.contains('.')
            when {
                hasDecimal && decimalPart.length >= 2 -> current
                current.length >= MAX_INPUT_DIGITS -> current
                current == "0" -> key
                else -> current + key
            }
        }
    }
}

private fun parseInputToMinor(input: String, currencyCode: String): Long {
    val sanitized = input.trim().trimEnd('.')
    if (sanitized.isEmpty()) return 0L
    val exponent = if (currencyCode.equals("JPY", ignoreCase = true)) 0 else 2
    return runCatching {
        BigDecimal(sanitized).movePointRight(exponent).toLong()
    }.getOrDefault(0L)
}
