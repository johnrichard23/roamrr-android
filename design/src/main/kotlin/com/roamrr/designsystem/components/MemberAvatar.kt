package com.roamrr.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

private val AvatarPalette = listOf(
    Color(0xFFC1CDCE),
    Color(0xFFB9C6DA),
    Color(0xFFEBCBB4),
    Color(0xFFE2D8C9),
    Color(0xFFB8C5D4),
    Color(0xFFD5DDE7),
    Color(0xFFE4BC9F),
    Color(0xFFCCD5D6)
)
private val AvatarInk = Color(0xFF1A1917)

/**
 * Circular member avatar displaying a photo when provided or initials on a fixed muted hue.
 */
@Composable
fun MemberAvatar(
    displayName: String,
    colorIndex: Int,
    modifier: Modifier = Modifier,
    photoUrl: String? = null,
    size: Dp = 40.dp,
    ringColor: Color = MaterialTheme.colorScheme.surface
) {
    val bgColor = AvatarPalette[Math.floorMod(colorIndex, AvatarPalette.size)]
    val initials = displayName
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor)
            .border(2.dp, ringColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (!photoUrl.isNullOrBlank()) {
            AsyncImage(
                model = photoUrl,
                contentDescription = displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size)
            )
        } else {
            Text(
                text = initials,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = AvatarInk
            )
        }
    }
}
