package com.julcer26.tasave.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Tasa VE 2.0 — Stitch Liquid Glass & 3D Recessed Crystal Design System
 * Exact translation of Stitch classes:
 * - glass-well
 * - glass-btn-3d
 * - glass-btn-3d-emerald
 * - glass-btn-3d-amber
 * - glass-blue
 * - glass-card
 * - glass-dock
 * - glass-emerald
 */
object GlassTokens {
    val EmeraldGlowText = Color(0xFF6FFBBE)
    val EmeraldAccent = Color(0xFF10B981)
    val PrimaryCtaBg = Color(0xFF10B981)
    val PrimaryCtaContent = Color(0xFF04150E)
    val AmberAccent = Color(0xFFF59E0B)
    val BlueAccent = Color(0xFF60A5FA)
    val HairlineDark = Color(0x12FFFFFF) // rgba(255,255,255,0.07)
    val HairlineLight = Color(0x120F172A)
}

/**
 * Primary Solid Fintech CTA (Wise/Revolut-style unmistakable hierarchy).
 */
fun Modifier.primaryCtaEmerald(
    shape: Shape = RoundedCornerShape(999.dp)
): Modifier = this
    .clip(shape)
    .background(GlassTokens.PrimaryCtaBg)

fun Modifier.glassWell(
    isDark: Boolean,
    shape: Shape = RoundedCornerShape(999.dp)
): Modifier = this
    .clip(shape)
    .background(
        if (isDark) Color(0xFF0A0F17) else Color(0xFFEDF1F4)
    )
    .border(
        width = 0.75.dp,
        color = if (isDark) Color(0x0DFFFFFF) else Color(0x120F172A),
        shape = shape
    )

fun Modifier.glassBtn3d(
    isDark: Boolean,
    shape: Shape = RoundedCornerShape(999.dp)
): Modifier = this
    .clip(shape)
    .background(
        if (isDark) {
            Brush.verticalGradient(
                colors = listOf(Color(0xA607090D), Color(0x8F171C25))
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFF1F5F9))
            )
        }
    )
    .border(
        width = 1.dp,
        brush = if (isDark) {
            Brush.verticalGradient(
                colors = listOf(Color(0x18FFFFFF), Color(0x2BFFFFFF))
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(Color(0x1F0F172A), Color(0x120F172A))
            )
        },
        shape = shape
    )

fun Modifier.glassBtn3dEmerald(
    isDark: Boolean,
    shape: Shape = RoundedCornerShape(999.dp)
): Modifier = this
    .clip(shape)
    .background(
        if (isDark) {
            Brush.verticalGradient(
                colors = listOf(Color(0x5710B981), Color(0xAD003824))
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(Color(0xFF10B981), Color(0xFF047857))
            )
        }
    )
    .border(
        width = 1.dp,
        brush = if (isDark) {
            Brush.verticalGradient(
                colors = listOf(Color(0x456FFBBE), Color(0x786FFBBE))
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(Color(0x66FFFFFF), Color(0x22047857))
            )
        },
        shape = shape
    )

fun Modifier.glassBtn3dAmber(
    isDark: Boolean,
    shape: Shape = RoundedCornerShape(999.dp)
): Modifier = this
    .clip(shape)
    .background(
        if (isDark) {
            Brush.verticalGradient(
                colors = listOf(Color(0x42F59E0B), Color(0x9E472A00))
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(Color(0x28F59E0B), Color(0x18D97706))
            )
        }
    )
    .border(
        width = 1.dp,
        brush = if (isDark) {
            Brush.verticalGradient(
                colors = listOf(Color(0x4DFBBF24), Color(0x73FBBF24))
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(Color(0x55D97706), Color(0x33D97706))
            )
        },
        shape = shape
    )

fun Modifier.glassBtn3dRed(
    isDark: Boolean,
    shape: Shape = RoundedCornerShape(999.dp)
): Modifier = this
    .clip(shape)
    .background(
        if (isDark) {
            Brush.verticalGradient(
                colors = listOf(Color(0x42EF4444), Color(0x9E4C0519))
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(Color(0x22EF4444), Color(0x14DC2626))
            )
        }
    )
    .border(
        width = 1.dp,
        color = if (isDark) Color(0x6BF87171) else Color(0x44DC2626),
        shape = shape
    )

fun Modifier.glassBlue(
    isDark: Boolean,
    shape: Shape = RoundedCornerShape(999.dp)
): Modifier = this
    .clip(shape)
    .background(
        if (isDark) {
            Brush.linearGradient(
                colors = listOf(Color(0x3860A5FA), Color(0x7000315D))
            )
        } else {
            Brush.linearGradient(
                colors = listOf(Color(0x2460A5FA), Color(0x142563EB))
            )
        }
    )
    .border(
        width = 1.dp,
        color = if (isDark) Color(0x6693C5FD) else Color(0x442563EB),
        shape = shape
    )

fun Modifier.glassCard(
    isDark: Boolean,
    shape: Shape = RoundedCornerShape(24.dp)
): Modifier = this
    .clip(shape)
    .background(
        if (isDark) Color(0xFF101621) else Color(0xFFFFFFFF)
    )
    .border(
        width = 0.75.dp,
        color = if (isDark) Color(0x10FFFFFF) else Color(0x100F172A),
        shape = shape
    )

fun Modifier.glassDock(
    isDark: Boolean,
    shape: Shape = RoundedCornerShape(999.dp)
): Modifier = this
    .clip(shape)
    .background(
        if (isDark) {
            Brush.verticalGradient(
                colors = listOf(Color(0x18FFFFFF), Color(0xCC0D121B))
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(Color(0xF5FFFFFF), Color(0xEDF1F5F9))
            )
        }
    )
    .border(
        width = 1.dp,
        brush = if (isDark) {
            Brush.verticalGradient(
                colors = listOf(Color(0x2EFFFFFF), Color(0x12FFFFFF))
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(Color(0x220F172A), Color(0x120F172A))
            )
        },
        shape = shape
    )

