package com.roamrr.trips

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.roamrr.R
import com.roamrr.data.MockTrip
import com.roamrr.designsystem.RoamrrColors
import com.roamrr.designsystem.RoamrrMotion
import com.roamrr.designsystem.RoamrrShapes
import com.roamrr.designsystem.RoamrrSpacing

private val IdeaCardWidth = 172.dp
private val IdeaImageHeight = 96.dp
private val FooterClearance = 104.dp

@Immutable
data class PlanScreenActions(
    val onBack: () -> Unit,
    val onAddIdea: () -> Unit,
    val onSeeAllIdeas: () -> Unit,
    val onInvite: () -> Unit,
    val onAddActivity: () -> Unit,
    val onFinaliseItinerary: () -> Unit
)

@Immutable
private data class MockPlanIdea(
    val id: String,
    val title: String,
    val category: String,
    @param:DrawableRes val imageResId: Int,
    val baseVotes: Int,
    val initiallyVoted: Boolean
)

@Immutable
private data class MockScheduleStop(
    val time: String,
    val title: String,
    val isRequired: Boolean
)

private val DefaultPlanIdeas = listOf(
    MockPlanIdea("idea-1", "Sugba Lagoon", "Activity", R.drawable.sugba_lagoon, 4, true),
    MockPlanIdea("idea-2", "Shaka Cafe", "Food", R.drawable.shaka_cafe, 3, false),
    MockPlanIdea("idea-3", "Magpupungko", "Sights", R.drawable.magpupungko, 2, false)
)

private val DayTwoStops = listOf(
    MockScheduleStop("17:45", "Cloud 9 Sunset", isRequired = true),
    MockScheduleStop("19:30", "Ramen night", isRequired = false)
)

@Composable
fun PlanScreen(
    trip: MockTrip,
    actions: PlanScreenActions,
    modifier: Modifier = Modifier
) {
    val initialHasDates = remember(trip.id) {
        !trip.subtitle.contains("Dates not decided", ignoreCase = true)
    }
    var hasDates by remember(trip.id) { mutableStateOf(initialHasDates) }
    var votedIds by remember(trip.id) {
        mutableStateOf(DefaultPlanIdeas.filter { it.initiallyVoted }.map { it.id }.toSet())
    }
    val successColor = if (isSystemInDarkTheme()) RoamrrColors.SuccessDarkText else RoamrrColors.Success
    val totalMembers = trip.members.size.coerceAtLeast(5)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            PlanTopHeader(onBack = actions.onBack, onAddIdea = actions.onAddIdea)
            Column(
                verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Lg),
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = RoamrrSpacing.Md, bottom = FooterClearance)
                    .navigationBarsPadding()
            ) {
                TopVotedIdeasSection(
                    ideas = DefaultPlanIdeas,
                    votedIds = votedIds,
                    onToggleVote = { id ->
                        votedIds = if (id in votedIds) votedIds - id else votedIds + id
                    },
                    onSeeAll = actions.onSeeAllIdeas
                )
                PlanScheduleContent(
                    hasDates = hasDates,
                    totalMembers = totalMembers,
                    successColor = successColor,
                    onInvite = actions.onInvite,
                    onAddActivity = actions.onAddActivity
                )
            }
        }

        PlanStickyFooter(
            hasDates = hasDates,
            onAddActivity = actions.onAddActivity,
            onPrimaryAction = {
                if (hasDates) {
                    actions.onFinaliseItinerary()
                } else {
                    hasDates = true
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun PlanTopHeader(
    onBack: () -> Unit,
    onAddIdea: () -> Unit
) {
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
                    contentDescription = stringResource(R.string.plan_back_desc),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Text(
            text = stringResource(R.string.plan_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Button(
            onClick = onAddIdea,
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            modifier = Modifier.heightIn(min = 40.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.plan_add_idea),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun TopVotedIdeasSection(
    ideas: List<MockPlanIdea>,
    votedIds: Set<String>,
    onToggleVote: (String) -> Unit,
    onSeeAll: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = RoamrrSpacing.PageMargin)
        ) {
            Text(
                text = stringResource(R.string.plan_top_voted_ideas),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.plan_all_count, ideas.size + 1),
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onSeeAll)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = RoamrrSpacing.PageMargin)
        ) {
            ideas.forEach { idea ->
                val isVoted = idea.id in votedIds
                val voteDelta = when {
                    isVoted && !idea.initiallyVoted -> 1
                    !isVoted && idea.initiallyVoted -> -1
                    else -> 0
                }
                IdeaCard(
                    idea = idea,
                    voteCount = idea.baseVotes + voteDelta,
                    isVoted = isVoted,
                    onToggleVote = { onToggleVote(idea.id) }
                )
            }
        }
    }
}

@Composable
private fun IdeaCard(
    idea: MockPlanIdea,
    voteCount: Int,
    isVoted: Boolean,
    onToggleVote: () -> Unit
) {
    Surface(
        shape = RoamrrShapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.width(IdeaCardWidth)
    ) {
        Column {
            AsyncImage(
                model = idea.imageResId,
                contentDescription = idea.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IdeaImageHeight)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm),
                modifier = Modifier.padding(RoamrrSpacing.Md)
            ) {
                Column {
                    Text(
                        text = idea.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = idea.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                VoteCountPill(voteCount = voteCount, isVoted = isVoted, onClick = onToggleVote)
            }
        }
    }
}

@Composable
private fun VoteCountPill(
    voteCount: Int,
    isVoted: Boolean,
    onClick: () -> Unit
) {
    val container = if (isVoted) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val content = if (isVoted) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = container
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = if (isVoted) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = voteCount.toString(),
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = content
            )
        }
    }
}

