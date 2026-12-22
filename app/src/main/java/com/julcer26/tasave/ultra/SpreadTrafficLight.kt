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
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import com.julcer26.tasave.ui.GlassTokens
import com.julcer26.tasave.ui.glassBtn3d
import com.julcer26.tasave.ui.glassBtn3dAmber
import com.julcer26.tasave.ui.glassBtn3dEmerald
import com.julcer26.tasave.ui.glassBtn3dRed
import com.julcer26.tasave.ui.glassCard
import com.julcer26.tasave.ui.glassWell
import com.julcer26.tasave.ui.theme.InterFont
import com.julcer26.tasave.ui.theme.PlusJakartaSans
import androidx.compose.material3.HorizontalDivider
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

    val textPrimary = if (isDark) Color(0xFFECF0FE) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA7ABB7) else Color(0xFF475569)
    val sign = if (spreadPct >= 0.0) "+" else ""
    val bannerShape = RoundedCornerShape(22.dp)
    val glassModifier = when (level) {
        SpreadLevel.LOW -> Modifier.glassBtn3dEmerald(isDark = isDark, shape = bannerShape)
        SpreadLevel.MEDIUM -> Modifier.glassBtn3dAmber(isDark = isDark, shape = bannerShape)
        SpreadLevel.HIGH -> Modifier.glassBtn3dRed(isDark = isDark, shape = bannerShape)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(glassModifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.TrendingUp,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(18.dp)
        )

        val shortLevel = when (level) {
            SpreadLevel.LOW -> "Baja"
            SpreadLevel.MEDIUM -> "Moderada"
            SpreadLevel.HIGH -> "Alta"
        }
        Text(
            text = "Brecha $sign${VeNumberFormat.formatPercent(spreadPct, 1)}% · $shortLevel",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (level == SpreadLevel.LOW && !isDark) Color.White else textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        if (alertEnabled) {
            Icon(
                imageVector = Icons.Default.NotificationsActive,
                contentDescription = "Alerta activa",
                tint = accent,
                modifier = Modifier.size(15.dp)
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Ver detalle de brecha",
            tint = if (level == SpreadLevel.LOW && !isDark) Color.White.copy(alpha = 0.85f) else textSecondary,
            modifier = Modifier.size(18.dp)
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

    val dialogBg = if (isDark) Color(0xFF07090D) else Color(0xFFF4F5F3)
    val cardBg = if (isDark) Color(0xFF0F141D) else Color.White
    val subCardBg = if (isDark) Color(0xFF171C25) else Color(0xFFF1F5F9)
    val textPrimary = if (isDark) Color(0xFFECF0FE) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA7ABB7) else Color(0xFF475569)
    val borderCol = if (isDark) Color(0xFF2C303A) else Color(0x1F475569)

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
                // Header (Stitch 1:1 — 09_brecha_detalle.png)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Semáforo de Brecha",
                            fontFamily = PlusJakartaSans,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = "Diferencia entre BCV oficial y USDT",
                            fontFamily = InterFont,
                            fontSize = 11.5.sp,
                            color = textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .glassBtn3d(isDark = isDark, shape = CircleShape)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = textSecondary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                // Frameless Hero Gap Indicator + Level Pill
                val sign = if (spreadPct >= 0.0) "+" else ""
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "$sign${VeNumberFormat.formatPercent(spreadPct, 1)}%",
                        fontFamily = PlusJakartaSans,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-1.0).sp,
                        color = accent
                    )
                    val levelPillMod = when (level) {
                        SpreadLevel.LOW -> Modifier.glassBtn3dEmerald(isDark = isDark)
                        SpreadLevel.MEDIUM -> Modifier.glassBtn3dAmber(isDark = isDark)
                        SpreadLevel.HIGH -> Modifier.glassBtn3dRed(isDark = isDark)
                    }
                    Box(
                        modifier = levelPillMod.padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${level.label} · Bs. ${VeNumberFormat.formatRate(diffBsPerUsd, 2)} por dólar",
                            fontFamily = InterFont,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (level == SpreadLevel.LOW && !isDark) Color.White else accent
                        )
                    }
                }

                // 3-Zone Gauge inside Sunken Crystal Well
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassWell(isDark = isDark, shape = RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(10f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(Color(0xFF10B981))
                            )
                            Box(
                                modifier = Modifier
                                    .weight(8f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(Color(0xFFF59E0B))
                            )
                            Box(
                                modifier = Modifier
                                    .weight(12f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(Color(0xFFEF4444).copy(alpha = 0.65f))
                            )
                        }
                        Box(
                            modifier = Modifier
                                .offset(x = (barWidth - 15.dp) * fraction)
                                .size(15.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFF7ED))
                                .border(2.5.dp, accent, CircleShape)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("<10% Baja", fontFamily = InterFont, fontSize = 10.sp, color = Color(0xFF10B981), fontWeight = FontWeight.SemiBold)
                        Text("10–18% Media", fontFamily = InterFont, fontSize = 10.sp, color = Color(0xFFF59E0B), fontWeight = FontWeight.Bold)
                        Text(">18% Alta", fontFamily = InterFont, fontSize = 10.sp, color = Color(0xFFEF4444), fontWeight = FontWeight.SemiBold)
                    }
                }

                // Side-by-Side Open Rate Comparison Strip (Hairline top/bottom)
                val hairlineCol = if (isDark) GlassTokens.HairlineDark else GlassTokens.HairlineLight
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(thickness = 1.dp, color = hairlineCol)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Dólar BCV Oficial", fontFamily = InterFont, fontSize = 11.sp, color = textSecondary)
                            Text(
                                text = "Bs. ${VeNumberFormat.formatRate(usdBcv, 2)}",
                                fontFamily = PlusJakartaSans,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = GlassTokens.EmeraldAccent
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(36.dp)
                                .background(hairlineCol)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("USDT Binance P2P", fontFamily = InterFont, fontSize = 11.sp, color = textSecondary)
                            Text(
                                text = "Bs. ${VeNumberFormat.formatRate(usdt, 2)}",
                                fontFamily = PlusJakartaSans,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = GlassTokens.AmberAccent
                            )
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = hairlineCol)
                }

                // Keep compact advice card below
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassWell(isDark = isDark, shape = RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {

                    Text(
                        text = SpreadEvaluator.shortAdvice(level),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = textPrimary
                    )
                }

                // 3 KPI Mini-Cards in Sunken Crystal Wells (Stitch 1:1)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpreadKpiTile(
                        title = "Dif. x $1",
                        value = "Bs. ${VeNumberFormat.formatMoney(diffBsPerUsd)}",
                        accent = textPrimary,
                        isDark = isDark,
                        labelColor = textSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    SpreadKpiTile(
                        title = "Ahorro x $100",
                        value = "$${VeNumberFormat.formatMoney(savings100)}",
                        accent = GlassTokens.EmeraldAccent,
                        isDark = isDark,
                        labelColor = textSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    SpreadKpiTile(
                        title = "Prom. rec.",
                        value = if (avgSpread != null) "${VeNumberFormat.formatPercent(avgSpread, 1)}%" else "Hoy",
                        accent = GlassTokens.BlueAccent,
                        isDark = isDark,
                        labelColor = textSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Smart Spread Alerts Card (Stitch 1:1 Liquid Glass — 09_brecha_detalle.png)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassCard(isDark = isDark, shape = RoundedCornerShape(20.dp))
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
                                    fontFamily = PlusJakartaSans,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary
                                )
                                if (!isUltraUser) {
                                    Box(
                                        modifier = Modifier
                                            .glassBtn3dAmber(isDark = isDark)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = null,
                                                tint = GlassTokens.AmberAccent,
                                                modifier = Modifier.size(10.dp)
                                            )
                                            Text(
                                                text = "ULTRA",
                                                fontFamily = InterFont,
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = GlassTokens.AmberAccent
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = "Te avisamos si la brecha cruza tus límites.",
                                fontFamily = InterFont,
                                fontSize = 11.sp,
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
                                checkedThumbColor = Color(0xFF002113),
                                checkedTrackColor = GlassTokens.EmeraldAccent
                            )
                        )
                    }

                    // Threshold Steppers in Liquid Glass
                    ThresholdStepperRow(
                        label = "Avisar si baja de:",
                        valuePct = alertConfig.lowThresholdPct,
                        accent = GlassTokens.EmeraldAccent,
                        isDark = isDark,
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
                        isDark = isDark,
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
    isDark: Boolean,
    labelColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .glassWell(isDark = isDark, shape = RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = title,
            fontFamily = InterFont,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            fontFamily = PlusJakartaSans,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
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
    isDark: Boolean,
    textPrimary: Color,
    textSecondary: Color,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glassWell(isDark = isDark, shape = RoundedCornerShape(999.dp))
            .padding(start = 14.dp, end = 5.dp, top = 5.dp, bottom = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = InterFont,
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
                    .glassBtn3d(isDark = isDark, shape = CircleShape)
                    .clickable(onClick = onDecrease),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Bajar", tint = accent, modifier = Modifier.size(15.dp))
            }
            Text(
                text = "$valuePct%",
                fontFamily = PlusJakartaSans,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .glassBtn3d(isDark = isDark, shape = CircleShape)
                    .clickable(onClick = onIncrease),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, contentDescription = "Subir", tint = accent, modifier = Modifier.size(15.dp))
            }
        }
    }
}
