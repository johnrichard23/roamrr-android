package com.roamrr.money

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.roamrr.R
import com.roamrr.data.MockTrip
import com.roamrr.designsystem.MoneyFormatter
import com.roamrr.designsystem.RoamrrColors
import com.roamrr.designsystem.RoamrrShapes
import com.roamrr.designsystem.RoamrrSpacing

private val FooterClearance = 104.dp
private const val MOCK_TRIP_TOTAL_MINOR = 1_248_000L
private const val MOCK_TRIP_TOTAL_JPY = 12_480L

enum class ExpenseCategory(val displayLabel: String) {
    ALL("All"),
    FOOD("Food"),
    TRANSIT("Transit"),
    ACTIVITIES("Activities"),
    STAYS("Stays")
}

@Immutable
data class MockExpenseItem(
    val id: String,
    val title: String,
    val category: ExpenseCategory,
    val categoryLabel: String,
    val payerName: String,
    val amountMinor: Long,
    val userDeltaMinor: Long,
    val dayGroupLabel: String
)

@Immutable
data class ExpensesScreenActions(
    val onBack: () -> Unit,
    val onOpenExpense: (MockExpenseItem) -> Unit,
    val onAddExpense: () -> Unit
)

private fun mockExpensesForCurrency(currencyCode: String): List<MockExpenseItem> {
    val scale = if (currencyCode.equals("JPY", ignoreCase = true)) 1L else 100L
    return listOf(
        MockExpenseItem(
            id = "exp-ramen",
            title = "Ramen night",
            category = ExpenseCategory.FOOD,
            categoryLabel = "Food",
            payerName = "You",
            amountMinor = 2240L * scale,
            userDeltaMinor = 1680L * scale,
            dayGroupLabel = "TODAY · NOV 5"
        ),
        MockExpenseItem(
            id = "exp-tricycle",
            title = "Tricycle to Cloud 9",
            category = ExpenseCategory.TRANSIT,
            categoryLabel = "Transit",
            payerName = "Mia",
            amountMinor = 980L * scale,
            userDeltaMinor = -245L * scale,
            dayGroupLabel = "TODAY · NOV 5"
        ),
        MockExpenseItem(
            id = "exp-board",
            title = "Board rental",
            category = ExpenseCategory.ACTIVITIES,
            categoryLabel = "Activity",
            payerName = "Leo",
            amountMinor = 1000L * scale,
            userDeltaMinor = -500L * scale,
            dayGroupLabel = "YESTERDAY · NOV 4"
        )
    )
}

@Immutable
private data class ExpenseFilterState(
    val query: String,
    val selectedCategory: ExpenseCategory,
    val onQueryChange: (String) -> Unit,
    val onSelectCategory: (ExpenseCategory) -> Unit
)

@Composable
fun ExpensesScreen(
    trip: MockTrip,
    actions: ExpensesScreenActions,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember(trip.id) { mutableStateOf("") }
    var selectedCategory by remember(trip.id) { mutableStateOf(ExpenseCategory.ALL) }
    val allExpenses = remember(trip.currencyCode) { mockExpensesForCurrency(trip.currencyCode) }
    val filteredGroups = remember(allExpenses, searchQuery, selectedCategory) {
        filterAndGroupExpenses(allExpenses, searchQuery, selectedCategory)
    }
    val tripTotalFormatted = remember(trip.currencyCode) {
        val totalMinor = if (trip.currencyCode.equals("JPY", ignoreCase = true)) {
            MOCK_TRIP_TOTAL_JPY
        } else {
            MOCK_TRIP_TOTAL_MINOR
        }
        MoneyFormatter.format(totalMinor, trip.currencyCode)
    }
    val successColor = if (isSystemInDarkTheme()) RoamrrColors.SuccessDarkText else RoamrrColors.Success
    val filterState = ExpenseFilterState(
        query = searchQuery,
        selectedCategory = selectedCategory,
        onQueryChange = { searchQuery = it },
        onSelectCategory = { selectedCategory = it }
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ExpensesStickyHeader(
                tripTotalFormatted = tripTotalFormatted,
                filterState = filterState,
                onBack = actions.onBack
            )
            ExpensesFeedList(
                groupedExpenses = filteredGroups,
                currencyCode = trip.currencyCode,
                successColor = successColor,
                onOpenExpense = actions.onOpenExpense,
                onClearFilters = {
                    searchQuery = ""
                    selectedCategory = ExpenseCategory.ALL
                },
                modifier = Modifier.weight(1f)
            )
        }

        ExpensesPinnedFooter(
            onAddExpense = actions.onAddExpense,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

private fun filterAndGroupExpenses(
    expenses: List<MockExpenseItem>,
    query: String,
    category: ExpenseCategory
): Map<String, List<MockExpenseItem>> {
    val trimmed = query.trim().lowercase()
    return expenses
        .filter { item ->
            val matchesCategory = category == ExpenseCategory.ALL || item.category == category
            val matchesQuery = trimmed.isEmpty() ||
                item.title.lowercase().contains(trimmed) ||
                item.categoryLabel.lowercase().contains(trimmed) ||
                item.payerName.lowercase().contains(trimmed)
            matchesCategory && matchesQuery
        }
        .groupBy { it.dayGroupLabel }
}

@Composable
private fun ExpensesStickyHeader(
    tripTotalFormatted: String,
    filterState: ExpenseFilterState,
    onBack: () -> Unit
) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column {
            Column(
                verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md),
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = RoamrrSpacing.Md, bottom = RoamrrSpacing.Md)
            ) {
                ExpensesNavRow(tripTotalFormatted = tripTotalFormatted, onBack = onBack)
                ExpenseSearchPill(
                    query = filterState.query,
                    onQueryChange = filterState.onQueryChange,
                    modifier = Modifier.padding(horizontal = RoamrrSpacing.PageMargin)
                )
                ExpenseCategoryChipRow(
                    selected = filterState.selectedCategory,
                    onSelect = filterState.onSelectCategory
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        }
    }
}

