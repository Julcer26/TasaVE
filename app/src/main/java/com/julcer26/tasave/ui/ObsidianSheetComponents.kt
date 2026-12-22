package com.julcer26.tasave.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.julcer26.tasave.ui.theme.InterFont
import com.julcer26.tasave.ui.theme.PlusJakartaSans

/**
 * Material 3 Expressive-aligned physics tokens for Tasa VE 2.0:
 * - spatialSpec: slight natural spring (damping 0.8f) for scale/size/position
 * - effectsSpec: critically damped (1.0f) for opacity & color (zero overshoot flicker)
 */
object TasaVeMotion {
    fun <T> spatialSpec() = spring<T>(
        dampingRatio = 0.8f,
        stiffness = 420f
    )

    fun <T> effectsSpec() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 500f
    )
}

/**
 * Tactile spring press scale + optional subtle haptic tick.
 */
fun Modifier.tactileClickable(
    haptic: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val hapticFeedback = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.965f else 1f,
        animationSpec = TasaVeMotion.spatialSpec(),
        label = "tactileScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null
        ) {
            if (haptic) {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            onClick()
        }
}

/**
 * Tasa VE 2.0 — Híbrido Obsidian Sheet Container
 * 30.dp top curve crowned with the Amber -> Emerald luminous rim.
 */
@Composable
fun ObsidianRisingSheet(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val rimBrush = if (isDark) {
        Brush.horizontalGradient(
            colors = listOf(
                Color(0xA6F59E0B),
                Color(0xC810B981),
                Color(0x1EFFFFFF)
            )
        )
    } else {
        Brush.horizontalGradient(
            colors = listOf(
                Color(0x88D97706),
                Color(0x99047857),
                Color(0x180F172A)
            )
        )
    }

    val sheetBg = if (isDark) Color(0xFF11151C) else Color(0xFFFFFFFF)
    val handleColor = if (isDark) Color(0x2BFFFFFF) else Color(0x260F172A)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
            .background(rimBrush)
            .padding(top = 1.5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.5.dp, topEnd = 28.5.dp))
                .background(sheetBg)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(handleColor)
            )
            content()
        }
    }
}

@Composable
fun ObsidianSegmentedBar(
    items: List<Pair<String, String>>,
    selectedKey: String,
    isDark: Boolean,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val trackBg = if (isDark) Color(0xFF0A0D12) else Color(0xFFF1F5F9)
    val trackBorder = if (isDark) Color(0x12FFFFFF) else Color(0x140F172A)
    val activeBg = if (isDark) Color(0xFF18202B) else Color(0xFFFFFFFF)
    val activeBorder = if (isDark) Color(0x5210B981) else Color(0x45047857)
    val activeText = if (isDark) Color(0xFF34D399) else Color(0xFF047857)
    val inactiveText = Color(0xFF64748B)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .background(trackBg)
            .border(1.dp, trackBorder, RoundedCornerShape(15.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items.forEach { (key, label) ->
            val selected = key == selectedKey
            val bg by animateColorAsState(
                targetValue = if (selected) activeBg else Color.Transparent,
                animationSpec = TasaVeMotion.effectsSpec(),
                label = "segBg"
            )
            val txtColor by animateColorAsState(
                targetValue = if (selected) activeText else inactiveText,
                animationSpec = TasaVeMotion.effectsSpec(),
                label = "segTxt"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(bg)
                    .then(
                        if (selected) Modifier.border(1.dp, activeBorder, RoundedCornerShape(11.dp))
                        else Modifier
                    )
                    .clickable {
                        if (!selected) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(key)
                        }
                    }
                    .padding(vertical = 8.5.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontFamily = InterFont,
                    fontSize = 11.5.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = txtColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ObsidianGroupedCard(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val bg = if (isDark) Color(0xFF0F141D) else Color(0xFFFFFFFF)
    val border = if (isDark) Color(0x16FFFFFF) else Color(0x140F172A)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
fun ObsidianRateListRow(
    symbol: String,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    valueText: String,
    badgeText: String,
    badgeTint: Color,
    isSelected: Boolean,
    isDark: Boolean,
    showDivider: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0B1220)
    val textSecondary = if (isDark) Color(0xFF64748B) else Color(0xFF64748B)
    val selectedBg by animateColorAsState(
        targetValue = if (isSelected) {
            if (isDark) Color(0x1610B981) else Color(0x10047857)
        } else Color.Transparent,
        animationSpec = TasaVeMotion.effectsSpec(),
        label = "rateRowBg"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(selectedBg)
            .then(
                if (onClick != null) {
                    Modifier.clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClick()
                    }
                } else Modifier
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = symbol,
                        fontFamily = PlusJakartaSans,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = iconTint
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontFamily = InterFont,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        fontFamily = InterFont,
                        fontSize = 11.sp,
                        color = textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = valueText,
                    fontFamily = PlusJakartaSans,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                    maxLines = 1
                )
                Text(
                    text = badgeText,
                    fontFamily = InterFont,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = badgeTint,
                    maxLines = 1
                )
            }
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 14.dp),
                thickness = 1.dp,
                color = if (isDark) Color(0x0DFFFFFF) else Color(0x0F0F172A)
            )
        }
    }
}

