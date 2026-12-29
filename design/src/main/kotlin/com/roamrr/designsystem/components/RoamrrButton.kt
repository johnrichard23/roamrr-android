package com.roamrr.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val PillShape = RoundedCornerShape(percent = 50)
private val MinButtonHeight = 52.dp
private val ButtonContentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)

enum class RoamrrButtonKind {
    Primary,
    Secondary,
    Tertiary,
    Destructive
}

/**
 * Full-pill button honoring the minimum 48dp+ touch target and Digital Travel Gear palette.
 */
@Composable
fun RoamrrButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: RoamrrButtonKind = RoamrrButtonKind.Primary,
    enabled: Boolean = true,
    fullWidth: Boolean = true
) {
    val sizedModifier = modifier
        .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
        .defaultMinSize(minHeight = MinButtonHeight)

    when (kind) {
        RoamrrButtonKind.Primary -> {
            Button(
                onClick = onClick,
                enabled = enabled,
                shape = PillShape,
                contentPadding = ButtonContentPadding,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = sizedModifier
            ) {
                Text(text = text, style = MaterialTheme.typography.labelLarge)
            }
        }

        RoamrrButtonKind.Secondary -> {
            OutlinedButton(
                onClick = onClick,
                enabled = enabled,
                shape = PillShape,
                contentPadding = ButtonContentPadding,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = sizedModifier
            ) {
                Text(text = text, style = MaterialTheme.typography.labelLarge)
            }
        }

        RoamrrButtonKind.Tertiary -> {
            TextButton(
                onClick = onClick,
                enabled = enabled,
                shape = PillShape,
                contentPadding = ButtonContentPadding,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                modifier = sizedModifier
            ) {
                Text(text = text, style = MaterialTheme.typography.labelLarge)
            }
        }

        RoamrrButtonKind.Destructive -> {
            TextButton(
                onClick = onClick,
                enabled = enabled,
                shape = PillShape,
                contentPadding = ButtonContentPadding,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                modifier = sizedModifier
            ) {
                Text(text = text, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
