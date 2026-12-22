package com.julcer26.tasave.ultra

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.widget.Toast
import com.julcer26.tasave.R
import com.julcer26.tasave.ui.DualGlowRatePillCard
import com.julcer26.tasave.ui.ObsidianSegmentedBar
import com.julcer26.tasave.ui.amberEmeraldFrame
import com.julcer26.tasave.ui.glassBlue
import com.julcer26.tasave.ui.glassBtn3dAmber
import com.julcer26.tasave.ui.glassCard
import com.julcer26.tasave.ui.primaryCtaEmerald
import com.julcer26.tasave.ui.tactileClickable
import com.julcer26.tasave.ui.theme.InterFont
import com.julcer26.tasave.ui.theme.PlusJakartaSans
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.absoluteValue
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AddToHomeScreen
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.julcer26.tasave.ads.TopBannerAd
import com.julcer26.tasave.data.RateInfo
import com.julcer26.tasave.share.ShareCardGenerator
import com.julcer26.tasave.ui.BcvEmblemIcon
import com.julcer26.tasave.ui.EurEmblemIcon
import com.julcer26.tasave.ui.GlassTokens
import com.julcer26.tasave.ui.RateSelectorCard
import com.julcer26.tasave.ui.TasaVeUiState
import com.julcer26.tasave.ui.UsdtEmblemIcon
import com.julcer26.tasave.ui.VeNumberFormat
import com.julcer26.tasave.ui.VenezuelanNumberVisualTransformation
import com.julcer26.tasave.ui.glassBtn3d
import com.julcer26.tasave.ui.glassBtn3dEmerald
import com.julcer26.tasave.ui.glassWell
import com.julcer26.tasave.widget.TasaVeRatesWidgetProvider
import com.julcer26.tasave.widget.TasaVeUltraWidgetProvider
import java.util.Locale
import kotlin.math.roundToInt

private val Emerald = Color(0xFF10B981)
private val EmeraldLight = Color(0xFF34D399)
private val BlueEuro = Color(0xFF60A5FA)
private val AmberUltra = Color(0xFFF59E0B)
private val PurpleZelle = Color(0xFFA855F7)

// =========================================================================
// TAB 2: CARRO DE COMPRAS CON ESCÁNER, EDICIÓN + IVA / IGTF
// =========================================================================
@Composable
fun CartTab(
    isDark: Boolean,
    isUltraUser: Boolean,
    isAdFreePassActive: Boolean = false,
    ultraPrice: String,
    uiState: TasaVeUiState,
    effectiveUsdBcv: RateInfo? = uiState.usdBcv,
    effectiveEurBcv: RateInfo? = uiState.eurBcv,
    cartItems: List<CartItem>,
    applyIva: Boolean,
    applyIgtf: Boolean,
    cartBudget: CartBudget? = null,
    onSetBudget: (Double, PaymentDepositCurrency) -> Unit = { _, _ -> },
    onClearBudget: () -> Unit = {},
    onToggleItemChecked: (Long) -> Unit = {},
    paymentProfiles: List<PaymentMethodProfile> = emptyList(),
    selectedProfileId: Long? = null,
    customBrandName: String = "",
    customBrandLogoRevision: Long = 0L,
    onAddManualItem: (name: String, amount: Double, isVes: Boolean, quantity: Int) -> Boolean,
    onEditItem: (id: Long, name: String, amount: Double, isVes: Boolean, quantity: Int) -> Unit,
    onScanToCart: () -> Unit,
    onUpdateQuantity: (Long, Int) -> Unit,
    onRemoveItem: (Long) -> Unit,
    onClearCart: () -> Unit,
    onToggleIva: () -> Boolean,
    onToggleIgtf: () -> Boolean,
    onOpenPlans: () -> Unit,
    onOpenPlansWithTrigger: ((String) -> Unit)? = null,
    externalSubTab: String? = null
) {
    val context = LocalContext.current
    val textPrimary = if (isDark) Color(0xFFECF0FE) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA7ABB7) else Color(0xFF475569)
    val cardBg = if (isDark) Color(0xFF0F141D) else Color.White
    val borderCol = if (isDark) Color(0xFF2C303A) else Color(0x140F172A)

    val usdRate = effectiveUsdBcv?.rate ?: uiState.usdBcv?.rate ?: 0.0
    val eurRate = effectiveEurBcv?.rate ?: uiState.eurBcv?.rate ?: 0.0
    val usdtRate = uiState.usdtParalelo?.rate ?: 0.0

    val effectiveApplyIva = isUltraUser && applyIva
    val effectiveApplyIgtf = isUltraUser && applyIgtf

    val summary = remember(cartItems, effectiveApplyIva, effectiveApplyIgtf, usdRate, eurRate, usdtRate) {
        UltraMath.calculateCartSummary(
            items = cartItems,
            applyIva = effectiveApplyIva,
            applyIgtf = effectiveApplyIgtf,
            usdRate = usdRate,
            eurRate = eurRate,
            usdtRate = usdtRate
        )
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<CartItem?>(null) }
    val cartFullForFree = !isUltraUser && !UltraMath.canAddCartItem(cartItems.size, isUltraUser)
    val budgetStatus = remember(cartBudget, summary, uiState.copPerUsd) {
        cartBudget?.let {
            UltraMath.calculateCartBudgetStatus(
                budget = it,
                summary = summary,
                copPerUsd = uiState.copPerUsd
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // ═══ CART 2.0 OPEN CANVAS HEADER (FRAMELESS ON OBSIDIAN / WARM DAYLIGHT) ═══
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 2.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TopBannerAd(isDark = isDark, isUltraUser = isUltraUser, isAdFreePassActive = isAdFreePassActive)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "TOTAL DEL CARRITO",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldLight,
                            letterSpacing = 0.6.sp
                        )
                        if (!isUltraUser) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (cartFullForFree) Color(0x26F59E0B) else Color(0x1F10B981))
                                    .clickable { onOpenPlans() }
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${cartItems.size}/${UltraMath.FREE_CART_MAX_ITEMS} gratis",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (cartFullForFree) AmberUltra else EmeraldLight
                                )
                            }
                        }
                    }
                    Text(
                        text = "$ ${VeNumberFormat.formatMoney(summary.totalUsd)}",
                        fontFamily = PlusJakartaSans,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-1.1).sp,
                        color = textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "En Bolívares (BCV)",
                        fontSize = 10.sp,
                        color = textSecondary
                    )
                    Text(
                        text = "Bs. ${VeNumberFormat.formatMoney(summary.totalVes)}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "€ ${VeNumberFormat.formatMoney(summary.totalEur)}  •  ₮ ${VeNumberFormat.formatMoney(summary.totalUsdt)}",
                        fontSize = 10.5.sp,
                        color = textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Presupuesto estimado multimoneda (gratis, nunca bloquea agregar)
            if (budgetStatus == null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardBg)
                        .border(1.dp, borderCol, RoundedCornerShape(16.dp))
                        .tactileClickable { showBudgetDialog = true }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = EmeraldLight,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Presupuesto estimado ($, Bs., €, USDT, COP)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Establecer presupuesto",
                        tint = EmeraldLight,
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else {
                val barColor = when {
                    budgetStatus.isExceeded -> Color(0xFFEF4444)
                    budgetStatus.progressFraction >= 0.85f -> AmberUltra
                    else -> EmeraldLight
                }
                val boxBg = when {
                    budgetStatus.isExceeded -> Color(0x1AEF4444)
                    budgetStatus.progressFraction >= 0.85f -> Color(0x1AF59E0B)
                    else -> Color(0x1410B981)
                }
                val boxBorder = when {
                    budgetStatus.isExceeded -> Color(0x66EF4444)
                    budgetStatus.progressFraction >= 0.85f -> Color(0x55F59E0B)
                    else -> Color(0x4410B981)
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(boxBg)
                        .border(1.dp, boxBorder, RoundedCornerShape(14.dp))
                        .clickable { showBudgetDialog = true }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Row 1: Presupuesto label + full formatted amount (never clips large Bs./COP values)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (budgetStatus.isExceeded) Icons.Default.WarningAmber else Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = barColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Presupuesto",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = formatCartBudgetMoney(budgetStatus.budgetAmount, budgetStatus.currency),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    // Row 2: Progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (isDark) Color(0x33FFFFFF) else Color(0x1F0F172A))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(budgetStatus.progressFraction)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(999.dp))
                                .background(barColor)
                        )
                    }

                    // Row 3: Full-width remaining / exceeded status so large amounts NEVER disappear off-screen
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (budgetStatus.isExceeded) "Excedido" else "Disponible",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = barColor
                        )
                        Text(
                            text = if (budgetStatus.isExceeded) {
                                "+${formatCartBudgetMoney(budgetStatus.exceededByInBudgetCurrency, budgetStatus.currency)}"
                            } else {
                                formatCartBudgetMoney(budgetStatus.remainingInBudgetCurrency, budgetStatus.currency)
                            },
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = barColor,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    if (budgetStatus.isExceeded) {
                        Text(
                            text = "Ya superaste tu presupuesto por ${formatCartBudgetMoney(budgetStatus.exceededByInBudgetCurrency, budgetStatus.currency)}. Puedes seguir agregando o tocar aquí para ajustarlo.",
                            fontSize = 10.5.sp,
                            color = Color(0xFFFCA5A5).takeIf { isDark } ?: Color(0xFFB91C1C),
                            lineHeight = 14.sp
                        )
                    }
                }
            }

        }

        // ═══ CART 2.0 DUAL-GLOW HORIZON BODY (FRAMELESS FLOW) ═══
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // IVA & IGTF Quick Toggles inside Sunken Crystal Well (Stitch 1:1 — 02_carrito.png)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassWell(isDark = isDark)
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (effectiveApplyIva) Modifier.glassBtn3dEmerald(isDark = isDark)
                            else Modifier.glassBtn3d(isDark = isDark)
                        )
                        .tactileClickable {
                            if (!isUltraUser || !onToggleIva()) {
                                Toast.makeText(
                                    context,
                                    "IVA automático es exclusivo de Tasa VE Ultra ($ultraPrice)",
                                    Toast.LENGTH_SHORT
                                ).show()
                                onOpenPlans()
                            }
                        }
                        .padding(vertical = 9.dp, horizontal = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = when {
                            !isUltraUser -> Icons.Default.Lock
                            effectiveApplyIva -> Icons.Default.CheckCircle
                            else -> Icons.Default.RadioButtonUnchecked
                        },
                        contentDescription = null,
                        tint = when {
                            !isUltraUser -> AmberUltra
                            effectiveApplyIva -> if (isDark) GlassTokens.EmeraldGlowText else Color.White
                            else -> textSecondary
                        },
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "IVA 16%",
                        fontFamily = InterFont,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (effectiveApplyIva) (if (isDark) GlassTokens.EmeraldGlowText else Color.White) else textPrimary,
                        maxLines = 1
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (effectiveApplyIgtf) Modifier.glassBtn3dAmber(isDark = isDark)
                            else Modifier.glassBtn3d(isDark = isDark)
                        )
                        .tactileClickable {
                            if (!isUltraUser || !onToggleIgtf()) {
                                Toast.makeText(
                                    context,
                                    "IGTF automático es exclusivo de Tasa VE Ultra ($ultraPrice)",
                                    Toast.LENGTH_SHORT
                                ).show()
                                onOpenPlans()
                            }
                        }
                        .padding(vertical = 9.dp, horizontal = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = when {
                            !isUltraUser -> Icons.Default.Lock
                            effectiveApplyIgtf -> Icons.Default.CheckCircle
                            else -> Icons.Default.RadioButtonUnchecked
                        },
                        contentDescription = null,
                        tint = when {
                            !isUltraUser -> AmberUltra
                            effectiveApplyIgtf -> AmberUltra
                            else -> textSecondary
                        },
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "IGTF 3%",
                        fontFamily = InterFont,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (effectiveApplyIgtf) AmberUltra else textPrimary,
                        maxLines = 1
                    )
                }

                if (cartItems.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .weight(0.85f)
                            .glassBtn3d(isDark = isDark)
                            .tactileClickable(onClick = onClearCart)
                            .padding(vertical = 9.dp, horizontal = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Vaciar carrito",
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Vaciar",
                            fontFamily = InterFont,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            if (effectiveApplyIva || effectiveApplyIgtf) {
                Text(
                    text = "Subtotal: $${VeNumberFormat.formatMoney(summary.subtotalUsd)}" +
                        (if (effectiveApplyIva) " + IVA $${VeNumberFormat.formatMoney(summary.ivaUsd)}" else "") +
                        (if (effectiveApplyIgtf) " + IGTF $${VeNumberFormat.formatMoney(summary.igtfUsd)}" else ""),
                    fontSize = 10.5.sp,
                    color = textSecondary
                )
            }

            if (cartItems.isNotEmpty()) {
                val activeProfile = remember(paymentProfiles, selectedProfileId) {
                    paymentProfiles.firstOrNull { it.id == selectedProfileId }
                        ?: paymentProfiles.firstOrNull()
                }
                val customLogoFile = remember(customBrandLogoRevision, isUltraUser) {
                    if (isUltraUser) ShareCardGenerator.getCustomBrandLogoFile(context) else null
                }
                val quoteText = remember(
                    cartItems,
                    summary,
                    usdRate,
                    effectiveApplyIva,
                    effectiveApplyIgtf,
                    activeProfile,
                    isUltraUser,
                    customBrandName
                ) {
                    ShareCardGenerator.formatCartQuoteText(
                        items = cartItems,
                        summary = summary,
                        usdRate = usdRate,
                        applyIva = effectiveApplyIva,
                        applyIgtf = effectiveApplyIgtf,
                        profile = activeProfile,
                        customBrandName = if (isUltraUser) customBrandName else null
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1.25f)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0x2210B981))
                            .border(1.dp, Color(0x5510B981), RoundedCornerShape(999.dp))
                            .tactileClickable {
                                val cleanCartCaption = activeProfile
                                    ?.formatBankAutoPaste(
                                        amountVes = summary.totalVes,
                                        amountUsd = summary.totalUsd
                                    )
                                    ?.takeIf { it.isNotBlank() }
                                    ?: quoteText
                                ShareCardGenerator.shareCartQuoteCard(
                                    context = context,
                                    isDark = isDark,
                                    items = cartItems,
                                    summary = summary,
                                    usdRate = usdRate,
                                    applyIva = effectiveApplyIva,
                                    applyIgtf = effectiveApplyIgtf,
                                    profile = activeProfile,
                                    captionText = cleanCartCaption,
                                    customBrandName = if (isUltraUser) customBrandName else null,
                                    customBrandLogoFile = customLogoFile
                                )
                            }
                            .padding(horizontal = 12.dp, vertical = 9.5.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = null,
                            tint = EmeraldLight,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Resumen IMG",
                            fontFamily = InterFont,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldLight,
                            maxLines = 1
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(999.dp))
                            .background(cardBg)
                            .border(1.dp, borderCol, RoundedCornerShape(999.dp))
                            .tactileClickable {
                                sharePlainText(context, "Compartir presupuesto", quoteText)
                            }
                            .padding(horizontal = 12.dp, vertical = 9.5.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = textPrimary
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "WhatsApp",
                            fontFamily = InterFont,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textPrimary,
                            maxLines = 1
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(cardBg)
                            .border(1.dp, borderCol, CircleShape)
                            .tactileClickable {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Presupuesto Tasa VE", quoteText))
                                Toast.makeText(context, "Presupuesto copiado", Toast.LENGTH_SHORT).show()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copiar presupuesto",
                            modifier = Modifier.size(15.dp),
                            tint = textPrimary
                        )
                    }
                }
            }

        // Clean Equal-Height Twin CTAs (Primary Solid Emerald + Neutral Secondary, no nested tray)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1.12f)
                    .height(46.dp)
                    .primaryCtaEmerald()
                    .tactileClickable {
                        if (cartFullForFree) {
                            Toast.makeText(
                                context,
                                "Límite de 5 productos gratis. Pásate a Ultra para artículos ilimitados.",
                                Toast.LENGTH_SHORT
                            ).show()
                            onOpenPlans()
                        } else {
                            onScanToCart()
                        }
                    }
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_price_scanner_123),
                    contentDescription = null,
                    tint = GlassTokens.PrimaryCtaContent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = "Escanear",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp,
                    color = GlassTokens.PrimaryCtaContent,
                    maxLines = 1
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .glassBtn3d(isDark = isDark)
                    .tactileClickable {
                        if (cartFullForFree) {
                            Toast.makeText(
                                context,
                                "Límite de 5 productos gratis. Pásate a Ultra para artículos ilimitados.",
                                Toast.LENGTH_SHORT
                            ).show()
                            onOpenPlans()
                        } else {
                            showAddDialog = true
                        }
                    }
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp), tint = textPrimary)
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Agregar",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = textPrimary,
                    maxLines = 1
                )
            }
        }

        // Cart Items List
        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(cardBg.copy(alpha = 0.6f))
                    .border(1.dp, borderCol, RoundedCornerShape(20.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCartCheckout,
                        contentDescription = null,
                        tint = textSecondary.copy(alpha = 0.6f),
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = "Tu carrito está vacío",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Text(
                        text = "Escanea etiquetas o agrega productos manualmente.",
                        fontSize = 12.sp,
                        color = textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // Stitch Grouped Checklist Card (single elevated satin container + #2C303A dividers)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(cardBg)
                    .border(1.dp, borderCol, RoundedCornerShape(24.dp)),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(
                    items = cartItems,
                    key = { it.id }
                ) { item ->
                    val lineUsd = item.unitPriceUsd * item.quantity
                    val lineVes = lineUsd * usdRate
                    Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (item.isChecked) Color(0x0D10B981) else Color.Transparent)
                            .clickable { editingItem = item }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Circular "En cesta" checkbox
                        Box(
                            modifier = Modifier
                                .padding(end = 10.dp)
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(
                                    if (item.isChecked) Emerald else Color.Transparent
                                )
                                .border(
                                    width = 1.8.dp,
                                    color = if (item.isChecked) Emerald else textSecondary.copy(alpha = 0.55f),
                                    shape = CircleShape
                                )
                                .clickable { onToggleItemChecked(item.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (item.isChecked) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "En cesta",
                                    tint = Color.Black,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = item.name,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.isChecked) textSecondary else textPrimary,
                                    textDecoration = if (item.isChecked) androidx.compose.ui.text.style.TextDecoration.LineThrough else null,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Editar producto",
                                    tint = EmeraldLight.copy(alpha = 0.85f),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = "$${VeNumberFormat.formatMoney(item.unitPriceUsd)} c/u • Total Bs. ${VeNumberFormat.formatMoney(lineVes)}",
                                fontSize = 11.sp,
                                color = if (item.isChecked) textSecondary.copy(alpha = 0.7f) else textSecondary
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = { onUpdateQuantity(item.id, -1) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RemoveCircleOutline,
                                    contentDescription = "Restar",
                                    tint = textSecondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Text(
                                text = "${item.quantity}",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = textPrimary,
                                modifier = Modifier.widthIn(min = 20.dp),
                                textAlign = TextAlign.Center
                            )
                            IconButton(
                                onClick = { onUpdateQuantity(item.id, +1) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddCircleOutline,
                                    contentDescription = "Sumar",
                                    tint = EmeraldLight,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(
                                onClick = { onRemoveItem(item.id) },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Eliminar",
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        color = borderCol
                    )
                    }
                }
            }
        }
        }
    }

    if (showAddDialog) {
        CartItemEditorDialog(
            isDark = isDark,
            initialItem = null,
            usdRate = usdRate,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, amount, isVes, qty ->
                val added = onAddManualItem(name, amount, isVes, qty)
                showAddDialog = false
                if (!added) {
                    Toast.makeText(
                        context,
                        "Límite de 5 productos gratis. Pásate a Ultra para artículos ilimitados.",
                        Toast.LENGTH_SHORT
                    ).show()
                    onOpenPlans()
                }
            }
        )
    }

    editingItem?.let { item ->
        CartItemEditorDialog(
            isDark = isDark,
            initialItem = item,
            usdRate = usdRate,
            onDismiss = { editingItem = null },
            onConfirm = { name, amount, isVes, qty ->
                onEditItem(item.id, name, amount, isVes, qty)
                editingItem = null
            }
        )
    }

    if (showBudgetDialog) {
        CartBudgetDialog(
            isDark = isDark,
            currentBudget = cartBudget,
            onDismiss = { showBudgetDialog = false },
            onSave = { amount, currency ->
                onSetBudget(amount, currency)
                showBudgetDialog = false
            },
            onClear = {
                onClearBudget()
                showBudgetDialog = false
            }
        )
    }
}

