package com.roamrr.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.roamrr.R
import com.roamrr.data.MockMember
import com.roamrr.designsystem.RoamrrMonoFontFamily
import com.roamrr.designsystem.RoamrrSpacing
import com.roamrr.designsystem.components.MemberAvatar
import com.roamrr.designsystem.components.RoamrrButton
import com.roamrr.designsystem.components.RoamrrButtonKind
import com.roamrr.designsystem.components.RoamrrCard

@Composable
fun SettingsScreen(
    me: MockMember,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = RoamrrSpacing.PageMargin,
            end = RoamrrSpacing.PageMargin,
            top = RoamrrSpacing.Lg,
            bottom = RoamrrSpacing.BottomNavClearance
        ),
        verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Lg)
    ) {
        item {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            Text(
                text = stringResource(R.string.settings_profile_section),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(RoamrrSpacing.Sm))
            RoamrrCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MemberAvatar(
                        displayName = me.name,
                        colorIndex = me.colorIndex,
                        size = 52.dp
                    )
                    Spacer(modifier = Modifier.width(RoamrrSpacing.Md))
                    Column {
                        Text(
                            text = me.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "PHL · ${me.id.uppercase()}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = RoamrrMonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = stringResource(R.string.settings_preferences_section),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(RoamrrSpacing.Sm))
            RoamrrCard(modifier = Modifier.fillMaxWidth()) {
                SettingsValueRow(
                    label = stringResource(R.string.settings_connected_accounts),
                    value = "Google"
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(vertical = RoamrrSpacing.Md)
                )
                SettingsValueRow(
                    label = stringResource(R.string.settings_currency),
                    value = "PHP"
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(vertical = RoamrrSpacing.Md)
                )
                SettingsValueRow(
                    label = stringResource(R.string.settings_language),
                    value = stringResource(R.string.settings_english)
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(vertical = RoamrrSpacing.Md)
                )
                SettingsValueRow(
                    label = stringResource(R.string.settings_export_data),
                    value = ""
                )
            }
        }

        item {
            RoamrrButton(
                text = stringResource(R.string.settings_sign_out),
                onClick = onSignOut,
                kind = RoamrrButtonKind.Destructive
            )
        }
    }
}

@Composable
private fun SettingsValueRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (value.isNotEmpty()) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
