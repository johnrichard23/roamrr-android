package com.roamrr.trips

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.roamrr.R
import com.roamrr.data.CreatedTripInvite
import com.roamrr.designsystem.RoamrrColors
import com.roamrr.designsystem.RoamrrMonoFontFamily
import com.roamrr.designsystem.RoamrrSpacing
import com.roamrr.designsystem.components.RoamrrButton
import kotlinx.coroutines.delay

private val ReadyPosterShape = RoundedCornerShape(24.dp)
private val CodeCardShape = RoundedCornerShape(16.dp)
private val PillShape = RoundedCornerShape(percent = 50)
private val FrostedFill = Color.Black.copy(alpha = 0.45f)
private val FrostedBorder = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
private val ReadyPosterScrim = Brush.verticalGradient(
    0.0f to Color.Black.copy(alpha = 0.65f),
    0.5f to Color.Black.copy(alpha = 0.45f),
    1.0f to Color.Black.copy(alpha = 0.75f)
)
private const val COPIED_RESET_DELAY_MS = 1800L

@Composable
fun TripCreatedScreen(
    created: CreatedTripInvite,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(COPIED_RESET_DELAY_MS)
            copied = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        TripCreatedHeader()

        ReadyPosterCard(
            created = created,
            copied = copied,
            onCopyCode = {
                copyCodeToClipboard(context, created.inviteCode)
                copied = true
            },
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = RoamrrSpacing.PageMargin)
                .padding(bottom = RoamrrSpacing.Lg)
        )

        TripCreatedFooter(
            onInviteFriends = { shareInvite(context, created) },
            onNotNow = onDone
        )
    }
}

@Composable
private fun TripCreatedHeader() {
    val successColor = if (isSystemInDarkTheme()) RoamrrColors.SuccessDarkText else RoamrrColors.Success

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = RoamrrSpacing.PageMargin, vertical = RoamrrSpacing.Md),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = successColor,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = stringResource(R.string.trip_created_status),
            style = MaterialTheme.typography.titleMedium,
            color = successColor,
            modifier = Modifier.padding(start = 6.dp)
        )
    }
}

@Composable
private fun ReadyPosterCard(
    created: CreatedTripInvite,
    copied: Boolean,
    onCopyCode: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = ReadyPosterShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = created.trip.coverResId,
                contentDescription = created.trip.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ReadyPosterScrim)
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(RoamrrSpacing.Lg),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm),
                    modifier = Modifier.padding(top = RoamrrSpacing.Xl, start = 8.dp, end = 8.dp)
                ) {
                    Text(
                        text = created.trip.title,
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = created.trip.subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }

                InviteCodeCard(
                    code = created.inviteCode,
                    copied = copied,
                    onCopyCode = onCopyCode
                )
            }
        }
    }
}

@Composable
private fun InviteCodeCard(
    code: String,
    copied: Boolean,
    onCopyCode: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = CodeCardShape,
        color = FrostedFill,
        border = FrostedBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(RoamrrSpacing.Lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm)
        ) {
            Text(
                text = stringResource(R.string.trip_created_share_eyebrow),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.80f)
            )
            Text(
                text = code,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = RoamrrMonoFontFamily,
                    letterSpacing = 4.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = Color.White
            )
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .clip(PillShape)
                    .clickable(onClick = onCopyCode)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (copied) {
                        stringResource(R.string.trip_created_copied)
                    } else {
                        stringResource(R.string.trip_created_copy_code)
                    },
                    style = MaterialTheme.typography.labelLarge.copy(
                        textDecoration = TextDecoration.Underline
                    ),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun TripCreatedFooter(
    onInviteFriends: () -> Unit,
    onNotNow: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = RoamrrSpacing.PageMargin)
            .padding(bottom = RoamrrSpacing.Md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Xs)
    ) {
        RoamrrButton(
            text = stringResource(R.string.trip_created_invite_friends),
            onClick = onInviteFriends
        )
        Box(
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .clip(PillShape)
                .clickable(onClick = onNotNow)
                .padding(horizontal = RoamrrSpacing.Lg),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.trip_created_not_now),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun copyCodeToClipboard(context: Context, code: String) {
    val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText("Roamrr invite code", code))
}

private fun shareInvite(context: Context, created: CreatedTripInvite) {
    val message = context.getString(
        R.string.trip_created_share_message,
        created.trip.title,
        created.inviteCode
    )
    val chooserTitle = context.getString(R.string.trip_created_share_chooser)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
    }
    context.startActivity(Intent.createChooser(intent, chooserTitle))
}
