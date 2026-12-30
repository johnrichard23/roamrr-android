package com.roamrr.trips

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.roamrr.R
import com.roamrr.data.CreateTripDraft
import com.roamrr.designsystem.RoamrrSpacing
import com.roamrr.designsystem.components.RoamrrButton

private data class PosterUiState(
    @param:DrawableRes val coverResId: Int,
    val currencyLabel: String,
    val title: String,
    val dateLabel: String?,
    val isGroup: Boolean
)

private data class PosterActions(
    val onTitleChange: (String) -> Unit,
    val onCycleCover: () -> Unit,
    val onCycleCurrency: () -> Unit,
    val onToggleDates: () -> Unit,
    val onToggleCompanions: () -> Unit
)

private val PosterShape = RoundedCornerShape(24.dp)
private val PillShape = RoundedCornerShape(percent = 50)
private val FrostedFill = Color.Black.copy(alpha = 0.45f)
private val FrostedBorder = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
private val PosterScrim = Brush.verticalGradient(
    0.0f to Color.Black.copy(alpha = 0.50f),
    0.5f to Color.Black.copy(alpha = 0.40f),
    1.0f to Color.Black.copy(alpha = 0.70f)
)
private val CoverOptions = listOf(
    R.drawable.sagada_mountain,
    R.drawable.baguio_pine,
    R.drawable.el_nido_lagoon
)
private val CurrencyOptions = listOf(
    "PHP" to "₱ PHP",
    "JPY" to "¥ JPY",
    "USD" to "$ USD",
    "KRW" to "₩ KRW"
)

@Composable
fun CreateTripScreen(
    onCancel: () -> Unit,
    onCreateTrip: (CreateTripDraft) -> Unit,
    modifier: Modifier = Modifier
) {
    val defaultTitle = stringResource(R.string.create_trip_default_name)
    val sampleDates = stringResource(R.string.create_trip_sample_dates)
    var title by rememberSaveable { mutableStateOf(defaultTitle) }
    var coverIndex by rememberSaveable { mutableIntStateOf(0) }
    var currencyIndex by rememberSaveable { mutableIntStateOf(0) }
    var hasDates by rememberSaveable { mutableStateOf(false) }
    var isGroup by rememberSaveable { mutableStateOf(true) }

    val canSubmit = title.isNotBlank()
    val submitDraft = {
        if (canSubmit) {
            onCreateTrip(
                CreateTripDraft(
                    title = title.trim(),
                    currencyCode = CurrencyOptions[currencyIndex].first,
                    dateLabel = if (hasDates) sampleDates else null,
                    isGroup = isGroup,
                    coverResId = CoverOptions[coverIndex]
                )
            )
        }
    }
    val posterState = PosterUiState(
        coverResId = CoverOptions[coverIndex],
        currencyLabel = CurrencyOptions[currencyIndex].second,
        title = title,
        dateLabel = if (hasDates) sampleDates else null,
        isGroup = isGroup
    )
    val posterActions = remember {
        PosterActions(
            onTitleChange = { title = it },
            onCycleCover = { coverIndex = (coverIndex + 1) % CoverOptions.size },
            onCycleCurrency = { currencyIndex = (currencyIndex + 1) % CurrencyOptions.size },
            onToggleDates = { hasDates = !hasDates },
            onToggleCompanions = { isGroup = !isGroup }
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
        CreateTripTopBar(canSubmit = canSubmit, onCancel = onCancel, onDone = submitDraft)
        InvitePosterCard(
            state = posterState,
            actions = posterActions,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = RoamrrSpacing.PageMargin)
                .padding(bottom = RoamrrSpacing.Lg)
        )
        CreateTripFooter(canSubmit = canSubmit, onCreate = submitDraft)
    }
}

@Composable
private fun CreateTripFooter(
    canSubmit: Boolean,
    onCreate: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = RoamrrSpacing.PageMargin)
            .padding(bottom = RoamrrSpacing.Lg)
    ) {
        RoamrrButton(
            text = stringResource(R.string.action_create_trip),
            onClick = onCreate,
            enabled = canSubmit
        )
    }
}