@Composable
fun ObsidianDualCtaRow(
    primaryLabel: String,
    primaryIcon: ImageVector,
    onPrimaryClick: () -> Unit,
    secondaryLabel: String,
    secondaryIcon: ImageVector,
    onSecondaryClick: () -> Unit,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1.08f)
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0xFF10B981))
                .tactileClickable(onClick = onPrimaryClick)
                .padding(vertical = 13.5.dp, horizontal = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = primaryIcon,
                contentDescription = null,
                tint = Color(0xFF041C14),
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = primaryLabel,
                fontFamily = PlusJakartaSans,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF041C14),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(999.dp))
                .background(if (isDark) Color(0xFF10151E) else Color(0xFFFFFFFF))
                .border(
                    1.dp,
                    if (isDark) Color(0xD9FFFFFF) else Color(0x330F172A),
                    RoundedCornerShape(999.dp)
                )
                .tactileClickable(onClick = onSecondaryClick)
                .padding(vertical = 13.5.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = secondaryIcon,
                contentDescription = null,
                tint = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0B1220),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = secondaryLabel,
                fontFamily = PlusJakartaSans,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF0B1220),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ObsidianTripleActionRow(
    primaryLabel: String,
    primaryIcon: ImageVector,
    onPrimaryClick: () -> Unit,
    secondLabel: String,
    secondIcon: ImageVector,
    onSecondClick: () -> Unit,
    thirdLabel: String,
    thirdIcon: ImageVector,
    onThirdClick: () -> Unit,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val secBg = if (isDark) Color(0xFF19202B) else Color(0xFFF1F5F9)
    val secBorder = if (isDark) Color(0x16FFFFFF) else Color(0x160F172A)
    val secTxt = if (isDark) Color(0xFFE2E8F0) else Color(0xFF0B1220)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1.45f)
                .clip(RoundedCornerShape(15.dp))
                .background(Color(0xFF10B981))
                .tactileClickable(onClick = onPrimaryClick)
                .padding(vertical = 12.5.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(primaryIcon, null, tint = Color(0xFF041C14), modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = primaryLabel,
                fontFamily = PlusJakartaSans,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF041C14),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(15.dp))
                .background(secBg)
                .border(1.dp, secBorder, RoundedCornerShape(15.dp))
                .tactileClickable(onClick = onSecondClick)
                .padding(vertical = 12.5.dp, horizontal = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(secondIcon, null, tint = secTxt, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = secondLabel,
                fontFamily = InterFont,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = secTxt,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(15.dp))
                .background(secBg)
                .border(1.dp, secBorder, RoundedCornerShape(15.dp))
                .tactileClickable(onClick = onThirdClick)
                .padding(vertical = 12.5.dp, horizontal = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(thirdIcon, null, tint = secTxt, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = thirdLabel,
                fontFamily = InterFont,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = secTxt,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ObsidianBentoTile(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    badge: String? = null,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = if (isDark) Color(0xFF161B24) else Color(0xFFF8FAFC)
    val border = if (isDark) Color(0x12FFFFFF) else Color(0x140F172A)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0B1220)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(19.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(19.dp))
            .tactileClickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(19.dp))
            }
            if (badge != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0x22F59E0B))
                        .border(1.dp, Color(0x55F59E0B), RoundedCornerShape(999.dp))
                        .padding(horizontal = 7.dp, vertical = 2.5.dp)
                ) {
                    Text(
                        text = badge,
                        fontFamily = InterFont,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309),
                        maxLines = 1
                    )
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = title,
                fontFamily = PlusJakartaSans,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                fontFamily = InterFont,
                fontSize = 11.sp,
                lineHeight = 14.5.sp,
                color = textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
