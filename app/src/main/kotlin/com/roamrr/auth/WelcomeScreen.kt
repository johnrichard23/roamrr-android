package com.roamrr.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roamrr.R
import com.roamrr.core.AppEnvironment
import com.roamrr.designsystem.RoamrrSpacing

private val AuthSheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
private val AuthPillShape = RoundedCornerShape(percent = 50)
private val AuthButtonHeight = 52.dp

@Composable
fun WelcomeScreen(
    environment: AppEnvironment,
    onContinueWithGoogle: () -> Unit,
    onContinueWithFacebook: () -> Unit,
    onContinueWithApple: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Full-bleed atmospheric dusk hero extending cleanly behind the sheet's rounded corners
        Image(
            painter = painterResource(id = R.drawable.welcome_dusk_hero),
            contentDescription = stringResource(R.string.auth_hero_image_desc),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.78f)
                .align(Alignment.TopCenter)
        )

        // Top & bottom scrim for WCAG AA contrast
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.78f)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.35f),
                        0.45f to Color.Black.copy(alpha = 0.20f),
                        1.0f to Color.Black.copy(alpha = 0.75f)
                    )
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Hero foreground copy pinned directly above the rounded auth sheet
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .statusBarsPadding()
                    .padding(horizontal = RoamrrSpacing.PageMargin)
                    .padding(top = RoamrrSpacing.Sm, bottom = RoamrrSpacing.Xl),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Explore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.brand_wordmark),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    }

                    if (environment != AppEnvironment.PROD) {
                        Surface(
                            shape = AuthPillShape,
                            color = Color.Black.copy(alpha = 0.45f)
                        ) {
                            Text(
                                text = stringResource(R.string.env_build_badge, environment.rawValue.uppercase()),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Sm)) {
                    Text(
                        text = stringResource(R.string.brand_tagline),
                        style = MaterialTheme.typography.displayLarge.copy(lineHeight = 40.sp),
                        color = Color.White
                    )
                    Text(
                        text = stringResource(R.string.auth_hero_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.90f)
                    )
                }
            }

            // Overlapping rounded warm paper auth sheet directly over the dusk photo
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = AuthSheetShape,
                color = MaterialTheme.colorScheme.background
            ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = RoamrrSpacing.PageMargin)
                    .padding(top = RoamrrSpacing.Xl, bottom = RoamrrSpacing.Lg),
                verticalArrangement = Arrangement.spacedBy(RoamrrSpacing.Md),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Continue with Apple (prominent dark ink pill)
                Button(
                    onClick = onContinueWithApple,
                    shape = AuthPillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onSurface,
                        contentColor = MaterialTheme.colorScheme.background
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(AuthButtonHeight)
                ) {
                    Icon(
                        imageVector = AppleLogoIcon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(RoamrrSpacing.Sm))
                    Text(
                        text = stringResource(R.string.auth_continue_apple),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                // Continue with Google
                OutlinedButton(
                    onClick = onContinueWithGoogle,
                    shape = AuthPillShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(AuthButtonHeight)
                ) {
                    Image(
                        imageVector = GoogleLogoIcon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(RoamrrSpacing.Sm))
                    Text(
                        text = stringResource(R.string.auth_continue_google),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                // Continue with Facebook
                OutlinedButton(
                    onClick = onContinueWithFacebook,
                    shape = AuthPillShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(AuthButtonHeight)
                ) {
                    Image(
                        imageVector = FacebookLogoIcon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(RoamrrSpacing.Sm))
                    Text(
                        text = stringResource(R.string.auth_continue_facebook),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                val legalText = buildAnnotatedString {
                    append(stringResource(R.string.auth_legal_prefix))
                    append(" ")
                    withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                        append(stringResource(R.string.auth_terms))
                    }
                    append(" ")
                    append(stringResource(R.string.auth_legal_and))
                    append(" ")
                    withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                        append(stringResource(R.string.auth_privacy_policy))
                    }
                }
                Text(
                    text = legalText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = RoamrrSpacing.Xs)
                )
            }
        }
        }
    }
}

private val AppleLogoIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "AppleLogo",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.White)) {
            moveTo(16.365f, 1.43f)
            curveTo(16.365f, 2.57f, 15.872f, 3.7f, 15.188f, 4.51f)
            curveTo(14.444f, 5.41f, 13.198f, 6.08f, 12.201f, 6.08f)
            curveTo(12.081f, 6.08f, 11.971f, 6.06f, 11.901f, 6.05f)
            curveTo(11.891f, 5.99f, 11.861f, 5.83f, 11.861f, 5.66f)
            curveTo(11.861f, 4.51f, 12.433f, 3.39f, 13.067f, 2.68f)
            curveTo(13.871f, 1.74f, 15.209f, 1.04f, 16.315f, 1.0f)
            curveTo(16.345f, 1.13f, 16.365f, 1.28f, 16.365f, 1.43f)
            close()
            moveTo(20.93f, 17.14f)
            curveTo(20.9f, 17.21f, 20.467f, 18.72f, 19.412f, 20.26f)
            curveTo(18.467f, 21.6f, 17.472f, 22.97f, 15.982f, 22.97f)
            curveTo(14.465f, 22.97f, 14.082f, 22.09f, 12.352f, 22.09f)
            curveTo(10.654f, 22.09f, 10.05f, 23.0f, 8.682f, 23.0f)
            curveTo(7.305f, 23.0f, 6.35f, 21.74f, 5.254f, 20.2f)
            curveTo(3.967f, 18.38f, 2.931f, 15.57f, 2.931f, 12.92f)
            curveTo(2.931f, 8.64f, 5.728f, 6.37f, 8.483f, 6.37f)
            curveTo(9.931f, 6.37f, 11.158f, 7.32f, 12.083f, 7.32f)
            curveTo(12.948f, 7.32f, 14.305f, 6.31f, 15.985f, 6.31f)
            curveTo(16.598f, 6.31f, 18.871f, 6.37f, 20.359f, 8.5f)
            curveTo(20.229f, 8.59f, 17.976f, 9.87f, 17.976f, 12.69f)
            curveTo(17.976f, 15.95f, 20.83f, 17.11f, 20.931f, 17.14f)
            close()
        }
    }.build()
}