@Composable
private fun PlanScheduleContent(
    hasDates: Boolean,
    totalMembers: Int,
    successColor: Color,
    onInvite: () -> Unit,
    onAddActivity: () -> Unit
) {
    AnimatedContent(
        targetState = hasDates,
        transitionSpec = {
            fadeIn(tween(RoamrrMotion.SheetPresentMs, easing = RoamrrMotion.SheetPresentEasing))
                .togetherWith(fadeOut(tween(RoamrrMotion.ReducedFadeMs)))
        },
        label = "planDatesState"
    ) { datesSet ->
        if (datesSet) {
            DatesSetScheduleSection(
                totalMembers = totalMembers,
                successColor = successColor,
                onInvite = onInvite,
                onAddActivity = onAddActivity
            )
        } else {
            DatesNotSetSection(
                totalMembers = totalMembers,
                onInvite = onInvite
            )
        }
    }
}

@Composable
private fun DatesSetScheduleSection(
    totalMembers: Int,
    successColor: Color,
    onInvite: () -> Unit,
    onAddActivity: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Lg),
        modifier = Modifier.padding(horizontal = RoamrrSpacing.PageMargin)
    ) {
        CompactVotingStatusRow(totalMembers = totalMembers, onInvite = onInvite)
        Column(verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md)) {
            Text(
                text = stringResource(R.string.plan_schedule_by_day),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            DayScheduleCard(
                dayHeader = "THU · NOV 5 · DAY 2",
                stops = DayTwoStops,
                successColor = successColor
            )
            FreeDayCard(
                dayHeader = "FRI · NOV 6 · DAY 3",
                onAddActivity = onAddActivity
            )
        }
    }
}

@Composable
private fun CompactVotingStatusRow(
    totalMembers: Int,
    onInvite: () -> Unit
) {
    Surface(
        shape = RoamrrShapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = RoamrrSpacing.Lg, vertical = RoamrrSpacing.Md)
        ) {
            Text(
                text = stringResource(R.string.plan_voted_summary, totalMembers - 1, totalMembers, "Jo"),
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(RoamrrSpacing.Sm))
            InviteChipButton(onClick = onInvite)
        }
    }
}

@Composable
private fun InviteChipButton(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.PersonAdd,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = stringResource(R.string.plan_invite),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun DayScheduleCard(
    dayHeader: String,
    stops: List<MockScheduleStop>,
    successColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xs)) {
        Text(
            text = dayHeader,
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            shape = RoamrrShapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                stops.forEachIndexed { index, stop ->
                    if (index > 0) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    }
                    ScheduleStopRow(stop = stop, successColor = successColor)
                }
            }
        }
    }
}

