package com.roamrr.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roamrr.R
import com.roamrr.data.MockMember
import com.roamrr.designsystem.RoamrrColors
import com.roamrr.designsystem.RoamrrMonoFontFamily
import com.roamrr.designsystem.RoamrrSpacing

private val CardShape = RoundedCornerShape(16.dp)
private val PortraitShape = RoundedCornerShape(12.dp)
private val StampShape = RoundedCornerShape(4.dp)
private val PortraitGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF3E6B7E), RoamrrColors.StampSlate)
)
private val DarkStampSlate = Color(0xFF8FB0DC)

@Composable
fun SettingsScreen(
    me: MockMember,
    tripCount: Int,
    appVersion: String,
    onActionClick: (String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = RoamrrSpacing.PageMargin,
            end = RoamrrSpacing.PageMargin,
            top = RoamrrSpacing.Xl,
            bottom = RoamrrSpacing.BottomNavClearance
        ),
        verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xl)
    ) {
        item(key = "header") {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        item(key = "passport_card") {
            PassportDataCard(me = me, tripCount = tripCount)
        }
        item(key = "settings_list") {
            SettingsGroupCard(onActionClick = onActionClick)
        }
        item(key = "footer") {
            SettingsFooterRow(
                appVersion = appVersion,
                onSignOut = onSignOut
            )
        }
    }
}

@Composable
private fun PassportDataCard(
    me: MockMember,
    tripCount: Int
) {
    val mrzLine = remember(me.name) { buildMrzLine(me.name) }

    Surface(
        shape = CardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            PassportIdentityBody(me = me, tripCount = tripCount)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            PassportMrzStrip(mrzLine = mrzLine)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PassportIdentityBody(
    me: MockMember,
    tripCount: Int
) {
    val initials = remember(me.name) { extractInitials(me.name) }
    val darkTheme = isSystemInDarkTheme()
    val slateColor = if (darkTheme) DarkStampSlate else RoamrrColors.StampSlate
    val successColor = if (darkTheme) RoamrrColors.SuccessDarkText else RoamrrColors.Success

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(RoamrrSpacing.Lg),
        horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Lg),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .width(64.dp)
                .height(80.dp)
                .clip(PortraitShape)
                .background(PortraitGradient),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xs)
        ) {
            Text(
                text = stringResource(R.string.settings_traveler_eyebrow),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = me.name,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.settings_passport_summary, "PHP", tripCount),
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                modifier = Modifier.padding(top = RoamrrSpacing.Sm),
                horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm),
                verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xs)
            ) {
                PassportStamp(code = "IAO", color = MaterialTheme.colorScheme.primary, degrees = -3f)
                PassportStamp(code = "SEL", color = slateColor, degrees = 2f)
                PassportStamp(code = "NRT", color = successColor, degrees = -1f)
            }
        }
    }
}

@Composable
private fun PassportMrzStrip(mrzLine: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = RoamrrSpacing.Lg, vertical = 10.dp)
    ) {
        Text(
            text = mrzLine,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RoamrrMonoFontFamily,
                letterSpacing = 0.8.sp,
                fontFeatureSettings = "tnum"
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Clip
        )
    }
}

private fun extractInitials(name: String): String =
    name
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }

@Composable
private fun PassportStamp(
    code: String,
    color: Color,
    degrees: Float
) {
    Surface(
        modifier = Modifier.rotate(degrees),
        shape = StampShape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, color)
    ) {
        Text(
            text = code,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = RoamrrMonoFontFamily),
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun SettingsGroupCard(onActionClick: (String) -> Unit) {
    val editProfile = stringResource(R.string.settings_edit_profile)
    val notifications = stringResource(R.string.settings_notifications)
    val connectedAccounts = stringResource(R.string.settings_connected_accounts)
    val privacy = stringResource(R.string.settings_privacy)
    val help = stringResource(R.string.settings_help_diagnostics)

    Surface(
        shape = CardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            SettingsRow(title = editProfile, onClick = { onActionClick(editProfile) })
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            SettingsRow(
                title = notifications,
                value = stringResource(R.string.settings_notifications_on),
                onClick = { onActionClick(notifications) }
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            SettingsRow(
                title = connectedAccounts,
                value = stringResource(R.string.settings_connected_provider_google),
                onClick = { onActionClick(connectedAccounts) }
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            SettingsRow(title = privacy, onClick = { onActionClick(privacy) })
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            SettingsRow(title = help, onClick = { onActionClick(help) })
        }
    }
}

@Composable
private fun SettingsRow(
    title: String,
    onClick: () -> Unit,
    value: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = RoamrrSpacing.Lg, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xs)
        ) {
            if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
private fun SettingsFooterRow(
    appVersion: String,
    onSignOut: () -> Unit
) {
    val dotColor = if (isSystemInDarkTheme()) RoamrrColors.SuccessDarkText else RoamrrColors.Success

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = RoamrrSpacing.Sm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onSignOut)
                .padding(end = RoamrrSpacing.Sm),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = stringResource(R.string.settings_sign_out),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(dotColor, CircleShape)
            )
            Text(
                text = stringResource(R.string.settings_synced_version, appVersion),
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun buildMrzLine(displayName: String): String {
    val parts = displayName
        .uppercase()
        .replace(Regex("[^A-Z\\s]"), "")
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
    val surname = parts.lastOrNull() ?: "TRAVELER"
    val given = parts.dropLast(1).joinToString("<").ifEmpty { "ROAM" }
    val prefix = "P<PHL$surname<<$given"
    val suffix = "ROAMRR26"
    val fillerCount = (34 - prefix.length - suffix.length).coerceAtLeast(2)
    return "$prefix${"<".repeat(fillerCount)}$suffix"
}
