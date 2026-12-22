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
import com.julcer26.tasave.ui.RateSelectorCard
import com.julcer26.tasave.ui.TasaVeUiState
import com.julcer26.tasave.ui.VeNumberFormat
import com.julcer26.tasave.ui.VenezuelanNumberVisualTransformation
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
    onOpenPlansWithTrigger: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val cardBg = if (isDark) Color(0xFF141418) else Color.White
    val borderCol = if (isDark) Color(0x1F94A3B8) else Color(0x19475569)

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
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TopBannerAd(isDark = isDark, isUltraUser = isUltraUser, isAdFreePassActive = isAdFreePassActive)

        // Summary Header Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(cardBg)
                .border(1.dp, borderCol, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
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
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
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
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color(0xFF1C1F26) else Color(0xFFF1F5F9))
                        .border(1.dp, borderCol, RoundedCornerShape(12.dp))
                        .clickable { showBudgetDialog = true }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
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

            // IVA & IGTF Quick Toggles (Ultra Exclusive)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = effectiveApplyIva,
                    onClick = {
                        if (!isUltraUser || !onToggleIva()) {
                            Toast.makeText(
                                context,
                                "IVA automático es exclusivo de Tasa VE Ultra ($ultraPrice)",
                                Toast.LENGTH_SHORT
                            ).show()
                            onOpenPlans()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    label = {
                        Text(
                            text = if (isUltraUser) "IVA 16%" else "IVA 16% • ULTRA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = when {
                                !isUltraUser -> Icons.Default.Lock
                                effectiveApplyIva -> Icons.Default.CheckCircle
                                else -> Icons.Default.AddCircleOutline
                            },
                            contentDescription = null,
                            tint = if (!isUltraUser) AmberUltra else LocalContentColor.current,
                            modifier = Modifier.size(15.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0x2610B981),
                        selectedLabelColor = EmeraldLight,
                        selectedLeadingIconColor = EmeraldLight
                    )
                )
                FilterChip(
                    selected = effectiveApplyIgtf,
                    onClick = {
                        if (!isUltraUser || !onToggleIgtf()) {
                            Toast.makeText(
                                context,
                                "IGTF automático es exclusivo de Tasa VE Ultra ($ultraPrice)",
                                Toast.LENGTH_SHORT
                            ).show()
                            onOpenPlans()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    label = {
                        Text(
                            text = if (isUltraUser) "IGTF 3%" else "IGTF 3% • ULTRA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = when {
                                !isUltraUser -> Icons.Default.Lock
                                effectiveApplyIgtf -> Icons.Default.CheckCircle
                                else -> Icons.Default.AddCircleOutline
                            },
                            contentDescription = null,
                            tint = if (!isUltraUser) AmberUltra else LocalContentColor.current,
                            modifier = Modifier.size(15.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0x26F59E0B),
                        selectedLabelColor = AmberUltra,
                        selectedLeadingIconColor = AmberUltra
                    )
                )
                Spacer(modifier = Modifier.weight(1f))
                if (cartItems.isNotEmpty()) {
                    IconButton(onClick = onClearCart) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Vaciar carrito",
                            tint = Color(0xFFEF4444)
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
                    Button(
                        onClick = {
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
                        },
                        modifier = Modifier
                            .weight(1.25f)
                            .heightIn(min = 40.dp),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0x2610B981),
                            contentColor = EmeraldLight
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Resumen (IMG)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            sharePlainText(context, "Compartir presupuesto", quoteText)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 40.dp),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        border = BorderStroke(1.dp, borderCol)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = textPrimary
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "WhatsApp",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textPrimary
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Presupuesto Tasa VE", quoteText))
                            Toast.makeText(context, "Presupuesto copiado", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.heightIn(min = 40.dp),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        border = BorderStroke(1.dp, borderCol)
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
        }

        // Action Buttons: Scan or Manual Add
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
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
                },
                modifier = Modifier
                    .weight(1.3f)
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Emerald,
                    contentColor = Color.Black
                )
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_price_scanner_123),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Escanear al carrito", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
            }

            OutlinedButton(
                onClick = {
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
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, borderCol)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp), tint = textPrimary)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Agregar", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = textPrimary)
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
                        text = "Apunta la cámara a las etiquetas del supermercado o agrega productos manualmente. Toca cualquier producto para editar su nombre o precio.",
                        fontSize = 12.sp,
                        color = textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(
                    items = cartItems,
                    key = { it.id }
                ) { item ->
                    val lineUsd = item.unitPriceUsd * item.quantity
                    val lineVes = lineUsd * usdRate
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (item.isChecked) cardBg.copy(alpha = 0.62f) else cardBg)
                            .border(
                                1.dp,
                                if (item.isChecked) EmeraldLight.copy(alpha = 0.35f) else borderCol,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { editingItem = item }
                            .padding(horizontal = 10.dp, vertical = 10.dp),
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

    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val dialogBg = if (isDark) Color(0xFF14161D) else Color.White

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

    val dialogBg = if (isDark) Color(0xFF141418) else Color.White
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val borderCol = if (isDark) Color(0x2694A3B8) else Color(0x1F475569)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .border(1.dp, borderCol, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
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
    onOpenPlansWithTrigger: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val cardBg = if (isDark) Color(0xFF141418) else Color.White
    val borderCol = if (isDark) Color(0x1F94A3B8) else Color(0x19475569)
    val surfaceMuted = if (isDark) Color(0xFF1B1C22) else Color(0xFFF1F5F9)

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
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TopBannerAd(isDark = isDark, isUltraUser = isUltraUser, isAdFreePassActive = isAdFreePassActive)

        if (selectedTool != null) {
            // Clean minimal back header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(cardBg)
                        .border(1.dp, borderCol, CircleShape)
                        .clickable { selectedTool = null },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver a Extras",
                        tint = EmeraldLight,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedTool!!.title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Extras",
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
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.Black)
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Compartir imagen", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        } else {
            // 1. Clean Top Reference Strip ($ BCV vs USDT)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardBg)
                    .border(1.dp, borderCol, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column {
                        Text("DÓLAR BCV", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = textSecondary, letterSpacing = 0.6.sp)
                        Text("Bs. ${formatDec2(usdRate)}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = textPrimary)
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(22.dp)
                            .background(borderCol)
                    )
                    Column {
                        Text("USDT", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = textSecondary, letterSpacing = 0.6.sp)
                        Text("Bs. ${formatDec2(usdtRate)}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = textPrimary)
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0x20F59E0B))
                        .border(1.dp, Color(0x45F59E0B), RoundedCornerShape(999.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "${if (spreadUsdtVsBcv >= 0) "+" else ""}${formatDec2(spreadUsdtVsBcv)}%",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AmberUltra
                    )
                }
            }

            // 2. HERRAMIENTAS — Full-width sleek interactive cards (zero truncation!)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "HERRAMIENTAS",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldLight,
                    letterSpacing = 0.9.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                val toolCards = listOf(
                    Triple(
                        UtilTool.COMPARE,
                        Icons.AutoMirrored.Filled.CompareArrows,
                        Pair(EmeraldLight, "Compara si te conviene pagar en Bs. vendiendo USDT, efectivo o Zelle.")
                    ),
                    Triple(
                        UtilTool.SPLIT,
                        Icons.Default.Group,
                        Pair(PurpleZelle, "Reparte la cuenta entre amigos y comparte la imagen resumen.")
                    )
                )

                toolCards.forEach { (tool, icon, meta) ->
                    val (accent, desc) = meta
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(cardBg)
                            .border(1.dp, borderCol, RoundedCornerShape(20.dp))
                            .clickable {
                                selectedTool = tool
                                onTrackUtilTool(tool.analyticsKey)
                            }
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(13.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(accent.copy(alpha = 0.15f))
                                .border(1.dp, accent.copy(alpha = 0.30f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = tool.title,
                                tint = accent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = tool.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Text(
                                text = desc,
                                fontSize = 11.5.sp,
                                color = textSecondary,
                                lineHeight = 15.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(surfaceMuted),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Abrir",
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // 3. ACCESO RÁPIDO — Lector Pago Móvil, Notificación flotante y Aviso BCV (Ultra)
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
                    text = "ACCESO RÁPIDO",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldLight,
                    letterSpacing = 0.9.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                // Lector de capturas Pago Móvil (1 toque desde galería o compartir desde WhatsApp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(cardBg)
                        .border(1.dp, borderCol, RoundedCornerShape(20.dp))
                        .clickable {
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
                                    androidx.activity.result.PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AmberUltra.copy(alpha = 0.14f))
                            .border(1.dp, AmberUltra.copy(alpha = 0.28f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                            contentDescription = "Lector Pago Móvil",
                            tint = AmberUltra,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Lector Pago Móvil",
                                fontSize = 14.sp,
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
                                    color = AmberUltra,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                        Text(
                            text = "Elige una captura o compártela desde WhatsApp para convertir el monto en Bs. al instante.",
                            fontSize = 11.5.sp,
                            color = textSecondary,
                            lineHeight = 15.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(surfaceMuted),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Abrir",
                            tint = AmberUltra,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(cardBg)
                        .border(1.dp, borderCol, RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Emerald.copy(alpha = 0.14f))
                            .border(1.dp, Emerald.copy(alpha = 0.28f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = EmeraldLight,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Notificación flotante",
                                fontSize = 14.sp,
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
                                    color = AmberUltra,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                        Text(
                            text = "Notificación fija con tasas, calculadora flotante y copia tu Pago Móvil.",
                            fontSize = 11.5.sp,
                            color = textSecondary,
                            lineHeight = 15.sp
                        )
                    }
                    Switch(
                        checked = isUltraUser && persistentNotifEnabled,
                        onCheckedChange = { enable ->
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
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Emerald,
                            checkedTrackColor = Color(0x4D10B981)
                        )
                    )
                }

                // Alerta local: Nueva tasa BCV mañana publicada (Ultra opt-in)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(cardBg)
                        .border(1.dp, borderCol, RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AmberUltra.copy(alpha = 0.14f))
                            .border(1.dp, AmberUltra.copy(alpha = 0.28f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = AmberUltra,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Aviso nueva tasa BCV",
                                fontSize = 14.sp,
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
                                    color = AmberUltra,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                        Text(
                            text = "Recibe una notificación puntual cuando salga la tasa BCV de mañana.",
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
    sectionMode: Int = 0, // 0 = Mis Datos, 1 = Pago Mixto
    todaySales: List<DailySaleRecord> = emptyList(),
    onRecordSale: (amountVes: Double, amountUsd: Double, summary: String, itemsCount: Int, profileLabel: String) -> Unit = { _, _, _, _, _ -> },
    onDeleteSale: (Long) -> Unit = {},
    onClearTodaySales: () -> Unit = {},
    onOpenPlans: () -> Unit,
    onOpenPlansWithTrigger: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val cardBg = if (isDark) Color(0xFF141418) else Color.White
    val borderCol = if (isDark) Color(0x1F94A3B8) else Color(0x19475569)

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
    var showQrPaymentDialog by remember { mutableStateOf(false) }
    var qrProfileOverrideId by remember { mutableStateOf<Long?>(null) }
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

    val shareSummaryText = remember(result, paidSummaryText, rateLabel, rateDecimals, activeRate, selectedProfile, isUltraUser, customBrandName) {
        buildString {
            if (result.totalUsd > 0.005) {
                val brandHeader = if (isUltraUser && customBrandName.isNotBlank()) customBrandName.trim() else "Tasa VE"
                appendLine("*$brandHeader • Instrucciones de Pago*")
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TopBannerAd(isDark = isDark, isUltraUser = isUltraUser, isAdFreePassActive = isAdFreePassActive)

        DailySalesSummaryStrip(
            isDark = isDark,
            todaySales = todaySales,
            onClick = { showSalesLogDialog = true }
        )

        // 1. MIS DATOS (Perfiles ilimitados gratis para Pago Móvil / Zelle / Binance)
        val storageHelper = remember(context) { com.julcer26.tasave.data.LocalStorageHelper(context) }
        var hideSensitiveData by remember { mutableStateOf(storageHelper.isHideSensitiveData()) }

        if (sectionMode == 0) Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(cardBg)
                .border(1.dp, borderCol, RoundedCornerShape(20.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mis Perfiles (${paymentProfiles.size})",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Text(
                        text = if (hideSensitiveData) {
                            "Datos ocultos • Toca el ojo para mostrar"
                        } else {
                            "Copia en 1 toque listo para pegar en tu banco"
                        },
                        fontSize = 10.5.sp,
                        color = if (hideSensitiveData) AmberUltra else textSecondary
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                if (hideSensitiveData) Color(0x29F59E0B)
                                else if (isDark) Color(0x1AFFFFFF) else Color(0x140F172A)
                            )
                            .border(
                                width = 1.dp,
                                color = if (hideSensitiveData) Color(0x88F59E0B) else borderCol,
                                shape = CircleShape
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
                            contentDescription = if (hideSensitiveData) "Mostrar datos sensibles" else "Ocultar datos sensibles",
                            tint = if (hideSensitiveData) AmberUltra else textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    FilledTonalButton(
                        onClick = {
                            editingProfile = null
                            showProfileDialog = true
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Nuevo",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (paymentProfiles.isEmpty()) {
                Button(
                    onClick = {
                        editingProfile = null
                        showProfileDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.Black)
                ) {
                    Icon(Icons.Default.AccountBalance, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Crea tu primer Pago Móvil en 20s", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    paymentProfiles.forEach { profile ->
                        val isSelected = profile.id == selectedProfile?.id
                        val badgeBg = when (profile.type) {
                            PaymentMethodType.PAGO_MOVIL -> Color(0x2610B981)
                            PaymentMethodType.BANK_ACCOUNT -> Color(0x2660A5FA)
                            PaymentMethodType.ZELLE -> Color(0x26A855F7)
                            PaymentMethodType.BINANCE -> Color(0x26F59E0B)
                        }
                        val badgeTextCol = when (profile.type) {
                            PaymentMethodType.PAGO_MOVIL -> EmeraldLight
                            PaymentMethodType.BANK_ACCOUNT -> BlueEuro
                            PaymentMethodType.ZELLE -> PurpleZelle
                            PaymentMethodType.BINANCE -> AmberUltra
                        }
                        val badgeLabel = when (profile.type) {
                            PaymentMethodType.PAGO_MOVIL -> "PAGO MÓVIL"
                            PaymentMethodType.BANK_ACCOUNT -> "CUENTA"
                            PaymentMethodType.ZELLE -> "ZELLE"
                            PaymentMethodType.BINANCE -> "BINANCE PAY"
                        }
                        val rawSub = when (profile.type) {
                            PaymentMethodType.PAGO_MOVIL ->
                                "${profile.formattedBank()} • ${profile.formattedDoc()} • ${profile.formattedPhone()}"
                            PaymentMethodType.BANK_ACCOUNT ->
                                "${profile.formattedBank()} • ${profile.accountNumber}"
                            PaymentMethodType.ZELLE ->
                                listOf(profile.digitalIdentifier, profile.accountHolder)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" • ")
                                    .ifBlank { "Cuenta Zelle" }
                            PaymentMethodType.BINANCE ->
                                listOf(profile.digitalIdentifier, profile.accountHolder)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" • ")
                                    .ifBlank { "Binance Pay" }
                        }
                        val sub = if (hideSensitiveData) {
                            when (profile.type) {
                                PaymentMethodType.PAGO_MOVIL -> {
                                    val docTail = profile.formattedDoc().takeLast(3)
                                    val phoneTail = profile.formattedPhone().takeLast(3)
                                    "${profile.formattedBank()} • ••••$docTail • ••••$phoneTail"
                                }
                                PaymentMethodType.BANK_ACCOUNT -> {
                                    val accTail = profile.accountNumber.takeLast(4)
                                    "${profile.formattedBank()} • •••• •••• $accTail"
                                }
                                PaymentMethodType.ZELLE -> "•••••• • Cuenta Zelle protegida"
                                PaymentMethodType.BINANCE -> "•••••• • Binance Pay protegido"
                            }
                        } else {
                            rawSub
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) {
                                        if (isDark) Color(0x1F10B981) else Color(0x1410B981)
                                    } else {
                                        if (isDark) Color(0xFF1B1B21) else Color(0xFFF8FAFC)
                                    }
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) Emerald else borderCol,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    onSelectProfile(if (isSelected) null else profile.id)
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isSelected) EmeraldLight else textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(badgeBg)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = badgeLabel,
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = badgeTextCol
                                            )
                                        }
                                        Text(
                                            text = profile.displayTitle(),
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = sub,
                                        fontSize = 10.5.sp,
                                        color = textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        editingProfile = profile
                                        showProfileDialog = true
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Editar",
                                        tint = textSecondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteProfile(profile.id) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Eliminar",
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }

                            // Clean 2-button action row: Copiar datos + Mostrar QR
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0x2610B981))
                                        .clickable {
                                            val copyText = profile.formatBankAutoPaste().ifBlank { rawSub }
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                            cm.setPrimaryClip(android.content.ClipData.newPlainText("Perfil Tasa VE", copyText))
                                            com.julcer26.tasave.analytics.AnalyticsTracker.logProfileCopiedQuick(
                                                context, "profiles_tab", profile.type.name
                                            )
                                            Toast.makeText(context, "Datos copiados listos para tu banco", Toast.LENGTH_SHORT).show()
                                        }
                                        .padding(vertical = 8.dp, horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = null,
                                        tint = EmeraldLight,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Copiar datos",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldLight,
                                        maxLines = 1
                                    )
                                }

                                if (profile.type == PaymentMethodType.PAGO_MOVIL) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isDark) Color(0x14FFFFFF) else Color(0x0F0F172A))
                                            .border(1.dp, borderCol, RoundedCornerShape(10.dp))
                                            .clickable {
                                                if (isUltraUser) {
                                                    qrProfileOverrideId = profile.id
                                                    showQrPaymentDialog = true
                                                } else {
                                                    (onOpenPlansWithTrigger?.invoke("qr_payment_lock") ?: onOpenPlans())
                                                }
                                            }
                                            .padding(vertical = 8.dp, horizontal = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (isUltraUser) Icons.Default.QrCode2 else Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = if (isUltraUser) textPrimary else AmberUltra,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = if (isUltraUser) "Mostrar QR" else "QR ★",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isUltraUser) textPrimary else AmberUltra,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. CESTA DE VENTA + RATE SELECTOR & PAGO MIXTO (only shown in Venta tab)
        if (sectionMode == 1) Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(cardBg)
                .border(1.dp, borderCol, RoundedCornerShape(20.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (saleBasketItems.isEmpty()) "Cesta de Venta" else "Cesta de Venta (${saleBasketItems.sumOf { it.quantity }})",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Text(
                        text = "Agrega productos en vivo para cobrar y registrar",
                        fontSize = 10.5.sp,
                        color = textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (saleBasketItems.isNotEmpty()) {
                        IconButton(
                            onClick = { saleBasketItems = emptyList() },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Limpiar cesta",
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    FilledTonalButton(
                        onClick = { showAddSaleItemDialog = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Producto", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (saleBasketItems.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    saleBasketItems.forEach { item ->
                        val itemTotalUsd = item.unitPriceUsd * item.quantity
                        val itemTotalVes = itemTotalUsd * activeRate
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isDark) Color(0xFF1B1B21) else Color(0xFFF8FAFC))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$${VeNumberFormat.formatMoney(itemTotalUsd)} • Bs. ${VeNumberFormat.formatMoney(itemTotalVes)}",
                                    fontSize = 10.5.sp,
                                    color = EmeraldLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(if (isDark) Color(0x1AFFFFFF) else Color(0x140F172A))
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
                                    Text("-", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                                }
                                Text(
                                    text = "${item.quantity}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x2610B981))
                                        .clickable {
                                            saleBasketItems = saleBasketItems.map {
                                                if (it.id == item.id) it.copy(quantity = it.quantity + 1) else it
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("+", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = EmeraldLight)
                                }
                            }
                        }
                    }
                }

                // Total Cesta + Quick QR button right here
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x1A10B981))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total cesta", fontSize = 10.sp, color = textSecondary)
                        Text(
                            text = "Bs. ${VeNumberFormat.formatMoney(saleBasketTotalUsd * activeRate)}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldLight
                        )
                    }
                    Text(
                        text = "$${VeNumberFormat.formatMoney(saleBasketTotalUsd)}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = textPrimary
                    )
                }

                Button(
                    onClick = {
                        if (isUltraUser) {
                            qrProfileOverrideId = selectedProfileId
                            showQrPaymentDialog = true
                        } else {
                            (onOpenPlansWithTrigger?.invoke("qr_payment_lock") ?: onOpenPlans())
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color(0xFF04130D))
                ) {
                    Icon(
                        imageVector = if (isUltraUser) Icons.Default.QrCode2 else Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isUltraUser) "Mostrar QR y registrar venta" else "Mostrar QR en caja ★ ULTRA",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 2. RATE SELECTOR & SACA TU CUENTA (only shown in Venta tab)
        if (sectionMode == 1) Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Triple("USD_BCV", effectiveUsdBcv, "USD BCV"),
                Triple("EUR_BCV", effectiveEurBcv, "EUR BCV"),
                Triple("USDT", uiState.usdtParalelo, "USDT")
            ).forEach { (key, info, label) ->
                RateSelectorCard(
                    modifier = Modifier.weight(1f),
                    key = key,
                    rateInfo = info,
                    customLabel = label,
                    isDark = isDark,
                    isSelected = selectedRateKey == key,
                    onSelect = { selectedRateKey = key }
                )
            }
        }

        // Inputs Card
        if (sectionMode == 1) Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(cardBg)
                .border(1.dp, borderCol, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SACA TU CUENTA",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldLight,
                    letterSpacing = 0.6.sp
                )
                if (cartTotalUsd > 0.005) {
                    TextButton(
                        onClick = {
                            totalUsdStr = VeNumberFormat.toCanonicalFixed(cartTotalUsd, decimals = 2)
                            Toast.makeText(context, "Total del carrito cargado", Toast.LENGTH_SHORT).show()
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier.height(26.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCartCheckout,
                            contentDescription = null,
                            tint = EmeraldLight,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Traer carrito ($${VeNumberFormat.formatMoney(cartTotalUsd)})",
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
                label = { Text("Total de la cuenta ($)") },
                placeholder = { Text("Ej. 25,00") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            if (deposits.isEmpty()) {
                OutlinedButton(
                    onClick = {
                        deposits = listOf(
                            PaymentDeposit(id = nextDepositId, currency = PaymentDepositCurrency.USD)
                        )
                        nextDepositId += 1L
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 42.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, borderCol)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = EmeraldLight,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "¿Tiene abono? Agregar abono",
                        fontSize = 12.sp,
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
                        text = "ABONADO",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldLight,
                        letterSpacing = 0.6.sp
                    )
                    TextButton(
                        onClick = {
                            val usedCurrencies = deposits.map { it.currency }.toSet()
                            val suggestedNext = PaymentDepositCurrency.entries.firstOrNull { it !in usedCurrencies }
                                ?: PaymentDepositCurrency.VES
                            deposits = deposits + PaymentDeposit(
                                id = nextDepositId,
                                currency = suggestedNext
                            )
                            nextDepositId += 1L
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = EmeraldLight,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Agregar otro abono",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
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
        val isChange = result.changeUsd > 0.005
        val isPaidExact = result.totalUsd > 0 && result.remainingUsd <= 0.005 && !isChange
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

        // Solicitud de Pago con QR (Ultra) - in Pago Mixto
        if (sectionMode == 1) Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(cardBg)
                .border(
                    width = 1.dp,
                    color = if (isUltraUser) Color(0x4D10B981) else borderCol,
                    shape = RoundedCornerShape(18.dp)
                )
                .clickable {
                    if (isUltraUser) {
                        qrProfileOverrideId = selectedProfileId
                        showQrPaymentDialog = true
                    } else {
                        (onOpenPlansWithTrigger?.invoke("qr_payment_lock") ?: onOpenPlans())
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
                Icon(
                    imageVector = Icons.Default.QrCode2,
                    contentDescription = "Solicitud de Pago QR",
                    tint = if (isUltraUser) EmeraldLight else AmberUltra,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Solicitud de pago con QR",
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
                Text(
                    text = "Muestra tu QR oficial del banco con monto y registra ventas",
                    fontSize = 10.5.sp,
                    color = textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = if (isUltraUser) Icons.Default.ChevronRight else Icons.Default.Lock,
                contentDescription = null,
                tint = if (isUltraUser) EmeraldLight else AmberUltra,
                modifier = Modifier.size(18.dp)
            )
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
                            "Activa tu Perfil personalizado con Tasa VE Ultra.",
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
                        contentDescription = "Imagen de perfil personalizado",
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
                        customBrandName.ifBlank { "Perfil personalizado" }
                    } else {
                        "Perfil personalizado"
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
                contentDescription = "Configurar perfil personalizado",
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

        Button(
            onClick = {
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
                    captionText = bankAutoPasteText.ifBlank { shareSummaryText },
                    customBrandName = if (isUltraUser) customBrandName.takeIf { it.isNotBlank() } else null,
                    customBrandLogoFile = if (isUltraUser) customLogoFile else null,
                    paidSummaryOverride = paidSummaryText.takeIf { it.isNotBlank() }
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.Black)
        ) {
            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Compartir perfil", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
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

    if (showQrPaymentDialog) {
        val basketQty = saleBasketItems.sumOf { it.quantity }.coerceAtLeast(1)
        val basketSummary = if (saleBasketItems.isNotEmpty()) {
            saleBasketItems.take(3).joinToString(", ") { item ->
                if (item.quantity > 1) "${item.quantity}x ${item.name}" else item.name
            }.let { base ->
                if (saleBasketItems.size > 3) "$base +${saleBasketItems.size - 3} más" else base
            }
        } else ""
        QrPaymentRequestDialog(
            isDark = isDark,
            paymentProfiles = paymentProfiles,
            initialProfileId = qrProfileOverrideId ?: selectedProfileId,
            initialAmountUsd = if (totalUsd > 0.005) totalUsd else null,
            initialConcept = basketSummary,
            initialItemsCount = basketQty,
            usdBcv = usdBcvRate,
            eurBcv = eurBcvRate,
            usdt = usdtRate,
            customBrandName = customBrandName,
            onSaleRegistered = { ves, usd, summaryTxt, count, profLbl ->
                onRecordSale(ves, usd, summaryTxt, count, profLbl)
                if (saleBasketItems.isNotEmpty()) {
                    saleBasketItems = emptyList()
                }
            },
            onDismiss = {
                showQrPaymentDialog = false
                qrProfileOverrideId = null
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
    val dialogBg = if (isDark) Color(0xFF141418) else Color.White
    val subCardBg = if (isDark) Color(0xFF1B1C22) else Color(0xFFF8FAFC)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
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
                            text = "Perfil personalizado",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = "Muestra tu nombre y foto o logo al compartir tu perfil.",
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
    val dialogBg = if (isDark) Color(0xFF141418) else Color.White
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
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
    val dialogBg = if (isDark) Color(0xFF141418) else Color.White
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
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
    val dialogBg = if (isDark) Color(0xFF0E0E11) else Color(0xFFF8FAFC)
    val cardBg = if (isDark) Color(0xFF17171D) else Color.White
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)

    var selectedYearly by remember { mutableStateOf(false) }

    val (headline, subtitle) = when (triggerSource) {
        "cart_limit", "cart_tax" ->
            "Suma todo tu mercado sin límites" to "Carrito ilimitado, escáner continuo y cálculo de IVA/IGTF"
        "profile_limit", "brand_lock" ->
            "Presenta tus tarjetas con tu marca" to "Tu logo y nombre comercial en cada tarjeta de pago"
        "qr_payment_lock" ->
            "Muestra tu QR del banco con el monto exacto" to "Carga tu QR oficial, muéstralo directo desde el Carrito y lleva tu registro de ventas del día"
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
                "Prueba Tasa VE Ultra 7 días gratis" to "Cero anuncios, lector de Pago Móvil, carrito ilimitado y alertas BCV"
            } else {
                "Descubre lo nuevo de Tasa VE Ultra" to "Cero anuncios, lector de Pago Móvil, carrito ilimitado y alertas BCV"
            }
        else ->
            "Tasa VE Ultra" to "Cero publicidad y todas las funciones ilimitadas"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .wrapContentHeight()
                .border(1.dp, Color(0x33F59E0B), RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = headline,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = textPrimary
                        )
                        Text(
                            text = subtitle,
                            fontSize = 11.5.sp,
                            color = EmeraldLight,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = textSecondary)
                    }
                }

                // Ultra CTA Card (Annual anchored first - Save 33%)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x2AF59E0B), Color(0x12F59E0B))
                            )
                        )
                        .border(1.dp, Color(0x66F59E0B), RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isUltraUser) "Tasa VE Ultra Activo ⭐" else "Elige tu plan Ultra",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = textPrimary
                    )
                    if (!isUltraUser) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Monthly Option (First & Preselected)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (!selectedYearly) Color(0x33F59E0B) else cardBg
                                    )
                                    .border(
                                        width = if (!selectedYearly) 2.dp else 1.dp,
                                        color = if (!selectedYearly) AmberUltra else Color(0x3394A3B8),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable {
                                        selectedYearly = false
                                        com.julcer26.tasave.analytics.AnalyticsTracker.logPaywallPlanSelected(
                                            context, "monthly", hasMonthlyFreeTrial
                                        )
                                    }
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = if (monthlyTrialLabel != null) "MENSUAL • $monthlyTrialLabel" else "MENSUAL",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (monthlyTrialLabel != null) EmeraldLight else textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = ultraMonthlyPrice,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = textPrimary
                                )
                                Text(
                                    text = "Cancela cuando quieras",
                                    fontSize = 10.sp,
                                    color = textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Yearly Option (Second, Save 33%)
                            Column(
                                modifier = Modifier
                                    .weight(1.08f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (selectedYearly) Color(0x33F59E0B) else cardBg
                                    )
                                    .border(
                                        width = if (selectedYearly) 2.dp else 1.dp,
                                        color = if (selectedYearly) AmberUltra else Color(0x3394A3B8),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable {
                                        selectedYearly = true
                                        com.julcer26.tasave.analytics.AnalyticsTracker.logPaywallPlanSelected(
                                            context, "yearly", hasYearlyFreeTrial
                                        )
                                    }
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(AmberUltra)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (yearlyTrialLabel != null) "AHORRA 33% • $yearlyTrialLabel" else "AHORRA 33%",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = ultraYearlyPrice,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = textPrimary
                                )
                                Text(
                                    text = "Solo $0.67 / mes",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = EmeraldLight
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (selectedYearly) onPurchaseUltraYearly() else onPurchaseUltraMonthly()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberUltra,
                                contentColor = Color.Black
                            )
                        ) {
                            Icon(Icons.Default.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    selectedYearly && yearlyTrialLabel != null -> "Probar $yearlyTrialLabel ($ultraYearlyPrice)"
                                    selectedYearly -> "Activar Ultra Anual ($ultraYearlyPrice)"
                                    !selectedYearly && monthlyTrialLabel != null -> "Probar $monthlyTrialLabel ($ultraMonthlyPrice)"
                                    else -> "Activar Ultra Mensual ($ultraMonthlyPrice)"
                                },
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp
                            )
                        }
                    } else {
                        Text(
                            text = "Tienes todas las funciones activas y cero anuncios.",
                            fontSize = 11.5.sp,
                            color = EmeraldLight,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Compact Benefits Comparison Table (Gratis vs Ultra)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(cardBg)
                        .border(1.dp, Color(0x1F94A3B8), RoundedCornerShape(20.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("Función", modifier = Modifier.weight(1.8f), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = textSecondary)
                        Text("Gratis", modifier = Modifier.weight(0.75f), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = textSecondary, textAlign = TextAlign.Center)
                        Text("Ultra", modifier = Modifier.weight(0.85f), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = AmberUltra, textAlign = TextAlign.Center)
                    }
                    HorizontalDivider(color = Color(0x1A94A3B8))

                    val rows = listOf(
                        listOf("Cero publicidad en toda la app", "—", "✓ Siempre"),
                        listOf("Escáner continuo de precios", "3/día", "∞ Ráfaga"),
                        listOf("Carrito inteligente + IVA/IGTF", "5 prod.", "∞ + IVA/IGTF"),
                        listOf("Perfiles bancarios + tu logo", "1 perfil", "∞ + Logo"),
                        listOf("Notificación flotante y Widget Ultra", "—", "✓"),
                        listOf("Lector de capturas Pago Móvil (OCR)", "—", "✓"),
                        listOf("Aviso puntual nueva tasa BCV mañana", "—", "✓"),
                        listOf("Conversor 5 monedas, Calendario y Extras", "✓", "✓")
                    )
                    rows.forEach { cols ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(cols[0], modifier = Modifier.weight(1.8f), fontSize = 11.sp, color = textPrimary)
                            Text(cols[1], modifier = Modifier.weight(0.75f), fontSize = 11.sp, color = textSecondary, textAlign = TextAlign.Center)
                            Text(cols[2], modifier = Modifier.weight(0.85f), fontSize = 11.sp, color = AmberUltra, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onRestorePurchases) {
                        Text("Restaurar suscripción", fontSize = 11.sp, color = textSecondary)
                    }
                }

                Text(
                    text = if (hasMonthlyFreeTrial || hasYearlyFreeTrial) {
                        "Incluye prueba gratis para cuentas elegibles; al finalizar los 7 días se renueva automáticamente por el precio del plan elegido vía Google Play salvo cancelación previa en Google Play > Suscripciones. Reembolsos sujetos a las políticas de Google Play."
                    } else {
                        "La suscripción Ultra se renueva automáticamente por el período elegido a través de Google Play salvo cancelación al menos 24 h antes del vencimiento desde Google Play > Suscripciones. Reembolsos sujetos a las políticas de Google Play."
                    },
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    color = textSecondary.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