private fun formatCartBudgetMoney(amount: Double, currency: PaymentDepositCurrency): String {
    return when (currency) {
        PaymentDepositCurrency.USD -> "$${VeNumberFormat.formatMoney(amount)}"
        PaymentDepositCurrency.VES -> "Bs. ${VeNumberFormat.formatMoney(amount)}"
        PaymentDepositCurrency.EUR -> "€ ${VeNumberFormat.formatMoney(amount)}"
        PaymentDepositCurrency.USDT -> "₮ ${VeNumberFormat.formatMoney(amount)}"
        PaymentDepositCurrency.COP -> "COP ${VeNumberFormat.formatCop(amount)}"
    }
}

@Composable
private fun CartBudgetDialog(
    isDark: Boolean,
    currentBudget: CartBudget?,
    onDismiss: () -> Unit,
    onSave: (Double, PaymentDepositCurrency) -> Unit,
    onClear: () -> Unit
) {
    var selectedCurrency by remember(currentBudget) {
        mutableStateOf(currentBudget?.currency ?: PaymentDepositCurrency.USD)
    }
    var amountStr by remember(currentBudget) {
        mutableStateOf(
            if (currentBudget != null && currentBudget.amount > 0.0) {
                VeNumberFormat.toCanonicalFixed(currentBudget.amount, 2)
            } else {
                ""
            }
        )
    }

    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val dialogBg = if (isDark) Color(0xFF07090D) else Color(0xFFF4F5F3)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = dialogBg,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = null,
                    tint = EmeraldLight
                )
                Text(
                    text = "Presupuesto del carrito",
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                    fontSize = 18.sp
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Define tu monto estimado en cualquier moneda. Verás cuánto te queda al ir agregando productos y te avisaremos si lo superas sin bloquearte.",
                    fontSize = 12.sp,
                    color = textSecondary,
                    lineHeight = 17.sp
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PaymentDepositCurrency.entries.forEach { cur ->
                        val isSelected = selectedCurrency == cur
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCurrency = cur },
                            shape = RoundedCornerShape(12.dp),
                            label = {
                                Text(
                                    text = if (cur == PaymentDepositCurrency.COP) "🇨🇴 COP" else cur.shortLabel,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0x2610B981),
                                selectedLabelColor = EmeraldLight
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { raw ->
                        VeNumberFormat.sanitizeEditableInput(raw, amountStr)?.let { amountStr = it }
                    },
                    visualTransformation = VenezuelanNumberVisualTransformation,
                    label = { Text("Monto estimado (${selectedCurrency.displayLabel})") },
                    placeholder = {
                        Text(
                            when (selectedCurrency) {
                                PaymentDepositCurrency.USD -> "Ej. 40"
                                PaymentDepositCurrency.VES -> "Ej. 35.000"
                                PaymentDepositCurrency.EUR -> "Ej. 35"
                                PaymentDepositCurrency.USDT -> "Ej. 45"
                                PaymentDepositCurrency.COP -> "Ej. 160.000"
                            }
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = VeNumberFormat.parseFlexibleDouble(amountStr)
                    if (parsed != null && parsed > 0.0) {
                        onSave(parsed, selectedCurrency)
                    }
                },
                enabled = (VeNumberFormat.parseFlexibleDouble(amountStr) ?: 0.0) > 0.0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Emerald,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Guardar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (currentBudget != null) {
                    TextButton(onClick = onClear) {
                        Text("Quitar", color = Color(0xFFEF4444), fontWeight = FontWeight.SemiBold)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancelar", color = textSecondary)
                }
            }
        }
    )
}

