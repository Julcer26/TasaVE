package com.julcer26.tasave.ui

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.julcer26.tasave.ads.InterstitialAdManager
import com.julcer26.tasave.ads.RewardedAdManager
import com.julcer26.tasave.ads.TopBannerAd
import com.julcer26.tasave.data.TasaVeRepository
import com.julcer26.tasave.feedback.FeedbackReporter
import com.julcer26.tasave.feedback.FeedbackSubmission
import com.julcer26.tasave.feedback.FeedbackSubmitResult
import com.julcer26.tasave.feedback.FeedbackType
import com.julcer26.tasave.scanner.PriceScannerDialog
import com.julcer26.tasave.share.ShareCardGenerator
import com.julcer26.tasave.ui.theme.InterFont
import com.julcer26.tasave.ui.theme.PlusJakartaSans
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.julcer26.tasave.BuildConfig
import com.julcer26.tasave.R
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.julcer26.tasave.analytics.AnalyticsTracker
import com.julcer26.tasave.calendar.BcvCalendarHelper
import com.julcer26.tasave.data.ConversionHistory
import com.julcer26.tasave.data.RateInfo
import com.julcer26.tasave.ultra.AppTab
import com.julcer26.tasave.ultra.CartTab
import com.julcer26.tasave.ultra.CheckoutTab
import com.julcer26.tasave.ultra.DebtLedgerTab
import com.julcer26.tasave.ultra.MarketTab
import com.julcer26.tasave.ultra.PlansComparisonDialog
import com.julcer26.tasave.ultra.RateSnapshot
import com.julcer26.tasave.ultra.SpreadInsightDialog
import com.julcer26.tasave.ultra.UltraMath
import com.julcer26.tasave.ultra.UserTier
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TasaVeScreen(
    viewModel: TasaVeViewModel,
    activity: Activity? = null,
    widgetAction: String? = null,
    onConsumeWidgetAction: () -> Unit = {}
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val coroutineScope = rememberCoroutineScope()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val isUltraUser by viewModel.isUltraUser.collectAsStateWithLifecycle()
    val debugTier by viewModel.debugTier.collectAsStateWithLifecycle()
    val ultraMonthlyPrice by viewModel.ultraMonthlyPrice.collectAsStateWithLifecycle()
    val ultraYearlyPrice by viewModel.ultraYearlyPrice.collectAsStateWithLifecycle()
    val hasMonthlyFreeTrial by viewModel.hasMonthlyFreeTrial.collectAsStateWithLifecycle()
    val monthlyTrialLabel by viewModel.monthlyTrialLabel.collectAsStateWithLifecycle()
    val hasYearlyFreeTrial by viewModel.hasYearlyFreeTrial.collectAsStateWithLifecycle()
    val yearlyTrialLabel by viewModel.yearlyTrialLabel.collectAsStateWithLifecycle()
    val purchaseStatus by viewModel.purchaseStatusMessage.collectAsStateWithLifecycle()
    val historyList by viewModel.historyState.collectAsStateWithLifecycle()
    val remainingFreeScans by viewModel.remainingFreeScans.collectAsStateWithLifecycle()
    val canClaimRewardedScanBonus by viewModel.canClaimRewardedScanBonus.collectAsStateWithLifecycle()
    val canClaimAdFreePassToday by viewModel.canClaimAdFreePassToday.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val cartIvaEnabled by viewModel.cartIvaEnabled.collectAsStateWithLifecycle()
    val cartIgtfEnabled by viewModel.cartIgtfEnabled.collectAsStateWithLifecycle()
    val cartBudget by viewModel.cartBudget.collectAsStateWithLifecycle()
    val rateSnapshots by viewModel.rateSnapshots.collectAsStateWithLifecycle()
    val isHistoryLoading by viewModel.isHistoryLoading.collectAsStateWithLifecycle()
    val paymentProfiles by viewModel.paymentProfiles.collectAsStateWithLifecycle()
    val selectedPaymentProfileId by viewModel.selectedPaymentProfileId.collectAsStateWithLifecycle()
    val customBrandName by viewModel.customBrandName.collectAsStateWithLifecycle()
    val customBrandLogoRevision by viewModel.customBrandLogoRevision.collectAsStateWithLifecycle()
    val persistentNotifEnabled by viewModel.persistentNotifEnabled.collectAsStateWithLifecycle()
    val bcvTomorrowAlertEnabled by viewModel.bcvTomorrowAlertEnabled.collectAsStateWithLifecycle()
    val spreadAlertConfig by viewModel.spreadAlertConfig.collectAsStateWithLifecycle()
    val debtLedgerEntries by viewModel.debtLedgerEntries.collectAsStateWithLifecycle()
    val dailySales by viewModel.dailySales.collectAsStateWithLifecycle()
    val todaySales = remember(dailySales) { com.julcer26.tasave.ultra.filterTodaySales(dailySales) }
    val analyticsEnabled by viewModel.analyticsEnabled.collectAsStateWithLifecycle()
    val whatsappTipDismissed by viewModel.whatsappTipDismissed.collectAsStateWithLifecycle()
    val widgetTipDismissed by viewModel.widgetTipDismissed.collectAsStateWithLifecycle()

    val adFreePassUntilMs by viewModel.adFreePassUntilMs.collectAsStateWithLifecycle()
    val isAdFreePassActive = adFreePassUntilMs > System.currentTimeMillis()
    val isAdsDisabled = isUltraUser || isAdFreePassActive

    val rewardedAdManager = remember { RewardedAdManager() }
    val isRewardedAdLoading by rewardedAdManager.isLoading.collectAsStateWithLifecycle()
    val interstitialAdManager = remember { InterstitialAdManager() }

    LaunchedEffect(isAdsDisabled) {
        if (!isAdsDisabled) {
            rewardedAdManager.preload(context)
            interstitialAdManager.preload(context, isAdFree = false)
        }
    }

    val isDark = themeMode == "DARK"

    // Navigation & Modal States
    var currentTab by remember { mutableStateOf(AppTab.CONVERTER) }
    var showWrittenGuide by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var showScanner by remember { mutableStateOf(false) }
    var scannerForCart by remember { mutableStateOf(false) }
    var scannedDuringDialog by remember { mutableStateOf(false) }
    var burstScanCount by remember { mutableStateOf(0) }
    var showPlansDialog by remember { mutableStateOf(false) }
    var paywallTriggerSource by remember { mutableStateOf("manual") }
    var showCalendarDialog by remember { mutableStateOf(false) }
    var showSpreadDialog by remember { mutableStateOf(false) }
    var checkoutSubTabKey by remember { mutableStateOf("PERFILES") }

    val openPaywall: (String) -> Unit = { source ->
        paywallTriggerSource = source
        showPlansDialog = true
    }

    LaunchedEffect(isUltraUser, isDark) {
        AnalyticsTracker.syncUserProperties(context, isUltra = isUltraUser, isDark = isDark)
    }

    // One-time welcome trial paywall on first launch after updating (Free users only, shown once ever)
    LaunchedEffect(isUltraUser, showWrittenGuide) {
        if (!isUltraUser && !showWrittenGuide && !viewModel.hasSeenV14TrialPaywall() && widgetAction == null) {
            kotlinx.coroutines.delay(1800L)
            if (!isUltraUser && !showWrittenGuide && !showPlansDialog) {
                viewModel.markV14TrialPaywallShown()
                openPaywall("v14_welcome_trial")
            }
        }
    }

    LaunchedEffect(showPlansDialog) {
        if (showPlansDialog) {
            AnalyticsTracker.logPlansOpened(context, isUltra = isUltraUser, triggerSource = paywallTriggerSource)
        }
    }

    LaunchedEffect(showScanner) {
        if (showScanner) {
            AnalyticsTracker.logScannerOpened(context, source = if (scannerForCart) "cart" else "topbar")
        }
    }

    LaunchedEffect(widgetAction) {
        when (widgetAction) {
            com.julcer26.tasave.widget.TasaVeUltraWidgetProvider.LAUNCH_CONVERTER -> {
                currentTab = AppTab.CONVERTER
                onConsumeWidgetAction()
            }
            com.julcer26.tasave.widget.TasaVeUltraWidgetProvider.LAUNCH_CART -> {
                currentTab = AppTab.CART
                onConsumeWidgetAction()
            }
            com.julcer26.tasave.widget.TasaVeUltraWidgetProvider.LAUNCH_CHECKOUT -> {
                currentTab = AppTab.CHECKOUT
                onConsumeWidgetAction()
            }
            com.julcer26.tasave.widget.TasaVeUltraWidgetProvider.LAUNCH_SCANNER -> {
                viewModel.refreshRemainingFreeScans()
                scannerForCart = false
                burstScanCount = 0
                showScanner = true
                onConsumeWidgetAction()
            }
            com.julcer26.tasave.widget.TasaVeUltraWidgetProvider.LAUNCH_PLANS,
            "open_plans" -> {
                openPaywall("widget_lock")
                onConsumeWidgetAction()
            }
        }
    }

    val triggerWatchAdFreePass: () -> Unit = {
        if (!canClaimAdFreePassToday) {
            Toast.makeText(context, "Ya usaste tu pase sin anuncios de hoy.", Toast.LENGTH_SHORT).show()
        } else {
            AnalyticsTracker.logAction(context, "ad_free_pass_clicked")
            rewardedAdManager.showOrLoad(
                activity = activity,
                onRewarded = {
                    viewModel.grantAdFreePassHours(4)
                    AnalyticsTracker.logRewardedAdCompleted(context, "ad_free_pass")
                    Toast.makeText(
                        context,
                        "¡Pase de 4 horas sin anuncios activado!",
                        Toast.LENGTH_LONG
                    ).show()
                },
                onError = { msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    LaunchedEffect(purchaseStatus) {
        purchaseStatus?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearPurchaseStatus()
        }
    }

    // Focus state for inputs
    var topFocused by remember { mutableStateOf(false) }
    var bottomFocused by remember { mutableStateOf(false) }

    // Copying tick indicator feedback
    var isConvertedCopied by remember { mutableStateOf(false) }

    // Tasa VE 2.0 — Stitch Liquid Glass Atmospheric Horizon (Multi-Stop Dual-Glow)
    val bgTop = if (isDark) Color(0xFF090E17) else Color(0xFFF4F5F3)
    val bgMid = if (isDark) Color(0xFF07090D) else Color(0xFFF0F2EE)
    val bgBottom = if (isDark) Color(0xFF05130E) else Color(0xFFE9EEEB)

    val amberGlowCore = if (isDark) Color(0x38F59E0B) else Color(0x1FF59E0B)
    val emeraldGlowCore = if (isDark) Color(0x3810B981) else Color(0x1F10B981)
    val lowerEmeraldGlow = if (isDark) Color(0x1F10B981) else Color(0x1010B981)
    val lowerBlueGlow = if (isDark) Color(0x1460A5FA) else Color(0x0D60A5FA)
    val textPrimary = if (isDark) Color(0xFFECF0FE) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA7ABB7) else Color(0xFF475569)

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                // Clean, sober fintech obsidian backdrop (no noisy AI glow blobs)
                drawRect(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to bgTop,
                            0.50f to bgMid,
                            1.0f to bgBottom
                        )
                    )
                )
                // Barely-perceptible top horizon sheen
                drawCircle(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.0f to (if (isDark) Color(0x0B10B981) else Color(0x0810B981)),
                            0.65f to Color.Transparent
                        ),
                        center = Offset(size.width * 0.50f, 0f),
                        radius = size.width * 0.90f
                    ),
                    radius = size.width * 0.90f,
                    center = Offset(size.width * 0.50f, 0f)
                )
            },
        containerColor = Color.Transparent, // Transparent scaffold content area to show backdrops
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Official Tasa VE App Logo
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = "Tasa VE Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    width = 1.dp,
                                    color = if (isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                        )
                        Text(
                            text = "Tasa VE",
                            fontFamily = PlusJakartaSans,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary,
                            letterSpacing = (-0.3).sp,
                            maxLines = 1
                        )
                    }
                },
                actions = {
                    val hasUpcomingHoliday = remember { BcvCalendarHelper.hasUpcomingBankHolidaySoon() }
                    val topIconTint = if (isDark) Color(0xFFA7ABB7) else textPrimary

                    // Stitch Sunken Crystal Well grouping header action icons
                    Row(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .glassWell(isDark = isDark)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1. Refresh Rates
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .glassBtn3d(isDark = isDark, shape = CircleShape)
                                .tactileClickable { viewModel.fetchRates() },
                            contentAlignment = Alignment.Center
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = GlassTokens.EmeraldAccent
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Actualizar tasas",
                                    tint = GlassTokens.EmeraldAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // 2. Bank Calendar
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .glassBtn3d(isDark = isDark, shape = CircleShape)
                                .tactileClickable {
                                    viewModel.ensureHistoricalRatesLoaded()
                                    showCalendarDialog = true
                                    AnalyticsTracker.logCalendarOpened(context)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = "Calendario BCV",
                                tint = topIconTint,
                                modifier = Modifier.size(16.dp)
                            )
                            if (hasUpcomingHoliday) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(5.dp)
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(GlassTokens.AmberAccent)
                                )
                            }
                        }

                        // 3. History
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .glassBtn3d(isDark = isDark, shape = CircleShape)
                                .tactileClickable { showHistory = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = "Historial",
                                tint = topIconTint,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        // 4. Tasa VE Ultra (only shown in Free mode)
                        if (!isUltraUser) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .glassBtn3dAmber(isDark = isDark, shape = CircleShape)
                                    .tactileClickable { openPaywall("topbar") },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WorkspacePremium,
                                    contentDescription = "Tasa VE Ultra",
                                    tint = GlassTokens.AmberAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // 5. Settings
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .glassBtn3d(isDark = isDark, shape = CircleShape)
                                .tactileClickable { showSettings = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Configuración",
                                tint = topIconTint,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent
                )
            )
        },
        bottomBar = {
            val activeLedgerCount = remember(debtLedgerEntries) { debtLedgerEntries.count { !it.isSettled } }
            val navItems = listOf(
                Triple(AppTab.CONVERTER, Icons.Default.CurrencyExchange, AppTab.CONVERTER.shortLabel),
                Triple(AppTab.CART, Icons.Default.ShoppingCart, AppTab.CART.shortLabel),
                Triple(AppTab.MARKET, Icons.Default.GridView, AppTab.MARKET.shortLabel),
                Triple(AppTab.CHECKOUT, Icons.Default.Storefront, AppTab.CHECKOUT.shortLabel)
            )
            val selectedIndex = navItems.indexOfFirst { it.first == currentTab }.coerceAtLeast(0)

            // Fluid Stitch Liquid-Glass Capsule Dock:
            // Inactive = icon-only circular button, Active = expanding emerald glass pill with icon + label side-by-side
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .glassDock(isDark = isDark)
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    navItems.forEach { (tab, icon, label) ->
                        val selected = currentTab == tab
                        val activeTint = if (isDark) GlassTokens.EmeraldGlowText else Color.White
                        val inactiveTint = if (isDark) Color(0xFFA7ABB7) else textSecondary
                        val contentColor by animateColorAsState(
                            targetValue = if (selected) activeTint else inactiveTint,
                            animationSpec = tween(durationMillis = 200),
                            label = "dockTabColor_${tab.name}"
                        )
                        val badgeCount = when (tab) {
                            AppTab.CART -> cartItems.sumOf { it.quantity }
                            AppTab.CHECKOUT -> activeLedgerCount
                            else -> 0
                        }
                        val isAmberBadge = tab == AppTab.CHECKOUT

                        Row(
                            modifier = Modifier
                                .height(46.dp)
                                .then(
                                    if (selected) Modifier.glassEmeraldPill(isDark = isDark)
                                    else Modifier.clip(CircleShape)
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    if (currentTab != tab) {
                                        currentTab = tab
                                        AnalyticsTracker.logTabOpened(context, tab.shortLabel)
                                    }
                                }
                                .animateContentSize(
                                    animationSpec = spring(
                                        dampingRatio = 0.80f,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                                .padding(horizontal = if (selected) 16.dp else 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = contentColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                if (badgeCount > 0 && !selected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 11.dp, y = (-7).dp)
                                            .clip(CircleShape)
                                            .background(if (isAmberBadge) GlassTokens.AmberAccent else GlassTokens.EmeraldAccent)
                                            .padding(horizontal = 4.5.dp, vertical = 0.5.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$badgeCount",
                                            fontFamily = InterFont,
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isAmberBadge) Color(0xFF2A1700) else Color(0xFF002113)
                                        )
                                    }
                                }
                            }
                            if (selected) {
                                Spacer(modifier = Modifier.width(7.dp))
                                Text(
                                    text = label,
                                    fontFamily = InterFont,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = activeTint,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                if (badgeCount > 0) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (isAmberBadge) GlassTokens.AmberAccent else Color(0xFF002113))
                                            .padding(horizontal = 5.5.dp, vertical = 1.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$badgeCount",
                                            fontFamily = InterFont,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isAmberBadge) Color(0xFF2A1700) else GlassTokens.EmeraldGlowText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Crossfade(
            targetState = currentTab,
            animationSpec = TasaVeMotion.effectsSpec(),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            label = "tabCrossfade"
        ) { activeTab ->
            when (activeTab) {
                AppTab.CART -> {
                    CartTab(
                        isDark = isDark,
                        isUltraUser = isUltraUser,
                        isAdFreePassActive = isAdFreePassActive,
                        ultraPrice = ultraMonthlyPrice,
                        uiState = uiState,
                        effectiveUsdBcv = viewModel.getEffectiveUsdBcv(),
                        effectiveEurBcv = viewModel.getEffectiveEurBcv(),
                        cartItems = cartItems,
                        applyIva = cartIvaEnabled,
                        applyIgtf = cartIgtfEnabled,
                        cartBudget = cartBudget,
                        onSetBudget = { amount, currency -> viewModel.setCartBudget(amount, currency) },
                        onClearBudget = { viewModel.clearCartBudget() },
                        onToggleItemChecked = { id -> viewModel.toggleCartItemChecked(id) },
                        paymentProfiles = paymentProfiles,
                        selectedProfileId = selectedPaymentProfileId,
                        customBrandName = customBrandName,
                        customBrandLogoRevision = customBrandLogoRevision,
                        onAddManualItem = { name, amount, isVes, quantity ->
                            viewModel.addCartItem(name, amount, isVes, quantity = quantity)
                        },
                        onEditItem = { id, name, amount, isVes, quantity ->
                            viewModel.editCartItem(id, name, amount, isVes, quantity)
                        },
                        onScanToCart = {
                            viewModel.refreshRemainingFreeScans()
                            scannerForCart = true
                            burstScanCount = 0
                            showScanner = true
                        },
                        onUpdateQuantity = { id, delta -> viewModel.updateCartItemQuantity(id, delta) },
                        onRemoveItem = { id -> viewModel.removeCartItem(id) },
                        onClearCart = { viewModel.clearCart() },
                        onToggleIva = { viewModel.toggleCartIva() },
                        onToggleIgtf = { viewModel.toggleCartIgtf() },
                        onOpenPlans = { openPaywall("cart_limit") },
                        onOpenPlansWithTrigger = { trigger -> openPaywall(trigger) }
                    )
                }
                AppTab.MARKET -> {
                    MarketTab(
                        isDark = isDark,
                        isUltraUser = isUltraUser,
                        isAdFreePassActive = isAdFreePassActive,
                        ultraPrice = ultraMonthlyPrice,
                        uiState = uiState,
                        snapshots = rateSnapshots,
                        isHistoryLoading = isHistoryLoading,
                        persistentNotifEnabled = persistentNotifEnabled,
                        bcvTomorrowAlertEnabled = bcvTomorrowAlertEnabled,
                        whatsappTipDismissed = whatsappTipDismissed,
                        onTrackUtilTool = { toolKey -> AnalyticsTracker.logUtilToolOpened(context, toolKey) },
                        onRefreshHistory = { viewModel.fetchHistoricalRates(forceRefresh = true) },
                        onTogglePersistentNotif = { viewModel.setPersistentRateNotifEnabled(it) },
                        onToggleBcvTomorrowAlert = { viewModel.setBcvTomorrowAlertEnabled(it) },
                        onDismissWhatsappTip = { viewModel.dismissWhatsappTip() },
                        onOpenPlans = { openPaywall("notif_lock") },
                        onOpenPlansWithTrigger = { trigger -> openPaywall(trigger) }
                    )
                }
                AppTab.CHECKOUT -> {
                    val activeLedgerCount = remember(debtLedgerEntries) { debtLedgerEntries.count { !it.isSettled } }
                    val saldosTitle = if (activeLedgerCount > 0) "Saldos ($activeLedgerCount)" else "Saldos"

                    Column(modifier = Modifier.fillMaxSize()) {
                        // Stitch Unified 3-Pill Switcher inside Sunken Crystal Well
                        val negocioTabs = listOf(
                            "PERFILES" to "Cuentas",
                            "COBRO" to "Venta",
                            "SALDOS" to saldosTitle
                        )
                        val selectedNegocioIdx = negocioTabs.indexOfFirst { it.first == checkoutSubTabKey }.coerceAtLeast(0)

                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .height(46.dp)
                                .glassWell(isDark = isDark)
                                .padding(4.dp)
                        ) {
                            val tabSlotWidth = maxWidth / negocioTabs.size
                            val tabSlideOffset by animateDpAsState(
                                targetValue = tabSlotWidth * selectedNegocioIdx,
                                animationSpec = spring(
                                    dampingRatio = 0.80f,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                label = "negocioTopSlider"
                            )

                            // Fluid sliding emerald glass capsule
                            Box(
                                modifier = Modifier
                                    .offset(x = tabSlideOffset)
                                    .width(tabSlotWidth)
                                    .fillMaxHeight()
                                    .glassBtn3dEmerald(isDark = isDark)
                            )

                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                negocioTabs.forEach { (key, title) ->
                                    val isSel = checkoutSubTabKey == key
                                    val tabTextCol by animateColorAsState(
                                        targetValue = when {
                                            isSel && isDark -> GlassTokens.EmeraldGlowText
                                            isSel && !isDark -> Color.White
                                            else -> if (isDark) Color(0xFFA7ABB7) else textSecondary
                                        },
                                        animationSpec = tween(durationMillis = 200),
                                        label = "negocioTabCol_$key"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) { checkoutSubTabKey = key },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = title,
                                            fontFamily = InterFont,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                            color = tabTextCol,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        if (checkoutSubTabKey == "SALDOS") {
                            DebtLedgerTab(
                                isDark = isDark,
                                isUltraUser = isUltraUser,
                                isAdFreePassActive = isAdFreePassActive,
                                usdBcv = viewModel.getEffectiveUsdBcv()?.rate ?: uiState.usdBcv?.rate ?: 0.0,
                                eurBcv = viewModel.getEffectiveEurBcv()?.rate ?: uiState.eurBcv?.rate ?: 0.0,
                                usdt = uiState.usdtParalelo?.rate ?: 0.0,
                                entries = debtLedgerEntries,
                                paymentProfiles = paymentProfiles,
                                selectedProfileId = selectedPaymentProfileId,
                                customBrandName = customBrandName,
                                onAddEntry = { name, dir, currency, amount, note ->
                                    viewModel.addDebtEntry(name, dir, currency, amount, note)
                                },
                                onEditEntry = { id, name, dir, currency, amount, note ->
                                    viewModel.editDebtEntry(id, name, dir, currency, amount, note)
                                },
                                onAddPayment = { id, amountInput, paidInVes, note ->
                                    viewModel.addDebtPayment(id, amountInput, paidInVes, note)
                                },
                                onToggleSettled = { id ->
                                    viewModel.toggleDebtSettled(id)
                                },
                                onDeleteEntry = { id ->
                                    viewModel.deleteDebtEntry(id)
                                },
                                onOpenUltra = { source ->
                                    openPaywall(source)
                                }
                            )
                        } else {
                            CheckoutTab(
                                isDark = isDark,
                                isUltraUser = isUltraUser,
                                isAdFreePassActive = isAdFreePassActive,
                                ultraPrice = ultraMonthlyPrice,
                                uiState = uiState,
                                effectiveUsdBcv = viewModel.getEffectiveUsdBcv(),
                                effectiveEurBcv = viewModel.getEffectiveEurBcv(),
                                cartTotalUsd = viewModel.getCartTotalUsd(),
                                paymentProfiles = paymentProfiles,
                                selectedProfileId = selectedPaymentProfileId,
                                onSelectProfile = { viewModel.selectPaymentProfile(it) },
                                onSaveProfile = { viewModel.savePaymentProfile(it) },
                                onDeleteProfile = { viewModel.deletePaymentProfile(it) },
                                customBrandName = customBrandName,
                                customBrandLogoRevision = customBrandLogoRevision,
                                onSaveCustomBrandName = { viewModel.saveCustomBrandName(it) },
                                onImportCustomBrandLogo = { viewModel.importCustomBrandLogo(it) },
                                onRemoveCustomBrandLogo = { viewModel.removeCustomBrandLogo() },
                                todaySales = todaySales,
                                onRecordSale = { ves, usd, summaryTxt, count, profLbl ->
                                    viewModel.recordDailySale(ves, usd, summaryTxt, count, profLbl)
                                },
                                onDeleteSale = { viewModel.deleteDailySale(it) },
                                onClearTodaySales = { viewModel.clearTodaySales() },
                                onOpenPlans = { openPaywall("profile_limit") },
                                onOpenPlansWithTrigger = { trigger -> openPaywall(trigger) },
                                externalSubTab = checkoutSubTabKey
                            )
                        }
                    }
                }
                AppTab.CONVERTER -> {
                    ConverterTabV2(
                        viewModel = viewModel,
                        uiState = uiState,
                        isDark = isDark,
                        isUltraUser = isUltraUser,
                        isAdFreePassActive = isAdFreePassActive,
                        isAdsDisabled = isAdsDisabled,
                        customBrandName = customBrandName,
                        activity = activity,
                        interstitialAdManager = interstitialAdManager,
                        spreadAlertEnabled = isUltraUser && spreadAlertConfig.enabled,
                        onOpenSpreadDialog = {
                            viewModel.ensureHistoricalRatesLoaded()
                            showSpreadDialog = true
                        },
                        onOpenScanner = {
                            viewModel.refreshRemainingFreeScans()
                            scannerForCart = false
                            showScanner = true
                        },
                        onOpenHistory = { showHistory = true }
                    )
                }
            }
        }
    }
    // 4. DIALOGS: HISTORY, SETTINGS, SPREAD, PLANS AND SCANNER
    if (showSpreadDialog) {
        SpreadInsightDialog(
            isDark = isDark,
            isUltraUser = isUltraUser,
            usdBcv = viewModel.getEffectiveUsdBcv()?.rate ?: uiState.usdBcv?.rate ?: 0.0,
            usdt = uiState.usdtParalelo?.rate ?: 0.0,
            snapshots = rateSnapshots,
            alertConfig = spreadAlertConfig,
            onUpdateAlertConfig = { updated ->
                viewModel.updateSpreadAlertConfig(updated)
            },
            onOpenUltra = {
                showSpreadDialog = false
                openPaywall("spread_alert")
            },
            onDismiss = { showSpreadDialog = false }
        )
    }

    if (showHistory) {
        HistoryDialog(
            isDark = isDark,
            historyList = historyList,
            onDismiss = { showHistory = false },
            onLoadItem = { item ->
                viewModel.loadConversion(item)
                showHistory = false
                Toast.makeText(context, "Conversión cargada en la calculadora", Toast.LENGTH_SHORT).show()
            },
            onClearHistory = {
                viewModel.clearHistory()
                Toast.makeText(context, "Historial vaciado", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showSettings) {
        val currentDefaultRateKey by viewModel.defaultRateKey.collectAsStateWithLifecycle()
        val currentAmountDecimals by viewModel.amountDecimals.collectAsStateWithLifecycle()
        SleekSettingsDialog(
            isDark = isDark,
            isUltraUser = isUltraUser,
            isAdFreePassActive = isAdFreePassActive,
            canClaimAdFreePassToday = canClaimAdFreePassToday,
            isRewardedAdLoading = isRewardedAdLoading,
            debugTier = debugTier,
            ultraMonthlyPrice = ultraMonthlyPrice,
            defaultRateKey = currentDefaultRateKey,
            amountDecimals = currentAmountDecimals,
            onDismiss = { showSettings = false },
            onToggleTheme = { viewModel.toggleTheme() },
            onSelectDefaultRate = { key -> viewModel.setDefaultRateKey(key) },
            onSelectAmountDecimals = { dec -> viewModel.setAmountDecimals(dec) },
            onSelectDebugTier = { tier -> viewModel.setDebugTier(tier) },
            onOpenPlans = {
                showSettings = false
                openPaywall("settings")
            },
            onWatchAdFreePass = triggerWatchAdFreePass,
            onRestorePurchases = {
                viewModel.restorePurchases()
            },
            onOpenWrittenGuide = {
                showSettings = false
                showWrittenGuide = true
            }
        )
    }

    if (showWrittenGuide) {
        WrittenGuideDialog(
            isDark = isDark,
            onDismiss = { showWrittenGuide = false }
        )
    }

    if (showCalendarDialog) {
        BcvCalendarDialog(
            isDark = isDark,
            isUltraUser = isUltraUser,
            isAdFreePassActive = isAdFreePassActive,
            snapshots = rateSnapshots,
            currentUsd = viewModel.getEffectiveUsdBcv()?.rate ?: uiState.usdBcv?.rate ?: 0.0,
            currentEur = viewModel.getEffectiveEurBcv()?.rate ?: uiState.eurBcv?.rate ?: 0.0,
            currentUsdt = uiState.usdtParalelo?.rate ?: 0.0,
            onApplyQuickAmount = { amountVal, rateKey ->
                currentTab = AppTab.CONVERTER
                viewModel.selectRate(rateKey)
                viewModel.updateForeignAmount(amountVal)
                showCalendarDialog = false
            },
            onDismiss = { showCalendarDialog = false }
        )
    }

    if (showPlansDialog) {
        PlansComparisonDialog(
            isDark = isDark,
            isUltraUser = isUltraUser,
            isAdFreePassActive = isAdFreePassActive,
            isRewardedAdLoading = isRewardedAdLoading,
            ultraMonthlyPrice = ultraMonthlyPrice,
            ultraYearlyPrice = ultraYearlyPrice,
            triggerSource = paywallTriggerSource,
            hasMonthlyFreeTrial = hasMonthlyFreeTrial,
            monthlyTrialLabel = monthlyTrialLabel,
            hasYearlyFreeTrial = hasYearlyFreeTrial,
            yearlyTrialLabel = yearlyTrialLabel,
            onPurchaseUltraMonthly = {
                AnalyticsTracker.logUltraPurchaseClicked(context, "monthly", paywallTriggerSource)
                if (activity != null) {
                    viewModel.purchaseUltra(activity, yearly = false, triggerSource = paywallTriggerSource)
                } else {
                    Toast.makeText(context, "Servicio de Google Play no disponible en este momento.", Toast.LENGTH_SHORT).show()
                }
            },
            onPurchaseUltraYearly = {
                AnalyticsTracker.logUltraPurchaseClicked(context, "yearly", paywallTriggerSource)
                if (activity != null) {
                    viewModel.purchaseUltra(activity, yearly = true, triggerSource = paywallTriggerSource)
                } else {
                    Toast.makeText(context, "Servicio de Google Play no disponible en este momento.", Toast.LENGTH_SHORT).show()
                }
            },
            onWatchAdFreePass = triggerWatchAdFreePass,
            onRestorePurchases = {
                viewModel.restorePurchases()
            },
            onDismiss = { showPlansDialog = false }
        )
    }

    if (showScanner) {
        val useBurstMode = scannerForCart && isUltraUser
        PriceScannerDialog(
            isUltraUser = isUltraUser,
            remainingFreeScans = remainingFreeScans,
            ultraPrice = ultraMonthlyPrice,
            selectedRateKey = viewModel.selectedRateKey,
            usdBcv = viewModel.getEffectiveUsdBcv(),
            eurBcv = viewModel.getEffectiveEurBcv(),
            usdtParalelo = uiState.usdtParalelo,
            burstMode = useBurstMode,
            burstAddedCount = burstScanCount,
            canClaimRewardedBonus = canClaimRewardedScanBonus,
            isRewardedAdLoading = isRewardedAdLoading,
            onWatchRewardedAd = {
                rewardedAdManager.showOrLoad(
                    activity = activity,
                    onRewarded = {
                        val next = viewModel.grantRewardedScans(UltraMath.REWARDED_SCAN_BONUS)
                        Toast.makeText(
                            context,
                            "¡+5 escaneos desbloqueados! ($next disponibles)",
                            Toast.LENGTH_LONG
                        ).show()
                    },
                    onError = { msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                )
            },
            onSelectRate = { key -> viewModel.selectRate(key) },
            onApplyPrice = { amount, isVes, rateKey ->
                if (scannerForCart) {
                    val added = viewModel.addCartItem("Producto #${cartItems.size + 1}", amount, isVes, rateKey, fromScanner = true)
                    if (added) {
                        scannedDuringDialog = true
                        burstScanCount += 1
                        AnalyticsTracker.logScannerPriceApplied(
                            context,
                            source = "cart",
                            mode = if (useBurstMode) "burst" else "single",
                            remainingFreeScans = viewModel.remainingFreeScans.value
                        )
                        Toast.makeText(
                            context,
                            if (useBurstMode) "Agregado (#$burstScanCount) • Sigue escaneando" else "Producto agregado al carrito",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        scannedDuringDialog = false
                        showScanner = false
                        Toast.makeText(context, "Límite de 5 productos gratis en el carrito", Toast.LENGTH_SHORT).show()
                        openPaywall("cart_limit")
                    }
                } else {
                    scannedDuringDialog = true
                    viewModel.applyScannedPrice(amount, isVes, rateKey)
                    AnalyticsTracker.logScannerPriceApplied(
                        context,
                        source = "topbar",
                        mode = "single",
                        remainingFreeScans = viewModel.remainingFreeScans.value
                    )
                    Toast.makeText(context, "Precio escaneado aplicado", Toast.LENGTH_SHORT).show()
                }
            },
            onUpgradeUltra = {
                scannedDuringDialog = false
                showScanner = false
                openPaywall("scanner_limit")
            },
            onDismiss = {
                showScanner = false
                burstScanCount = 0
                if (scannedDuringDialog) {
                    scannedDuringDialog = false
                    interstitialAdManager.maybeShowAfterAction(
                        activity = activity,
                        isAdFree = isAdsDisabled,
                        appLaunchCount = viewModel.appLaunchCount
                    )
                }
            }
        )
    }
}

@Composable
fun RateSelectorCard(
    modifier: Modifier = Modifier,
    key: String,
    rateInfo: RateInfo?,
    customLabel: String,
    isDark: Boolean,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    // Gentle floating scale representation on hover/selection
    val scale = animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 1.00f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "select_scale"
    )

    // Tag Custom Colors matching Dual-Glow Horizon
    val tagColor = when (key) {
        "USD_BCV" -> Color(0xFF34D399) // Emerald
        "EUR_BCV" -> Color(0xFF60A5FA) // Blue EUR
        else -> Color(0xFFF59E0B) // Amber USDT
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .clip(RoundedCornerShape(20.dp))
            .clickable { onSelect() }
            .background(
                if (isSelected) {
                    tagColor.copy(alpha = if (isDark) 0.16f else 0.12f)
                } else {
                    if (isDark) Color(0xFF0F141D) else Color.White
                }
            )
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) {
                    tagColor.copy(alpha = 0.85f)
                } else {
                    if (isDark) Color(0x18FFFFFF) else Color(0x160F172A)
                },
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 10.dp, vertical = 11.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(3.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = customLabel.uppercase(Locale.getDefault()),
                fontFamily = InterFont,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = tagColor,
                letterSpacing = 0.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (rateInfo == null) {
                Box(
                    modifier = Modifier.padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = tagColor
                    )
                }
            } else {
                val decimals = if (key == "USDT") 2 else 4
                Text(
                    text = VeNumberFormat.formatRate(rateInfo.rate, decimals),
                    fontFamily = PlusJakartaSans,
                    fontSize = if (key == "USDT") 16.sp else 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A),
                    letterSpacing = (-0.4).sp,
                    maxLines = 1
                )

                val pct = rateInfo.changePercent
                if (pct != null && kotlin.math.abs(pct) >= 0.005) {
                    val isUp = pct > 0.0
                    val pctColor = if (isUp) Color(0xFF10B981) else Color(0xFFEF4444)
                    val pctSign = if (isUp) "+" else ""
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(pctColor.copy(alpha = 0.16f))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "$pctSign${VeNumberFormat.formatPercent(pct, 2)}%",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = pctColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryDialog(
    isDark: Boolean,
    historyList: List<ConversionHistory>,
    onDismiss: () -> Unit,
    onLoadItem: (ConversionHistory) -> Unit,
    onClearHistory: () -> Unit
) {
    val dialogBg = if (isDark) Color(0xFF07090D) else Color(0xFFF4F5F3)
    val itemBg = if (isDark) Color(0xFF0F141D) else Color.White
    val itemBorder = if (isDark) Color(0x18FFFFFF) else Color(0x140F172A)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val modalBorder = if (isDark) {
        Brush.linearGradient(listOf(Color(0x66F59E0B), Color(0x6610B981)))
    } else {
        Brush.linearGradient(listOf(Color(0x260F172A), Color(0x260F172A)))
    }

    val histAmber = if (isDark) Color(0x3CF59E0B) else Color(0x1CF59E0B)
    val histEmerald = if (isDark) Color(0x3610B981) else Color(0x1C10B981)

    Dialog(
        onDismissRequest = { onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(dialogBg)
                    drawCircle(
                        brush = Brush.radialGradient(listOf(histAmber, Color.Transparent), Offset(size.width * 0.14f, 110.dp.toPx()), 290.dp.toPx()),
                        radius = 290.dp.toPx(),
                        center = Offset(size.width * 0.14f, 110.dp.toPx())
                    )
                    drawCircle(
                        brush = Brush.radialGradient(listOf(histEmerald, Color.Transparent), Offset(size.width * 0.88f, 130.dp.toPx()), 300.dp.toPx()),
                        radius = 300.dp.toPx(),
                        center = Offset(size.width * 0.88f, 130.dp.toPx())
                    )
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFF34D399) else Color(0xFF059669),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Historial de Conversiones",
                            fontFamily = PlusJakartaSans,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = textPrimary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(itemBg)
                            .border(1.dp, itemBorder, CircleShape)
                            .tactileClickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = textSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                HorizontalDivider(color = itemBorder)

                if (historyList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BookmarkBorder,
                                contentDescription = null,
                                tint = textSecondary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "Sin conversiones guardadas aún",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textPrimary
                            )
                            Text(
                                text = "Usa 'Guardar cálculo' en la calculadora para almacenar tus conversiones aquí.",
                                fontSize = 11.sp,
                                color = textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        historyList.forEach { item ->
                            val dateStr = SimpleDateFormat("dd/MM/yyyy h:mm a", Locale.getDefault()).format(Date(item.timestamp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(itemBg)
                                    .border(1.dp, itemBorder, RoundedCornerShape(18.dp))
                                    .tactileClickable { onLoadItem(item) }
                                    .padding(13.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = "${VeNumberFormat.formatMoney(item.amountFrom)} ${item.currencyFrom} = ${VeNumberFormat.formatMoney(item.amountTo)} ${item.currencyTo}",
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = textPrimary
                                        )
                                        val isCopItem = item.currencyFrom == "COP" || item.currencyTo == "COP"
                                        val isUsdtItem = item.currencyFrom == "₮" || item.currencyTo == "₮"
                                        val historyRateLabel = when {
                                            isCopItem -> "1.000 COP = Bs. ${VeNumberFormat.formatMoney(item.rate * 1000.0)}"
                                            isUsdtItem -> "Tasa: Bs. ${VeNumberFormat.formatRate(item.rate, 2)}"
                                            else -> "Tasa: Bs. ${VeNumberFormat.formatRate(item.rate, 4)}"
                                        }
                                        Text(
                                            text = "$historyRateLabel • $dateStr",
                                            fontSize = 10.sp,
                                            color = textSecondary
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isDark) Color(0x1F10B981) else Color(0x1410B981))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "Cargar",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Color(0xFF34D399) else Color(0xFF047857)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Botón para vaciar historial
                    OutlinedButton(
                        onClick = onClearHistory,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFFEF4444)
                        ),
                        border = BorderStroke(1.dp, Color(0x40EF4444))
                    ) {
                        Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Borrar todo el historial", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun SleekSettingsDialog(
    isDark: Boolean,
    isUltraUser: Boolean,
    isAdFreePassActive: Boolean = false,
    canClaimAdFreePassToday: Boolean = true,
    isRewardedAdLoading: Boolean = false,
    debugTier: UserTier,
    ultraMonthlyPrice: String,
    defaultRateKey: String = "USD_BCV",
    amountDecimals: Int = 2,
    onDismiss: () -> Unit,
    onToggleTheme: () -> Unit,
    onSelectDefaultRate: (String) -> Unit = {},
    onSelectAmountDecimals: (Int) -> Unit = {},
    onSelectDebugTier: (UserTier) -> Unit,
    onOpenPlans: () -> Unit,
    onWatchAdFreePass: (() -> Unit)? = null,
    onRestorePurchases: () -> Unit,
    onOpenWrittenGuide: () -> Unit = {}
) {
    val context = LocalContext.current
    var legalDialogTab by remember { mutableStateOf<Int?>(null) }
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var showSocialDialog by remember { mutableStateOf(false) }

    val bgStart = if (isDark) Color(0xFF07090D) else Color(0xFFF4F5F3)
    val bgEnd = if (isDark) Color(0xFF0A0D13) else Color(0xFFECEFEB)
    val amberGlowCore = if (isDark) Color(0x42F59E0B) else Color(0x20F59E0B)
    val emeraldGlowCore = if (isDark) Color(0x3810B981) else Color(0x2010B981)
    val satinCardBg = if (isDark) Color(0xFF0F141D) else Color.White
    val dividerColor = if (isDark) Color(0x14FFFFFF) else Color(0x120F172A)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val accentEmerald = if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    val accentAmber = if (isDark) Color(0xFFF59E0B) else Color(0xFFD97706)
    val dualRimBrush = if (isDark) {
        Brush.linearGradient(listOf(Color(0x88F59E0B), Color(0x7710B981)))
    } else {
        Brush.linearGradient(listOf(Color(0x66D97706), Color(0x66059669)))
    }

    Dialog(
        onDismissRequest = { onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(Brush.verticalGradient(listOf(bgStart, bgEnd)))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(amberGlowCore, Color.Transparent),
                            center = Offset(size.width * 0.14f, 110.dp.toPx()),
                            radius = 300.dp.toPx()
                        ),
                        radius = 300.dp.toPx(),
                        center = Offset(size.width * 0.14f, 110.dp.toPx())
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(emeraldGlowCore, Color.Transparent),
                            center = Offset(size.width * 0.88f, 130.dp.toPx()),
                            radius = 310.dp.toPx()
                        ),
                        radius = 310.dp.toPx(),
                        center = Offset(size.width * 0.88f, 130.dp.toPx())
                    )
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 1. Full-Screen Header: Circular Back Button + Bold Title + Version Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .glassBtn3d(isDark = isDark, shape = CircleShape)
                                .tactileClickable { onDismiss() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver",
                                tint = textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "Configuración",
                            fontFamily = PlusJakartaSans,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary,
                            letterSpacing = (-0.4).sp
                        )
                    }
                }

                // 2. Compact Ultra Hero Card (clean elevated surface, uncircled icon)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassCard(isDark = isDark, shape = RoundedCornerShape(22.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = if (isUltraUser) accentEmerald else accentAmber,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isUltraUser) "Tasa VE Ultra Activo" else "Tasa VE Ultra",
                                fontFamily = PlusJakartaSans,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Text(
                                text = "Alertas de brecha, OCR y sin anuncios",
                                fontFamily = InterFont,
                                fontSize = 11.5.sp,
                                color = textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .then(
                                    if (isUltraUser) Modifier.glassBtn3dEmerald(isDark = isDark)
                                    else Modifier.glassBtn3dAmber(isDark = isDark)
                                )
                                .tactileClickable(onClick = onOpenPlans)
                                .padding(horizontal = 13.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = if (isUltraUser) "Activo" else "Activar",
                                fontFamily = InterFont,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isUltraUser) (if (isDark) GlassTokens.EmeraldGlowText else Color.White) else accentAmber
                            )
                        }
                    }

                    if (!isUltraUser && onWatchAdFreePass != null) {
                        if (isAdFreePassActive) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, null, tint = accentEmerald, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Pase 4h sin anuncios activo",
                                    fontFamily = InterFont,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = accentEmerald
                                )
                            }
                        } else if (canClaimAdFreePassToday) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color(0x1410B981))
                                    .border(1.dp, Color(0x4510B981), RoundedCornerShape(999.dp))
                                    .tactileClickable { if (!isRewardedAdLoading) onWatchAdFreePass() }
                                    .padding(vertical = 10.dp, horizontal = 14.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isRewardedAdLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = accentEmerald)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Cargando video...", fontFamily = InterFont, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = accentEmerald)
                                } else {
                                    Icon(Icons.Default.PlayCircle, null, tint = accentEmerald, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("4h sin anuncios (Ver 1 video)", fontFamily = InterFont, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = accentEmerald)
                                }
                            }
                        }
                    }

                    if (!isUltraUser) {
                        Text(
                            text = "Restaurar suscripción",
                            fontFamily = InterFont,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textSecondary,
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .clickable { onRestorePurchases() }
                                .padding(vertical = 2.dp)
                        )
                    }
                }

                // 3. GROUP 1: PREFERENCIAS (Stitch 1:1 — 10_configuracion.png — 100% REAL & PERSISTENT)
                val defaultRateLabel = when (defaultRateKey) {
                    "EUR_BCV" -> "EUR"
                    "USDT" -> "USDT"
                    else -> "BCV"
                }
                val decimalsLabel = when (amountDecimals) {
                    0 -> "Sin decimales"
                    4 -> "4 decimales"
                    else -> "2 decimales"
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "PREFERENCIAS",
                        fontFamily = InterFont,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textSecondary,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassCard(isDark = isDark, shape = RoundedCornerShape(20.dp))
                    ) {
                        // Row 1: Apariencia (Obsidian / Claro)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleTheme() }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                                    contentDescription = null,
                                    tint = accentEmerald,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Apariencia",
                                    fontFamily = InterFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = textPrimary
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (isDark) "Obsidian" else "Claro",
                                    fontFamily = InterFont,
                                    fontSize = 12.5.sp,
                                    color = textSecondary
                                )
                                Icon(Icons.Default.ChevronRight, null, tint = textSecondary, modifier = Modifier.size(18.dp))
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = dividerColor)

                        // Row 2: Tasa predeterminada (BCV / EUR / USDT) — REAL
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val nextKey = when (defaultRateKey) {
                                        "USD_BCV" -> "EUR_BCV"
                                        "EUR_BCV" -> "USDT"
                                        else -> "USD_BCV"
                                    }
                                    onSelectDefaultRate(nextKey)
                                    val lbl = when (nextKey) {
                                        "EUR_BCV" -> "EUR"
                                        "USDT" -> "USDT"
                                        else -> "BCV"
                                    }
                                    Toast.makeText(context, "Tasa predeterminada aplicada: $lbl", Toast.LENGTH_SHORT).show()
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AttachMoney,
                                    contentDescription = null,
                                    tint = GlassTokens.BlueAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Tasa predeterminada",
                                    fontFamily = InterFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = textPrimary
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = defaultRateLabel,
                                    fontFamily = InterFont,
                                    fontSize = 12.5.sp,
                                    color = accentEmerald,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Icon(Icons.Default.ChevronRight, null, tint = textSecondary, modifier = Modifier.size(18.dp))
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = dividerColor)

                        // Row 3: Redondeo de montos (2 / 4 / 0 decimales) — REAL
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val nextDec = when (amountDecimals) {
                                        2 -> 4
                                        4 -> 0
                                        else -> 2
                                    }
                                    onSelectAmountDecimals(nextDec)
                                    val lbl = when (nextDec) {
                                        0 -> "Sin decimales"
                                        4 -> "4 decimales"
                                        else -> "2 decimales"
                                    }
                                    Toast.makeText(context, "Redondeo aplicado: $lbl", Toast.LENGTH_SHORT).show()
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Pin,
                                    contentDescription = null,
                                    tint = accentAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Redondeo de montos",
                                    fontFamily = InterFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = textPrimary
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = decimalsLabel,
                                    fontFamily = InterFont,
                                    fontSize = 12.5.sp,
                                    color = accentAmber,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Icon(Icons.Default.ChevronRight, null, tint = textSecondary, modifier = Modifier.size(18.dp))
                            }
                        }

                        // Row 2 (Debug only): Compact Free / Ultra Simulator Pill
                        if (BuildConfig.DEBUG) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = dividerColor
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 13.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Science,
                                        contentDescription = null,
                                        tint = accentEmerald,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Modo Prueba",
                                        fontFamily = InterFont,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = textPrimary
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .glassWell(isDark = isDark)
                                        .padding(3.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    listOf(UserTier.FREE to "Free", UserTier.ULTRA to "Ultra").forEach { (tier, lbl) ->
                                        val sel = debugTier == tier
                                        Box(
                                            modifier = Modifier
                                                .then(
                                                    if (sel) Modifier.glassBtn3dEmerald(isDark = isDark)
                                                    else Modifier.clip(RoundedCornerShape(999.dp))
                                                )
                                                .clickable { onSelectDebugTier(tier) }
                                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                        ) {
                                            Text(
                                                text = lbl,
                                                fontFamily = InterFont,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (sel) (if (isDark) GlassTokens.EmeraldGlowText else Color.White) else textSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. GROUP 2: COMUNIDAD Y SOPORTE (Exact Stitch Open Hairline List — matching user screenshot!)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Comunidad y Soporte",
                        fontFamily = InterFont,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textSecondary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                    )
                    HorizontalDivider(color = dividerColor)

                    // Row 1: Guía de uso >
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenWrittenGuide() }
                            .padding(horizontal = 4.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, null, tint = GlassTokens.BlueAccent, modifier = Modifier.size(20.dp))
                            Text(
                                text = "Guía de uso",
                                fontFamily = InterFont,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = textPrimary
                            )
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = textSecondary, modifier = Modifier.size(18.dp))
                    }

                    HorizontalDivider(color = dividerColor)

                    // Row 3: Redes sociales >
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showSocialDialog = true }
                            .padding(horizontal = 4.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Public, null, tint = GlassTokens.BlueAccent, modifier = Modifier.size(20.dp))
                            Text(
                                text = "Redes sociales",
                                fontFamily = InterFont,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = textPrimary
                            )
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = textSecondary, modifier = Modifier.size(18.dp))
                    }

                    HorizontalDivider(color = dividerColor)

                    // Row 2: Compartir Tasa VE >
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Descarga Tasa VE — Conversor BCV, EUR, USDT, Carrito y Negocio en Venezuela:\nhttps://play.google.com/store/apps/details?id=com.julcer26.tasave"
                                    )
                                }
                                context.startActivity(Intent.createChooser(send, "Compartir Tasa VE"))
                            }
                            .padding(horizontal = 4.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Share, null, tint = GlassTokens.EmeraldAccent, modifier = Modifier.size(20.dp))
                            Text(
                                text = "Compartir Tasa VE",
                                fontFamily = InterFont,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = textPrimary
                            )
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = textSecondary, modifier = Modifier.size(18.dp))
                    }

                    HorizontalDivider(color = dividerColor)

                    // Row 3: Reportar error o sugerencia >
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showFeedbackDialog = true }
                            .padding(horizontal = 4.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Feedback, null, tint = accentAmber, modifier = Modifier.size(20.dp))
                            Text(
                                text = "Reportar error o sugerencia",
                                fontFamily = InterFont,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = textPrimary
                            )
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = textSecondary, modifier = Modifier.size(18.dp))
                    }

                    HorizontalDivider(color = dividerColor)

                    // Row 4: Privacidad y Términos >
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { legalDialogTab = 0 }
                            .padding(horizontal = 4.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.PrivacyTip, null, tint = GlassTokens.EmeraldAccent, modifier = Modifier.size(20.dp))
                            Text(
                                text = "Privacidad y Términos",
                                fontFamily = InterFont,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = textPrimary
                            )
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = textSecondary, modifier = Modifier.size(18.dp))
                    }

                    HorizontalDivider(color = dividerColor)

                    // Row 5: Soporte técnico   v2.0.0
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:soporte@tasave.net")))
                                }
                            }
                            .padding(horizontal = 4.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Filled.HelpOutline, null, tint = textSecondary, modifier = Modifier.size(20.dp))
                            Text(
                                text = "Soporte técnico",
                                fontFamily = InterFont,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = textPrimary
                            )
                        }
                        Text(
                            text = "v${BuildConfig.VERSION_NAME}",
                            fontFamily = InterFont,
                            fontSize = 12.sp,
                            color = textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 5. Minimal Centered Footer (no redundant plan label)
                Text(
                    text = "Tasa VE",
                    fontFamily = PlusJakartaSans,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textSecondary.copy(alpha = 0.6f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (showSocialDialog) {
        Dialog(onDismissRequest = { showSocialDialog = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(if (isDark) Color(0xFF0A1019) else Color(0xFFFAFAF8))
                    .glassCard(isDark = isDark, shape = RoundedCornerShape(24.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Redes sociales · @tasa.ve",
                        fontFamily = PlusJakartaSans,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .glassBtn3d(isDark = isDark, shape = CircleShape)
                            .clickable { showSocialDialog = false },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Close, null, tint = textSecondary, modifier = Modifier.size(16.dp))
                    }
                }
                listOf(
                    Triple("Sitio web oficial", "tasave.net", "https://tasave.net"),
                    Triple("Instagram", "@tasa.ve", "https://www.instagram.com/tasa.ve/"),
                    Triple("TikTok", "@tasa.ve", "https://www.tiktok.com/@tasa.ve")
                ).forEachIndexed { idx, (title, handle, url) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassWell(isDark = isDark, shape = RoundedCornerShape(16.dp))
                            .tactileClickable {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                }.onFailure {
                                    Toast.makeText(context, "No se pudo abrir el enlace", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            when (idx) {
                                0 -> {
                                    // Official Tasa VE Web Badge
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .glassBtn3dEmerald(isDark = isDark, shape = RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Public,
                                            contentDescription = "Web",
                                            tint = if (isDark) GlassTokens.EmeraldGlowText else Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                1 -> {
                                    // Official Instagram Vector Logo
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_social_instagram),
                                        contentDescription = "Instagram",
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                }
                                else -> {
                                    // Official TikTok Vector Logo
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_social_tiktok),
                                        contentDescription = "TikTok",
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                }
                            }
                            Column {
                                Text(title, fontFamily = PlusJakartaSans, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                                Text(handle, fontFamily = InterFont, fontSize = 11.5.sp, color = GlassTokens.EmeraldAccent)
                            }
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = textSecondary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }

    if (showFeedbackDialog) {
        FeedbackReportDialog(
            isDark = isDark,
            isUltraUser = isUltraUser,
            onDismiss = { showFeedbackDialog = false }
        )
    }

    legalDialogTab?.let { initialTab ->
        LegalCenterDialog(
            isDark = isDark,
            initialTab = initialTab,
            onOpenWeb = {
                runCatching {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse("https://tasave.net/privacy-policy.html"))
                    )
                }.onFailure {
                    Toast.makeText(context, "No se pudo abrir el navegador", Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { legalDialogTab = null }
        )
    }
}

@Composable
private fun LegalMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String? = null,
    isDark: Boolean,
    accentColor: Color = Color(0xFF10B981),
    onClick: () -> Unit
) {
    val rowBg = if (isDark) Color(0x12FFFFFF) else Color(0xFFF8FAFC)
    val rowBorder = if (isDark) Color(0x1F94A3B8) else Color(0x19475569)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(rowBg)
            .border(1.dp, rowBorder, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = if (subtitle.isNullOrBlank()) 10.dp else 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accentColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 10.5.sp,
                    color = textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = textSecondary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FeedbackReportDialog(
    isDark: Boolean,
    isUltraUser: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val dialogBaseBg = if (isDark) Color(0xFF070C14) else Color(0xFFF6F7F4)
    val textPrimary = if (isDark) Color(0xFFECF0FE) else Color(0xFF0B1220)
    val textSecondary = if (isDark) Color(0xFFA7ABB7) else Color(0xFF475569)
    val inputBg = if (isDark) Color(0xFF0D1420) else Color(0xFFFFFFFF)
    val inputBorderUnfocused = if (isDark) Color(0x26FFFFFF) else Color(0x1E0F172A)
    val glassFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = inputBg,
        unfocusedContainerColor = inputBg,
        focusedBorderColor = GlassTokens.EmeraldAccent,
        unfocusedBorderColor = inputBorderUnfocused,
        focusedLabelColor = GlassTokens.EmeraldAccent,
        unfocusedLabelColor = textSecondary,
        focusedTextColor = textPrimary,
        unfocusedTextColor = textPrimary,
        focusedPlaceholderColor = textSecondary.copy(alpha = 0.65f),
        unfocusedPlaceholderColor = textSecondary.copy(alpha = 0.65f),
        cursorColor = GlassTokens.EmeraldAccent
    )

    var selectedType by remember { mutableStateOf(FeedbackType.SUGGESTION) }
    var selectedModule by remember { mutableStateOf(FeedbackReporter.MODULES.first()) }
    var description by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var fallbackErrorMessage by remember { mutableStateOf<String?>(null) }

    val buildSubmission = {
        FeedbackSubmission(
            type = selectedType,
            module = selectedModule,
            description = description.trim(),
            contact = contact.trim(),
            planLabel = if (isUltraUser) "Ultra" else "Gratis"
        )
    }

    Dialog(
        onDismissRequest = { if (!isSending) onDismiss() },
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
            // Subtle top radial emerald aura matching Ultra Panel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                if (isDark) Color(0x2210B981) else Color(0x1410B981),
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
                // Top Badge + Close Button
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
                            imageVector = Icons.Default.Feedback,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFFFDE68A) else Color(0xFF92400E),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "SOPORTE Y MEJORAS",
                            fontFamily = PlusJakartaSans,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp,
                            color = if (isDark) Color(0xFFFDE68A) else Color(0xFF92400E)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .glassBtn3d(isDark = isDark, shape = CircleShape)
                            .tactileClickable { if (!isSending) onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = textSecondary, modifier = Modifier.size(16.dp))
                    }
                }

                Text(
                    text = "Reportes y Sugerencias",
                    fontFamily = PlusJakartaSans,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textPrimary
                )

                // Type Toggle inside Sunken Crystal Well (Liquid Glass — no Material FilterChips)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassWell(isDark = isDark)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val isBug = selectedType == FeedbackType.BUG
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (isBug) Modifier.glassBtn3dAmber(isDark = isDark)
                                else Modifier.clip(RoundedCornerShape(999.dp))
                            )
                            .clickable { selectedType = FeedbackType.BUG }
                            .padding(vertical = 9.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.BugReport,
                            contentDescription = null,
                            tint = if (isBug) GlassTokens.AmberAccent else textSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Reportar error",
                            fontFamily = InterFont,
                            fontSize = 11.5.sp,
                            fontWeight = if (isBug) FontWeight.Bold else FontWeight.Medium,
                            color = if (isBug) GlassTokens.AmberAccent else textSecondary
                        )
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (!isBug) Modifier.glassBtn3dEmerald(isDark = isDark)
                                else Modifier.clip(RoundedCornerShape(999.dp))
                            )
                            .clickable { selectedType = FeedbackType.SUGGESTION }
                            .padding(vertical = 9.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = if (!isBug) (if (isDark) GlassTokens.EmeraldGlowText else Color.White) else textSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Sugerir función",
                            fontFamily = InterFont,
                            fontSize = 11.5.sp,
                            fontWeight = if (!isBug) FontWeight.Bold else FontWeight.Medium,
                            color = if (!isBug) (if (isDark) GlassTokens.EmeraldGlowText else Color.White) else textSecondary
                        )
                    }
                }

                // Module selector (Liquid Glass full-pills)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "PANTALLA O MÓDULO",
                        fontFamily = InterFont,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textSecondary,
                        letterSpacing = 0.6.sp
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FeedbackReporter.MODULES.forEach { mod ->
                            val isSel = selectedModule == mod
                            Box(
                                modifier = Modifier
                                    .then(
                                        if (isSel) Modifier.glassBtn3dEmerald(isDark = isDark)
                                        else Modifier.glassBtn3d(isDark = isDark)
                                    )
                                    .clickable { selectedModule = mod }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = mod,
                                    fontFamily = InterFont,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSel) (if (isDark) GlassTokens.EmeraldGlowText else Color.White) else textSecondary
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { if (it.length <= 600) description = it },
                    label = {
                        Text(
                            text = if (selectedType == FeedbackType.BUG) {
                                "¿Qué error ocurrió y cómo reproducirlo?"
                            } else {
                                "¿Qué más te gustaría ver en la app?"
                            },
                            fontFamily = InterFont,
                            fontSize = 12.sp
                        )
                    },
                    placeholder = {
                        Text(
                            text = if (selectedType == FeedbackType.BUG) {
                                "Ej. Al escanear una etiqueta con luz baja..."
                            } else {
                                "Ej. Me gustaría exportar el carrito a PDF..."
                            },
                            fontFamily = InterFont,
                            fontSize = 12.sp
                        )
                    },
                    textStyle = TextStyle(fontFamily = InterFont, fontSize = 13.sp, color = textPrimary),
                    colors = glassFieldColors,
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = contact,
                    onValueChange = { if (it.length <= 80) contact = it },
                    label = { Text("Contacto opcional (correo o @instagram)", fontFamily = InterFont, fontSize = 12.sp) },
                    placeholder = { Text("Solo si deseas recibir respuesta", fontFamily = InterFont, fontSize = 12.sp) },
                    textStyle = TextStyle(fontFamily = InterFont, fontSize = 13.sp, color = textPrimary),
                    colors = glassFieldColors,
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                fallbackErrorMessage?.let { msg ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassWell(isDark = isDark, shape = RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = msg,
                            fontFamily = InterFont,
                            fontSize = 11.sp,
                            color = GlassTokens.AmberAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassBtn3dAmber(isDark = isDark)
                                .tactileClickable {
                                    val opened = FeedbackReporter.openEmailFallback(context, buildSubmission())
                                    if (opened) {
                                        onDismiss()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "No hay app de correo instalada (soporte@tasave.net)",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(16.dp), tint = GlassTokens.AmberAccent)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Enviar por correo a soporte@tasave.net",
                                fontFamily = InterFont,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = GlassTokens.AmberAccent
                            )
                        }
                    }
                }

                // Primary Solid Emerald CTA Pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .primaryCtaEmerald()
                        .tactileClickable {
                            if (isSending) return@tactileClickable
                            if (description.trim().length < 5) {
                                Toast.makeText(
                                    context,
                                    "Cuéntanos un poco más (mínimo 5 caracteres).",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@tactileClickable
                            }
                            isSending = true
                            fallbackErrorMessage = null
                            val submission = buildSubmission()
                            coroutineScope.launch {
                                when (val result = FeedbackReporter.submitFeedback(context, submission)) {
                                    is FeedbackSubmitResult.SentToSheet -> {
                                        isSending = false
                                        Toast.makeText(
                                            context,
                                            "¡Recibido! Gracias por ayudarnos a mejorar Tasa VE.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        onDismiss()
                                    }
                                    is FeedbackSubmitResult.WebhookNotConfigured -> {
                                        isSending = false
                                        val opened = FeedbackReporter.openEmailFallback(context, submission)
                                        if (opened) {
                                            onDismiss()
                                        } else {
                                            fallbackErrorMessage = "Envío directo pendiente de activación. Escríbenos a soporte@tasave.net."
                                        }
                                    }
                                    is FeedbackSubmitResult.Error -> {
                                        isSending = false
                                        fallbackErrorMessage = result.message
                                    }
                                }
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isSending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = GlassTokens.PrimaryCtaContent
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Enviando...",
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = GlassTokens.PrimaryCtaContent
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            tint = GlassTokens.PrimaryCtaContent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Enviar reporte / sugerencia",
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = GlassTokens.PrimaryCtaContent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegalCenterDialog(
    isDark: Boolean,
    initialTab: Int,
    onOpenWeb: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    var expandedIndex by remember(selectedTab) { mutableStateOf(0) }

    val dialogBaseBg = if (isDark) Color(0xFF070C14) else Color(0xFFF6F7F4)
    val textPrimary = if (isDark) Color(0xFFECF0FE) else Color(0xFF0B1220)
    val textSecondary = if (isDark) Color(0xFFA7ABB7) else Color(0xFF475569)

    val privacySections = remember {
        listOf(
            "1. Responsable y alcance" to
                "Tasa VE es una aplicación independiente de conversión y cálculo financiero orientada principalmente a usuarios en Venezuela. Esta Política de Privacidad aplica a la aplicación oficial Tasa VE en Google Play y a su sitio web informativo https://tasave.net.",
            "2. Fuentes de cotizaciones y caché sin conexión (offline)" to
                "Las cotizaciones mostradas (Dólar BCV, Euro BCV, USDT, Peso Colombiano COP/TRM y series históricas) provienen de APIs públicas de terceros (ve.dolarapi.com, rates.dolarvzla.com, co.dolarapi.com y open.er-api.com). Tasa VE no controla su disponibilidad, continuidad ni exactitud, y no está afiliada al BCV, SENIAT, Zelle, Binance ni entidad bancaria o pasarela alguna. Las últimas tasas se almacenan localmente para operar sin conexión y alimentar los widgets.",
            "3. Datos almacenados localmente (sin cuentas)" to
                "Tasa VE no exige registro ni crea cuentas en servidores propios. Tu historial, carrito, parámetros referenciales de impuestos (IVA/IGTF), tus cuentas en Negocio · Mis Cuentas (Pago Móvil, Cuenta Bancaria, Zelle, Binance Pay — sin límite en el plan gratuito), tus cálculos en Cuenta de Venta y Vuelto (cesta de venta y abonos multimoneda), el Registro de ventas del día, Saldos y Vueltos, tu identidad de Mi Tienda (nombre y foto o logo) y las tarjetas PNG compartidas (FileProvider) se almacenan exclusivamente en tu dispositivo Android y están excluidos del respaldo automático en la nube. Eres responsable de verificar la exactitud de los datos que compartas con terceros.",
            "4. Reportes voluntarios, sugerencias y soporte técnico" to
                "Cuando decides enviar un reporte de error, consulta o sugerencia desde la app o a soporte@tasave.net, se procesa tu mensaje, el módulo indicado, el contacto opcional si decides suministrarlo y datos técnicos básicos del entorno (versión de la app, tipo de plan, fabricante/modelo del equipo y versión de Android). Esta información se utiliza exclusivamente para diagnosticar fallos, mejorar la estabilidad, responderte y mantenerse como referencia e historial técnico interno de soporte y evolución de la aplicación, salvo que solicites su eliminación expresa escribiendo a soporte@tasave.net.",
            "5. Analítica, publicidad, facturación y servicios de terceros" to
                "• Google Firebase Analytics: Métricas agregadas y estadísticas de uso general de pantallas y funciones, sin montos ingresados ni datos bancarios (firebase.google.com/support/privacy).\n• Google Mobile Ads (AdMob): Anuncios en el plan gratuito (incluyendo un pase opcional temporal de 4 horas sin anuncios al ver un anuncio bonificado); puede acceder al ID de publicidad (GAID), metadatos de red y señales antifraude (policies.google.com/technologies/ads). Puedes restablecer o limitar el GAID desde los ajustes de Android.\n• Google Play Billing: Gestiona la suscripción opcional Tasa VE Ultra (\$0.99 USD/mes o \$7.99 USD/año o equivalente local) sin que Tasa VE acceda a tu tarjeta (play.google.com/intl/es_es/about/play-terms/).\n• Google ML Kit: Reconocimiento OCR local en el dispositivo sin subir fotografías a ningún tipo de servidor.",
            "6. Permisos del sistema Android, widgets y seguridad" to
                "• Cámara (CAMERA): Solo al abrir el escáner de precios; no lee códigos QR ni de barras, no graba video ni sube fotos a ningún tipo de servidor.\n• Notificaciones (POST_NOTIFICATIONS): Opcional en Android 13+ para alertas locales (Aviso BCV Mañana / Alerta de Brecha) o la notificación flotante (Ultra).\n• Widgets de pantalla de inicio (AppWidget / WorkManager): No requieren permisos invasivos; solo operan si los agregas a tu pantalla de inicio, usando caché local, conectividad de red para refrescar tasas y el portapapeles únicamente cuando pulsas copiar datos.\n• Conectividad y facturación (INTERNET, ACCESS_NETWORK_STATE, BILLING): Cotizaciones públicas, anuncios gratuitos, métricas agregadas y suscripciones.\nLas comunicaciones usan cifrado HTTPS/TLS y puedes ocultar datos sensibles en pantalla con el botón de privacidad visual. Ningún sistema es infalible al 100 %; mantén tu equipo actualizado y protegido.",
            "7. Derechos del usuario, eliminación de datos y menores" to
                "• Borrado de datos locales: Puedes eliminar historial, carrito o cuentas guardadas desde la app, o en Ajustes > Aplicaciones > Tasa VE > Almacenamiento y caché > Borrar caché (archivos temporales) o Borrar datos / Eliminar almacenamiento (restablecimiento completo).\n• Derechos y eliminación de soporte: Conforme a la normativa aplicable, puedes solicitar información, rectificación o eliminación de reportes enviados a soporte escribiendo a soporte@tasave.net con la fecha aproximada y contacto usado.\n• Menores de edad: Tasa VE no está dirigida a menores de 13 años (o la edad mínima legal en tu jurisdicción) ni recopila conscientemente sus datos. Si eres padre, madre o representante legal y consideras que un menor hizo uso indebido de la plataforma o envió datos a soporte, repórtalo de inmediato a soporte@tasave.net para tomar las medidas y eliminaciones correspondientes.",
            "8. Actualizaciones de estas políticas y contacto" to
                "Actualizaremos estas políticas cada vez que existan cambios funcionales, técnicos, normativos o actualizaciones relevantes en las políticas de Google Play, publicando siempre la fecha vigente (15 de diciembre de 2026). Mis Cuentas, Cuenta de Venta, Registro de ventas del día y Saldos y Vueltos se almacenan 100% de forma local en tu dispositivo y nunca se envían a servidores externos. Para consultar las condiciones vigentes de Google, revisa play.google.com/intl/es_es/about/play-terms/ y policies.google.com/privacy.\nContacto: soporte@tasave.net • Web: https://tasave.net"
        )
    }

    val termsSections = remember {
        listOf(
            "1. Naturaleza informativa y no intermediación" to
                "Tasa VE es una herramienta utilitaria de cálculo, conversión referencial y organización de información financiera. TASA VE NO ES UNA ENTIDAD BANCARIA, CASA DE CAMBIO, MERCADO DE DIVISAS, PROCESADOR DE PAGOS, BILLETERA ELECTRÓNICA, ASESORA FINANCIERA, NI ADMINISTRADORA TRIBUTARIA, Y TAMPOCO RECIBE, CUSTODIA, TRANSFIERE, LIQUIDA NI PROCESA DINERO, FONDOS O COBROS POR CUENTA DE LOS USUARIOS.",
            "2. Exactitud referencial de tasas y cálculos" to
                "Las tasas, conversiones multimoneda, el Semáforo de Brecha, estimaciones de impuestos aplicables, calendarios, herramientas de Extras y los registros locales de Negocio (Cuenta de Venta, Registro de ventas del día y Saldos y Vueltos) tienen fines estrictamente orientativos e informativos. Tasa VE no es una entidad bancaria, no procesa ni intermedia transferencias, no gestiona préstamos ni cobranzas y no sustituye facturación fiscal oficial (SENIAT) ni asesoría financiera, contable o legal.",
            "3. Mis Cuentas, Cuenta de Venta e imágenes compartidas" to
                "Las plantillas de texto para autocompletar en bancos, los cálculos de Cuenta de Venta y Vuelto, las cuentas guardadas en Mis Cuentas y las tarjetas PNG compartidas (incluyendo tu marca de Mi Tienda y las cuentas divididas) son simples fichas informativas generadas bajo tu exclusiva dirección y responsabilidad. No constituyen facturas fiscales, recibos oficiales ni comprobantes bancarios de pago. Tasa VE no verifica titularidad de cuentas, no confirma recepciones de fondos ni asume responsabilidad por errores de digitación, suplantaciones o disputas entre terceros.",
            "4. Plan gratuito, suscripción Ultra, cancelación y reembolsos" to
                "El Plan Gratuito incluye conversor, calendario, cuentas bancarias ilimitadas y funciones base financiadas mediante publicidad de Google AdMob (con opción de pase temporal de 4 horas sin anuncios mediante anuncio bonificado). Tasa VE Ultra (\$0.99 USD/mes o \$7.99 USD/año, o equivalente local en Google Play) se renueva automáticamente salvo cancelación al menos 24 horas antes siguiendo: Google Play Store > Foto de perfil > Pagos y suscripciones > Suscripciones > Tasa VE > Cancelar suscripción (y confirmar en pantalla). Puedes restaurar compras desde la app; los reembolsos se rigen por las políticas vigentes de Google Play.",
            "5. Propiedad intelectual y titularidad de contenido" to
                "El código, diseño, interfaz, marca y logotipos de Tasa VE pertenecen a su titular o licenciantes, otorgándose una licencia limitada, revocable, no exclusiva e intransferible de uso. El usuario declara y garantiza contar con la titularidad o autorización legítima sobre los logotipos, marcas comerciales e información que suministre o cargue en la aplicación, asumiendo plena y exclusiva responsabilidad ante cualquier reclamo, controversia o circunstancia que surja del suministro de dichos logotipos o de la información y comprobantes generados en la plataforma.",
            "6. Conducta prohibida" to
                "Queda prohibido utilizar Tasa VE para actividades ilícitas, fraudulentas o engañosas; suplantar identidad o falsificar comprobantes; intentar eludir controles técnicos o de suscripción; realizar ingeniería inversa, descompilar o extraer indebidamente el código o servicios asociados más allá de lo permitido por la ley; o sobrecargar/interferir con la infraestructura o APIs conectadas.",
            "7. Niveles de gravedad, responsabilidad civil y penal, y resolución extrajudicial" to
                "El incumplimiento de las conductas prohibidas será evaluado según su gravedad:\n• Nivel leve: Uso irregular sin perjuicio técnico ni económico grave (advertencia formal o restricción preventiva).\n• Nivel moderado: Reincidencia, elusión de controles/suscripciones o uso engañoso de plantillas/tarjetas (suspensión o revocación de licencia y reclamo de reparación).\n• Nivel grave: Fraude, suplantación, ataques a la infraestructura/APIs, ingeniería inversa ilícita o vulneración de propiedad intelectual o derechos de terceros (revocación inmediata y responsabilidad civil por daños y perjuicios y/o responsabilidad penal ante las autoridades competentes).\nCuando la naturaleza del hecho lo permita, el titular podrá procurar inicialmente un arreglo extrajudicial (conciliación, mediación o resarcimiento amistoso) para evitar instancias judiciales, sin perjuicio de actuar de inmediato en hechos graves o constitutivos de delito.",
            "8. Exclusión de garantías y limitación de responsabilidad" to
                "Tasa VE se ofrece \"TAL CUAL\" (AS IS) y \"SEGÚN DISPONIBILIDAD\" (AS AVAILABLE), sin garantías expresas ni implícitas de exactitud continua o ausencia de errores. En la máxima medida permitida por la ley, el titular no será responsable por pérdidas económicas, lucro cesante, diferencias cambiarias, fallos en APIs externas o decisiones tomadas con base en la app.",
            "9. Indemnización" to
                "Aceptas mantener indemne al titular de Tasa VE frente a reclamaciones, daños o responsabilidades de terceros derivados del uso indebido de la aplicación, de la infracción de estos Términos o de la vulneración de derechos de terceros por parte tuya.",
            "10. Ley aplicable y resolución de controversias" to
                "Estos Términos se regirán e interpretarán conforme a las leyes aplicables de la República Bolivariana de Venezuela, sin perjuicio de las normas imperativas de protección al consumidor o privacidad vigentes en la jurisdicción del usuario. Ante cualquier controversia, se procurará primero una solución amistosa de buena fe o un arreglo extrajudicial vía soporte@tasave.net (salvo hechos graves que requieran acción inmediata). De no llegarse a un acuerdo satisfactorio, el asunto será sometido ante los tribunales y entes judiciales correspondientes según la naturaleza civil, mercantil o penal del caso.",
            "11. Divisibilidad e integridad" to
                "Si alguna disposición de estos Términos resulta declarada inválida o inaplicable por autoridad competente, dicha cláusula se ajustará en la medida mínima necesaria y las restantes disposiciones conservarán plena vigencia y validez legal.",
            "12. Contacto legal y soporte" to
                "Para consultas legales, reportes de soporte, ejercicio de derechos de privacidad o notificaciones sobre uso indebido por menores, comunícate a soporte@tasave.net o consulta el documento completo en https://tasave.net/privacy-policy.html."
        )
    }

    val activeSections = if (selectedTab == 0) privacySections else termsSections

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.86f)
                .clip(RoundedCornerShape(28.dp))
                .background(dialogBaseBg)
                .amberEmeraldFrame(isDark = isDark, shape = RoundedCornerShape(28.dp))
        ) {
            // Subtle top emerald aura
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                if (isDark) Color(0x2210B981) else Color(0x1410B981),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .glassBtn3dEmerald(isDark = isDark)
                            .padding(horizontal = 11.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PrivacyTip,
                            contentDescription = null,
                            tint = if (isDark) GlassTokens.EmeraldGlowText else Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "CENTRO LEGAL",
                            fontFamily = PlusJakartaSans,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp,
                            color = if (isDark) GlassTokens.EmeraldGlowText else Color.White
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .glassBtn3d(isDark = isDark, shape = CircleShape)
                            .tactileClickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = textSecondary, modifier = Modifier.size(16.dp))
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Privacidad y Términos",
                        fontFamily = PlusJakartaSans,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = textPrimary
                    )
                    Text(
                        text = "Actualizado: 8 dic 2026 · Tasa VE",
                        fontFamily = InterFont,
                        fontSize = 11.5.sp,
                        color = GlassTokens.EmeraldAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Segmented Selector inside Sunken Crystal Well (Liquid Glass)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassWell(isDark = isDark)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    listOf(
                        0 to "Privacidad (${privacySections.size})",
                        1 to "Términos y Descargo"
                    ).forEach { (idx, lbl) ->
                        val isSel = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .then(
                                    if (isSel) Modifier.glassBtn3dEmerald(isDark = isDark)
                                    else Modifier.clip(RoundedCornerShape(999.dp))
                                )
                                .clickable { selectedTab = idx }
                                .padding(vertical = 9.dp, horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lbl,
                                fontFamily = InterFont,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSel) (if (isDark) GlassTokens.EmeraldGlowText else Color.White) else textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activeSections.forEachIndexed { index, (title, body) ->
                        SleekDisclosurePanel(
                            title = title,
                            isExpanded = expandedIndex == index,
                            isDark = isDark,
                            onToggle = {
                                expandedIndex = if (expandedIndex == index) -1 else index
                            },
                            content = body
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1.15f)
                            .heightIn(min = 44.dp)
                            .glassBtn3d(isDark = isDark)
                            .tactileClickable(onClick = onOpenWeb)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp), tint = GlassTokens.EmeraldAccent)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ver en Web", fontFamily = InterFont, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .primaryCtaEmerald()
                            .tactileClickable(onClick = onDismiss)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Entendido",
                            fontFamily = PlusJakartaSans,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GlassTokens.PrimaryCtaContent
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SleekDisclosurePanel(
    title: String,
    isExpanded: Boolean,
    isDark: Boolean,
    onToggle: () -> Unit,
    content: String
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "chevronRotation"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isExpanded) {
                    Modifier.glassCard(isDark = isDark, shape = RoundedCornerShape(16.dp))
                } else {
                    Modifier.glassWell(isDark = isDark, shape = RoundedCornerShape(16.dp))
                }
            )
            .clickable { onToggle() }
            .animateContentSize(
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
            )
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isExpanded) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(16.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(GlassTokens.EmeraldAccent)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = title,
                fontFamily = PlusJakartaSans,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (isExpanded) GlassTokens.EmeraldAccent else if (isDark) Color(0xFFECF0FE) else Color(0xFF0B1220),
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Default.ExpandMore,
                contentDescription = if (isExpanded) "Cerrar" else "Abrir",
                tint = if (isExpanded) GlassTokens.EmeraldAccent else if (isDark) Color(0xFFA7ABB7) else Color(0xFF475569),
                modifier = Modifier
                    .size(18.dp)
                    .graphicsLayer { rotationZ = chevronRotation }
            )
        }

        if (isExpanded) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = content,
                fontSize = 11.5.sp,
                lineHeight = 17.sp,
                color = if (isDark) Color(0xFFCBD5E1) else Color(0xFF334155),
                textAlign = TextAlign.Start
            )
        }
    }
}

