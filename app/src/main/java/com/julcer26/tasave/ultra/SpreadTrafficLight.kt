package com.julcer26.tasave.ultra

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.julcer26.tasave.ui.VeNumberFormat

object SpreadEvaluator {
    fun computeSpreadPercent(usdBcv: Double, usdt: Double): Double? {
        if (usdBcv <= 0.0 || usdt <= 0.0) return null
        return ((usdt - usdBcv) / usdBcv) * 100.0
    }

    fun classify(spreadPct: Double): SpreadLevel = when {
        spreadPct < 10.0 -> SpreadLevel.LOW
        spreadPct <= 18.0 -> SpreadLevel.MEDIUM
        else -> SpreadLevel.HIGH
    }

    fun accentColor(level: SpreadLevel): Color = when (level) {
        SpreadLevel.LOW -> Color(0xFF10B981)
        SpreadLevel.MEDIUM -> Color(0xFFF59E0B)
        SpreadLevel.HIGH -> Color(0xFFEF4444)
    }

    fun shortAdvice(level: SpreadLevel): String = when (level) {
        SpreadLevel.LOW -> "Brecha baja: poco descuento al cambiar USDT hoy."
        SpreadLevel.MEDIUM -> "Si tienes USDT, rendirá más pagando a tasa BCV."
        SpreadLevel.HIGH -> "Pagar en Bs. (BCV) usando USDT maximiza tu ahorro."
    }

    fun savingsPer100Usd(usdBcv: Double, usdt: Double): Double {
        if (usdBcv <= 0.0 || usdt <= 0.0) return 0.0
        val bsFor100Bcv = 100.0 * usdBcv
        val usdtNeeded = bsFor100Bcv / usdt
        return (100.0 - usdtNeeded).coerceAtLeast(0.0)
    }
}