@Composable
private fun CartItemEditorDialog(
    isDark: Boolean,
    initialItem: CartItem?,
    usdRate: Double,
    onDismiss: () -> Unit,
    onConfirm: (name: String, amount: Double, isVes: Boolean, quantity: Int) -> Unit
) {
    val isEdit = initialItem != null
    var name by remember(initialItem) { mutableStateOf(initialItem?.name ?: "") }
    var isVes by remember(initialItem) { mutableStateOf(false) }
    var amountStr by remember(initialItem) {
        mutableStateOf(
            if (initialItem != null) VeNumberFormat.toCanonicalFixed(initialItem.unitPriceUsd, 2) else ""
        )
    }
    var qty by remember(initialItem) { mutableStateOf(initialItem?.quantity ?: 1) }

    val dialogBg = if (isDark) Color(0xFF07090D) else Color(0xFFF4F5F3)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val borderCol = if (isDark) Color(0x18FFFFFF) else Color(0x140F172A)
    val modalBorder = if (isDark) {
        Brush.linearGradient(listOf(Color(0x66F59E0B), Color(0x6610B981)))
    } else {
        Brush.linearGradient(listOf(borderCol, borderCol))
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .border(1.2.dp, modalBorder, RoundedCornerShape(26.dp)),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = dialogBg)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEdit) "Editar producto" else "Agregar producto",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = textSecondary)
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del producto") },
                    placeholder = { Text("Ej. Harina PAN") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { raw ->
                        VeNumberFormat.sanitizeEditableInput(raw, amountStr)?.let { amountStr = it }
                    },
                    visualTransformation = VenezuelanNumberVisualTransformation,
                    label = { Text(if (isVes) "Precio unitario (Bs.)" else "Precio unitario ($)") },
                    placeholder = { Text("0,00") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !isVes,
                        onClick = {
                            if (isVes && usdRate > 0.0) {
                                val current = VeNumberFormat.parseFlexibleDouble(amountStr)
                                if (current != null && current > 0) {
                                    amountStr = VeNumberFormat.toCanonicalFixed(current / usdRate, 2)
                                }
                            }
                            isVes = false
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0x2610B981),
                            selectedLabelColor = EmeraldLight
                        ),
                        label = {
                            Text(
                                text = "En Dólares ($)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    )
                    FilterChip(
                        selected = isVes,
                        onClick = {
                            if (!isVes && usdRate > 0.0) {
                                val current = VeNumberFormat.parseFlexibleDouble(amountStr)
                                if (current != null && current > 0) {
                                    amountStr = VeNumberFormat.toCanonicalFixed(current * usdRate, 2)
                                }
                            }
                            isVes = true
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0x2610B981),
                            selectedLabelColor = EmeraldLight
                        ),
                        label = {
                            Text(
                                text = "En Bolívares (Bs.)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isDark) Color(0xFF1B1B21) else Color(0xFFF8FAFC))
                        .border(1.dp, borderCol, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Cantidad",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isDark) Color(0x1F94A3B8) else Color(0x14475569))
                                .clickable { if (qty > 1) qty -= 1 },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Menos", tint = textPrimary, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = "$qty",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary,
                            modifier = Modifier.widthIn(min = 20.dp),
                            textAlign = TextAlign.Center
                        )
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x2610B981))
                                .clickable { qty += 1 },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Más", tint = EmeraldLight, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 46.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, borderCol)
                    ) {
                        Text("Cancelar", fontWeight = FontWeight.SemiBold, color = textPrimary)
                    }
                    Button(
                        onClick = {
                            val value = VeNumberFormat.parseFlexibleDouble(amountStr)
                            if (value != null && value > 0.0) {
                                onConfirm(name, value, isVes, qty)
                            }
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .heightIn(min = 46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.Black)
                    ) {
                        Text(if (isEdit) "Guardar cambios" else "Agregar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// =========================================================================
// =========================================================================
// TAB 3: EXTRAS (HERRAMIENTAS DEL DÍA A DÍA, ACCESOS RÁPIDOS Y WIDGETS)
// =========================================================================
private enum class UtilTool(val title: String, val subtitle: String, val analyticsKey: String) {
    COMPARE("¿Qué me conviene más?", "USDT vs Efectivo/$", "compare_payment"),
    SPLIT("¿Dividimos la cuenta?", "Entre amigos o grupo", "split_bill")
}

private fun formatDec2(value: Double): String = VeNumberFormat.formatMoney(value, decimals = 2)

private fun formatCopAmount(value: Double): String = VeNumberFormat.formatCop(value)

private fun formatSplitCurrencyValue(value: Double, currency: SplitCurrency): String =
    when (currency) {
        SplitCurrency.USD -> "$${formatDec2(value)}"
        SplitCurrency.EUR -> "€${formatDec2(value)}"
        SplitCurrency.VES -> "Bs. ${formatDec2(value)}"
        SplitCurrency.USDT -> "${formatDec2(value)} USDT"
        SplitCurrency.COP -> "${formatCopAmount(value)} COP"
    }

private fun sharePlainText(context: Context, title: String, body: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, body)
    }
    context.startActivity(Intent.createChooser(sendIntent, title))
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun MarketTab(
    isDark: Boolean,
    isUltraUser: Boolean,
    isAdFreePassActive: Boolean = false,
    ultraPrice: String,
    uiState: TasaVeUiState,
    snapshots: List<RateSnapshot>,
    isHistoryLoading: Boolean,
    persistentNotifEnabled: Boolean = false,
    bcvTomorrowAlertEnabled: Boolean = false,
    whatsappTipDismissed: Boolean = true,
    onTrackUtilTool: (String) -> Unit = {},
    onRefreshHistory: () -> Unit,
    onTogglePersistentNotif: (Boolean) -> Boolean = { false },
    onToggleBcvTomorrowAlert: (Boolean) -> Boolean = { false },
    onDismissWhatsappTip: () -> Unit = {},
    onOpenPlans: () -> Unit,
    onOpenPlansWithTrigger: ((String) -> Unit)? = null,
    externalSubTab: String? = null
) {
    val context = LocalContext.current
    val textPrimary = if (isDark) Color(0xFFECF0FE) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA7ABB7) else Color(0xFF475569)
    val cardBg = if (isDark) Color(0xFF0F141D) else Color.White
    val borderCol = if (isDark) Color(0xFF2C303A) else Color(0x140F172A)
    val surfaceMuted = if (isDark) Color(0xFF19202B) else Color(0xFFF1F5F9)

    val usdRate = uiState.usdBcv?.rate ?: 0.0
    val eurRate = uiState.eurBcv?.rate?.takeIf { it > 0.0 } ?: usdRate
    val usdtRate = uiState.usdtParalelo?.rate ?: 0.0
    val copPerUsd = uiState.copPerUsd.takeIf { it > 0.0 } ?: 4320.0
    val spreadUsdtVsBcv = UltraMath.calculateSpreadPercent(usdtRate, usdRate)

    var selectedTool by remember { mutableStateOf<UtilTool?>(null) }
    var pendingNotifAction by remember { mutableStateOf<String?>(null) }

    val persistentNotifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            when (pendingNotifAction) {
                "bcv_alert" -> {
                    if (onToggleBcvTomorrowAlert(true)) {
                        Toast.makeText(context, "Alerta de nueva tasa BCV activada", Toast.LENGTH_SHORT).show()
                    }
                }
                else -> {
                    if (onTogglePersistentNotif(true)) {
                        Toast.makeText(context, "Notificación flotante activada", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        } else {
            Toast.makeText(context, "Permiso de notificaciones denegado", Toast.LENGTH_SHORT).show()
        }
        pendingNotifAction = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        if (selectedTool != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                TopBannerAd(isDark = isDark, isUltraUser = isUltraUser, isAdFreePassActive = isAdFreePassActive)
            // Dual-Glow Horizon Back Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(cardBg)
                        .border(1.dp, borderCol, CircleShape)
                        .tactileClickable { selectedTool = null },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver a Extras",
                        tint = textPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedTool!!.title,
                        fontFamily = PlusJakartaSans,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.4).sp,
                        color = textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Herramienta · Extras",
                        fontFamily = InterFont,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = textSecondary
                    )
                }
                if (selectedTool == UtilTool.COMPARE && usdRate > 0.0 && usdtRate > 0.0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0x22F59E0B))
                            .border(1.dp, Color(0x4DF59E0B), RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "Dif. ${if (spreadUsdtVsBcv >= 0) "+" else ""}${formatDec2(spreadUsdtVsBcv)}%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AmberUltra
                        )
                    }
                }
            }

            when (selectedTool!!) {
                UtilTool.COMPARE -> {
                    var priceText by remember { mutableStateOf("100") }
                    var discountText by remember { mutableStateOf("0") }
                    var isFixedUsdDiscount by remember { mutableStateOf(false) }

                    val price = VeNumberFormat.parseFlexibleDouble(priceText) ?: 0.0
                    val discountVal = VeNumberFormat.parseFlexibleDouble(discountText) ?: 0.0
                    val res = UltraMath.calculatePaymentComparison(
                        priceUsd = price,
                        bcvRate = usdRate,
                        usdtRate = usdtRate,
                        cashDiscountPercent = if (isFixedUsdDiscount) 0.0 else discountVal,
                        cashDiscountFixedUsd = if (isFixedUsdDiscount) discountVal else 0.0
                    )

                    // Card 1: Clean Inputs Card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(cardBg)
                            .border(1.dp, borderCol, RoundedCornerShape(22.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { raw ->
                                VeNumberFormat.sanitizeEditableInput(raw, priceText)?.let { priceText = it }
                            },
                            visualTransformation = VenezuelanNumberVisualTransformation,
                            label = { Text("Monto ($)") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Descuento en efectivo / Zelle",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textSecondary
                                )
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(surfaceMuted)
                                        .border(1.dp, borderCol, RoundedCornerShape(10.dp))
                                        .padding(2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    listOf(false to "%", true to "$").forEach { (isFixed, lbl) ->
                                        val active = isFixedUsdDiscount == isFixed
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (active) Emerald else Color.Transparent)
                                                .clickable { isFixedUsdDiscount = isFixed }
                                                .padding(horizontal = 12.dp, vertical = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = lbl,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (active) Color.Black else textSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            val presets = if (isFixedUsdDiscount) {
                                listOf("0" to "Sin desc.", "5" to "-\$5", "10" to "-\$10", "20" to "-\$20")
                            } else {
                                listOf("0" to "Sin desc.", "5" to "-5%", "10" to "-10%", "15" to "-15%")
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                presets.forEach { (valStr, labelStr) ->
                                    val active = discountText.trim() == valStr
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (active) Color(0x2610B981) else surfaceMuted)
                                            .border(
                                                1.dp,
                                                if (active) Emerald else borderCol,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable { discountText = valStr }
                                            .padding(vertical = 9.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = labelStr,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (active) EmeraldLight else textPrimary
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = discountText,
                                onValueChange = { raw ->
                                    VeNumberFormat.sanitizeEditableInput(raw, discountText, maxIntDigits = 10)?.let {
                                        discountText = it
                                    }
                                },
                                visualTransformation = VenezuelanNumberVisualTransformation,
                                label = {
                                    Text(
                                        if (isFixedUsdDiscount) "Otro descuento en $"
                                        else "Otro descuento en %"
                                    )
                                },
                                placeholder = {
                                    Text(if (isFixedUsdDiscount) "Ej: 8,50" else "Ej: 7,5")
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Card 2: Dedicated Verdict & Side-by-Side Comparison Card
                    val winnerColor = if (res.recommendUsdt) EmeraldLight else BlueEuro
                    val winnerBorder = if (res.recommendUsdt) Color(0x5510B981) else Color(0x5560A5FA)
                    val savingsAmount = if (res.recommendUsdt) res.usdtSavingsVsCashUsd else res.cashSavingsVsUsdtUsd
                    val discountDesc = when {
                        discountVal <= 0.0 -> "Directo en divisas"
                        isFixedUsdDiscount -> "Con -$${formatDec2(res.cashDiscountUsd)} desc."
                        else -> "Con -${formatDec2(res.cashDiscountPercent).removeSuffix(",00")}% desc."
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(cardBg)
                            .border(1.dp, winnerBorder, RoundedCornerShape(22.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = "MEJOR OPCIÓN",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = winnerColor,
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    text = if (res.recommendUsdt) "Cambiar USDT a Bs." else "Efectivo \$ / Zelle",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = textPrimary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(winnerColor.copy(alpha = 0.16f))
                                    .padding(horizontal = 11.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Ahorras $${formatDec2(savingsAmount)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = winnerColor
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (res.recommendUsdt) Color(0x1810B981) else surfaceMuted)
                                    .border(1.5.dp, if (res.recommendUsdt) Emerald else borderCol, RoundedCornerShape(16.dp))
                                    .padding(13.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (res.recommendUsdt) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = EmeraldLight,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = "Cambiando USDT",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (res.recommendUsdt) EmeraldLight else textSecondary
                                    )
                                }
                                Text(
                                    text = "${formatDec2(res.usdtNeededToCoverBs)} USDT",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Bs. ${formatDec2(res.bsAmount)}",
                                    fontSize = 11.sp,
                                    color = textSecondary
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (!res.recommendUsdt) Color(0x1860A5FA) else surfaceMuted)
                                    .border(1.5.dp, if (!res.recommendUsdt) BlueEuro else borderCol, RoundedCornerShape(16.dp))
                                    .padding(13.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (!res.recommendUsdt) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = BlueEuro,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = "Efectivo \$ / Zelle",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (!res.recommendUsdt) BlueEuro else textSecondary
                                    )
                                }
                                Text(
                                    text = "$${formatDec2(res.cashOrZelleEffectiveUsd)}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = discountDesc,
                                    fontSize = 11.sp,
                                    color = textSecondary
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val rec = if (res.recommendUsdt) {
                                "Conviene cambiar ${formatDec2(res.usdtNeededToCoverBs)} USDT (ahorro $${formatDec2(res.usdtSavingsVsCashUsd)})"
                            } else {
                                "Conviene usar $${formatDec2(res.cashOrZelleEffectiveUsd)} directo (ahorro $${formatDec2(res.cashSavingsVsUsdtUsd)})"
                            }
                            val discNote = if (res.cashDiscountUsd > 0.0) {
                                " (desc. -$${formatDec2(res.cashDiscountUsd)} / -${formatDec2(res.cashDiscountPercent).removeSuffix(",00")}%)"
                            } else ""
                            sharePlainText(
                                context,
                                "Compartir comparación",
                                "¿Qué me conviene más para $${formatDec2(res.priceUsd)}?\n• Cambiando USDT: ${formatDec2(res.usdtNeededToCoverBs)} USDT (Bs. ${formatDec2(res.bsAmount)})\n• Efectivo/Zelle: $${formatDec2(res.cashOrZelleEffectiveUsd)}$discNote\n$rec"
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.Black)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Compartir resultado", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                UtilTool.SPLIT -> {
                    var selectedCurrency by remember { mutableStateOf(SplitCurrency.USD) }
                    var totalBillText by remember { mutableStateOf("60") }
                    var people by remember { mutableIntStateOf(4) }

                    val billTotal = VeNumberFormat.parseFlexibleDouble(totalBillText) ?: 0.0
                    val splitRes = UltraMath.calculateSplitBillMultiCurrency(
                        totalAmount = billTotal,
                        currency = selectedCurrency,
                        peopleCount = people,
                        usdRate = usdRate,
                        eurRate = eurRate,
                        usdtRate = usdtRate,
                        copPerUsd = copPerUsd
                    )

                    val perPersonPrimary = if (selectedCurrency == SplitCurrency.VES) {
                        "Bs. ${formatDec2(splitRes.perPersonBs)}"
                    } else {
                        formatSplitCurrencyValue(splitRes.perPersonInCurrency, selectedCurrency)
                    }
                    val perPersonConversion = if (selectedCurrency == SplitCurrency.VES) {
                        "$${formatDec2(splitRes.perPersonUsd)}"
                    } else {
                        "Bs. ${formatDec2(splitRes.perPersonBs)}"
                    }
                    val totalPrimary = if (selectedCurrency == SplitCurrency.VES) {
                        "Bs. ${formatDec2(splitRes.totalBs)}"
                    } else {
                        formatSplitCurrencyValue(splitRes.totalInCurrency, selectedCurrency)
                    }
                    val totalConversion = if (selectedCurrency == SplitCurrency.VES) {
                        "$${formatDec2(splitRes.totalUsd)}"
                    } else {
                        "Bs. ${formatDec2(splitRes.totalBs)}"
                    }

                    // Card 1: Clean Inputs Card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(cardBg)
                            .border(1.dp, borderCol, RoundedCornerShape(22.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "MONEDA",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = textSecondary,
                                letterSpacing = 0.8.sp
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SplitCurrency.entries.forEach { cur ->
                                    val active = selectedCurrency == cur
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (active) Color(0x2610B981) else surfaceMuted)
                                            .border(
                                                1.dp,
                                                if (active) Emerald else borderCol,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable { selectedCurrency = cur }
                                            .padding(vertical = 9.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = cur.chipLabel,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (active) EmeraldLight else textPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = totalBillText,
                            onValueChange = { raw ->
                                VeNumberFormat.sanitizeEditableInput(raw, totalBillText)?.let { totalBillText = it }
                            },
                            visualTransformation = VenezuelanNumberVisualTransformation,
                            label = { Text(selectedCurrency.inputLabel) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Personas", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(surfaceMuted)
                                            .border(1.dp, borderCol, CircleShape)
                                            .clickable { if (people > 2) people-- },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Menos", tint = textPrimary, modifier = Modifier.size(16.dp))
                                    }
                                    Text(
                                        text = "$people",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = textPrimary,
                                        modifier = Modifier.widthIn(min = 24.dp),
                                        textAlign = TextAlign.Center
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x2610B981))
                                            .border(1.dp, Color(0x5510B981), CircleShape)
                                            .clickable { if (people < 30) people++ },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Más", tint = EmeraldLight, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(2, 3, 4, 6, 8).forEach { cnt ->
                                    val active = people == cnt
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (active) Color(0x2610B981) else surfaceMuted)
                                            .border(1.dp, if (active) Emerald else borderCol, RoundedCornerShape(12.dp))
                                            .clickable { people = cnt }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("$cnt", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (active) EmeraldLight else textPrimary)
                                    }
                                }
                            }
                        }
                    }

                    // Card 2: Focused Per-Person Result (Selected Currency + Single Conversion only)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0x1610B981))
                            .border(1.dp, Color(0x4D10B981), RoundedCornerShape(22.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "POR PERSONA (${splitRes.peopleCount} PERS. • ${selectedCurrency.code})",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldLight,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = perPersonPrimary,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = perPersonConversion,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldLight
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 6.dp),
                            color = Color(0x2E10B981)
                        )
                        Text(
                            text = "Cuenta total: $totalPrimary  •  $totalConversion",
                            fontSize = 12.sp,
                            color = textSecondary
                        )
                    }

                    Button(
                        onClick = {
                            val rateSubtitle = when (selectedCurrency) {
                                SplitCurrency.USD, SplitCurrency.VES -> "Tasa $: Bs. ${VeNumberFormat.formatRate(usdRate, 4)}"
                                SplitCurrency.EUR -> "Tasa €: Bs. ${VeNumberFormat.formatRate(eurRate, 4)}"
                                SplitCurrency.USDT -> "Tasa USDT: Bs. ${VeNumberFormat.formatRate(usdtRate, 2)}"
                                SplitCurrency.COP -> "1 $ = ${formatCopAmount(copPerUsd)} COP"
                            }
                            ShareCardGenerator.shareSplitBillCard(
                                context = context,
                                isDark = isDark,
                                peopleCount = splitRes.peopleCount,
                                currencyCode = selectedCurrency.code,
                                perPersonPrimary = perPersonPrimary,
                                perPersonConversion = perPersonConversion,
                                totalPrimary = totalPrimary,
                                totalConversion = totalConversion,
                                rateSubtitle = rateSubtitle
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color(0xFF041C14))
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Compartir imagen", fontFamily = PlusJakartaSans, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
                    }
                }
            }
            }
        } else {
            // ═══ EXTRAS & MERCADO 2.0 DUAL-GLOW HORIZON HEADER + 7D SPARKLINE ═══
            val sparkPoints = remember(snapshots, usdRate) {
                val real = snapshots.takeLast(7).map { it.usdBcv }.filter { it > 0.0 }
                when {
                    real.size >= 2 -> real
                    usdRate > 0.0 -> listOf(
                        usdRate * 0.988,
                        usdRate * 0.991,
                        usdRate * 0.990,
                        usdRate * 0.995,
                        usdRate * 0.997,
                        usdRate * 0.999,
                        usdRate
                    )
                    else -> listOf(1.0, 1.01, 1.02)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 6.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TopBannerAd(isDark = isDark, isUltraUser = isUltraUser, isAdFreePassActive = isAdFreePassActive)

                // Stitch Elevated 7-Day BCV Sparkline Card (#0F141D, 24.dp, #2C303A border)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(cardBg)
                        .border(1.dp, borderCol, RoundedCornerShape(24.dp))
                        .clickable { onRefreshHistory() }
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Dólar BCV · 7 días",
                                fontFamily = InterFont,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textSecondary
                            )
                            Text(
                                text = "Bs. ${formatDec2(usdRate)}",
                                fontFamily = PlusJakartaSans,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-0.5).sp,
                                color = textPrimary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (isDark) Color(0xFF003824) else Color(0x1F10B981))
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "Brecha ${if (spreadUsdtVsBcv >= 0) "+" else ""}${formatDec2(spreadUsdtVsBcv)}%",
                                fontFamily = InterFont,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFF6FFBBE) else Color(0xFF047857)
                            )
                        }
                    }

                    // 7-day Emerald Trend Sparkline Canvas (Stitch 72.dp height)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .drawWithCache {
                                val minV = sparkPoints.minOrNull() ?: 0.0
                                val maxV = sparkPoints.maxOrNull() ?: 1.0
                                val range = (maxV - minV).takeIf { it > 0.0001 } ?: 1.0
                                val stepX = if (sparkPoints.size > 1) size.width / (sparkPoints.size - 1) else size.width
                                val pts = sparkPoints.mapIndexed { idx, v ->
                                    val x = idx * stepX
                                    val norm = ((v - minV) / range).toFloat()
                                    val y = size.height - (norm * (size.height * 0.78f)) - (size.height * 0.11f)
                                    Offset(x, y)
                                }
                                val linePath = Path().apply {
                                    pts.forEachIndexed { idx, p ->
                                        if (idx == 0) moveTo(p.x, p.y)
                                        else {
                                            val prev = pts[idx - 1]
                                            val midX = (prev.x + p.x) / 2f
                                            cubicTo(midX, prev.y, midX, p.y, p.x, p.y)
                                        }
                                    }
                                }
                                val fillPath = Path().apply {
                                    addPath(linePath)
                                    pts.lastOrNull()?.let { lineTo(it.x, size.height) }
                                    pts.firstOrNull()?.let { lineTo(it.x, size.height) }
                                    close()
                                }
                                onDrawBehind {
                                    drawPath(
                                        path = fillPath,
                                        brush = Brush.verticalGradient(
                                            colors = listOf(Color(0x4710B981), Color(0x0010B981))
                                        )
                                    )
                                    drawPath(
                                        path = linePath,
                                        color = Color(0xFF10B981),
                                        style = Stroke(
                                            width = 2.6.dp.toPx(),
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round
                                        )
                                    )
                                    pts.lastOrNull()?.let { last ->
                                        drawCircle(color = Color(0x4D10B981), radius = 7.dp.toPx(), center = last)
                                        drawCircle(color = Color(0xFF10B981), radius = 4.dp.toPx(), center = last)
                                    }
                                }
                            }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("EUR ${formatDec2(eurRate)}", fontFamily = InterFont, fontSize = 11.5.sp, color = BlueEuro, fontWeight = FontWeight.Medium)
                        Text("USDT ${formatDec2(usdtRate)}", fontFamily = InterFont, fontSize = 11.5.sp, color = AmberUltra, fontWeight = FontWeight.Medium)
                        Text("Hoy ${formatDec2(usdRate)}", fontFamily = InterFont, fontSize = 11.5.sp, color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                    }
                }
            }

            // ═══ EXTRAS 2.0 DUAL-GLOW HORIZON BODY (2x2 BENTO + ACCESS) ═══
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

            // 2. HERRAMIENTAS — Dual-Glow Horizon 2×2 Bento Grid
            val receiptPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { pickedUri ->
                if (pickedUri != null) {
                    val readIntent = Intent(context, com.julcer26.tasave.quick.QuickCalcActivity::class.java).apply {
                        action = Intent.ACTION_SEND
                        type = "image/*"
                        putExtra(Intent.EXTRA_STREAM, pickedUri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    runCatching { context.startActivity(readIntent) }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "HERRAMIENTAS",
                    fontFamily = InterFont,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldLight,
                    letterSpacing = 0.9.sp,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Tile 1: Comparar Pagos (Stitch 1:1 — 03_extras.png)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .glassCard(isDark = isDark, shape = RoundedCornerShape(22.dp))
                            .tactileClickable {
                                selectedTool = UtilTool.COMPARE
                                onTrackUtilTool(UtilTool.COMPARE.analyticsKey)
                            }
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.CompareArrows,
                                contentDescription = UtilTool.COMPARE.title,
                                tint = EmeraldLight,
                                modifier = Modifier.size(24.dp)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Comparar Pagos",
                                fontFamily = PlusJakartaSans,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Efectivo vs Pago Móvil",
                                fontFamily = InterFont,
                                fontSize = 11.sp,
                                color = textSecondary,
                                lineHeight = 14.5.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Tile 2: Dividir Cuenta (Stitch 1:1 — 03_extras.png)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .glassCard(isDark = isDark, shape = RoundedCornerShape(22.dp))
                            .tactileClickable {
                                selectedTool = UtilTool.SPLIT
                                onTrackUtilTool(UtilTool.SPLIT.analyticsKey)
                            }
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Group,
                                contentDescription = UtilTool.SPLIT.title,
                                tint = BlueEuro,
                                modifier = Modifier.size(24.dp)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Dividir Cuenta",
                                fontFamily = PlusJakartaSans,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Entre amigos al instante",
                                fontFamily = InterFont,
                                fontSize = 11.sp,
                                color = textSecondary,
                                lineHeight = 14.5.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Tile 3: Lector Pago Móvil (OCR) (Stitch 1:1 — 03_extras.png)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .glassCard(isDark = isDark, shape = RoundedCornerShape(22.dp))
                            .tactileClickable {
                                if (!isUltraUser) {
                                    Toast.makeText(
                                        context,
                                        "El Lector de Pago Móvil es exclusivo de Tasa VE Ultra.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    (onOpenPlansWithTrigger?.invoke("receipt_ocr_lock") ?: onOpenPlans())
                                } else {
                                    onTrackUtilTool("receipt_ocr")
                                    receiptPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            }
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                contentDescription = "Lector Pago Móvil",
                                tint = AmberUltra,
                                modifier = Modifier.size(24.dp)
                            )
                            if (!isUltraUser) {
                                Box(
                                    modifier = Modifier
                                        .glassBtn3dAmber(isDark = isDark)
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "ULTRA",
                                        fontFamily = InterFont,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = AmberUltra
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Lector Pago Móvil",
                                fontFamily = PlusJakartaSans,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Extrae datos por OCR",
                                fontFamily = InterFont,
                                fontSize = 11.sp,
                                color = textSecondary,
                                lineHeight = 14.5.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Tile 4: Notificación Flotante (Stitch 1:1 — 03_extras.png)
                    val notifActive = isUltraUser && persistentNotifEnabled
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .glassCard(isDark = isDark, shape = RoundedCornerShape(22.dp))
                            .tactileClickable {
                                val enable = !persistentNotifEnabled
                                if (!isUltraUser) {
                                    Toast.makeText(
                                        context,
                                        "La notificación flotante es exclusiva de Tasa VE Ultra.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    (onOpenPlansWithTrigger?.invoke("notif_lock") ?: onOpenPlans())
                                } else if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                                    PackageManager.PERMISSION_GRANTED
                                ) {
                                    pendingNotifAction = "persistent"
                                    persistentNotifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    val ok = onTogglePersistentNotif(enable)
                                    if (ok) {
                                        Toast.makeText(
                                            context,
                                            if (enable) "Notificación flotante activada" else "Notificación flotante desactivada",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = "Notificación flotante",
                                tint = if (notifActive) EmeraldLight else AmberUltra,
                                modifier = Modifier.size(24.dp)
                            )
                            if (notifActive) {
                                Box(
                                    modifier = Modifier
                                        .glassBtn3dEmerald(isDark = isDark)
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "ACTIVA",
                                        fontFamily = InterFont,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (isDark) GlassTokens.EmeraldGlowText else Color.White
                                    )
                                }
                            } else if (!isUltraUser) {
                                Box(
                                    modifier = Modifier
                                        .glassBtn3dAmber(isDark = isDark)
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "ULTRA",
                                        fontFamily = InterFont,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = AmberUltra
                                    )
                                }
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Notif. Flotante",
                                fontFamily = PlusJakartaSans,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Tasa en vivo siempre visible",
                                fontFamily = InterFont,
                                fontSize = 11.sp,
                                color = textSecondary,
                                lineHeight = 14.5.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 3. ALERTAS — Aviso BCV Mañana (Grouped Clean Satin Card)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "ALERTAS",
                    fontFamily = InterFont,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldLight,
                    letterSpacing = 0.9.sp,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )

                // Alerta local: Nueva tasa BCV mañana publicada (clean uncircled icon, concise copy)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassCard(isDark = isDark, shape = RoundedCornerShape(22.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = EmeraldLight,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Aviso BCV",
                                fontFamily = PlusJakartaSans,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (!isUltraUser) {
                                Box(
                                    modifier = Modifier
                                        .glassBtn3dAmber(isDark = isDark)
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "ULTRA",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = AmberUltra,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Notificación al publicar la tasa de mañana",
                            fontSize = 11.5.sp,
                            color = textSecondary,
                            lineHeight = 15.sp
                        )
                    }
                    Switch(
                        checked = isUltraUser && bcvTomorrowAlertEnabled,
                        onCheckedChange = { enable ->
                            if (!isUltraUser) {
                                Toast.makeText(
                                    context,
                                    "El aviso de nueva tasa BCV es exclusivo de Tasa VE Ultra.",
                                    Toast.LENGTH_SHORT
                                ).show()
                                (onOpenPlansWithTrigger?.invoke("bcv_alert_lock") ?: onOpenPlans())
                            } else if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                                PackageManager.PERMISSION_GRANTED
                            ) {
                                pendingNotifAction = "bcv_alert"
                                persistentNotifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                val ok = onToggleBcvTomorrowAlert(enable)
                                if (ok) {
                                    Toast.makeText(
                                        context,
                                        if (enable) "Aviso de nueva tasa BCV activado" else "Aviso de nueva tasa BCV desactivado",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AmberUltra,
                            checkedTrackColor = Color(0x4DF59E0B)
                        )
                    )
                }

                // Tip contextual descartable: Compartir desde WhatsApp -> Tasa VE
                if (!whatsappTipDismissed) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isDark) Color(0x1710B981) else Color(0x1210B981))
                            .border(1.dp, Color(0x3810B981), RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TipsAndUpdates,
                            contentDescription = null,
                            tint = EmeraldLight,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Tip: selecciona cualquier precio en WhatsApp → Compartir → Tasa VE para convertir sin salir del chat.",
                            fontSize = 11.sp,
                            color = textPrimary,
                            lineHeight = 15.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onDismissWhatsappTip,
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Ocultar tip",
                                tint = textSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // 4. WIDGETS DE INICIO — Clean grouped card with inline action pills
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "WIDGETS DE INICIO",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldLight,
                    letterSpacing = 0.9.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(cardBg)
                        .border(1.dp, borderCol, RoundedCornerShape(20.dp))
                ) {
                    // Row 1: Widget Tasas del Día (Gratis)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(Emerald.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = EmeraldLight,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Tasas del Día",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Text(
                                text = "$, € y USDT en tu pantalla · Gratis",
                                fontSize = 11.5.sp,
                                color = textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                TasaVeRatesWidgetProvider.updateAllWidgets(context)
                                com.julcer26.tasave.analytics.AnalyticsTracker.logWidgetPinned(context, "free_rates")
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    val manager = AppWidgetManager.getInstance(context)
                                    val provider = ComponentName(context, TasaVeRatesWidgetProvider::class.java)
                                    if (manager.isRequestPinAppWidgetSupported) {
                                        manager.requestPinAppWidget(provider, null, null)
                                    } else {
                                        Toast.makeText(context, "Agrégalo desde Widgets → Tasa VE • Tasas del Día.", Toast.LENGTH_LONG).show()
                                    }
                                } else {
                                    Toast.makeText(context, "Mantén presionada tu pantalla de inicio → Widgets → Tasa VE.", Toast.LENGTH_LONG).show()
                                }
                            },
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, Color(0x4D10B981)),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text(
                                text = "Fijar",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldLight
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        color = borderCol
                    )

                    // Row 2: Widget Calculadora y Perfiles (Ultra)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(AmberUltra.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Widgets,
                                contentDescription = null,
                                tint = AmberUltra,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Calculadora y Perfiles",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0x26F59E0B))
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "ULTRA",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = AmberUltra
                                    )
                                }
                            }
                            Text(
                                text = "Convierte y copia desde tu inicio",
                                fontSize = 11.5.sp,
                                color = textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (isUltraUser) {
                            Button(
                                onClick = {
                                    TasaVeRatesWidgetProvider.updateAllWidgets(context)
                                    com.julcer26.tasave.analytics.AnalyticsTracker.logWidgetPinned(context, "ultra_calc")
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        val manager = AppWidgetManager.getInstance(context)
                                        val provider = ComponentName(context, TasaVeUltraWidgetProvider::class.java)
                                        if (manager.isRequestPinAppWidgetSupported) {
                                            manager.requestPinAppWidget(provider, null, null)
                                        } else {
                                            Toast.makeText(context, "Agrégalo desde Widgets → Tasa VE Ultra • Calculadora y Perfiles.", Toast.LENGTH_LONG).show()
                                        }
                                    } else {
                                        Toast.makeText(context, "Mantén presionada tu pantalla de inicio → Widgets → Tasa VE Ultra.", Toast.LENGTH_LONG).show()
                                    }
                                },
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.Black),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Fijar", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        } else {
                            Button(
                                onClick = { (onOpenPlansWithTrigger?.invoke("widget_lock") ?: onOpenPlans()) },
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AmberUltra, contentColor = Color.Black),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Ultra", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

// =========================================================================
// TAB 4: PAGOS (PAGO MIXTO, MÚLTIPLES MÉTODOS, TARJETA PNG Y WHATSAPP)
// =========================================================================
@Composable
fun CheckoutTab(
    isDark: Boolean,
    isUltraUser: Boolean,
    isAdFreePassActive: Boolean = false,
    ultraPrice: String,
    uiState: TasaVeUiState,
    effectiveUsdBcv: RateInfo? = uiState.usdBcv,
    effectiveEurBcv: RateInfo? = uiState.eurBcv,
    cartTotalUsd: Double = 0.0,
    paymentProfiles: List<PaymentMethodProfile>,
    selectedProfileId: Long?,
    onSelectProfile: (Long?) -> Unit,
    onSaveProfile: (PaymentMethodProfile) -> Boolean,
    onDeleteProfile: (Long) -> Unit,
    customBrandName: String = "",
    customBrandLogoRevision: Long = 0L,
    onSaveCustomBrandName: (String) -> Unit = {},
    onImportCustomBrandLogo: (Uri) -> Boolean = { false },
    onRemoveCustomBrandLogo: () -> Unit = {},
    todaySales: List<DailySaleRecord> = emptyList(),
    onRecordSale: (amountVes: Double, amountUsd: Double, summary: String, itemsCount: Int, profileLabel: String) -> Unit = { _, _, _, _, _ -> },
    onDeleteSale: (Long) -> Unit = {},
    onClearTodaySales: () -> Unit = {},
    onOpenPlans: () -> Unit,
    onOpenPlansWithTrigger: ((String) -> Unit)? = null,
    externalSubTab: String? = null
) {
    val context = LocalContext.current
    val textPrimary = if (isDark) Color(0xFFECF0FE) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA7ABB7) else Color(0xFF475569)
    val cardBg = if (isDark) Color(0xFF0F141D) else Color.White
    val borderCol = if (isDark) Color(0xFF2C303A) else Color(0x140F172A)

    var selectedRateKey by remember { mutableStateOf("USD_BCV") }
    var totalUsdStr by remember { mutableStateOf("") }
    var deposits by remember { mutableStateOf<List<PaymentDeposit>>(emptyList()) }
    var nextDepositId by remember { mutableStateOf(1L) }

    var editingProfile by remember { mutableStateOf<PaymentMethodProfile?>(null) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showBrandDialog by remember { mutableStateOf(false) }

    val customLogoFile = remember(customBrandLogoRevision, isUltraUser) {
        if (isUltraUser) ShareCardGenerator.getCustomBrandLogoFile(context) else null
    }
    val customLogoPreviewBitmap = remember(customLogoFile?.absolutePath, customBrandLogoRevision) {
        runCatching {
            customLogoFile?.let { BitmapFactory.decodeFile(it.absolutePath)?.asImageBitmap() }
        }.getOrNull()
    }

    val selectedProfile = remember(paymentProfiles, selectedProfileId) {
        paymentProfiles.firstOrNull { it.id == selectedProfileId }
    }
    var saleBasketItems by remember { mutableStateOf<List<CartItem>>(emptyList()) }
    var nextSaleItemId by remember { mutableStateOf(1L) }
    var showAddSaleItemDialog by remember { mutableStateOf(false) }
    var showSalesLogDialog by remember { mutableStateOf(false) }

    val activeRate = when (selectedRateKey) {
        "EUR_BCV" -> effectiveEurBcv?.rate ?: 1.0
        "USDT" -> uiState.usdtParalelo?.rate ?: 1.0
        else -> effectiveUsdBcv?.rate ?: 1.0
    }
    val rateLabel = when (selectedRateKey) {
        "EUR_BCV" -> "Euro BCV"
        "USDT" -> "USDT"
        else -> "Dólar BCV"
    }
    val rateDecimals = if (selectedRateKey == "USDT") 2 else 4

    val saleBasketTotalUsd = remember(saleBasketItems) {
        saleBasketItems.sumOf { it.unitPriceUsd * it.quantity }
    }
    val totalUsd = if (saleBasketItems.isNotEmpty()) {
        saleBasketTotalUsd
    } else {
        VeNumberFormat.parseFlexibleDouble(totalUsdStr) ?: 0.0
    }
    val usdBcvRate = effectiveUsdBcv?.rate?.takeIf { it > 0.0 } ?: activeRate
    val eurBcvRate = effectiveEurBcv?.rate?.takeIf { it > 0.0 } ?: activeRate
    val usdtRate = uiState.usdtParalelo?.rate?.takeIf { it > 0.0 } ?: activeRate
    val copPerUsd = uiState.copPerUsd.takeIf { it > 0.0 } ?: 4320.0

    val parsedDeposits = remember(deposits) {
        deposits.mapNotNull { dep ->
            val v = VeNumberFormat.parseFlexibleDouble(dep.amountStr) ?: 0.0
            if (v > 0.0) dep.currency to v else null
        }
    }

    val paidSummaryText = remember(parsedDeposits) {
        parsedDeposits.joinToString(" + ") { (currency, amount) ->
            when (currency) {
                PaymentDepositCurrency.USD -> "$${VeNumberFormat.formatMoney(amount)}"
                PaymentDepositCurrency.VES -> "Bs. ${VeNumberFormat.formatMoney(amount)}"
                PaymentDepositCurrency.EUR -> "€${VeNumberFormat.formatMoney(amount)}"
                PaymentDepositCurrency.USDT -> "${VeNumberFormat.formatMoney(amount)} USDT"
                PaymentDepositCurrency.COP -> "${VeNumberFormat.formatCop(amount)} COP"
            }
        }
    }

    val result = remember(totalUsd, parsedDeposits, activeRate, usdBcvRate, eurBcvRate, usdtRate, copPerUsd) {
        UltraMath.calculateMixedPaymentMultiCurrency(
            totalUsd = totalUsd,
            deposits = parsedDeposits,
            checkoutRate = activeRate,
            usdBcvRate = usdBcvRate,
            eurBcvRate = eurBcvRate,
            usdtRate = usdtRate,
            copPerUsd = copPerUsd
        )
    }

    val shareSummaryText = remember(saleBasketItems, result, paidSummaryText, rateLabel, rateDecimals, activeRate, selectedProfile, isUltraUser, customBrandName) {
        buildString {
            if (result.totalUsd > 0.005 || saleBasketItems.isNotEmpty()) {
                val brandHeader = if (isUltraUser && customBrandName.isNotBlank()) customBrandName.trim() else "Tasa VE"
                appendLine("*$brandHeader • ${if (saleBasketItems.isNotEmpty()) "Detalle de Venta" else "Instrucciones de Pago"}*")
                if (saleBasketItems.isNotEmpty()) {
                    saleBasketItems.forEach { item ->
                        val lineUsd = item.unitPriceUsd * item.quantity
                        appendLine("• ${item.quantity}× ${item.name}: $${VeNumberFormat.formatMoney(lineUsd)}")
                    }
                    appendLine()
                }
                appendLine("Total: $${VeNumberFormat.formatMoney(result.totalUsd)} • Bs. ${VeNumberFormat.formatMoney(result.totalVes)}")
                appendLine("Tasa ($rateLabel): Bs. ${VeNumberFormat.formatRate(activeRate, rateDecimals)}")
                if (paidSummaryText.isNotBlank()) {
                    appendLine("Abonado: $paidSummaryText")
                }
                if (result.remainingUsd > 0.005) {
                    appendLine("Por pagar: $${VeNumberFormat.formatMoney(result.remainingUsd)} / Bs. ${VeNumberFormat.formatMoney(result.remainingVes)}")
                } else if (result.changeUsd > 0.005) {
                    appendLine("Vuelto: $${VeNumberFormat.formatMoney(result.changeUsd)} / Bs. ${VeNumberFormat.formatMoney(result.changeVes)}")
                } else {
                    appendLine("Estado: Pagado completo ✅")
                }
            }
            selectedProfile?.let { profile ->
                if (result.totalUsd > 0.005) appendLine()
                val aliasSuffix = if (profile.alias.isNotBlank()) " (${profile.alias})" else ""
                when (profile.type) {
                    PaymentMethodType.PAGO_MOVIL -> {
                        appendLine("*Pago Móvil$aliasSuffix*")
                        appendLine("Banco: ${profile.formattedBank()}")
                        if (profile.docNumber.isNotBlank()) appendLine("CI/RIF: ${profile.formattedDoc()}")
                        if (profile.phoneNumber.isNotBlank()) appendLine("Teléfono: ${profile.formattedPhone()}")
                    }
                    PaymentMethodType.BANK_ACCOUNT -> {
                        appendLine("*Cuenta Bancaria$aliasSuffix*")
                        appendLine("Banco: ${profile.formattedBank()}")
                        if (profile.accountNumber.isNotBlank()) appendLine("Cuenta: ${profile.accountNumber}")
                        if (profile.docNumber.isNotBlank()) appendLine("CI/RIF: ${profile.formattedDoc()}")
                        if (profile.accountHolder.isNotBlank()) appendLine("Titular: ${profile.accountHolder}")
                    }
                    PaymentMethodType.ZELLE -> {
                        appendLine("*Datos Zelle$aliasSuffix*")
                        if (profile.digitalIdentifier.isNotBlank()) appendLine("Correo / Tel: ${profile.digitalIdentifier}")
                        if (profile.accountHolder.isNotBlank()) appendLine("Titular: ${profile.accountHolder}")
                    }
                    PaymentMethodType.BINANCE -> {
                        appendLine("*Binance Pay$aliasSuffix*")
                        if (profile.digitalIdentifier.isNotBlank()) appendLine("Pay ID / Correo: ${profile.digitalIdentifier}")
                        if (profile.accountHolder.isNotBlank()) appendLine("Titular: ${profile.accountHolder}")
                    }
                }
            }
        }.trim()
    }

    var internalSubTab by remember { mutableStateOf("PERFILES") }
    val checkoutSubTab = externalSubTab ?: internalSubTab

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        TopBannerAd(
            isDark = isDark,
            isUltraUser = isUltraUser,
            isAdFreePassActive = isAdFreePassActive
        )
        // ═══ NEGOCIO 2.0 HEADER: Only show frameless total on VENTA or MIXTO (Mis Datos opens directly on Hero Bank Card!) ═══
        if (checkoutSubTab != "PERFILES") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 4.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (saleBasketItems.isNotEmpty()) {
                            "${saleBasketItems.sumOf { it.quantity }} ${if (saleBasketItems.sumOf { it.quantity } == 1) "ítem" else "ítems"}"
                        } else {
                            "Total"
                        },
                        fontFamily = InterFont,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textSecondary
                    )
                }
                Text(
                    text = "$ ${VeNumberFormat.formatMoney(result.totalUsd)}",
                    fontFamily = PlusJakartaSans,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-1.0).sp,
                    color = textPrimary
                )
                Text(
                    text = "Bs. ${VeNumberFormat.formatMoney(result.totalVes)}",
                    fontFamily = PlusJakartaSans,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldLight
                )
                if (result.totalUsd > 0.005 && parsedDeposits.isNotEmpty() && checkoutSubTab == "COBRO") {
                    val statusHint = when {
                        result.changeUsd > 0.005 -> "Vuelto: $${VeNumberFormat.formatMoney(result.changeUsd)} · Bs. ${VeNumberFormat.formatMoney(result.changeVes)}"
                        result.remainingUsd > 0.005 -> "Resta: $${VeNumberFormat.formatMoney(result.remainingUsd)} · Bs. ${VeNumberFormat.formatMoney(result.remainingVes)}"
                        else -> "Cuenta saldada completo ✓"
                    }
                    val isRem = result.remainingUsd > 0.005
                    val hintColor = if (isRem) AmberUltra else EmeraldLight
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .then(
                                if (isRem) Modifier.glassBtn3dAmber(isDark = isDark)
                                else Modifier.glassBtn3dEmerald(isDark = isDark)
                            )
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = statusHint,
                            fontFamily = InterFont,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!isRem && !isDark) Color.White else hintColor
                        )
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.height(6.dp))
        }

        // ═══ COBROS 2.0 DUAL-GLOW HORIZON BODY (FRAMELESS FLOW) ═══
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (externalSubTab == null) {
                ObsidianSegmentedBar(
                    items = listOf(
                        "PERFILES" to "Mis Datos",
                        "COBRO" to "Pago Mixto"
                    ),
                    selectedKey = checkoutSubTab,
                    isDark = isDark,
                    onSelect = { internalSubTab = it }
                )
            }

        val isChange = result.changeUsd > 0.005
        val isPaidExact = result.totalUsd > 0 && result.remainingUsd <= 0.005 && !isChange

        // 1. MIS CUENTAS (Swipeable HorizontalPager of Stitch Hero Bank Cards — no redundant list!)
        if (checkoutSubTab == "PERFILES") {
        val storageHelper = remember(context) { com.julcer26.tasave.data.LocalStorageHelper(context) }
        var hideSensitiveData by remember { mutableStateOf(storageHelper.isHideSensitiveData()) }

        // Compact header bar: "Mis Cuentas (N)" + Eye toggle + "+ Nueva"
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Mis Cuentas (${paymentProfiles.size})",
                    fontFamily = PlusJakartaSans,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
                if (hideSensitiveData) {
                    Text(
                        text = "Datos ocultos",
                        fontFamily = InterFont,
                        fontSize = 11.sp,
                        color = AmberUltra
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .then(
                            if (hideSensitiveData) Modifier.glassBtn3dAmber(isDark = isDark, shape = CircleShape)
                            else Modifier.glassBtn3d(isDark = isDark, shape = CircleShape)
                        )
                        .clickable {
                            val next = !hideSensitiveData
                            hideSensitiveData = next
                            storageHelper.setHideSensitiveData(next)
                            com.julcer26.tasave.widget.TasaVeUltraWidgetProvider.updateAll(context)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (hideSensitiveData) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (hideSensitiveData) "Mostrar datos" else "Ocultar datos",
                        tint = if (hideSensitiveData) AmberUltra else textSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .glassBtn3dEmerald(isDark = isDark)
                        .tactileClickable {
                            editingProfile = null
                            showProfileDialog = true
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = if (isDark) GlassTokens.EmeraldGlowText else Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Nueva",
                        fontFamily = InterFont,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) GlassTokens.EmeraldGlowText else Color.White
                    )
                }
            }
        }

        if (paymentProfiles.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .amberEmeraldFrame(isDark = isDark, shape = RoundedCornerShape(24.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .glassBtn3dEmerald(isDark = isDark, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.AccountBalance,
                        contentDescription = null,
                        tint = if (isDark) GlassTokens.EmeraldGlowText else Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = "Agrega tu primera cuenta",
                    fontFamily = PlusJakartaSans,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
                Text(
                    text = "Guarda Pago Móvil, Cuenta Bancaria, Zelle o Binance para copiar o compartir en 1 toque.",
                    fontFamily = InterFont,
                    fontSize = 11.5.sp,
                    color = textSecondary,
                    textAlign = TextAlign.Center
                )
                Row(
                    modifier = Modifier
                        .glassBtn3dEmerald(isDark = isDark)
                        .tactileClickable {
                            editingProfile = null
                            showProfileDialog = true
                        }
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        tint = if (isDark) GlassTokens.EmeraldGlowText else Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Crear cuenta",
                        fontFamily = PlusJakartaSans,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) GlassTokens.EmeraldGlowText else Color.White
                    )
                }
            }
        } else {
            val initialIdx = remember(paymentProfiles.size) {
                paymentProfiles.indexOfFirst { it.id == selectedProfileId }.coerceAtLeast(0)
            }
            val pagerState = rememberPagerState(
                initialPage = initialIdx,
                pageCount = { paymentProfiles.size }
            )
            LaunchedEffect(pagerState.settledPage, paymentProfiles) {
                val activeProf = paymentProfiles.getOrNull(pagerState.settledPage)
                if (activeProf != null && activeProf.id != selectedProfileId) {
                    onSelectProfile(activeProf.id)
                }
            }

            HorizontalPager(
                state = pagerState,
                pageSpacing = 12.dp,
                beyondViewportPageCount = 1,
                flingBehavior = PagerDefaults.flingBehavior(
                    state = pagerState,
                    snapPositionalThreshold = 0.22f
                ),
                contentPadding = PaddingValues(end = if (paymentProfiles.size > 1) 24.dp else 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) { pageIndex ->
                val profile = paymentProfiles[pageIndex]
                val pageOffset = ((pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                val scale = 1f - (pageOffset * 0.05f)
                val alphaVal = 1f - (pageOffset * 0.22f)
                val isCurrentPage = pagerState.currentPage == pageIndex
                val cardMod = if (isCurrentPage) {
                    Modifier.amberEmeraldFrame(isDark = isDark, shape = RoundedCornerShape(24.dp))
                } else {
                    Modifier.glassCard(isDark = isDark, shape = RoundedCornerShape(24.dp))
                }
                val typeIcon = when (profile.type) {
                    PaymentMethodType.PAGO_MOVIL -> Icons.Default.AccountBalance
                    PaymentMethodType.BANK_ACCOUNT -> Icons.Default.CreditCard
                    PaymentMethodType.ZELLE -> Icons.Default.AttachMoney
                    PaymentMethodType.BINANCE -> Icons.Default.CurrencyBitcoin
                }
                val accountTypeTitle = when (profile.type) {
                    PaymentMethodType.PAGO_MOVIL -> "Pago Móvil"
                    PaymentMethodType.BANK_ACCOUNT -> "Cuenta Bancaria"
                    PaymentMethodType.ZELLE -> "Zelle"
                    PaymentMethodType.BINANCE -> "Binance Pay"
                }
                val cleanBankName = profile.bankName.trim()
                val cleanAlias = profile.alias.trim().takeIf {
                    it.isNotBlank() &&
                        !it.equals(accountTypeTitle, ignoreCase = true) &&
                        !it.equals(cleanBankName, ignoreCase = true)
                }
                val accountSubtitle: String? = when (profile.type) {
                    PaymentMethodType.PAGO_MOVIL, PaymentMethodType.BANK_ACCOUNT -> {
                        when {
                            cleanBankName.isNotBlank() && cleanAlias != null -> "$cleanBankName · $cleanAlias"
                            cleanBankName.isNotBlank() -> cleanBankName
                            else -> cleanAlias
                        }
                    }
                    PaymentMethodType.ZELLE, PaymentMethodType.BINANCE -> cleanAlias
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            alpha = alphaVal
                        }
                        .then(cardMod)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .then(
                                        when (profile.type) {
                                            PaymentMethodType.PAGO_MOVIL -> Modifier.glassBtn3dEmerald(isDark = isDark, shape = CircleShape)
                                            PaymentMethodType.BANK_ACCOUNT -> Modifier.glassBlue(isDark = isDark, shape = CircleShape)
                                            PaymentMethodType.BINANCE -> Modifier.glassBtn3dAmber(isDark = isDark, shape = CircleShape)
                                            PaymentMethodType.ZELLE -> Modifier.glassBtn3d(isDark = isDark, shape = CircleShape)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = typeIcon,
                                    contentDescription = null,
                                    tint = when (profile.type) {
                                        PaymentMethodType.PAGO_MOVIL -> if (isDark) GlassTokens.EmeraldGlowText else Color.White
                                        PaymentMethodType.BANK_ACCOUNT -> BlueEuro
                                        PaymentMethodType.BINANCE -> AmberUltra
                                        PaymentMethodType.ZELLE -> PurpleZelle
                                    },
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = accountTypeTitle,
                                    fontFamily = PlusJakartaSans,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!accountSubtitle.isNullOrBlank()) {
                                    Text(
                                        text = accountSubtitle,
                                        fontFamily = InterFont,
                                        fontSize = 11.5.sp,
                                        color = textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val bankCodeBadge = profile.bankCode.takeIf { it.isNotBlank() }
                            if (bankCodeBadge != null) {
                                Box(
                                    modifier = Modifier
                                        .glassWell(isDark = isDark)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = bankCodeBadge,
                                        fontFamily = InterFont,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassTokens.EmeraldAccent
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .glassBtn3d(isDark = isDark, shape = CircleShape)
                                    .clickable {
                                        editingProfile = profile
                                        showProfileDialog = true
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Editar", tint = textSecondary, modifier = Modifier.size(14.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .glassBtn3d(isDark = isDark, shape = CircleShape)
                                    .clickable { onDeleteProfile(profile.id) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Eliminar", tint = Color(0xFFEF4444), modifier = Modifier.size(14.dp))
                            }
                        }
                    }

                    HorizontalDivider(
                        thickness = 1.dp,
                        color = if (isDark) GlassTokens.HairlineDark else GlassTokens.HairlineLight
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val leftLabel = when (profile.type) {
                            PaymentMethodType.PAGO_MOVIL, PaymentMethodType.BANK_ACCOUNT -> "Cédula / RIF"
                            else -> "Identificador"
                        }
                        val leftValue = when (profile.type) {
                            PaymentMethodType.PAGO_MOVIL, PaymentMethodType.BANK_ACCOUNT ->
                                if (hideSensitiveData) "••••${profile.formattedDoc().takeLast(3)}" else profile.formattedDoc()
                            else -> if (hideSensitiveData) "••••••" else profile.digitalIdentifier
                        }.ifBlank { "—" }

                        val rightLabel = when (profile.type) {
                            PaymentMethodType.PAGO_MOVIL -> "Teléfono"
                            PaymentMethodType.BANK_ACCOUNT -> "Cuenta"
                            else -> "Titular"
                        }
                        val rightValue = when (profile.type) {
                            PaymentMethodType.PAGO_MOVIL ->
                                if (hideSensitiveData) "••••${profile.formattedPhone().takeLast(3)}" else profile.formattedPhone()
                            PaymentMethodType.BANK_ACCOUNT ->
                                if (hideSensitiveData) "••••${profile.accountNumber.takeLast(4)}" else profile.accountNumber
                            else -> profile.accountHolder
                        }.ifBlank { "—" }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(leftLabel, fontFamily = InterFont, fontSize = 11.sp, color = textSecondary)
                            Text(
                                text = leftValue,
                                fontFamily = PlusJakartaSans,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rightLabel, fontFamily = InterFont, fontSize = 11.sp, color = textSecondary)
                            Text(
                                text = rightValue,
                                fontFamily = PlusJakartaSans,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Twin Equal-Height Pill Actions (Copiar datos + Compartir)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .primaryCtaEmerald()
                                .tactileClickable {
                                    val copyText = profile.formatBankAutoPaste()
                                        .ifBlank { "${profile.formattedBank()} · ${profile.formattedDoc()} · ${profile.formattedPhone()}" }
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                    cm.setPrimaryClip(android.content.ClipData.newPlainText("Cuenta Tasa VE", copyText))
                                    com.julcer26.tasave.analytics.AnalyticsTracker.logProfileCopiedQuick(
                                        context, "hero_carousel", profile.type.name
                                    )
                                    Toast.makeText(context, "Datos copiados listos para tu banco", Toast.LENGTH_SHORT).show()
                                }
                                .padding(horizontal = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = null,
                                tint = GlassTokens.PrimaryCtaContent,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Copiar datos",
                                fontFamily = InterFont,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GlassTokens.PrimaryCtaContent,
                                maxLines = 1
                            )
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .glassBtn3d(isDark = isDark)
                                .tactileClickable {
                                    val shareTxt = profile.formatBankAutoPaste()
                                        .ifBlank { "${profile.displayTitle()} · ${profile.digitalIdentifier}" }
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareTxt)
                                    }
                                    context.startActivity(Intent.createChooser(send, "Compartir cuenta"))
                                }
                                .padding(horizontal = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = textPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Compartir",
                                fontFamily = InterFont,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Pager Indicator Dots when > 1 account
            if (paymentProfiles.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(paymentProfiles.size) { idx ->
                        val activeDot = idx == pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .height(6.dp)
                                .width(if (activeDot) 18.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (activeDot) GlassTokens.EmeraldAccent
                                    else textSecondary.copy(alpha = 0.35f)
                                )
                        )
                    }
                }
            }
        }

        }

        // 2. VENTA Y VUELTO UNIFICADOS (Cesta de Venta + Pago Mixto / Vuelto en un solo flujo)
        if (checkoutSubTab == "COBRO" || checkoutSubTab == "VENTA") {
        DailySalesSummaryStrip(
            isDark = isDark,
            todaySales = todaySales,
            onClick = { showSalesLogDialog = true }
        )

        // Unified 2-line Spacious Rate Cards (matching ConverterTabV2)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val rateItems = listOf(
                Triple("USD_BCV", "BCV", Pair(effectiveUsdBcv?.rate ?: 0.0, EmeraldLight)),
                Triple("EUR_BCV", "EUR", Pair(effectiveEurBcv?.rate ?: 0.0, BlueEuro)),
                Triple("USDT", "USDT", Pair(uiState.usdtParalelo?.rate ?: 0.0, AmberUltra))
            )
            rateItems.forEach { (key, shortLbl, valAndAccent) ->
                val (rateVal, accentCol) = valAndAccent
                DualGlowRatePillCard(
                    modifier = Modifier.weight(1f),
                    label = shortLbl,
                    valueText = if (rateVal > 0) VeNumberFormat.formatRate(rateVal, 2) else "--",
                    accentColor = accentCol,
                    isSelected = selectedRateKey == key,
                    isDark = isDark,
                    onClick = { selectedRateKey = key }
                )
            }
        }

        // ═══ TARJETA UNIFICADA: CESTA DE VENTA + MONTO DIRECTO + ABONOS (Fusión 2.0) ═══
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glassCard(isDark = isDark, shape = RoundedCornerShape(22.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (saleBasketItems.isEmpty()) "Cuenta de Venta" else "Cesta · ${saleBasketItems.sumOf { it.quantity }} ítems",
                    fontFamily = PlusJakartaSans,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (saleBasketItems.isNotEmpty() || deposits.isNotEmpty() || totalUsdStr.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .glassBtn3d(isDark = isDark)
                                .clickable {
                                    saleBasketItems = emptyList()
                                    deposits = emptyList()
                                    totalUsdStr = ""
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("Limpiar", fontFamily = InterFont, fontSize = 11.sp, color = textSecondary)
                        }
                    }
                    Row(
                        modifier = Modifier
                            .glassBtn3dEmerald(isDark = isDark)
                            .tactileClickable { showAddSaleItemDialog = true }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = null,
                            tint = if (isDark) GlassTokens.EmeraldGlowText else Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            "Producto",
                            fontFamily = InterFont,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) GlassTokens.EmeraldGlowText else Color.White
                        )
                    }
                }
            }

            if (saleBasketItems.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    saleBasketItems.forEach { item ->
                        val itemTotalUsd = item.unitPriceUsd * item.quantity
                        val itemTotalVes = itemTotalUsd * activeRate
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = if (isDark) GlassTokens.HairlineDark else GlassTokens.HairlineLight
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    fontFamily = InterFont,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Bs. ${VeNumberFormat.formatMoney(itemTotalVes)}",
                                    fontFamily = InterFont,
                                    fontSize = 11.sp,
                                    color = textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .glassWell(isDark = isDark)
                                    .padding(3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .glassBtn3d(isDark = isDark, shape = CircleShape)
                                        .clickable {
                                            saleBasketItems = if (item.quantity <= 1) {
                                                saleBasketItems.filterNot { it.id == item.id }
                                            } else {
                                                saleBasketItems.map {
                                                    if (it.id == item.id) it.copy(quantity = it.quantity - 1) else it
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("−", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = textSecondary)
                                }
                                Text(
                                    text = "${item.quantity}",
                                    fontFamily = InterFont,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary,
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .glassBtn3dEmerald(isDark = isDark, shape = CircleShape)
                                        .clickable {
                                            saleBasketItems = saleBasketItems.map {
                                                if (it.id == item.id) it.copy(quantity = it.quantity + 1) else it
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "+",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) GlassTokens.EmeraldGlowText else Color.White
                                    )
                                }
                            }
                            Text(
                                text = "$ ${VeNumberFormat.formatMoney(itemTotalUsd)}",
                                fontFamily = PlusJakartaSans,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                        }
                    }
                }
            } else {
                // Direct total input when no basket items are added
                if (cartTotalUsd > 0.005) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Row(
                            modifier = Modifier
                                .glassBtn3d(isDark = isDark)
                                .clickable {
                                    totalUsdStr = VeNumberFormat.toCanonicalFixed(cartTotalUsd, decimals = 2)
                                    Toast.makeText(context, "Total del carrito cargado", Toast.LENGTH_SHORT).show()
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCartCheckout,
                                contentDescription = null,
                                tint = EmeraldLight,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Traer carrito ($${VeNumberFormat.formatMoney(cartTotalUsd)})",
                                fontFamily = InterFont,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldLight
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = totalUsdStr,
                    onValueChange = { raw ->
                        VeNumberFormat.sanitizeEditableInput(raw, totalUsdStr)?.let { totalUsdStr = it }
                    },
                    visualTransformation = VenezuelanNumberVisualTransformation,
                    label = { Text("Total directo de la venta ($)", fontFamily = InterFont, fontSize = 12.sp) },
                    placeholder = { Text("Ej. 25,00", fontFamily = InterFont) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = if (isDark) Color(0xFF0A101A) else Color.White,
                        unfocusedContainerColor = if (isDark) Color(0xFF0A101A) else Color.White,
                        focusedBorderColor = GlassTokens.EmeraldAccent,
                        unfocusedBorderColor = if (isDark) Color(0x26FFFFFF) else Color(0x1E0F172A),
                        focusedLabelColor = GlassTokens.EmeraldAccent,
                        unfocusedLabelColor = textSecondary,
                        focusedTextColor = textPrimary,
                        unfocusedTextColor = textPrimary,
                        cursorColor = GlassTokens.EmeraldAccent
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = if (isDark) GlassTokens.HairlineDark else GlassTokens.HairlineLight
            )

            if (deposits.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .glassBtn3d(isDark = isDark)
                        .tactileClickable {
                            deposits = listOf(
                                PaymentDeposit(id = nextDepositId, currency = PaymentDepositCurrency.USD)
                            )
                            nextDepositId += 1L
                        }
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = EmeraldLight,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Agregar abono",
                        fontFamily = PlusJakartaSans,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ABONOS RECIBIDOS (${deposits.size})",
                        fontFamily = InterFont,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = textSecondary,
                        letterSpacing = 0.8.sp
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0x2010B981))
                            .border(1.dp, Color(0x5210B981), RoundedCornerShape(999.dp))
                            .tactileClickable {
                                val usedCurrencies = deposits.map { it.currency }.toSet()
                                val suggestedNext = PaymentDepositCurrency.entries.firstOrNull { it !in usedCurrencies }
                                    ?: PaymentDepositCurrency.VES
                                deposits = deposits + PaymentDeposit(
                                    id = nextDepositId,
                                    currency = suggestedNext
                                )
                                nextDepositId += 1L
                            }
                            .padding(horizontal = 11.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "+ Agregar",
                            fontFamily = PlusJakartaSans,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldLight
                        )
                    }
                }

                deposits.forEach { deposit ->
                    var menuExpanded by remember(deposit.id) { mutableStateOf(false) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            OutlinedButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier
                                    .widthIn(min = 92.dp)
                                    .heightIn(min = 52.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, borderCol),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = deposit.currency.shortLabel,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EmeraldLight
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Elegir moneda del abono",
                                    tint = textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                PaymentDepositCurrency.entries.forEach { curr ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = curr.displayLabel,
                                                fontWeight = if (curr == deposit.currency) FontWeight.Bold else FontWeight.Normal,
                                                color = if (curr == deposit.currency) EmeraldLight else textPrimary
                                            )
                                        },
                                        onClick = {
                                            deposits = deposits.map {
                                                if (it.id == deposit.id) it.copy(currency = curr) else it
                                            }
                                            menuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = deposit.amountStr,
                            onValueChange = { raw ->
                                VeNumberFormat.sanitizeEditableInput(raw, deposit.amountStr)?.let { sanitized ->
                                    deposits = deposits.map {
                                        if (it.id == deposit.id) it.copy(amountStr = sanitized) else it
                                    }
                                }
                            },
                            visualTransformation = VenezuelanNumberVisualTransformation,
                            label = { Text("Abono (${deposit.currency.shortLabel})") },
                            placeholder = { Text("0,00") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = {
                                deposits = deposits.filterNot { it.id == deposit.id }
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Quitar abono",
                                tint = textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Result Card
        val accentColor = when {
            isChange -> AmberUltra
            isPaidExact -> EmeraldLight
            else -> textPrimary
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(cardBg)
                .border(1.dp, if (isChange) Color(0x4DF59E0B) else borderCol, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = when {
                    isChange -> "VUELTO A ENTREGAR"
                    isPaidExact -> "CUENTA SALDADA ✅"
                    else -> "RESTANTE"
                },
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isChange) AmberUltra else EmeraldLight,
                letterSpacing = 0.6.sp
            )

            val showUsd = if (isChange) result.changeUsd else result.remainingUsd
            val showVes = if (isChange) result.changeVes else result.remainingVes

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$ ${VeNumberFormat.formatMoney(showUsd)}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp)
                )
                Text(
                    text = "Bs. ${VeNumberFormat.formatMoney(showVes)}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        }

        // Custom Brand Header Card for Checkout PNG Cards (Ultra / Business)
        val hasCustomBrandConfigured = isUltraUser && (customLogoPreviewBitmap != null || customBrandName.isNotBlank())
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(cardBg)
                .border(
                    width = 1.dp,
                    color = if (hasCustomBrandConfigured) Color(0x4D10B981) else borderCol,
                    shape = RoundedCornerShape(18.dp)
                )
                .clickable {
                    if (isUltraUser) {
                        showBrandDialog = true
                    } else {
                        Toast.makeText(
                            context,
                            "Activa Mi Tienda con Tasa VE Ultra.",
                            Toast.LENGTH_SHORT
                        ).show()
                        (onOpenPlansWithTrigger?.invoke("brand_lock") ?: onOpenPlans())
                    }
                }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (isDark) Color(0xFF070C16) else Color(0xFFF1F5F9))
                    .border(1.dp, Color(0x4D10B981), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (customLogoPreviewBitmap != null) {
                    Image(
                        bitmap = customLogoPreviewBitmap,
                        contentDescription = "Logo de Mi Tienda",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Storefront,
                        contentDescription = null,
                        tint = if (isUltraUser) EmeraldLight else AmberUltra,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (hasCustomBrandConfigured) {
                        customBrandName.ifBlank { "Mi Tienda" }
                    } else {
                        "Mi Tienda"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!isUltraUser) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0x2EF59E0B))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "ULTRA",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AmberUltra
                        )
                    }
                }
            }

            Icon(
                imageVector = if (isUltraUser) Icons.Default.Edit else Icons.Default.Lock,
                contentDescription = "Configurar Mi Tienda",
                tint = if (isUltraUser) EmeraldLight else AmberUltra,
                modifier = Modifier.size(18.dp)
            )
        }

        // Copy, Visual PNG Card & WhatsApp Share Buttons
        val pendingVesForBank = when {
            result.remainingVes > 0.005 -> result.remainingVes
            result.totalVes > 0.005 && !isChange && !isPaidExact -> result.totalVes
            else -> null
        }
        val pendingUsdForBank = when {
            result.remainingUsd > 0.005 -> result.remainingUsd
            result.totalUsd > 0.005 && !isChange && !isPaidExact -> result.totalUsd
            else -> null
        }
        val bankAutoPasteText = remember(selectedProfile, pendingVesForBank, pendingUsdForBank) {
            selectedProfile?.formatBankAutoPaste(
                amountVes = pendingVesForBank,
                amountUsd = pendingUsdForBank
            ).orEmpty()
        }

        // Unified Action Bar for Venta only (clean equal-height 46dp buttons, no outer tray)
        if (checkoutSubTab != "PERFILES") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1.25f)
                    .height(46.dp)
                    .primaryCtaEmerald()
                    .tactileClickable {
                        val statusTitle = when {
                            isChange -> "VUELTO A ENTREGAR"
                            isPaidExact -> "CUENTA SALDADA"
                            else -> "RESTANTE"
                        }
                        ShareCardGenerator.shareCheckoutCard(
                            context = context,
                            isDark = isDark,
                            totalUsd = result.totalUsd,
                            totalVes = result.totalVes,
                            rateLabel = rateLabel,
                            rateValue = activeRate,
                            paidUsd = result.paidForeignUsd,
                            paidVes = result.paidVes,
                            statusTitle = statusTitle,
                            statusUsd = if (isChange) result.changeUsd else result.remainingUsd,
                            statusVes = if (isChange) result.changeVes else result.remainingVes,
                            profile = selectedProfile,
                            captionText = bankAutoPasteText,
                            customBrandName = if (isUltraUser) customBrandName.takeIf { it.isNotBlank() } else null,
                            customBrandLogoFile = if (isUltraUser) customLogoFile else null,
                            paidSummaryOverride = paidSummaryText.takeIf { it.isNotBlank() },
                            basketItems = saleBasketItems.map { Triple(it.name, it.quantity, it.unitPriceUsd * it.quantity) }
                        )
                    }
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Share,
                    contentDescription = null,
                    tint = GlassTokens.PrimaryCtaContent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Compartir",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp,
                    color = GlassTokens.PrimaryCtaContent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier
                    .weight(0.95f)
                    .height(46.dp)
                    .glassBtn3d(isDark = isDark)
                    .tactileClickable {
                        if (result.totalUsd <= 0.005) {
                            Toast.makeText(context, "Agrega un producto o monto para registrar la venta", Toast.LENGTH_SHORT).show()
                        } else {
                            val basketQty = saleBasketItems.sumOf { it.quantity }.coerceAtLeast(1)
                            val basketSummary = if (saleBasketItems.isNotEmpty()) {
                                saleBasketItems.take(3).joinToString(", ") { item ->
                                    if (item.quantity > 1) "${item.quantity}x ${item.name}" else item.name
                                }.let { base ->
                                    if (saleBasketItems.size > 3) "$base +${saleBasketItems.size - 3} más" else base
                                }
                            } else "Venta directa"
                            onRecordSale(
                                result.totalVes,
                                result.totalUsd,
                                basketSummary,
                                basketQty,
                                selectedProfile?.displayTitle().orEmpty()
                            )
                            if (saleBasketItems.isNotEmpty()) {
                                saleBasketItems = emptyList()
                            }
                            Toast.makeText(context, "Venta registrada en el resumen del día", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = textPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Registrar",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = textPrimary,
                    maxLines = 1
                )
            }

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .glassBtn3d(isDark = isDark, shape = CircleShape)
                    .tactileClickable {
                        val textToCopy = shareSummaryText.ifBlank { bankAutoPasteText }
                        if (textToCopy.isBlank()) {
                            Toast.makeText(context, "Agrega un producto, monto o cuenta para copiar", Toast.LENGTH_SHORT).show()
                        } else {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("Venta Tasa VE", textToCopy))
                            Toast.makeText(context, "Resumen copiado al portapapeles", Toast.LENGTH_SHORT).show()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Copiar resumen", tint = textPrimary, modifier = Modifier.size(16.dp))
            }
        }
        }
        Spacer(modifier = Modifier.height(14.dp))
        }
    }

    if (showBrandDialog) {
        CustomBrandDialog(
            isDark = isDark,
            initialBrandName = customBrandName,
            logoPreviewBitmap = customLogoPreviewBitmap,
            onDismiss = { showBrandDialog = false },
            onSaveName = { name ->
                onSaveCustomBrandName(name)
                showBrandDialog = false
                Toast.makeText(context, "Marca de tarjeta actualizada", Toast.LENGTH_SHORT).show()
            },
            onPickLogo = { uri ->
                val imported = onImportCustomBrandLogo(uri)
                Toast.makeText(
                    context,
                    if (imported) "Logo guardado (512×512 px)" else "No se pudo leer esa imagen",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onRemoveLogo = {
                onRemoveCustomBrandLogo()
                Toast.makeText(context, "Logo personalizado eliminado", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showAddSaleItemDialog) {
        CartItemEditorDialog(
            isDark = isDark,
            initialItem = null,
            usdRate = activeRate,
            onDismiss = { showAddSaleItemDialog = false },
            onConfirm = { name, amount, isVes, quantity ->
                val unitUsd = if (isVes && activeRate > 0.0) amount / activeRate else amount
                if (unitUsd > 0.0) {
                    val cleanName = name.trim().ifBlank { "Producto ${saleBasketItems.size + 1}" }
                    saleBasketItems = saleBasketItems + CartItem(
                        id = nextSaleItemId,
                        name = cleanName,
                        unitPriceUsd = unitUsd,
                        quantity = quantity.coerceAtLeast(1)
                    )
                    nextSaleItemId += 1L
                }
                showAddSaleItemDialog = false
            }
        )
    }

    if (showSalesLogDialog) {
        DailySalesLogDialog(
            isDark = isDark,
            todaySales = todaySales,
            onDeleteSale = onDeleteSale,
            onClearToday = onClearTodaySales,
            onDismiss = { showSalesLogDialog = false }
        )
    }

    if (showProfileDialog) {
        PaymentProfileEditorDialog(
            isDark = isDark,
            initial = editingProfile,
            onDismiss = { showProfileDialog = false },
            onSave = { profile ->
                val saved = onSaveProfile(profile)
                showProfileDialog = false
                if (saved) {
                    Toast.makeText(context, "Datos de pago guardados", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(
                        context,
                        "Gratis permite 1 perfil. Ultra desbloquea perfiles ilimitados.",
                        Toast.LENGTH_SHORT
                    ).show()
                    onOpenPlans()
                }
            }
        )
    }
}

@Composable
private fun CustomBrandDialog(
    isDark: Boolean,
    initialBrandName: String,
    logoPreviewBitmap: androidx.compose.ui.graphics.ImageBitmap?,
    onDismiss: () -> Unit,
    onSaveName: (String) -> Unit,
    onPickLogo: (Uri) -> Unit,
    onRemoveLogo: () -> Unit
) {
    val dialogBg = if (isDark) Color(0xFF07090D) else Color(0xFFF4F5F3)
    val subCardBg = if (isDark) Color(0xFF0F141D) else Color.White
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)

    var brandName by remember(initialBrandName) { mutableStateOf(initialBrandName) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickLogo(uri)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = dialogBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0x3310B981), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Mi Tienda",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = "Muestra el nombre y logo de tu negocio en tarjetas y comprobantes.",
                            fontSize = 10.5.sp,
                            color = textSecondary
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = textSecondary)
                    }
                }

                // Live Header Preview
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(subCardBg)
                        .border(1.dp, Color(0x2610B981), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF070C16))
                            .border(1.dp, Color(0x5510B981), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (logoPreviewBitmap != null) {
                            Image(
                                bitmap = logoPreviewBitmap,
                                contentDescription = "Vista previa logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            val initials = ShareCardGenerator.extractBrandInitials(
                                brandName.ifBlank { "Tasa VE" }
                            )
                            Text(
                                text = initials,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldLight
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = brandName.trim().ifBlank {
                            if (logoPreviewBitmap != null) "Solo logo centrado" else "Tasa VE (predeterminado)"
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedTextField(
                    value = brandName,
                    onValueChange = { if (it.length <= 40) brandName = it },
                    label = { Text("Nombre (personal o negocio)") },
                    placeholder = { Text("Ej. Mi Tienda VE") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0x4D10B981))
                    ) {
                        Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp), tint = EmeraldLight)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (logoPreviewBitmap != null) "Cambiar imagen" else "Subir foto o logo",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldLight
                        )
                    }

                    if (logoPreviewBitmap != null) {
                        OutlinedButton(
                            onClick = onRemoveLogo,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0x4DEF4444))
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Quitar imagen", modifier = Modifier.size(16.dp), tint = Color(0xFFEF4444))
                        }
                    }
                }

                // Clear specifications box so user photos/logos look crisp
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isDark) Color(0x1410B981) else Color(0x0F059669))
                        .border(1.dp, Color(0x3310B981), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "RECOMENDACIONES",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldLight,
                        letterSpacing = 0.6.sp
                    )
                    Text(
                        text = "• Puedes subir cualquier foto normal o tu logo (JPG, PNG o WebP).",
                        fontSize = 10.5.sp,
                        color = textSecondary
                    )
                    Text(
                        text = "• Se ajusta automáticamente a formato cuadrado 1:1 al centro.",
                        fontSize = 10.5.sp,
                        color = textSecondary
                    )
                    Text(
                        text = "• Recomendado ≥ 512 × 512 px para máxima nitidez.",
                        fontSize = 10.5.sp,
                        color = textSecondary
                    )
                    Text(
                        text = "• Se muestra en la cabecera de tu tarjeta; el pie de Tasa VE se mantiene abajo.",
                        fontSize = 10.5.sp,
                        color = textSecondary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = {
                            brandName = ""
                            onRemoveLogo()
                            onSaveName("")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Restablecer", color = textSecondary, fontSize = 12.sp)
                    }
                    Button(
                        onClick = { onSaveName(brandName) },
                        modifier = Modifier.weight(1.3f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.Black)
                    ) {
                        Text("Guardar marca", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentProfileEditorDialog(
    isDark: Boolean,
    initial: PaymentMethodProfile?,
    onDismiss: () -> Unit,
    onSave: (PaymentMethodProfile) -> Unit
) {
    val dialogBg = if (isDark) Color(0xFF07090D) else Color(0xFFF4F5F3)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)

    var methodType by remember(initial) { mutableStateOf(initial?.type ?: PaymentMethodType.PAGO_MOVIL) }
    var alias by remember(initial) { mutableStateOf(initial?.alias ?: "") }
    var selectedBank by remember(initial) {
        mutableStateOf(
            VENEZUELAN_BANKS.firstOrNull { it.code == initial?.bankCode }
                ?: VENEZUELAN_BANKS.first { it.code == "0134" }
        )
    }
    var docPrefix by remember(initial) { mutableStateOf(initial?.docPrefix ?: "V") }
    var docNumber by remember(initial) { mutableStateOf(initial?.docNumber ?: "") }
    var phonePrefix by remember(initial) { mutableStateOf(initial?.phonePrefix ?: "0414") }
    var phoneNumber by remember(initial) { mutableStateOf(initial?.phoneNumber ?: "") }
    var accountNumber by remember(initial) { mutableStateOf(initial?.accountNumber ?: "") }
    var accountHolder by remember(initial) { mutableStateOf(initial?.accountHolder ?: "") }
    var digitalIdentifier by remember(initial) { mutableStateOf(initial?.digitalIdentifier ?: "") }

    var showBankPicker by remember { mutableStateOf(false) }
    var expandDocMenu by remember { mutableStateOf(false) }
    var expandPhoneMenu by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .wrapContentHeight()
                .border(1.dp, Color(0x2694A3B8), RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = dialogBg)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initial == null) "Nuevos Datos de Pago" else "Editar Datos de Pago",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = textSecondary)
                    }
                }

                // Type Toggle: 2 rows of 2 chips (Pago Móvil / Cuenta Bancaria / Zelle / Binance Pay)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        listOf(PaymentMethodType.PAGO_MOVIL, PaymentMethodType.BANK_ACCOUNT),
                        listOf(PaymentMethodType.ZELLE, PaymentMethodType.BINANCE)
                    ).forEach { rowTypes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowTypes.forEach { t ->
                                FilterChip(
                                    selected = methodType == t,
                                    onClick = {
                                        methodType = t
                                        if (t == PaymentMethodType.BANK_ACCOUNT && accountNumber.isBlank()) {
                                            accountNumber = selectedBank.code
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    label = {
                                        Text(
                                            text = t.label,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0x2610B981),
                                        selectedLabelColor = EmeraldLight
                                    )
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = alias,
                    onValueChange = { alias = it },
                    label = { Text("Nombre o Alias (opcional)") },
                    placeholder = {
                        Text(
                            when (methodType) {
                                PaymentMethodType.ZELLE -> "Ej. Zelle Personal / Tienda"
                                PaymentMethodType.BINANCE -> "Ej. Binance Comercio"
                                else -> "Ej. Personal Banesco / Tienda"
                            }
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (methodType == PaymentMethodType.PAGO_MOVIL || methodType == PaymentMethodType.BANK_ACCOUNT) {
                    // Venezuelan Bank Dropdown Selector (0134 - Banesco, etc.)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Banco (Código + Nombre)", fontSize = 11.sp, color = textSecondary)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, Color(0x4D94A3B8), RoundedCornerShape(14.dp))
                                .clickable { showBankPicker = true }
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedBank.display(),
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Elegir banco",
                                tint = EmeraldLight
                            )
                        }
                    }

                    // Fixed Document Prefix (V / E / J / G / P / C) + Number
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Cédula / RIF", fontSize = 11.sp, color = textSecondary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box {
                                Row(
                                    modifier = Modifier
                                        .width(76.dp)
                                        .height(56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(1.dp, Color(0x4D94A3B8), RoundedCornerShape(14.dp))
                                        .clickable { expandDocMenu = true }
                                        .padding(horizontal = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(docPrefix, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = EmeraldLight)
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp), tint = textSecondary)
                                }
                                DropdownMenu(
                                    expanded = expandDocMenu,
                                    onDismissRequest = { expandDocMenu = false }
                                ) {
                                    DOC_PREFIXES.forEach { prefix ->
                                        DropdownMenuItem(
                                            text = { Text(prefix, fontWeight = FontWeight.Bold) },
                                            onClick = {
                                                docPrefix = prefix
                                                expandDocMenu = false
                                            }
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = docNumber,
                                onValueChange = { input -> docNumber = input.filter { it.isDigit() }.take(12) },
                                placeholder = { Text("12345678") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (methodType == PaymentMethodType.PAGO_MOVIL) {
                        // Fixed Phone Prefix (0412 / 0414 / 0424 / 0416 / 0426 / 0422) + 7 digits
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Teléfono (7 dígitos)", fontSize = 11.sp, color = textSecondary)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box {
                                    Row(
                                        modifier = Modifier
                                            .width(96.dp)
                                            .height(56.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .border(1.dp, Color(0x4D94A3B8), RoundedCornerShape(14.dp))
                                            .clickable { expandPhoneMenu = true }
                                            .padding(horizontal = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(phonePrefix, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = EmeraldLight)
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp), tint = textSecondary)
                                    }
                                    DropdownMenu(
                                        expanded = expandPhoneMenu,
                                        onDismissRequest = { expandPhoneMenu = false }
                                    ) {
                                        PHONE_PREFIXES.forEach { prefix ->
                                            DropdownMenuItem(
                                                text = { Text(prefix, fontWeight = FontWeight.Bold) },
                                                onClick = {
                                                    phonePrefix = prefix
                                                    expandPhoneMenu = false
                                                }
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = phoneNumber,
                                    onValueChange = { input -> phoneNumber = input.filter { it.isDigit() }.take(7) },
                                    placeholder = { Text("1234567") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = accountNumber,
                            onValueChange = { input -> accountNumber = input.filter { it.isDigit() }.take(20) },
                            label = { Text("Número de Cuenta (20 dígitos)") },
                            placeholder = { Text("${selectedBank.code}0000000000000000") },
                            supportingText = { Text("${accountNumber.length}/20 dígitos") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = accountHolder,
                            onValueChange = { accountHolder = it },
                            label = { Text("Titular de la cuenta (opcional)") },
                            placeholder = { Text("Nombre o razón social") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else if (methodType == PaymentMethodType.ZELLE) {
                    OutlinedTextField(
                        value = digitalIdentifier,
                        onValueChange = { digitalIdentifier = it },
                        label = { Text("Correo o Teléfono Zelle") },
                        placeholder = { Text("ej. pagos@miempresa.com o +1...") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = accountHolder,
                        onValueChange = { accountHolder = it },
                        label = { Text("Titular de la cuenta") },
                        placeholder = { Text("Nombre exacto del titular") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    OutlinedTextField(
                        value = digitalIdentifier,
                        onValueChange = { digitalIdentifier = it },
                        label = { Text("Binance Pay ID o Correo") },
                        placeholder = { Text("Ej. 123456789 o correo@ejemplo.com") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = accountHolder,
                        onValueChange = { accountHolder = it },
                        label = { Text("Alias / Titular (opcional)") },
                        placeholder = { Text("Nickname de Binance o nombre") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 46.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0x2694A3B8))
                    ) {
                        Text("Cancelar", fontWeight = FontWeight.SemiBold, color = textPrimary)
                    }
                    Button(
                        onClick = {
                            onSave(
                                PaymentMethodProfile(
                                    id = initial?.id ?: 0L,
                                    alias = alias.trim(),
                                    type = methodType,
                                    bankCode = selectedBank.code,
                                    bankName = selectedBank.name,
                                    docPrefix = docPrefix,
                                    docNumber = docNumber.trim(),
                                    phonePrefix = phonePrefix,
                                    phoneNumber = phoneNumber.trim(),
                                    accountNumber = accountNumber.trim(),
                                    accountHolder = accountHolder.trim(),
                                    digitalIdentifier = digitalIdentifier.trim()
                                )
                            )
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .heightIn(min = 46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.Black)
                    ) {
                        Text("Guardar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showBankPicker) {
        BankPickerDialog(
            isDark = isDark,
            selectedCode = selectedBank.code,
            onSelect = { bank ->
                val oldCode = selectedBank.code
                selectedBank = bank
                if (methodType == PaymentMethodType.BANK_ACCOUNT) {
                    accountNumber = if (accountNumber.isBlank() || accountNumber == oldCode) {
                        bank.code
                    } else if (accountNumber.startsWith(oldCode)) {
                        bank.code + accountNumber.removePrefix(oldCode)
                    } else {
                        accountNumber
                    }
                }
                showBankPicker = false
            },
            onDismiss = { showBankPicker = false }
        )
    }
}

@Composable
private fun BankPickerDialog(
    isDark: Boolean,
    selectedCode: String,
    onSelect: (VenezuelanBank) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val dialogBg = if (isDark) Color(0xFF07090D) else Color(0xFFF4F5F3)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)

    val filteredBanks = remember(query) {
        val q = query.trim()
        if (q.isEmpty()) VENEZUELAN_BANKS
        else VENEZUELAN_BANKS.filter {
            it.code.contains(q, ignoreCase = true) || it.name.contains(q, ignoreCase = true)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.75f)
                .border(1.dp, Color(0x2694A3B8), RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = dialogBg)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Selecciona el Banco",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = textSecondary)
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Buscar por código (0134) o nombre...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredBanks, key = { it.code }) { bank ->
                        val selected = bank.code == selectedCode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) Color(0x2610B981)
                                    else if (isDark) Color(0xFF1B1B21) else Color(0xFFF8FAFC)
                                )
                                .clickable { onSelect(bank) }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x2610B981))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = bank.code,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EmeraldLight
                                )
                            }
                            Text(
                                text = bank.name,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            if (selected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = EmeraldLight, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// COMPARATIVA DE PLANES: GRATIS vs TASA VE ULTRA ($0.99/mes o $7.99/año)
// =========================================================================
@Suppress("UNUSED_PARAMETER")
@Composable
fun PlansComparisonDialog(
    isDark: Boolean,
    isUltraUser: Boolean,
    isAdFreePassActive: Boolean = false,
    isRewardedAdLoading: Boolean = false,
    ultraMonthlyPrice: String,
    ultraYearlyPrice: String,
    triggerSource: String = "manual",
    hasMonthlyFreeTrial: Boolean = false,
    monthlyTrialLabel: String? = null,
    hasYearlyFreeTrial: Boolean = false,
    yearlyTrialLabel: String? = null,
    onPurchaseUltraMonthly: () -> Unit,
    onPurchaseUltraYearly: () -> Unit,
    onWatchAdFreePass: (() -> Unit)? = null,
    onRestorePurchases: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val dialogBaseBg = if (isDark) Color(0xFF070C14) else Color(0xFFF6F7F4)
    val textPrimary = if (isDark) Color(0xFFECF0FE) else Color(0xFF0B1220)
    val textSecondary = if (isDark) Color(0xFFA7ABB7) else Color(0xFF475569)
    val dividerColor = if (isDark) GlassTokens.HairlineDark else GlassTokens.HairlineLight

    var selectedYearly by remember { mutableStateOf(false) }

    val (headline, subtitle) = when (triggerSource) {
        "cart_limit", "cart_tax" ->
            "Suma todo tu mercado sin límites" to "Carrito ilimitado, escáner continuo y cálculo de IVA/IGTF"
        "profile_limit", "brand_lock" ->
            "Presenta tus tarjetas con Mi Tienda" to "Tu logo y nombre comercial en cada tarjeta y comprobante"
        "scanner_limit" ->
            "Escanea precios sin pausas ni límites" to "Escáner continuo directo al carrito y cero anuncios"
        "notif_lock", "widget_lock", "quick_calc_lock" ->
            "Convierte sin salir de tus chats" to "Notificación flotante, calculadora rápida y Widget Ultra"
        "bcv_alert_lock" ->
            "Entérate primero de la tasa BCV" to "Aviso puntual cuando publiquen la tasa de mañana + cero anuncios"
        "spread_alert" ->
            "Aprovecha el mejor momento para cambiar" to "Alertas automáticas cuando la brecha BCV/USDT cruce tus límites"
        "ledger_limit", "ledger_banner" ->
            "Lleva tus saldos y vueltos sin límite" to "Registros ilimitados, abonos parciales en Bs. y comprobantes con tu marca"
        "ledger_payment" ->
            "Registra abonos parciales al cambio del día" to "Descuenta abonos en Bs. o divisas y actualiza el saldo al instante"
        "ledger_receipt" ->
            "Comparte comprobantes con tu marca" to "Comprobantes claros y registros ilimitados con Tasa VE Ultra"
        "receipt_ocr_lock" ->
            "Lee capturas de Pago Móvil en 2 seg" to "Detecta el monto en Bs., referencia y equivalente en $ BCV y USDT"
        "v14_welcome_trial" ->
            if (hasMonthlyFreeTrial || hasYearlyFreeTrial) {
                "Prueba Tasa VE Ultra 7 días gratis" to "Cero anuncios, Negocio completo, OCR y alertas BCV/Brecha"
            } else {
                "Descubre Tasa VE Ultra" to "Cero anuncios, Negocio completo, OCR y alertas BCV/Brecha"
            }
        else ->
            "Tasa VE Ultra" to "Potencia tu negocio y tus finanzas sin anuncios ni límites"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .wrapContentHeight()
                .clip(RoundedCornerShape(28.dp))
                .background(dialogBaseBg)
                .amberEmeraldFrame(isDark = isDark, shape = RoundedCornerShape(28.dp))
        ) {
            // Subtle top radial amber/emerald aura
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                if (isDark) Color(0x28F59E0B) else Color(0x1AF59E0B),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Top Badge + Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .glassBtn3dAmber(isDark = isDark)
                            .padding(horizontal = 11.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFFFDE68A) else Color(0xFF92400E),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isUltraUser) "ULTRA ACTIVO" else "TASA VE ULTRA",
                            fontFamily = PlusJakartaSans,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp,
                            color = if (isDark) Color(0xFFFDE68A) else Color(0xFF92400E)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .glassBtn3d(isDark = isDark, shape = CircleShape)
                            .tactileClickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // 2. Hero Headline & Subtitle
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = headline,
                        fontFamily = PlusJakartaSans,
                        fontSize = 20.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = textPrimary
                    )
                    Text(
                        text = subtitle,
                        fontFamily = InterFont,
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                        color = if (isDark) EmeraldLight else Color(0xFF047857),
                        fontWeight = FontWeight.Medium
                    )
                }

                // 3. Active Status Banner OR Plan Selector + CTA
                if (isUltraUser) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassCard(isDark = isDark, shape = RoundedCornerShape(20.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .glassBtn3dEmerald(isDark = isDark, shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = if (isDark) GlassTokens.EmeraldGlowText else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tasa VE Ultra Activo",
                                fontFamily = PlusJakartaSans,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = textPrimary
                            )
                            Text(
                                text = "Todas las funciones 2.0 desbloqueadas y cero publicidad.",
                                fontFamily = InterFont,
                                fontSize = 11.5.sp,
                                color = textSecondary
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassCard(isDark = isDark, shape = RoundedCornerShape(22.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Monthly Glass Card
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .then(
                                        if (!selectedYearly) {
                                            Modifier.amberEmeraldFrame(isDark = isDark, shape = RoundedCornerShape(16.dp))
                                        } else {
                                            Modifier.glassWell(isDark = isDark, shape = RoundedCornerShape(16.dp))
                                        }
                                    )
                                    .tactileClickable {
                                        selectedYearly = false
                                        com.julcer26.tasave.analytics.AnalyticsTracker.logPaywallPlanSelected(
                                            context, "monthly", hasMonthlyFreeTrial
                                        )
                                    }
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (monthlyTrialLabel != null) "MENSUAL · $monthlyTrialLabel" else "MENSUAL",
                                    fontFamily = InterFont,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (monthlyTrialLabel != null) EmeraldLight else textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = ultraMonthlyPrice,
                                    fontFamily = PlusJakartaSans,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = textPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Cancela cuando quieras",
                                    fontFamily = InterFont,
                                    fontSize = 10.sp,
                                    color = textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Yearly Glass Card (Recommended - Save 33%)
                            Column(
                                modifier = Modifier
                                    .weight(1.08f)
                                    .then(
                                        if (selectedYearly) {
                                            Modifier.amberEmeraldFrame(isDark = isDark, shape = RoundedCornerShape(16.dp))
                                        } else {
                                            Modifier.glassWell(isDark = isDark, shape = RoundedCornerShape(16.dp))
                                        }
                                    )
                                    .tactileClickable {
                                        selectedYearly = true
                                        com.julcer26.tasave.analytics.AnalyticsTracker.logPaywallPlanSelected(
                                            context, "yearly", hasYearlyFreeTrial
                                        )
                                    }
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(AmberUltra)
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (yearlyTrialLabel != null) "AHORRA 33% · $yearlyTrialLabel" else "AHORRA 33%",
                                        fontFamily = InterFont,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF0A0F1A),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = ultraYearlyPrice,
                                    fontFamily = PlusJakartaSans,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = textPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Solo \$0.67 / mes",
                                    fontFamily = InterFont,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDark) EmeraldLight else Color(0xFF047857)
                                )
                            }
                        }

                        // Primary CTA Button (Amber-Gold Liquid Glass)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFF59E0B), Color(0xFFD97706))
                                    )
                                )
                                .border(1.dp, Color(0x66FEF3C7), RoundedCornerShape(999.dp))
                                .tactileClickable {
                                    if (selectedYearly) onPurchaseUltraYearly() else onPurchaseUltraMonthly()
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = Color(0xFF0A0F1A),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    selectedYearly && yearlyTrialLabel != null -> "Probar $yearlyTrialLabel ($ultraYearlyPrice)"
                                    selectedYearly -> "Activar Ultra Anual ($ultraYearlyPrice)"
                                    !selectedYearly && monthlyTrialLabel != null -> "Probar $monthlyTrialLabel ($ultraMonthlyPrice)"
                                    else -> "Activar Ultra Mensual ($ultraMonthlyPrice)"
                                },
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = Color(0xFF0A0F1A),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // 4. Updated 2.0 Benefits Matrix (Gratis vs Ultra)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassWell(isDark = isDark, shape = RoundedCornerShape(22.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "BENEFICIOS",
                            modifier = Modifier.weight(1.85f),
                            fontFamily = InterFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = textSecondary
                        )
                        Text(
                            text = "Gratis",
                            modifier = Modifier.weight(0.70f),
                            fontFamily = InterFont,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textSecondary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Ultra",
                            modifier = Modifier.weight(0.95f),
                            fontFamily = PlusJakartaSans,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AmberUltra,
                            textAlign = TextAlign.Center
                        )
                    }
                    HorizontalDivider(color = dividerColor)

                    val rows = listOf(
                        Triple("Cero publicidad en toda la app", "—", "✓ Siempre"),
                        Triple("Cuentas bancarias (Pago Móvil, Zelle)", "∞ Ilimit.", "∞ + Logo"),
                        Triple("Mi Tienda (logo y marca en tarjetas)", "—", "✓ Incluido"),
                        Triple("Venta en vivo (Cesta + Pago Mixto)", "Básico", "✓ Completo"),
                        Triple("Saldos y Vueltos con abonos", "3 reg.", "∞ + Recibos"),
                        Triple("Escáner OCR de precios (ráfaga)", "3/día", "∞ Ilimitado"),
                        Triple("Lector OCR de Pago Móvil", "—", "✓ Al instante"),
                        Triple("Carrito inteligente + IVA / IGTF", "5 prod.", "∞ + IVA/IGTF"),
                        Triple("Alertas BCV mañana y Brecha", "Vista", "✓ Alertas"),
                        Triple("Notificación flotante y Widget", "—", "✓ Activos"),
                        Triple("Conversor 5 monedas y Extras", "✓", "✓")
                    )
                    rows.forEachIndexed { idx, (feature, freeVal, ultraVal) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = feature,
                                modifier = Modifier.weight(1.85f),
                                fontFamily = InterFont,
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                color = textPrimary
                            )
                            Text(
                                text = freeVal,
                                modifier = Modifier.weight(0.70f),
                                fontFamily = InterFont,
                                fontSize = 10.5.sp,
                                color = textSecondary,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                            Text(
                                text = ultraVal,
                                modifier = Modifier.weight(0.95f),
                                fontFamily = InterFont,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (ultraVal == "✓") EmeraldLight else AmberUltra,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                        if (idx < rows.lastIndex) {
                            HorizontalDivider(color = dividerColor.copy(alpha = 0.5f))
                        }
                    }
                }

                // 5. Restore Subscription + Legal Notice
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .glassBtn3d(isDark = isDark)
                            .tactileClickable(onClick = onRestorePurchases)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Restaurar suscripción",
                            fontFamily = InterFont,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textSecondary
                        )
                    }
                }

                Text(
                    text = if (hasMonthlyFreeTrial || hasYearlyFreeTrial) {
                        "Incluye prueba gratis para cuentas elegibles; al finalizar los 7 días se renueva automáticamente por el precio del plan elegido vía Google Play salvo cancelación previa en Google Play > Suscripciones. Reembolsos sujetos a las políticas de Google Play."
                    } else {
                        "La suscripción Ultra se renueva automáticamente por el período elegido a través de Google Play salvo cancelación al menos 24 h antes del vencimiento desde Google Play > Suscripciones. Reembolsos sujetos a las políticas de Google Play."
                    },
                    fontFamily = InterFont,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    color = textSecondary.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
