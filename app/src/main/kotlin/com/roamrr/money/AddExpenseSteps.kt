package com.roamrr.money

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RadioButtonChecked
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.roamrr.R
import com.roamrr.designsystem.MoneyFormatter
import com.roamrr.designsystem.RoamrrColors
import com.roamrr.designsystem.RoamrrShapes
import com.roamrr.designsystem.RoamrrSpacing

private val DetailCategories = listOf("Food", "Transit", "Stay", "Activity")

@Immutable
internal data class DetailsSummaryState(
    val amountFormatted: String,
    val payerName: String,
    val splitMethod: SplitMethod,
    val memberCount: Int
)

@Immutable
internal data class DetailsFormState(
    val description: String,
    val selectedCategory: String,
    val note: String,
    val onDescriptionChange: (String) -> Unit,
    val onSelectCategory: (String) -> Unit,
    val onNoteChange: (String) -> Unit
)

@Composable
internal fun WhoPaidStepContent(
    amountFormatted: String,
    payers: List<String>,
    selectedPayer: String,
    onSelectPayer: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xl),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RoamrrSpacing.PageMargin, vertical = RoamrrSpacing.Xl)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xs),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.add_expense_who_paid_heading, amountFormatted),
                style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.add_expense_who_paid_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm)) {
            payers.forEach { payer ->
                PayerRadioCard(
                    name = payer,
                    selected = payer == selectedPayer,
                    onClick = { onSelectPayer(payer) }
                )
            }
        }
    }
}

@Composable
private fun PayerRadioCard(
    name: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    Surface(
        onClick = onClick,
        shape = RoamrrShapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(RoamrrSpacing.Lg)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md)
            ) {
                InitialAvatarCircle(initial = name.first().uppercase(), highlighted = selected, sizeDp = 36.dp)
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Icon(
                imageVector = if (selected) {
                    Icons.Rounded.RadioButtonChecked
                } else {
                    Icons.Outlined.RadioButtonUnchecked
                },
                contentDescription = null,
                tint = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun InitialAvatarCircle(
    initial: String,
    highlighted: Boolean,
    sizeDp: Dp
) {
    val bgColor = if (highlighted) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(sizeDp)
            .clip(CircleShape)
            .background(bgColor)
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.titleMedium,
            color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
internal fun SplitStepContent(
    amountMinor: Long,
    currencyCode: String,
    payers: List<String>,
    selectedMethod: SplitMethod,
    onSelectMethod: (SplitMethod) -> Unit
) {
    val totalFormatted = remember(amountMinor, currencyCode) {
        MoneyFormatter.format(amountMinor, currencyCode)
    }
    val shares = remember(amountMinor, payers.size) {
        splitEquallyMinor(amountMinor, payers.size)
    }
    val successColor = if (isSystemInDarkTheme()) RoamrrColors.SuccessDarkText else RoamrrColors.Success

    Column(
        verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xl),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RoamrrSpacing.PageMargin, vertical = RoamrrSpacing.Xl)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xs),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.add_expense_split_heading, totalFormatted),
                style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.add_expense_split_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        SplitMethodSegmentedBar(selected = selectedMethod, onSelect = onSelectMethod)
        MemberSplitListCard(payers = payers, shares = shares, currencyCode = currencyCode)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = successColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.add_expense_adds_up, totalFormatted),
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                color = successColor,
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}

@Composable
private fun SplitMethodSegmentedBar(
    selected: SplitMethod,
    onSelect: (SplitMethod) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp)
    ) {
        SplitMethod.entries.forEach { method ->
            val isSelected = method == selected
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .clickable(role = Role.Tab) { onSelect(method) }
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = method.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@Composable
private fun MemberSplitListCard(
    payers: List<String>,
    shares: List<Long>,
    currencyCode: String
) {
    Surface(
        shape = RoamrrShapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            payers.forEachIndexed { index, name ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                }
                val shareFormatted = remember(shares[index], currencyCode) {
                    MoneyFormatter.format(shares[index], currencyCode)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = RoamrrSpacing.Lg, vertical = RoamrrSpacing.Md)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md)
                    ) {
                        InitialAvatarCircle(
                            initial = name.first().uppercase(),
                            highlighted = index == 0,
                            sizeDp = 32.dp
                        )
                        Text(
                            text = name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = shareFormatted,
                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DetailsStepContent(
    summaryState: DetailsSummaryState,
    formState: DetailsFormState
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xl),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RoamrrSpacing.PageMargin, vertical = RoamrrSpacing.Xl)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.add_expense_details_heading),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Text(
                    text = stringResource(
                        R.string.add_expense_summary_pill,
                        summaryState.amountFormatted,
                        summaryState.payerName,
                        summaryState.splitMethod.label,
                        summaryState.memberCount
                    ),
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
        DetailsFormFields(formState = formState)
    }
}

@Composable
private fun DetailsFormFields(formState: DetailsFormState) {
    Column(verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md)) {
        LabeledInputField(
            label = stringResource(R.string.add_expense_description_label),
            value = formState.description,
            placeholder = stringResource(R.string.add_expense_description_placeholder),
            onValueChange = formState.onDescriptionChange
        )
        CategoryPickerSection(
            selectedCategory = formState.selectedCategory,
            onSelectCategory = formState.onSelectCategory
        )
        DateDisplayField()
        LabeledInputField(
            label = stringResource(R.string.add_expense_note_label),
            value = formState.note,
            placeholder = stringResource(R.string.add_expense_note_placeholder),
            onValueChange = formState.onNoteChange
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryPickerSection(
    selectedCategory: String,
    onSelectCategory: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xs)) {
        Text(
            text = stringResource(R.string.add_expense_category_label),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm),
            verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm)
        ) {
            DetailCategories.forEach { category ->
                val selected = category == selectedCategory
                Surface(
                    onClick = { onSelectCategory(category) },
                    shape = CircleShape,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DateDisplayField() {
    Column(verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xs)) {
        Text(
            text = stringResource(R.string.add_expense_date_label),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            shape = RoamrrShapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(horizontal = RoamrrSpacing.Lg, vertical = 12.dp)
            ) {
                Text(
                    text = stringResource(R.string.add_expense_date_default),
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun LabeledInputField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xs)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            shape = RoamrrShapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.padding(horizontal = RoamrrSpacing.Lg, vertical = 12.dp)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun splitEquallyMinor(totalMinor: Long, count: Int): List<Long> {
    if (count <= 0) return emptyList()
    val base = totalMinor / count
    val remainder = (totalMinor % count).toInt()
    return List(count) { index -> base + if (index < remainder) 1L else 0L }
}
