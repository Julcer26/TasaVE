package com.julcer26.tasave.ui

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import com.julcer26.tasave.R
import com.julcer26.tasave.ads.InterstitialAdManager
import com.julcer26.tasave.ads.TopBannerAd
import com.julcer26.tasave.data.TasaVeRepository
import com.julcer26.tasave.share.ShareCardGenerator
import com.julcer26.tasave.ui.theme.InterFont
import com.julcer26.tasave.ui.theme.PlusJakartaSans
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Tasa VE 2.0 — 3D Dual-Glow Horizon Converter (Approved v11 Custom Layout)
 * Exact order:
 * 1. Frameless hero USD + vertical ↑↓ swap + emerald VES with inline copy
 * 2. Compact pill row: "Guardar cálculo" + "Ver historial"
 * 3. 3 interactive Rate Pills/Cards showing live values (BCV / EUR / USDT) + COP/Tomorrow chips
 * 4. Side-by-side dual pill CTA row: "Escanear" (emerald) + "Compartir tasas" (outlined satin)
 */
@Composable
fun ConverterTabV2(
    viewModel: TasaVeViewModel,
    uiState: TasaVeUiState,
    isDark: Boolean,
    isUltraUser: Boolean,
    isAdFreePassActive: Boolean,
    isAdsDisabled: Boolean,
    customBrandName: String,
    activity: Activity?,
    interstitialAdManager: InterstitialAdManager,
    spreadAlertEnabled: Boolean = false,
    onOpenSpreadDialog: () -> Unit = {},
    onOpenScanner: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()

    var topFocused by remember { mutableStateOf(false) }
    var bottomFocused by remember { mutableStateOf(false) }
    var isConvertedCopied by remember { mutableStateOf(false) }

    // Stitch Design System Tokens (#07090D / #0F141D / #2C303A / #ECF0FE / #A7ABB7)
    val textPrimary = if (isDark) Color(0xFFECF0FE) else Color(0xFF0B1220)
    val textSecondary = if (isDark) Color(0xFFA7ABB7) else Color(0xFF475569)
    val accentEmerald = if (isDark) Color(0xFF10B981) else Color(0xFF047857)
    val accentAmber = if (isDark) Color(0xFFF59E0B) else Color(0xFFB45309)
    val accentBlue = if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB)
    val pillBg = if (isDark) Color(0xFF0F141D) else Color(0xFFFFFFFF)
    val pillBorder = if (isDark) Color(0xFF2C303A) else Color(0x1A0F172A)

    val effectiveUsdBcv = viewModel.getEffectiveUsdBcv()
    val effectiveEurBcv = viewModel.getEffectiveEurBcv()
    val representativeDate = effectiveUsdBcv?.dateUpdated
        ?: effectiveEurBcv?.dateUpdated
        ?: uiState.usdtParalelo?.dateUpdated
    val nextUsd = uiState.nextUsdBcv
    val nextDateIso = uiState.nextBcvDateIso
    val isCopSelected = viewModel.selectedRateKey == "COP"
    val copRateInfo = viewModel.getEffectiveCopRate()
    val currentRateInfo = viewModel.getSelectedRateInfo()

    val bcvUsdRate = effectiveUsdBcv?.rate ?: 0.0
    val bcvEurRate = effectiveEurBcv?.rate ?: 0.0
    val parallelUsdtRate = uiState.usdtParalelo?.rate ?: 0.0

    val topSymbol = if (viewModel.isVesAsInput) "Bs." else (currentRateInfo?.symbol ?: "$")
    val topCode = if (viewModel.isVesAsInput) "VES" else when (currentRateInfo?.key) {
        "EUR_BCV" -> "EUR"
        "USDT" -> "USDT"
        "COP" -> "COP"
        else -> "USD"
    }
    val topValue = if (viewModel.isVesAsInput) viewModel.vesAmount else viewModel.foreignAmount
    val onTopValueChange: (String) -> Unit = {
        if (viewModel.isVesAsInput) viewModel.updateVesAmount(it) else viewModel.updateForeignAmount(it)
    }
    val topTestTag = if (viewModel.isVesAsInput) "ves_input" else "foreign_input"
    val topTextColor = if (viewModel.isVesAsInput) accentEmerald else textPrimary
    val topFontSize = VeNumberFormat.adaptiveConverterFontSize(topValue)
    val activeDecimals = VeNumberFormat.defaultMoneyDecimals
    val zeroPlaceholder = VeNumberFormat.formatMoney(0.0, activeDecimals)

    val bottomSymbol = if (viewModel.isVesAsInput) (currentRateInfo?.symbol ?: "$") else "Bs."
    val bottomCode = if (viewModel.isVesAsInput) {
        when (currentRateInfo?.key) {
            "EUR_BCV" -> "EUR"
            "USDT" -> "USDT"
            "COP" -> "COP"
            else -> "USD"
        }
    } else "VES"
    val bottomValue = if (viewModel.isVesAsInput) viewModel.foreignAmount else viewModel.vesAmount
    val onBottomValueChange: (String) -> Unit = {
        if (viewModel.isVesAsInput) viewModel.updateForeignAmount(it) else viewModel.updateVesAmount(it)
    }
    val bottomTestTag = if (viewModel.isVesAsInput) "foreign_input" else "ves_input"
    val bottomTextColor = if (viewModel.isVesAsInput) textPrimary else accentEmerald
    val bottomFontSize = VeNumberFormat.adaptiveConverterFontSize(bottomValue)

    val copyConvertedOutput: () -> Unit = {
        if (bottomValue.isNotEmpty()) {
            val parsedVal = VeNumberFormat.parseFlexibleDouble(bottomValue)
            val formattedCopy = if (parsedVal != null) VeNumberFormat.formatMoney(parsedVal) else bottomValue
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("Tasa VE", formattedCopy))
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            isConvertedCopied = true
            coroutineScope.launch {
                delay(1800)
                isConvertedCopied = false
            }
            Toast.makeText(context, "$bottomSymbol $formattedCopy copiado", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Ingresa un monto primero", Toast.LENGTH_SHORT).show()
        }
    }

    val shareConvertedOutput: () -> Unit = {
        if (bottomValue.isNotEmpty() && topValue.isNotEmpty()) {
            val parsedTop = VeNumberFormat.parseFlexibleDouble(topValue)
            val parsedBottom = VeNumberFormat.parseFlexibleDouble(bottomValue)
            val formattedTop = if (parsedTop != null) VeNumberFormat.formatMoney(parsedTop) else topValue
            val formattedBottom = if (parsedBottom != null) VeNumberFormat.formatMoney(parsedBottom) else bottomValue
            val rateLabel = when (currentRateInfo?.key) {
                "EUR_BCV" -> "Tasa EUR BCV: Bs. ${VeNumberFormat.formatMoney(bcvEurRate)}"
                "USDT" -> "Tasa USDT: Bs. ${VeNumberFormat.formatMoney(parallelUsdtRate)}"
                "COP" -> "Tasa COP: ${VeNumberFormat.formatMoney(copRateInfo?.rate ?: 0.0)} COP/Bs"
                else -> "Tasa BCV: Bs. ${VeNumberFormat.formatMoney(bcvUsdRate)}"
            }
            val shareText = buildString {
                appendLine("💱 Conversión · Tasa VE")
                appendLine("$topSymbol $formattedTop ($topCode) = $bottomSymbol $formattedBottom ($bottomCode)")
                append(rateLabel)
            }
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            context.startActivity(Intent.createChooser(sendIntent, "Compartir resultado"))
        } else {
            Toast.makeText(context, "Ingresa un monto primero", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 6.dp, bottom = 20.dp)
            .testTag("calculator_card"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopBannerAd(
            isDark = isDark,
            isUltraUser = isUltraUser,
            isAdFreePassActive = isAdFreePassActive
        )

        if (uiState.isOfflineError || uiState.isPartialOffline || !uiState.hasRealCache) {
            val isExampleFallback = !uiState.hasRealCache && uiState.isOfflineError
            val isPartial = uiState.isPartialOffline && !uiState.isOfflineError
            val alertColor = if (isPartial) Color(0xFFF59E0B) else Color(0xFFEF4444)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(alertColor.copy(alpha = 0.14f))
                    .border(1.dp, alertColor.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isPartial) Icons.Default.WifiTetheringError else Icons.Default.CloudOff,
                    contentDescription = "Estado de conexión",
                    tint = alertColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = when {
                        isExampleFallback -> "Sin conexión • Tasas de ejemplo"
                        isPartial -> "Actualización parcial desde caché"
                        else -> "Modo fuera de línea • Última caché"
                    },
                    fontFamily = InterFont,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary,
                    fontSize = 11.sp
                )
            }
        }

        // ═══ 1. FRAMELESS HERO CONVERSION BLOCK (ON DUAL-GLOW HORIZON) ═══
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Amount Label + Row (Dólares · USD / $ 100,00)
            val foreignFullLabel = when (currentRateInfo?.key) {
                "EUR_BCV" -> "Euros · EUR"
                "USDT" -> "USDT · Paralelo"
                "COP" -> "Pesos · COP"
                else -> "Dólares · USD"
            }
            val topCurrencyLabel = if (viewModel.isVesAsInput) "Bolívares · VES" else foreignFullLabel
            val bottomCurrencyLabel = if (viewModel.isVesAsInput) foreignFullLabel else "Bolívares · VES"

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = topCurrencyLabel,
                    fontFamily = InterFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                Text(
                    text = topSymbol,
                    fontFamily = PlusJakartaSans,
                    fontSize = topFontSize,
                    fontWeight = FontWeight.Bold,
                    color = if (topFocused) accentEmerald else topTextColor.copy(alpha = 0.85f),
                    maxLines = 1,
                    modifier = Modifier.padding(end = 8.dp)
                )
                BasicTextField(
                    value = topValue,
                    onValueChange = onTopValueChange,
                    visualTransformation = VenezuelanNumberVisualTransformation,
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { topFocused = it.isFocused }
                        .testTag(topTestTag),
                    textStyle = TextStyle(
                        color = topTextColor,
                        fontSize = topFontSize,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-1.0).sp,
                        fontFamily = PlusJakartaSans,
                        fontFeatureSettings = "tnum"
                    ),
                    cursorBrush = SolidColor(accentEmerald),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    singleLine = true,
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (topValue.isEmpty()) {
                                Text(
                                    text = zeroPlaceholder,
                                    fontFamily = PlusJakartaSans,
                                    color = if (isDark) Color(0xFF475569) else Color(0xFFCBD5E1),
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            innerTextField()
                        }
                    }
                )
                if (topValue.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (isDark) Color(0x1EFFFFFF) else Color(0x120F172A))
                            .clickable { onTopValueChange("") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Limpiar",
                            tint = textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                }
            }

            // Circular Vertical Swap Button (3D Recessed Glass)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    thickness = 1.dp,
                    color = if (isDark) Color(0x1AFFFFFF) else Color(0x160F172A)
                )
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .glassBtn3d(isDark = isDark, shape = CircleShape)
                        .tactileClickable {
                            viewModel.swapAmounts()
                            Toast.makeText(context, "Montos intercambiados", Toast.LENGTH_SHORT).show()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapVert,
                        contentDescription = "Intercambiar monedas",
                        tint = textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    thickness = 1.dp,
                    color = if (isDark) Color(0x1AFFFFFF) else Color(0x160F172A)
                )
            }

            // Bottom Amount Label + Row (Bolívares · VES / Bs. 5.420,00  [📋]  [↗])
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = bottomCurrencyLabel,
                    fontFamily = InterFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                Text(
                    text = bottomSymbol,
                    fontFamily = PlusJakartaSans,
                    fontSize = bottomFontSize,
                    fontWeight = FontWeight.Bold,
                    color = bottomTextColor.copy(alpha = 0.88f),
                    maxLines = 1,
                    modifier = Modifier.padding(end = 8.dp)
                )
                BasicTextField(
                    value = bottomValue,
                    onValueChange = onBottomValueChange,
                    visualTransformation = VenezuelanNumberVisualTransformation,
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { bottomFocused = it.isFocused }
                        .testTag(bottomTestTag),
                    textStyle = TextStyle(
                        color = bottomTextColor,
                        fontSize = bottomFontSize,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.8).sp,
                        fontFamily = PlusJakartaSans,
                        fontFeatureSettings = "tnum"
                    ),
                    cursorBrush = SolidColor(accentEmerald),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    singleLine = true,
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (bottomValue.isEmpty()) {
                                Text(
                                    text = zeroPlaceholder,
                                    fontFamily = PlusJakartaSans,
                                    color = if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1),
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            innerTextField()
                        }
                    }
                )
                // Inline Copy Button (unified circular secondary button)
                Box(
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .size(34.dp)
                        .glassBtn3d(isDark = isDark, shape = CircleShape)
                        .tactileClickable(onClick = copyConvertedOutput),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isConvertedCopied) Icons.Default.Done else Icons.Default.ContentCopy,
                        contentDescription = "Copiar resultado",
                        tint = if (isConvertedCopied) accentEmerald else textPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                }
                // Inline Share Result Button (unified circular secondary button)
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .glassBtn3d(isDark = isDark, shape = CircleShape)
                        .tactileClickable(onClick = shareConvertedOutput),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Compartir resultado",
                        tint = accentEmerald,
                        modifier = Modifier.size(15.dp)
                    )
                }
                }
            }
        }

        // ═══ 2. STITCH BALANCED UTILITY BAR (Icon-only Bookmark + History + Timestamp) ═══
        HorizontalDivider(
            thickness = 1.dp,
            color = if (isDark) GlassTokens.HairlineDark else GlassTokens.HairlineLight
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .glassBtn3d(isDark = isDark, shape = CircleShape)
                        .tactileClickable {
                            val saved = viewModel.saveConversionToHistory()
                            if (saved) {
                                Toast.makeText(context, "Conversión guardada", Toast.LENGTH_SHORT).show()
                                interstitialAdManager.maybeShowAfterAction(
                                    activity = activity,
                                    isAdFree = isAdsDisabled,
                                    appLaunchCount = viewModel.appLaunchCount
                                )
                            } else {
                                Toast.makeText(context, "Ingresa un monto para guardar", Toast.LENGTH_SHORT).show()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.BookmarkAdd,
                        contentDescription = "Guardar cálculo",
                        tint = accentEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .glassBtn3d(isDark = isDark, shape = CircleShape)
                        .tactileClickable(onClick = onOpenHistory),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "Ver historial",
                        tint = textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .glassBtn3dEmerald(isDark = isDark, shape = CircleShape)
                        .tactileClickable(onClick = onOpenScanner),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_price_scanner_123),
                        contentDescription = "Escanear precio",
                        tint = if (isDark) GlassTokens.EmeraldGlowText else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(start = 8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .tactileClickable { viewModel.fetchRates(forceRefresh = true) }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(11.dp), strokeWidth = 1.5.dp, color = accentEmerald)
                }
                Text(
                    text = "Actualizado · ${representativeDate ?: "Hoy"}",
                    fontFamily = InterFont,
                    fontSize = 11.sp,
                    color = textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // ═══ 3. 3 INTERACTIVE RATE CARDS (Tall 2-line spacious fintech pills) ═══
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DualGlowRatePillCard(
                modifier = Modifier.weight(1f),
                label = "BCV",
                valueText = if (bcvUsdRate > 0) VeNumberFormat.formatRate(bcvUsdRate, 2) else "--",
                accentColor = accentEmerald,
                isSelected = viewModel.selectedRateKey == "USD_BCV",
                isDark = isDark,
                onClick = { viewModel.selectRate("USD_BCV") }
            )
            DualGlowRatePillCard(
                modifier = Modifier.weight(1f),
                label = "EUR",
                valueText = if (bcvEurRate > 0) VeNumberFormat.formatRate(bcvEurRate, 2) else "--",
                accentColor = accentBlue,
                isSelected = viewModel.selectedRateKey == "EUR_BCV",
                isDark = isDark,
                onClick = { viewModel.selectRate("EUR_BCV") }
            )
            DualGlowRatePillCard(
                modifier = Modifier.weight(1f),
                label = "USDT",
                valueText = if (parallelUsdtRate > 0) VeNumberFormat.formatRate(parallelUsdtRate, 2) else "--",
                accentColor = accentAmber,
                isSelected = viewModel.selectedRateKey == "USDT",
                isDark = isDark,
                alwaysTinted = true,
                onClick = { viewModel.selectRate("USDT") }
            )
        }

        // ═══ 3B. COP + COMPARTIR TASAS (Clean equal-height sibling pills, no nested tray) ═══
        val todayUsdVal = uiState.usdBcv?.rate ?: 0.0
        val hasTomorrow = nextUsd != null && nextDateIso != null && kotlin.math.abs(nextUsd.rate - todayUsdVal) >= 0.0001

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: COP Border Mode Pill
            Row(
                modifier = Modifier
                    .height(44.dp)
                    .then(
                        if (isCopSelected) Modifier.glassBtn3dAmber(isDark = isDark)
                        else Modifier.glassBtn3d(isDark = isDark)
                    )
                    .tactileClickable {
                        if (isCopSelected) viewModel.selectRate("USD_BCV") else viewModel.selectRate("COP")
                    }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (isCopSelected && copRateInfo != null) {
                        "COP · ${VeNumberFormat.formatMoney(copRateInfo.rate * 1000.0)} Bs"
                    } else "COP",
                    fontFamily = InterFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isCopSelected) accentAmber else textPrimary,
                    maxLines = 1
                )
            }

            // Right: Compartir tasas (Primary Solid Emerald CTA)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .primaryCtaEmerald()
                    .tactileClickable {
                        val dateLbl = if (viewModel.previewTomorrowBcv && nextDateIso != null) {
                            TasaVeRepository.formatIsoShortDate(nextDateIso)
                        } else {
                            representativeDate ?: "Hoy"
                        }
                        ShareCardGenerator.shareDailyRatesCard(
                            context = context,
                            isDark = isDark,
                            usdBcv = bcvUsdRate,
                            eurBcv = bcvEurRate,
                            usdt = parallelUsdtRate,
                            dateLabel = dateLbl,
                            isTomorrowPreview = viewModel.previewTomorrowBcv && nextDateIso != null,
                            customBrandName = customBrandName,
                            isUltra = isUltraUser
                        )
                    }
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    tint = GlassTokens.PrimaryCtaContent,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Compartir tasas",
                    fontFamily = PlusJakartaSans,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = GlassTokens.PrimaryCtaContent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (hasTomorrow) {
            val safeNextIso = nextDateIso ?: ""
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (viewModel.previewTomorrowBcv) Modifier.glassBtn3dAmber(isDark = isDark)
                        else Modifier.glassBtn3d(isDark = isDark)
                    )
                    .tactileClickable { viewModel.setTomorrowBcvPreview(!viewModel.previewTomorrowBcv) }
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (viewModel.previewTomorrowBcv) "Viendo tasa BCV Mañana ✓" else "Ver tasa BCV Mañana (${TasaVeRepository.formatIsoShortDate(safeNextIso)})",
                    fontFamily = InterFont,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentAmber
                )
            }
        }

        // ═══ 4. SEMÁFORO DE BRECHA (Below COP + Compartir tasas) ═══
        com.julcer26.tasave.ultra.SpreadTrafficLightBanner(
            isDark = isDark,
            usdBcv = bcvUsdRate,
            usdt = parallelUsdtRate,
            alertEnabled = spreadAlertEnabled,
            onClick = onOpenSpreadDialog
        )

        // Clean Borderless Multi-Currency Breakdown when amount > 0 (more visual breathing room)
        val parsedVes = VeNumberFormat.parseFlexibleDouble(viewModel.vesAmount) ?: 0.0
        Box(modifier = Modifier.animateContentSize(animationSpec = TasaVeMotion.spatialSpec())) {
            if (parsedVes > 0.0 && bcvUsdRate > 0.0) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(
                        thickness = 0.75.dp,
                        color = if (isDark) GlassTokens.HairlineDark else GlassTokens.HairlineLight
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val usdVal = parsedVes / bcvUsdRate
                        val eurVal = if (bcvEurRate > 0) parsedVes / bcvEurRate else 0.0
                        val usdtVal = if (parallelUsdtRate > 0) parsedVes / parallelUsdtRate else 0.0
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("USD BCV", fontFamily = InterFont, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = textSecondary)
                            Text("$${VeNumberFormat.formatMoney(usdVal)}", fontFamily = PlusJakartaSans, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = accentEmerald, maxLines = 1)
                        }
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("EUR BCV", fontFamily = InterFont, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = textSecondary)
                            Text("€${VeNumberFormat.formatMoney(eurVal)}", fontFamily = PlusJakartaSans, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = accentBlue, maxLines = 1)
                        }
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("USDT", fontFamily = InterFont, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = textSecondary)
                            Text("₮${VeNumberFormat.formatMoney(usdtVal)}", fontFamily = PlusJakartaSans, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = accentAmber, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DualGlowRatePillCard(
    label: String,
    valueText: String,
    accentColor: Color,
    isSelected: Boolean,
    isDark: Boolean,
    alwaysTinted: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val contentTextColor = when {
        isSelected && isDark -> GlassTokens.EmeraldGlowText
        isSelected && !isDark -> Color.White
        isDark -> Color(0xFFECF0FE)
        else -> Color(0xFF0B1220)
    }
    val labelTextColor = when {
        isSelected && isDark -> GlassTokens.EmeraldGlowText.copy(alpha = 0.90f)
        isSelected && !isDark -> Color.White.copy(alpha = 0.92f)
        isDark -> Color(0xFFA7ABB7)
        else -> Color(0xFF475569)
    }
    val emblemTint = if (isSelected) contentTextColor else accentColor
    val pillShape = RoundedCornerShape(18.dp)

    Column(
        modifier = modifier
            .height(64.dp)
            .then(
                if (isSelected) Modifier.glassBtn3dEmerald(isDark = isDark, shape = pillShape)
                else Modifier.glassBtn3d(isDark = isDark, shape = pillShape)
            )
            .tactileClickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.Start
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                when (label) {
                    "BCV" -> BcvEmblemIcon(tint = emblemTint, size = 15.dp)
                    "EUR" -> EurEmblemIcon(tint = emblemTint, size = 15.dp)
                    else -> UsdtEmblemIcon(tint = emblemTint, size = 15.dp)
                }
                Text(
                    text = label,
                    fontFamily = InterFont,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = labelTextColor,
                    maxLines = 1,
                    softWrap = false
                )
            }
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(contentTextColor)
                )
            }
        }

        Text(
            text = valueText,
            style = TextStyle(
                fontFamily = PlusJakartaSans,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = contentTextColor,
                fontFeatureSettings = "tnum",
                letterSpacing = (-0.3).sp
            ),
            maxLines = 1,
            softWrap = false
        )
    }
}
