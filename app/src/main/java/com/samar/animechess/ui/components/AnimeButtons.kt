package com.samar.animechess.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.samar.animechess.ui.theme.GameColors
import com.samar.animechess.ui.theme.GameTypography

private val TacticalButtonShape = RoundedCornerShape(8.dp)
private val CompactButtonShape = RoundedCornerShape(8.dp)

/**
 * Signature tactical game action button (used for Play and primary confirmations).
 * Uses restrained violet depth with a fine gold hairline — no neon glow or heavy shadow.
 */
@Composable
fun AnimePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.98f else 1f,
        animationSpec = tween(durationMillis = 90),
        label = "primaryBtnScale"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .scale(scale)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(TacticalButtonShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = TacticalButtonShape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, GameColors.HairlineGold)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF9368F7),
                            GameColors.Primary,
                            Color(0xFF7244E0)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            // Top inner edge highlight for subtle crafted materiality
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .align(Alignment.TopCenter)
                    .background(Color.White.copy(alpha = 0.22f))
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = GameColors.TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Text(
                    text = text,
                    style = GameTypography.ButtonPrimary,
                    color = GameColors.TextPrimary
                )
            }
        }
    }
}

/**
 * Quiet secondary menu button anchored in the midnight surface ramp.
 */
@Composable
fun AnimeSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.98f else 1f,
        animationSpec = tween(durationMillis = 90),
        label = "secondaryBtnScale"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .scale(scale)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(TacticalButtonShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = TacticalButtonShape,
        color = if (isPressed) GameColors.SurfaceElevated else GameColors.Surface.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, GameColors.Hairline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = GameColors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = GameTypography.ButtonCompact.copy(color = GameColors.TextPrimary),
                maxLines = 1
            )
        }
    }
}

/**
 * Compact icon-plus-label action button for the in-game control bar.
 */
@Composable
fun GameControlItem(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accented: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = tween(durationMillis = 90),
        label = "controlItemScale"
    )

    val containerColor = when {
        accented -> GameColors.PrimaryMuted
        isPressed -> GameColors.SurfaceElevated
        else -> GameColors.Surface
    }
    val borderColor = if (accented) GameColors.Primary.copy(alpha = 0.65f) else GameColors.Hairline
    val contentTint = if (accented) GameColors.TextPrimary else GameColors.TextSecondary

    Surface(
        modifier = modifier
            .height(44.dp)
            .scale(scale)
            .alpha(if (enabled) 1f else 0.36f)
            .clip(CompactButtonShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = CompactButtonShape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (accented) GameColors.PrimarySoft else contentTint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = GameTypography.ButtonCompact,
                color = GameColors.TextPrimary,
                maxLines = 1
            )
        }
    }
}

/**
 * Compact square icon button used in screen headers (Back, Menu, Settings).
 */
@Composable
fun GameHeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    Surface(
        modifier = modifier
            .size(40.dp)
            .clip(CompactButtonShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = CompactButtonShape,
        color = if (isPressed) GameColors.SurfaceElevated else GameColors.Surface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, GameColors.Hairline)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = GameColors.TextPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