@Composable
private fun ScheduleStopRow(
    stop: MockScheduleStop,
    successColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = RoamrrSpacing.Lg, vertical = RoamrrSpacing.Md)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = stop.time,
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stop.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(RoamrrSpacing.Sm))
        Text(
            text = stringResource(
                if (stop.isRequired) R.string.plan_attendance_all else R.string.plan_attendance_optional
            ),
            style = MaterialTheme.typography.labelSmall,
            color = if (stop.isRequired) successColor else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FreeDayCard(
    dayHeader: String,
    onAddActivity: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xs)) {
        Text(
            text = dayHeader,
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        DashedOutlineBox(
            backgroundColor = Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoamrrShapes.large)
                .clickable(role = Role.Button, onClick = onAddActivity)
                .padding(horizontal = RoamrrSpacing.Lg, vertical = RoamrrSpacing.Lg)
        ) {
            Text(
                text = stringResource(R.string.plan_free_day_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DatesNotSetSection(
    totalMembers: Int,
    onInvite: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md),
        modifier = Modifier.padding(horizontal = RoamrrSpacing.PageMargin)
    ) {
        Surface(
            shape = RoamrrShapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
                    horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md),
                    modifier = Modifier.weight(1f)
                ) {
                    VoterAvatarStack()
                    Column {
                        Text(
                            text = stringResource(R.string.plan_voted_count, totalMembers - 1, totalMembers),
                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.plan_waiting_for, "Jo"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                InviteChipButton(onClick = onInvite)
            }
        }

        DashedOutlineBox(
            backgroundColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = RoamrrSpacing.Lg, vertical = RoamrrSpacing.Xl)
        ) {
            Text(
                text = stringResource(R.string.plan_no_dates_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun VoterAvatarStack() {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val colors = MaterialTheme.colorScheme
    Box(modifier = Modifier.width(88.dp).height(28.dp)) {
        VoterAvatarDot("M", colors.primaryContainer, colors.primary, surfaceColor, 0)
        VoterAvatarDot("L", colors.onSurface, surfaceColor, surfaceColor, 20)
        VoterAvatarDot("B", colors.surfaceVariant, colors.onSurface, surfaceColor, 40)
        VoterAvatarDot("+2", colors.surfaceVariant, colors.onSurfaceVariant, surfaceColor, 60)
    }
}

@Composable
private fun VoterAvatarDot(
    label: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    offsetDp: Int
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .offset(x = offsetDp.dp)
            .size(28.dp)
            .clip(CircleShape)
            .background(containerColor)
            .border(2.dp, borderColor, CircleShape)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = contentColor
        )
    }
}

@Composable
private fun DashedOutlineBox(
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val density = LocalDensity.current
    val dashEffect = remember(density) {
        with(density) { PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()), 0f) }
    }
    val strokeWidthPx = with(density) { 1.dp.toPx() }
    val cornerRadiusPx = with(density) { 16.dp.toPx() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoamrrShapes.large)
            .background(backgroundColor)
            .drawBehind {
                drawRoundRect(
                    color = borderColor,
                    cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                    style = Stroke(width = strokeWidthPx, pathEffect = dashEffect)
                )
            }
            .then(modifier)
    ) {
        content()
    }
}

@Composable
private fun PlanStickyFooter(
    hasDates: Boolean,
    onAddActivity: () -> Unit,
    onPrimaryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.96f))
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md),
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
            Surface(
                onClick = onAddActivity,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.plan_add_activity_desc),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            PlanFooterPrimaryButton(
                hasDates = hasDates,
                onClick = onPrimaryAction,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PlanFooterPrimaryButton(
    hasDates: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = if (hasDates) {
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
    Button(
        onClick = onClick,
        shape = CircleShape,
        colors = colors,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        if (!hasDates) {
            Icon(
                imageVector = Icons.Outlined.CalendarMonth,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = stringResource(
                if (hasDates) R.string.plan_finalise_itinerary else R.string.plan_set_dates
            ),
            style = MaterialTheme.typography.labelLarge
        )
    }
}