@Composable
fun SpreadTrafficLightBanner(
    isDark: Boolean,
    usdBcv: Double,
    usdt: Double,
    alertEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spreadPct = SpreadEvaluator.computeSpreadPercent(usdBcv, usdt) ?: return
    val level = SpreadEvaluator.classify(spreadPct)
    val accent = SpreadEvaluator.accentColor(level)

    val cardBg = if (isDark) Color(0xFF121620) else Color.White
    val borderCol = if (isDark) Color(0x1FFFFFFF) else Color(0x1A0F172A)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val sign = if (spreadPct >= 0.0) "+" else ""

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(cardBg)
            .border(1.dp, borderCol, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(accent)
        )

        Text(
            text = "Brecha",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = textSecondary,
            maxLines = 1
        )

        Text(
            text = "$sign${VeNumberFormat.formatPercent(spreadPct, 1)}%",
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accent,
            maxLines = 1
        )

        Text(
            text = "• ${level.label}",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            color = textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        if (alertEnabled) {
            Icon(
                imageVector = Icons.Default.NotificationsActive,
                contentDescription = "Alerta activa",
                tint = accent,
                modifier = Modifier.size(14.dp)
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Ver detalle de brecha",
            tint = textSecondary,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun SpreadInsightDialog(
    isDark: Boolean,
    isUltraUser: Boolean,
    usdBcv: Double,
    usdt: Double,
    snapshots: List<RateSnapshot>,
    alertConfig: SpreadAlertConfig,
    onUpdateAlertConfig: (SpreadAlertConfig) -> Unit,
    onOpenUltra: () -> Unit,
    onDismiss: () -> Unit
) {
    val spreadPct = SpreadEvaluator.computeSpreadPercent(usdBcv, usdt) ?: 0.0
    val level = SpreadEvaluator.classify(spreadPct)
    val accent = SpreadEvaluator.accentColor(level)
    val diffBsPerUsd = (usdt - usdBcv).coerceAtLeast(0.0)
    val savings100 = SpreadEvaluator.savingsPer100Usd(usdBcv, usdt)

    val dialogBg = if (isDark) Color(0xFF0E1117) else Color(0xFFF8FAFC)
    val cardBg = if (isDark) Color(0xFF161B24) else Color.White
    val subCardBg = if (isDark) Color(0xFF1E2430) else Color(0xFFF1F5F9)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val borderCol = if (isDark) Color(0x2694A3B8) else Color(0x1F475569)

    // Average recent spread from snapshots (up to last 30)
    val recentSpreads = snapshots.takeLast(30).mapNotNull { snap ->
        SpreadEvaluator.computeSpreadPercent(snap.usdBcv, snap.usdt)
    }
    val avgSpread = if (recentSpreads.size >= 2) recentSpreads.average() else null

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .border(1.dp, borderCol, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = dialogBg)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Semáforo de Brecha",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = textPrimary
                        )
                        Text(
                            text = "Diferencia real entre USD BCV y USDT Binance",
                            fontSize = 10.5.sp,
                            color = textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = textSecondary)
                    }
                }

                // Visual Gauge Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardBg)
                        .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = level.label.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = accent,
                                letterSpacing = 0.8.sp
                            )
                            val sign = if (spreadPct >= 0.0) "+" else ""
                            Text(
                                text = "$sign${VeNumberFormat.formatPercent(spreadPct, 2)}%",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                color = textPrimary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "BCV: Bs. ${VeNumberFormat.formatRate(usdBcv, 2)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textSecondary
                            )
                            Text(
                                text = "USDT: Bs. ${VeNumberFormat.formatRate(usdt, 2)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFF59E0B)
                            )
                        }
                    }

                    // 3-zone gauge bar with live marker (0% -> 30%)
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        val barWidth = maxWidth
                        val fraction = (spreadPct / 30.0).toFloat().coerceIn(0.02f, 0.98f)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(99.dp)),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(10f)
                                    .fillMaxHeight()
                                    .background(Color(0xFF10B981))
                            )
                            Box(
                                modifier = Modifier
                                    .weight(8f)
                                    .fillMaxHeight()
                                    .background(Color(0xFFF59E0B))
                            )
                            Box(
                                modifier = Modifier
                                    .weight(12f)
                                    .fillMaxHeight()
                                    .background(Color(0xFFEF4444))
                            )
                        }
                        Box(
                            modifier = Modifier
                                .offset(x = (barWidth - 14.dp) * fraction)
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(2.5.dp, accent, CircleShape)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("<10% Baja", fontSize = 9.5.sp, color = Color(0xFF10B981), fontWeight = FontWeight.SemiBold)
                        Text("10-18% Media", fontSize = 9.5.sp, color = Color(0xFFF59E0B), fontWeight = FontWeight.SemiBold)
                        Text(">18% Alta", fontSize = 9.5.sp, color = Color(0xFFEF4444), fontWeight = FontWeight.SemiBold)
                    }

                    Text(
                        text = SpreadEvaluator.shortAdvice(level),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = textPrimary
                    )
                }

                // 3 KPI Mini-Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpreadKpiTile(
                        title = "Dif. x $1",
                        value = "Bs. ${VeNumberFormat.formatMoney(diffBsPerUsd)}",
                        accent = textPrimary,
                        bg = subCardBg,
                        labelColor = textSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    SpreadKpiTile(
                        title = "Ahorro x $100",
                        value = "$${VeNumberFormat.formatMoney(savings100)}",
                        accent = Color(0xFF10B981),
                        bg = subCardBg,
                        labelColor = textSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    SpreadKpiTile(
                        title = "Prom. rec.",
                        value = if (avgSpread != null) "${VeNumberFormat.formatPercent(avgSpread, 1)}%" else "Hoy",
                        accent = Color(0xFF60A5FA),
                        bg = subCardBg,
                        labelColor = textSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Ultra Smart Spread Alerts Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardBg)
                        .border(
                            1.dp,
                            if (isUltraUser) Color(0x4D10B981) else Color(0x4DF59E0B),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Alertas de Brecha",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = textPrimary
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0x26F59E0B))
                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isUltraUser) Icons.Default.Star else Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = Color(0xFFF59E0B),
                                            modifier = Modifier.size(10.dp)
                                        )
                                        Text(
                                            text = "ULTRA",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFF59E0B)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "Te avisamos automáticamente si la brecha cruza tus límites.",
                                fontSize = 10.5.sp,
                                color = textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = isUltraUser && alertConfig.enabled,
                            onCheckedChange = { checked ->
                                if (!isUltraUser) {
                                    onOpenUltra()
                                } else {
                                    onUpdateAlertConfig(alertConfig.copy(enabled = checked))
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = Color(0xFF10B981)
                            )
                        )
                    }

                    // Threshold Steppers
                    ThresholdStepperRow(
                        label = "Avisar si baja de:",
                        valuePct = alertConfig.lowThresholdPct,
                        accent = Color(0xFF10B981),
                        bg = subCardBg,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        onDecrease = {
                            if (!isUltraUser) onOpenUltra()
                            else onUpdateAlertConfig(
                                alertConfig.copy(lowThresholdPct = (alertConfig.lowThresholdPct - 1).coerceAtLeast(2))
                            )
                        },
                        onIncrease = {
                            if (!isUltraUser) onOpenUltra()
                            else onUpdateAlertConfig(
                                alertConfig.copy(
                                    lowThresholdPct = (alertConfig.lowThresholdPct + 1).coerceAtMost(alertConfig.highThresholdPct - 1)
                                )
                            )
                        }
                    )

                    ThresholdStepperRow(
                        label = "Avisar si sube de:",
                        valuePct = alertConfig.highThresholdPct,
                        accent = Color(0xFFEF4444),
                        bg = subCardBg,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        onDecrease = {
                            if (!isUltraUser) onOpenUltra()
                            else onUpdateAlertConfig(
                                alertConfig.copy(
                                    highThresholdPct = (alertConfig.highThresholdPct - 1).coerceAtLeast(alertConfig.lowThresholdPct + 1)
                                )
                            )
                        },
                        onIncrease = {
                            if (!isUltraUser) onOpenUltra()
                            else onUpdateAlertConfig(
                                alertConfig.copy(highThresholdPct = (alertConfig.highThresholdPct + 1).coerceAtMost(60))
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SpreadKpiTile(
    title: String,
    value: String,
    accent: Color,
    bg: Color,
    labelColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = title,
            fontSize = 9.5.sp,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ThresholdStepperRow(
    label: String,
    valuePct: Int,
    accent: Color,
    bg: Color,
    textPrimary: Color,
    textSecondary: Color,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            color = textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f))
                    .clickable(onClick = onDecrease),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Bajar", tint = accent, modifier = Modifier.size(15.dp))
            }
            Text(
                text = "$valuePct%",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textPrimary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f))
                    .clickable(onClick = onIncrease),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, contentDescription = "Subir", tint = accent, modifier = Modifier.size(15.dp))
            }
        }
    }
}