@Composable
fun GlassCard(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    glowColor: Color = Color.Transparent,
    content: @Composable () -> Unit
) {
    // Tasa VE 2.0 — Stepped Obsidian Sheet surface (clean solid luminance, zero muddy alpha)
    val cardBackground = if (isDark) Color(0xFF141922) else Color(0xFFFFFFFF)
    val borderStroke = if (isDark) Color(0x14FFFFFF) else Color(0x140F172A)

    Card(
        modifier = modifier
            .border(
                width = 1.dp,
                color = if (glowColor != Color.Transparent) glowColor.copy(alpha = 0.42f) else borderStroke,
                shape = RoundedCornerShape(22.dp)
            ),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 2.dp)
    ) {
        content()
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("Tasa VE", text)
    clipboard.setPrimaryClip(clip)
}

@Composable
private fun BcvCalendarDialog(
    isDark: Boolean,
    isUltraUser: Boolean = false,
    isAdFreePassActive: Boolean = false,
    snapshots: List<RateSnapshot>,
    currentUsd: Double,
    currentEur: Double,
    currentUsdt: Double,
    onApplyQuickAmount: (amount: String, rateKey: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val dialogBg = if (isDark) Color(0xFF07090D) else Color(0xFFF4F5F3)
    val cardBg = if (isDark) Color(0xFF0F141D) else Color.White
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val borderCol = if (isDark) Color(0x18FFFFFF) else Color(0x140F172A)
    val emerald = Color(0xFF10B981)
    val emeraldLight = Color(0xFF34D399)
    val amber = Color(0xFFF59E0B)

    val todayCal = remember { BcvCalendarHelper.todayCaracasCalendar() }
    val todayIso = remember { BcvCalendarHelper.formatIsoDate(todayCal) }
    var visibleYear by remember { mutableIntStateOf(todayCal.get(Calendar.YEAR)) }
    var visibleMonth by remember { mutableIntStateOf(todayCal.get(Calendar.MONTH)) }

    val gridCells = remember(visibleYear, visibleMonth) {
        BcvCalendarHelper.buildMonthGrid(visibleYear, visibleMonth)
    }

    var selectedDay by remember(visibleYear, visibleMonth) {
        mutableStateOf(
            gridCells.filterNotNull().firstOrNull { it.isoDate == todayIso }
                ?: gridCells.filterNotNull().first()
        )
    }

    var quickUsdText by remember { mutableStateOf("10") }
    var quickRateKey by remember { mutableStateOf("USD_BCV") }

    val dayLookup = remember(selectedDay, snapshots, currentUsd, currentEur, currentUsdt) {
        BcvCalendarHelper.lookupRateForDate(
            isoDate = selectedDay.isoDate,
            snapshots = snapshots,
            fallbackUsd = currentUsd,
            fallbackEur = currentEur,
            fallbackUsdt = currentUsdt
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(dialogBg)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .glassBtn3d(isDark = isDark, shape = CircleShape)
                            .tactileClickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "Calendario BCV",
                        fontFamily = PlusJakartaSans,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }

                TopBannerAd(
                    isDark = isDark,
                    isUltraUser = isUltraUser,
                    isAdFreePassActive = isAdFreePassActive
                )

                // Selector de Mes
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(cardBg)
                        .border(1.dp, borderCol, RoundedCornerShape(14.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (visibleMonth == 0) {
                                visibleMonth = 11
                                visibleYear -= 1
                            } else {
                                visibleMonth -= 1
                            }
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Mes anterior", tint = textPrimary)
                    }
                    Text(
                        text = BcvCalendarHelper.formatMonthYearEs(visibleYear, visibleMonth),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    IconButton(
                        onClick = {
                            if (visibleMonth == 11) {
                                visibleMonth = 0
                                visibleYear += 1
                            } else {
                                visibleMonth += 1
                            }
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Mes siguiente", tint = textPrimary)
                    }
                }

                // Cabecera Lun-Dom
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom").forEach { d ->
                        Text(
                            text = d,
                            modifier = Modifier.weight(1f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Cuadrícula del mes
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    gridCells.chunked(7).forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (i in 0 until 7) {
                                val cell = week.getOrNull(i)
                                if (cell == null) {
                                    Spacer(modifier = Modifier.weight(1f).height(38.dp))
                                } else {
                                    val isSelected = selectedDay.isoDate == cell.isoDate
                                    val isToday = cell.isoDate == todayIso
                                    val cellBg = when {
                                        isSelected -> emerald.copy(alpha = 0.24f)
                                        cell.isBankHoliday -> amber.copy(alpha = 0.16f)
                                        cell.isWeekend -> if (isDark) Color(0x0D94A3B8) else Color(0x0F475569)
                                        else -> cardBg
                                    }
                                    val cellBorder = when {
                                        isSelected -> emerald
                                        cell.isBankHoliday -> amber.copy(alpha = 0.65f)
                                        isToday -> emeraldLight.copy(alpha = 0.55f)
                                        else -> borderCol
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(cellBg)
                                            .border(if (isSelected) 1.5.dp else 1.dp, cellBorder, RoundedCornerShape(10.dp))
                                            .clickable {
                                                selectedDay = cell
                                                com.julcer26.tasave.analytics.AnalyticsTracker.logCalendarDaySelected(
                                                    context,
                                                    cell.isBankHoliday
                                                )
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "${cell.dayOfMonth}",
                                                fontSize = 11.5.sp,
                                                fontWeight = if (isSelected || isToday || cell.isBankHoliday) FontWeight.Bold else FontWeight.Medium,
                                                color = when {
                                                    cell.isBankHoliday -> amber
                                                    isSelected -> emeraldLight
                                                    else -> textPrimary
                                                }
                                            )
                                            if (cell.isBankHoliday || isToday) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(4.dp)
                                                        .clip(CircleShape)
                                                        .background(if (cell.isBankHoliday) amber else emeraldLight)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Detalle del día seleccionado
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardBg)
                        .border(1.dp, borderCol, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedDay.isoDate,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = if (dayLookup.isExactSnapshot) "Histórico exacto" else "Ref. más cercana",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedDay.isBankHoliday) amber else emeraldLight
                        )
                    }
                    Text(
                        text = selectedDay.statusSummary,
                        fontSize = 11.sp,
                        fontWeight = if (selectedDay.isBankHoliday) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selectedDay.isBankHoliday) amber else textSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple("USD BCV", dayLookup.usdBcv, GlassTokens.EmeraldAccent),
                            Triple("EUR BCV", dayLookup.eurBcv, Color(0xFF60A5FA)),
                            Triple("USDT Bin.", dayLookup.usdt, GlassTokens.AmberAccent)
                        ).forEach { (label, rateVal, accent) ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .glassWell(isDark = isDark, shape = RoundedCornerShape(14.dp))
                                    .padding(horizontal = 8.dp, vertical = 9.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = label,
                                    fontFamily = InterFont,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textSecondary,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Bs. ${VeNumberFormat.formatRate(rateVal, 2)}",
                                    fontFamily = PlusJakartaSans,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = accent,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Calculadora rápida Liquid Glass en el día elegido (USD BCV, EUR BCV o USDT)
                    val quickAmt = VeNumberFormat.parseFlexibleDouble(quickUsdText) ?: 0.0
                    val chosenRate = when (quickRateKey) {
                        "EUR_BCV" -> dayLookup.eurBcv
                        "USDT" -> dayLookup.usdt
                        else -> dayLookup.usdBcv
                    }
                    val todayRateForKey = when (quickRateKey) {
                        "EUR_BCV" -> currentEur
                        "USDT" -> currentUsdt
                        else -> currentUsd
                    }
                    val chosenSymbol = when (quickRateKey) {
                        "EUR_BCV" -> "€"
                        "USDT" -> "₮"
                        else -> "$"
                    }
                    val chosenLabel = when (quickRateKey) {
                        "EUR_BCV" -> "EUR BCV"
                        "USDT" -> "USDT"
                        else -> "USD BCV"
                    }
                    val chosenAccent = when (quickRateKey) {
                        "EUR_BCV" -> Color(0xFF60A5FA)
                        "USDT" -> GlassTokens.AmberAccent
                        else -> GlassTokens.EmeraldAccent
                    }
                    val quickBs = quickAmt * chosenRate
                    val todayBs = quickAmt * todayRateForKey
                    val diffBs = todayBs - quickBs
                    val diffPct = if (quickBs > 0.01) (diffBs / quickBs) * 100.0 else 0.0
                    val showTodayComparison = quickAmt > 0.0 &&
                        todayRateForKey > 0.0 &&
                        chosenRate > 0.0 &&
                        kotlin.math.abs(todayRateForKey - chosenRate) >= 0.01

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassWell(isDark = isDark, shape = RoundedCornerShape(18.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Segmented 3-rate selector
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isDark) Color.Black.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.05f))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(
                                Triple("USD_BCV", "USD BCV", GlassTokens.EmeraldAccent),
                                Triple("EUR_BCV", "EUR BCV", Color(0xFF60A5FA)),
                                Triple("USDT", "USDT", GlassTokens.AmberAccent)
                            ).forEach { (key, chipLabel, chipAccent) ->
                                val isSelected = quickRateKey == key
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(
                                            if (isSelected) chipAccent.copy(alpha = if (isDark) 0.24f else 0.16f)
                                            else Color.Transparent
                                        )
                                        .border(
                                            width = if (isSelected) 1.dp else 0.dp,
                                            color = if (isSelected) chipAccent.copy(alpha = 0.7f) else Color.Transparent,
                                            shape = RoundedCornerShape(9.dp)
                                        )
                                        .clickable { quickRateKey = key }
                                        .padding(vertical = 7.dp, horizontal = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = chipLabel,
                                        fontFamily = InterFont,
                                        fontSize = 10.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) chipAccent else textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Liquid Glass Input + Live Result row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1.05f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isDark) Color(0xFF0E1418) else Color.White)
                                    .border(
                                        width = 1.dp,
                                        color = chosenAccent.copy(alpha = if (isDark) 0.35f else 0.45f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(chosenAccent.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = chosenSymbol,
                                        fontFamily = PlusJakartaSans,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = chosenAccent
                                    )
                                }
                                BasicTextField(
                                    value = quickUsdText,
                                    onValueChange = { raw ->
                                        VeNumberFormat.sanitizeEditableInput(raw, quickUsdText, maxIntDigits = 10)?.let {
                                            quickUsdText = it
                                        }
                                    },
                                    visualTransformation = VenezuelanNumberVisualTransformation,
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    textStyle = TextStyle(
                                        fontFamily = PlusJakartaSans,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textPrimary
                                    ),
                                    cursorBrush = SolidColor(chosenAccent),
                                    modifier = Modifier.weight(1f),
                                    decorationBox = { innerTextField ->
                                        Box(contentAlignment = Alignment.CenterStart) {
                                            if (quickUsdText.isEmpty()) {
                                                Text(
                                                    text = "0,00",
                                                    fontFamily = PlusJakartaSans,
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = textSecondary.copy(alpha = 0.5f)
                                                )
                                            }
                                            innerTextField()
                                        }
                                    }
                                )
                            }

                            Column(
                                modifier = Modifier.weight(0.95f),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "A tasa $chosenLabel",
                                    fontFamily = InterFont,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Bs. ${VeNumberFormat.formatMoney(quickBs)}",
                                    fontFamily = PlusJakartaSans,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = chosenAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (showTodayComparison) {
                            val sign = if (diffPct >= 0.0) "+" else ""
                            val diffColor = if (diffPct >= 0.0) GlassTokens.AmberAccent else GlassTokens.EmeraldAccent
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(diffColor.copy(alpha = 0.11f))
                                    .border(1.dp, diffColor.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Con tasa de hoy:",
                                    fontFamily = InterFont,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = textSecondary,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Bs. ${VeNumberFormat.formatMoney(todayBs)} ($sign${VeNumberFormat.formatPercent(diffPct, 1)}%)",
                                    fontFamily = PlusJakartaSans,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = diffColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Liquid Glass Emerald CTA
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassBtn3dEmerald(isDark = isDark, shape = RoundedCornerShape(14.dp))
                                .tactileClickable { onApplyQuickAmount(quickUsdText, quickRateKey) }
                                .padding(vertical = 11.dp, horizontal = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Pasar al conversor ($chosenLabel)",
                                fontFamily = PlusJakartaSans,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) GlassTokens.EmeraldGlowText else Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = if (isDark) GlassTokens.EmeraldGlowText else Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}