private val GoogleLogoIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "GoogleLogo",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color(0xFF4285F4))) {
            moveTo(22.56f, 12.25f)
            curveTo(22.56f, 11.47f, 22.49f, 10.72f, 22.36f, 10.0f)
            horizontalLineTo(12.0f)
            verticalLineTo(14.26f)
            horizontalLineTo(17.92f)
            curveTo(17.66f, 15.63f, 16.88f, 16.79f, 15.71f, 17.57f)
            verticalLineTo(20.34f)
            horizontalLineTo(19.28f)
            curveTo(21.36f, 18.42f, 22.56f, 15.6f, 22.56f, 12.25f)
            close()
        }
        path(fill = SolidColor(Color(0xFF34A853))) {
            moveTo(12.0f, 23.0f)
            curveTo(14.97f, 23.0f, 17.46f, 22.02f, 19.28f, 20.34f)
            lineTo(15.71f, 17.57f)
            curveTo(14.73f, 18.23f, 13.48f, 18.63f, 12.0f, 18.63f)
            curveTo(9.14f, 18.63f, 6.71f, 16.7f, 5.84f, 14.1f)
            horizontalLineTo(2.18f)
            verticalLineTo(16.94f)
            curveTo(3.99f, 20.53f, 7.7f, 23.0f, 12.0f, 23.0f)
            close()
        }
        path(fill = SolidColor(Color(0xFFFBBC05))) {
            moveTo(5.84f, 14.09f)
            curveTo(5.62f, 13.43f, 5.49f, 12.73f, 5.49f, 12.0f)
            curveTo(5.49f, 11.27f, 5.62f, 10.57f, 5.84f, 9.91f)
            verticalLineTo(7.07f)
            horizontalLineTo(2.18f)
            curveTo(1.43f, 8.55f, 1.0f, 10.22f, 1.0f, 12.0f)
            curveTo(1.0f, 13.78f, 1.43f, 15.45f, 2.18f, 16.93f)
            lineTo(5.03f, 14.71f)
            lineTo(5.84f, 14.09f)
            close()
        }
        path(fill = SolidColor(Color(0xFFEA4335))) {
            moveTo(12.0f, 5.38f)
            curveTo(13.62f, 5.38f, 15.06f, 5.94f, 16.21f, 7.02f)
            lineTo(19.36f, 3.87f)
            curveTo(17.45f, 2.09f, 14.97f, 1.0f, 12.0f, 1.0f)
            curveTo(7.7f, 1.0f, 3.99f, 3.47f, 2.18f, 7.07f)
            lineTo(5.84f, 9.91f)
            curveTo(6.71f, 7.31f, 9.14f, 5.38f, 12.0f, 5.38f)
            close()
        }
    }.build()
}

private val FacebookLogoIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "FacebookLogo",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color(0xFF1877F2))) {
            moveTo(24.0f, 12.073f)
            curveTo(24.0f, 5.446f, 18.627f, 0.073f, 12.0f, 0.073f)
            reflectiveCurveTo(0.0f, 5.446f, 0.0f, 12.073f)
            curveTo(0.0f, 18.063f, 4.388f, 23.027f, 10.125f, 23.927f)
            verticalLineTo(15.542f)
            horizontalLineTo(7.078f)
            verticalLineTo(12.072f)
            horizontalLineTo(10.125f)
            verticalLineTo(9.43f)
            curveTo(10.125f, 6.423f, 11.917f, 4.761f, 14.658f, 4.761f)
            curveTo(15.97f, 4.761f, 17.344f, 4.996f, 17.344f, 4.996f)
            verticalLineTo(7.949f)
            horizontalLineTo(15.83f)
            curveTo(14.339f, 7.949f, 13.875f, 8.874f, 13.875f, 9.823f)
            verticalLineTo(12.073f)
            horizontalLineTo(17.203f)
            lineTo(16.671f, 15.543f)
            horizontalLineTo(13.875f)
            verticalLineTo(23.928f)
            curveTo(19.612f, 23.027f, 24.0f, 18.062f, 24.0f, 12.073f)
            close()
        }
    }.build()
}
