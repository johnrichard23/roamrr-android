package com.roamrr.trips

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roamrr.R
import com.roamrr.designsystem.RoamrrColors
import com.roamrr.designsystem.RoamrrMonoFontFamily
import com.roamrr.designsystem.RoamrrSpacing
import com.roamrr.designsystem.components.RoamrrButton

private val PillShape = RoundedCornerShape(percent = 50)
private val InputCardShape = RoundedCornerShape(24.dp)
private val BannerShape = RoundedCornerShape(12.dp)
private val PreviewCardShape = RoundedCornerShape(16.dp)
private val CodeKeyboardOptions = KeyboardOptions(
    capitalization = KeyboardCapitalization.Characters,
    autoCorrectEnabled = false
)

private data class JoinTripBodyState(
    val code: String,
    val clipboardCode: String?,
    val isReady: Boolean
)

private data class JoinTripBodyActions(
    val onCodeChange: (String) -> Unit,
    val onPaste: () -> Unit,
    val onUseClipboardCode: (String) -> Unit,
    val onJoin: () -> Unit
)

@Composable
fun JoinTripScreen(
    onCancel: () -> Unit,
    onJoinTrip: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardCode = remember(context) { readClipboardInviteCode(context) }
    var code by rememberSaveable { mutableStateOf("") }
    val normalized = remember(code) { InviteCodeParser.extract(code) }
    val isReady = InviteCodeParser.isReady(normalized)

    val bodyState = JoinTripBodyState(
        code = code,
        clipboardCode = clipboardCode,
        isReady = isReady
    )
    val bodyActions = remember(context, isReady, normalized, onJoinTrip) {
        JoinTripBodyActions(
            onCodeChange = { code = InviteCodeParser.extract(it) },
            onPaste = {
                val pasted = readClipboardInviteCode(context)
                if (pasted != null) code = pasted
            },
            onUseClipboardCode = { detected -> code = detected },
            onJoin = { if (isReady) onJoinTrip(normalized) }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        JoinTripTopBar(onCancel = onCancel)

        JoinTripBody(
            state = bodyState,
            actions = bodyActions,
            modifier = Modifier.weight(1f)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = RoamrrSpacing.PageMargin)
                .padding(bottom = RoamrrSpacing.Lg)
        ) {
            RoamrrButton(
                text = stringResource(R.string.action_join_trip),
                onClick = bodyActions.onJoin,
                enabled = isReady
            )
        }
    }
}

@Composable
private fun JoinTripTopBar(onCancel: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = RoamrrSpacing.PageMargin, vertical = RoamrrSpacing.Md),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onCancel,
            shape = PillShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Text(
                text = stringResource(R.string.action_cancel),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
            )
        }

        Text(
            text = stringResource(R.string.join_trip_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.width(64.dp))
    }
}

@Composable
private fun JoinTripBody(
    state: JoinTripBodyState,
    actions: JoinTripBodyActions,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = RoamrrSpacing.PageMargin)
            .padding(top = RoamrrSpacing.Lg),
        verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Lg)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xs)) {
            Text(
                text = stringResource(R.string.join_trip_heading),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.join_trip_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm)) {
            SmartInviteInputCard(
                value = state.code,
                onValueChange = actions.onCodeChange,
                onPaste = actions.onPaste
            )
            if (state.clipboardCode != null && state.clipboardCode != state.code) {
                ClipboardDetectedBanner(
                    detectedCode = state.clipboardCode,
                    onClick = { actions.onUseClipboardCode(state.clipboardCode) }
                )
            }
        }

        AnimatedVisibility(
            visible = state.isReady,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            TripFoundPreviewCard(onClick = actions.onJoin)
        }

        Text(
            text = stringResource(R.string.join_trip_helper_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = RoamrrSpacing.Xs)
        )
    }
}

@Composable
private fun SmartInviteInputCard(
    value: String,
    onValueChange: (String) -> Unit,
    onPaste: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = InputCardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = RoamrrSpacing.Lg, vertical = RoamrrSpacing.Md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                keyboardOptions = CodeKeyboardOptions,
                textStyle = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = RoamrrMonoFontFamily,
                    letterSpacing = 2.sp,
                    fontFeatureSettings = "tnum",
                    color = MaterialTheme.colorScheme.onSurface
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.weight(1f),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) {
                            Text(
                                text = stringResource(R.string.join_trip_placeholder),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = RoamrrMonoFontFamily,
                                    letterSpacing = 2.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            )
                        }
                        innerTextField()
                    }
                }
            )

            Spacer(modifier = Modifier.width(RoamrrSpacing.Sm))

            Surface(
                onClick = onPaste,
                shape = PillShape,
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = stringResource(R.string.join_trip_paste),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                )
            }
        }
    }
}

@Composable
private fun ClipboardDetectedBanner(
    detectedCode: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = BannerShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 44.dp)
                .padding(horizontal = RoamrrSpacing.Md, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm)
        ) {
            Icon(
                imageVector = Icons.Outlined.ContentPaste,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.join_trip_clipboard_detected, detectedCode),
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun TripFoundPreviewCard(onClick: () -> Unit) {
    val successColor = if (isSystemInDarkTheme()) RoamrrColors.SuccessDarkText else RoamrrColors.Success

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = PreviewCardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, successColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(RoamrrSpacing.Lg),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xs)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = successColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.join_trip_found_badge),
                        style = MaterialTheme.typography.labelLarge,
                        color = successColor
                    )
                }
                Text(
                    text = stringResource(R.string.join_trip_preview_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.join_trip_preview_meta),
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = null,
                tint = successColor,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

private fun readClipboardInviteCode(context: Context): String? =
    context.getSystemService(ClipboardManager::class.java)
        ?.primaryClip
        ?.takeIf { it.itemCount > 0 }
        ?.getItemAt(0)
        ?.coerceToText(context)
        ?.toString()
        ?.let(InviteCodeParser::extract)
        ?.takeIf(InviteCodeParser::isReady)