@Composable
private fun ExpensesNavRow(
    tripTotalFormatted: String,
    onBack: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = RoamrrSpacing.PageMargin)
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
                    contentDescription = stringResource(R.string.expenses_back_desc),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Text(
            text = stringResource(R.string.expenses_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = tripTotalFormatted,
            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun ExpenseSearchPill(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = RoamrrSpacing.Md)
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(R.string.expenses_search_placeholder),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.expenses_clear_search_desc),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun ExpenseCategoryChipRow(
    selected: ExpenseCategory,
    onSelect: (ExpenseCategory) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm),
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = RoamrrSpacing.PageMargin)
    ) {
        ExpenseCategory.entries.forEach { category ->
            val isSelected = category == selected
            Surface(
                onClick = { onSelect(category) },
                shape = CircleShape,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = if (isSelected) {
                    null
                } else {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                }
            ) {
                Text(
                    text = category.displayLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.surface
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun ExpensesFeedList(
    groupedExpenses: Map<String, List<MockExpenseItem>>,
    currencyCode: String,
    successColor: Color,
    onOpenExpense: (MockExpenseItem) -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xl),
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(
                start = RoamrrSpacing.PageMargin,
                end = RoamrrSpacing.PageMargin,
                top = RoamrrSpacing.Lg,
                bottom = FooterClearance
            )
            .navigationBarsPadding()
    ) {
        if (groupedExpenses.isEmpty()) {
            EmptyExpensesFilterCard(onClearFilters = onClearFilters)
        } else {
            groupedExpenses.forEach { (dateLabel, items) ->
                ExpenseDateGroup(
                    dateLabel = dateLabel,
                    items = items,
                    currencyCode = currencyCode,
                    successColor = successColor,
                    onOpenExpense = onOpenExpense
                )
            }
        }
        PendingSyncNotice(count = 1)
    }
}

@Composable
private fun ExpenseDateGroup(
    dateLabel: String,
    items: List<MockExpenseItem>,
    currencyCode: String,
    successColor: Color,
    onOpenExpense: (MockExpenseItem) -> Unit
) {
    val groupTotal = remember(items, currencyCode) {
        MoneyFormatter.format(items.sumOf { it.amountMinor }, currencyCode)
    }
    Column(verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = RoamrrSpacing.Xs)
        ) {
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = groupTotal,
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Surface(
            shape = RoamrrShapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                items.forEachIndexed { index, item ->
                    if (index > 0) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    }
                    ExpenseRowItem(
                        item = item,
                        currencyCode = currencyCode,
                        successColor = successColor,
                        onClick = { onOpenExpense(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpenseRowItem(
    item: MockExpenseItem,
    currencyCode: String,
    successColor: Color,
    onClick: () -> Unit
) {
    val amountFormatted = remember(item.amountMinor, currencyCode) {
        MoneyFormatter.format(item.amountMinor, currencyCode)
    }
    val deltaFormatted = remember(item.userDeltaMinor, currencyCode) {
        MoneyFormatter.format(item.userDeltaMinor, currencyCode, showSign = true)
    }
    val isLent = item.userDeltaMinor >= 0L
    val deltaText = stringResource(
        if (isLent) R.string.expenses_delta_lent else R.string.expenses_delta_owe,
        deltaFormatted
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = RoamrrSpacing.Lg, vertical = RoamrrSpacing.Md)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xs),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.expenses_meta_paid, item.categoryLabel, item.payerName),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = deltaText,
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = if (isLent) successColor else MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
            }
        }
        Spacer(modifier = Modifier.width(RoamrrSpacing.Md))
        Text(
            text = amountFormatted,
            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun EmptyExpensesFilterCard(onClearFilters: () -> Unit) {
    Surface(
        shape = RoamrrShapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm),
            modifier = Modifier.padding(RoamrrSpacing.Xl)
        ) {
            Text(
                text = stringResource(R.string.expenses_empty_filter),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onClearFilters) {
                Text(
                    text = stringResource(R.string.expenses_clear_filters),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun PendingSyncNotice(count: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = RoamrrSpacing.Xs)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(RoamrrColors.Warning)
        )
        Spacer(modifier = Modifier.width(RoamrrSpacing.Sm))
        Text(
            text = stringResource(R.string.expenses_pending_sync, count),
            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ExpensesPinnedFooter(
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
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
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