fun Modifier.glassEmeraldPill(
    isDark: Boolean,
    shape: Shape = RoundedCornerShape(999.dp)
): Modifier = this
    .clip(shape)
    .background(
        if (isDark) {
            Brush.linearGradient(
                colors = listOf(Color(0x4710B981), Color(0x7A003824))
            )
        } else {
            Brush.linearGradient(
                colors = listOf(Color(0xFF10B981), Color(0xFF059669))
            )
        }
    )
    .border(
        width = 1.dp,
        color = if (isDark) Color(0x6B6FFBBE) else Color(0x44FFFFFF),
        shape = shape
    )

/**
 * Elevated Fintech Hero Surface (clean tonal elevation, no flashy rainbow AI borders).
 */
fun Modifier.amberEmeraldFrame(
    isDark: Boolean,
    shape: Shape = RoundedCornerShape(24.dp)
): Modifier = this
    .clip(shape)
    .background(if (isDark) Color(0xFF131B28) else Color(0xFFFFFFFF))
    .border(
        width = 1.dp,
        brush = if (isDark) {
            Brush.verticalGradient(
                colors = listOf(Color(0x26FFFFFF), Color(0x0EFFFFFF))
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(Color(0x1A0F172A), Color(0x0F0F172A))
            )
        },
        shape = shape
    )

/**
 * Delicate BCV Bank Temple Emblem inside a fine circle (Stitch 1:1 SVG translation).
 */
@Composable
fun BcvEmblemIcon(
    tint: Color,
    size: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sx = w / 20f
        val sy = h / 20f

        drawCircle(
            color = tint.copy(alpha = 0.14f),
            radius = 8.5f * sx,
            center = Offset(10f * sx, 10f * sy)
        )
        drawCircle(
            color = tint.copy(alpha = 0.45f),
            radius = 8.5f * sx,
            center = Offset(10f * sx, 10f * sy),
            style = Stroke(width = 1.2f * sx)
        )
        val roof = Path().apply {
            moveTo(5.5f * sx, 8.2f * sy)
            lineTo(10f * sx, 5.5f * sy)
            lineTo(14.5f * sx, 8.2f * sy)
            close()
        }
        drawPath(roof, color = tint.copy(alpha = 0.85f))
        val stroke = 1.35f * sx
        drawLine(tint, Offset(7f * sx, 9.8f * sy), Offset(7f * sx, 13.2f * sy), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(10f * sx, 9.8f * sy), Offset(10f * sx, 13.2f * sy), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(13f * sx, 9.8f * sy), Offset(13f * sx, 13.2f * sy), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(5.8f * sx, 14f * sy), Offset(14.2f * sx, 14f * sy), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

/**
 * Delicate Euro Emblem inside a fine circle (Stitch 1:1 SVG translation).
 */
@Composable
fun EurEmblemIcon(
    tint: Color,
    size: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sx = w / 20f
        val sy = h / 20f

        drawCircle(
            color = tint.copy(alpha = 0.14f),
            radius = 8.5f * sx,
            center = Offset(10f * sx, 10f * sy)
        )
        drawCircle(
            color = tint.copy(alpha = 0.45f),
            radius = 8.5f * sx,
            center = Offset(10f * sx, 10f * sy),
            style = Stroke(width = 1.2f * sx)
        )
        drawArc(
            color = tint,
            startAngle = 48f,
            sweepAngle = 264f,
            useCenter = false,
            topLeft = Offset(6.2f * sx, 6f * sy),
            size = Size(7.8f * sx, 8f * sy),
            style = Stroke(width = 1.45f * sx, cap = StrokeCap.Round)
        )
        drawLine(tint, Offset(5.6f * sx, 9f * sy), Offset(10.8f * sx, 9f * sy), strokeWidth = 1.35f * sx, cap = StrokeCap.Round)
        drawLine(tint, Offset(5.6f * sx, 11f * sy), Offset(10.2f * sx, 11f * sy), strokeWidth = 1.35f * sx, cap = StrokeCap.Round)
    }
}

/**
 * Delicate Tether Hexagonal Emblem (Stitch 1:1 SVG translation).
 */
@Composable
fun UsdtEmblemIcon(
    tint: Color,
    size: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sx = w / 20f
        val sy = h / 20f

        val hex = Path().apply {
            moveTo(10f * sx, 1.8f * sy)
            lineTo(17f * sx, 5.8f * sy)
            lineTo(17f * sx, 14.2f * sy)
            lineTo(10f * sx, 18.2f * sy)
            lineTo(3f * sx, 14.2f * sy)
            lineTo(3f * sx, 5.8f * sy)
            close()
        }
        drawPath(hex, color = tint.copy(alpha = 0.14f))
        drawPath(hex, color = tint.copy(alpha = 0.48f), style = Stroke(width = 1.2f * sx, join = StrokeJoin.Round))
        drawLine(tint, Offset(6.3f * sx, 6.8f * sy), Offset(13.7f * sx, 6.8f * sy), strokeWidth = 1.45f * sx, cap = StrokeCap.Round)
        drawLine(tint, Offset(10f * sx, 6.8f * sy), Offset(10f * sx, 13.5f * sy), strokeWidth = 1.45f * sx, cap = StrokeCap.Round)
        drawOval(
            color = tint,
            topLeft = Offset(5.6f * sx, 8.65f * sy),
            size = Size(8.8f * sx, 2.9f * sy),
            style = Stroke(width = 1.2f * sx)
        )
    }
}