@Composable
private fun CreateTripTopBar(
    canSubmit: Boolean,
    onCancel: () -> Unit,
    onDone: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = RoamrrSpacing.PageMargin, vertical = RoamrrSpacing.Sm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .clip(PillShape)
                .clickable(onClick = onCancel),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = stringResource(R.string.action_cancel),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = stringResource(R.string.create_trip_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .clip(PillShape)
                .clickable(enabled = canSubmit, onClick = onDone),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                text = stringResource(R.string.action_done),
                style = MaterialTheme.typography.titleMedium,
                color = if (canSubmit) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                }
            )
        }
    }
}

@Composable
private fun InvitePosterCard(
    state: PosterUiState,
    actions: PosterActions,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = PosterShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = state.coverResId,
                contentDescription = state.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PosterScrim)
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(RoamrrSpacing.Lg),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PosterTopControls(
                    currencyLabel = state.currencyLabel,
                    onCycleCover = actions.onCycleCover,
                    onCycleCurrency = actions.onCycleCurrency
                )
                PosterCenterContent(state = state, actions = actions)
                Text(
                    text = if (state.isGroup) {
                        stringResource(R.string.create_trip_invite_hint)
                    } else {
                        stringResource(R.string.create_trip_solo_hint)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.90f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = RoamrrSpacing.Xs)
                )
            }
        }
    }
}

@Composable
private fun PosterTopControls(
    currencyLabel: String,
    onCycleCover: () -> Unit,
    onCycleCurrency: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onCycleCover,
            shape = PillShape,
            color = FrostedFill,
            border = FrostedBorder
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhotoCamera,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(R.string.create_trip_edit_cover),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        }

        Surface(
            onClick = onCycleCurrency,
            shape = PillShape,
            color = FrostedFill,
            border = FrostedBorder
        ) {
            Row(
                modifier = Modifier.padding(start = 14.dp, end = 10.dp, top = 9.dp, bottom = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = currencyLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                    color = Color.White
                )
                Icon(
                    imageVector = Icons.Outlined.ArrowDropDown,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun PosterCenterContent(
    state: PosterUiState,
    actions: PosterActions
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Lg),
        modifier = Modifier.padding(horizontal = RoamrrSpacing.Sm)
    ) {
        BasicTextField(
            value = state.title,
            onValueChange = actions.onTitleChange,
            textStyle = MaterialTheme.typography.displayLarge.copy(
                color = Color.White,
                textAlign = TextAlign.Center,
                lineHeight = 42.sp
            ),
            cursorBrush = SolidColor(Color.White),
            singleLine = false,
            maxLines = 2,
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.Center) {
                    if (state.title.isEmpty()) {
                        Text(
                            text = stringResource(R.string.create_trip_name_placeholder),
                            style = MaterialTheme.typography.displayLarge.copy(textAlign = TextAlign.Center),
                            color = Color.White.copy(alpha = 0.55f)
                        )
                    }
                    innerTextField()
                }
            }
        )

        PosterMetaPill(
            dateLabel = state.dateLabel,
            isGroup = state.isGroup,
            onToggleDates = actions.onToggleDates,
            onToggleCompanions = actions.onToggleCompanions
        )
    }
}

@Composable
private fun PosterMetaPill(
    dateLabel: String?,
    isGroup: Boolean,
    onToggleDates: () -> Unit,
    onToggleCompanions: () -> Unit
) {
    Surface(
        shape = PillShape,
        color = FrostedFill,
        border = FrostedBorder
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PosterPillSegment(
                icon = Icons.Outlined.CalendarMonth,
                label = dateLabel ?: stringResource(R.string.create_trip_add_dates),
                onClick = onToggleDates
            )
            Text(
                text = "·",
                color = Color.White.copy(alpha = 0.55f),
                modifier = Modifier.padding(horizontal = 2.dp)
            )
            PosterPillSegment(
                icon = if (isGroup) Icons.Outlined.Group else Icons.Outlined.Person,
                label = if (isGroup) {
                    stringResource(R.string.create_trip_with_friends)
                } else {
                    stringResource(R.string.create_trip_just_me)
                },
                onClick = onToggleCompanions
            )
        }
    }
}

@Composable
private fun PosterPillSegment(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(PillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
            color = Color.White
        )
    }
}
