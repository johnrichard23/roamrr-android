package com.roamrr.designsystem.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.roamrr.designsystem.MoneyFormatter

/**
 * Displays formatted minor-unit money with mandatory tabular numerals (`tnum`).
 */
@Composable
fun MoneyText(
    amountMinor: Long,
    currencyCode: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = MaterialTheme.colorScheme.onSurface,
    showSign: Boolean = false
) {
    Text(
        text = MoneyFormatter.format(amountMinor, currencyCode, showSign = showSign),
        style = style.copy(fontFeatureSettings = "tnum"),
        color = color,
        modifier = modifier
    )
}
