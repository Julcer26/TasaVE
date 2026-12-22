package com.julcer26.tasave.ui

import android.app.Activity
import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.julcer26.tasave.analytics.AnalyticsTracker
import com.julcer26.tasave.billing.BillingManager
import com.julcer26.tasave.data.*
import com.julcer26.tasave.quick.PersistentRateNotificationManager
import com.julcer26.tasave.share.ShareCardGenerator
import com.julcer26.tasave.ultra.*
import com.julcer26.tasave.widget.TasaVeRatesWidgetProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class TasaVeUiState(
    val isLoading: Boolean = false,
    val usdBcv: RateInfo? = null,
    val eurBcv: RateInfo? = null,
    val usdtParalelo: RateInfo? = null,
    val nextUsdBcv: RateInfo? = null,
    val nextEurBcv: RateInfo? = null,
    val nextBcvDateIso: String? = null,
    val copPerUsd: Double = 4320.0,
    val copRate: RateInfo? = null,
    val isFromCache: Boolean = false,
    val isOfflineError: Boolean = false,
    val isPartialOffline: Boolean = false,
    val hasRealCache: Boolean = true,
    val errorMessage: String? = null
)

class TasaVeViewModel(application: Application) : AndroidViewModel(application) {

    private val database by lazy { AppDatabase.getDatabase(application) }
    private val repository by lazy { TasaVeRepository(application, database.conversionHistoryDao) }
    private val localStorageHelper by lazy { LocalStorageHelper(application) }

    // Official Google Play Billing integration (Ultra)
    val billingManager by lazy {
        BillingManager(
            context = application,
            storageHelper = localStorageHelper,
            scope = viewModelScope
        )
    }

    val isUltraUser: StateFlow<Boolean> = billingManager.isUltraUser
    val debugTier: StateFlow<UserTier> = billingManager.debugTier
    val ultraMonthlyPrice: StateFlow<String> = billingManager.ultraMonthlyPrice
    val ultraYearlyPrice: StateFlow<String> = billingManager.ultraYearlyPrice
    val hasMonthlyFreeTrial: StateFlow<Boolean> = billingManager.hasMonthlyFreeTrial
    val monthlyTrialLabel: StateFlow<String?> = billingManager.monthlyTrialLabel
    val hasYearlyFreeTrial: StateFlow<Boolean> = billingManager.hasYearlyFreeTrial
    val yearlyTrialLabel: StateFlow<String?> = billingManager.yearlyTrialLabel
    val purchaseStatusMessage: StateFlow<String?> = billingManager.purchaseStatusMessage

    private val _uiState = MutableStateFlow(TasaVeUiState())
    val uiState: StateFlow<TasaVeUiState> = _uiState.asStateFlow()

    private val _themeMode = MutableStateFlow("DARK")
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _remainingFreeScans = MutableStateFlow(localStorageHelper.getRemainingFreeScans())
    val remainingFreeScans: StateFlow<Int> = _remainingFreeScans.asStateFlow()

    private val _canClaimRewardedScanBonus = MutableStateFlow(localStorageHelper.canClaimRewardedScanBonusToday())
    val canClaimRewardedScanBonus: StateFlow<Boolean> = _canClaimRewardedScanBonus.asStateFlow()

    private val _canClaimAdFreePassToday = MutableStateFlow(localStorageHelper.canClaimAdFreePassToday())
    val canClaimAdFreePassToday: StateFlow<Boolean> = _canClaimAdFreePassToday.asStateFlow()

    val appLaunchCount: Int = localStorageHelper.incrementAndGetAppLaunchCount()

    private val _adFreePassUntilMs = MutableStateFlow(localStorageHelper.getAdFreePassUntilMs())
    val adFreePassUntilMs: StateFlow<Long> = _adFreePassUntilMs.asStateFlow()

    private var hasLoggedFirstConversion = false
    private var hasLoadedRemoteHistory = false

    fun grantAdFreePassHours(hours: Int = 4): Long {
        val until = localStorageHelper.grantAdFreePassHours(hours)
        _adFreePassUntilMs.value = until
        _canClaimAdFreePassToday.value = localStorageHelper.canClaimAdFreePassToday()
        return until
    }

    fun grantAdFreePass12Hours(): Long = grantAdFreePassHours(4)

    // Shopping Cart State
    private val _cartItems = MutableStateFlow(localStorageHelper.getCartItems())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _cartIvaEnabled = MutableStateFlow(localStorageHelper.isCartIvaEnabled())
    val cartIvaEnabled: StateFlow<Boolean> = _cartIvaEnabled.asStateFlow()

    private val _cartIgtfEnabled = MutableStateFlow(localStorageHelper.isCartIgtfEnabled())
    val cartIgtfEnabled: StateFlow<Boolean> = _cartIgtfEnabled.asStateFlow()

    private val _cartBudget = MutableStateFlow(localStorageHelper.getCartBudget())
    val cartBudget: StateFlow<com.julcer26.tasave.ultra.CartBudget?> = _cartBudget.asStateFlow()

    // Market / Brecha Snapshots
    private val _rateSnapshots = MutableStateFlow(localStorageHelper.getRateSnapshots())
    val rateSnapshots: StateFlow<List<RateSnapshot>> = _rateSnapshots.asStateFlow()

    private val _isHistoryLoading = MutableStateFlow(false)
    val isHistoryLoading: StateFlow<Boolean> = _isHistoryLoading.asStateFlow()

    // Checkout / Mixed Payment & Payment Profiles (Pago Móvil, Cuentas, Zelle, Binance Pay)
    private val _pagoMovilInfo = MutableStateFlow(localStorageHelper.getPagoMovilInfo())
    val pagoMovilInfo: StateFlow<PagoMovilInfo> = _pagoMovilInfo.asStateFlow()

    private val _paymentProfiles = MutableStateFlow(localStorageHelper.getPaymentProfiles())
    val paymentProfiles: StateFlow<List<PaymentMethodProfile>> = _paymentProfiles.asStateFlow()

    private val _selectedPaymentProfileId = MutableStateFlow<Long?>(
        localStorageHelper.getSelectedPaymentProfileId()
            ?: _paymentProfiles.value.firstOrNull()?.id
    )
    val selectedPaymentProfileId: StateFlow<Long?> = _selectedPaymentProfileId.asStateFlow()

    // Custom Brand Logo & Name for Ultra / Business Share Cards
    private val _customBrandName = MutableStateFlow(localStorageHelper.getCustomBrandName())
    val customBrandName: StateFlow<String> = _customBrandName.asStateFlow()

    private val _customBrandLogoRevision = MutableStateFlow(0L)
    val customBrandLogoRevision: StateFlow<Long> = _customBrandLogoRevision.asStateFlow()

    // Privacy-safe Analytics
    private val _analyticsEnabled = MutableStateFlow(localStorageHelper.isAnalyticsEnabled())
    val analyticsEnabled: StateFlow<Boolean> = _analyticsEnabled.asStateFlow()

    // Persistent Live-Rate Notification (Ultra opt-in)
    private val _persistentNotifEnabled = MutableStateFlow(localStorageHelper.isPersistentRateNotifEnabled())
    val persistentNotifEnabled: StateFlow<Boolean> = _persistentNotifEnabled.asStateFlow()

    // BCV Tomorrow Published Alert (Ultra opt-in)
    private val _bcvTomorrowAlertEnabled = MutableStateFlow(localStorageHelper.isBcvTomorrowAlertEnabled())
    val bcvTomorrowAlertEnabled: StateFlow<Boolean> = _bcvTomorrowAlertEnabled.asStateFlow()

    // Spread Traffic Light Alert Config (Ultra opt-in)
    private val _spreadAlertConfig = MutableStateFlow(localStorageHelper.getSpreadAlertConfig())
    val spreadAlertConfig: StateFlow<com.julcer26.tasave.ultra.SpreadAlertConfig> = _spreadAlertConfig.asStateFlow()

    // Debt & Change Ledger ("Cuaderno de Cobros y Vueltos")
    private val _debtLedgerEntries = MutableStateFlow(localStorageHelper.getDebtLedgerEntries())
    val debtLedgerEntries: StateFlow<List<com.julcer26.tasave.ultra.DebtLedgerEntry>> = _debtLedgerEntries.asStateFlow()

    private val _dailySales = MutableStateFlow(localStorageHelper.getDailySales())
    val dailySales: StateFlow<List<com.julcer26.tasave.ultra.DailySaleRecord>> = _dailySales.asStateFlow()

    private val _defaultRateKey = MutableStateFlow(localStorageHelper.getDefaultRateKey())
    val defaultRateKey: StateFlow<String> = _defaultRateKey.asStateFlow()

    private val _amountDecimals = MutableStateFlow(localStorageHelper.getAmountDecimals())
    val amountDecimals: StateFlow<Int> = _amountDecimals.asStateFlow()

    fun setDefaultRateKey(key: String) {
        localStorageHelper.setDefaultRateKey(key)
        _defaultRateKey.value = localStorageHelper.getDefaultRateKey()
        selectRate(_defaultRateKey.value)
    }

    fun setAmountDecimals(decimals: Int) {
        localStorageHelper.setAmountDecimals(decimals)
        val valid = localStorageHelper.getAmountDecimals()
        _amountDecimals.value = valid
        VeNumberFormat.defaultMoneyDecimals = valid
        recalculateVES()
    }

    // Dismissible contextual tips
    private val _whatsappTipDismissed = MutableStateFlow(localStorageHelper.isWhatsappTipDismissed())
    val whatsappTipDismissed: StateFlow<Boolean> = _whatsappTipDismissed.asStateFlow()

    private val _widgetTipDismissed = MutableStateFlow(localStorageHelper.isWidgetTipDismissed())
    val widgetTipDismissed: StateFlow<Boolean> = _widgetTipDismissed.asStateFlow()

    fun dismissWhatsappTip() {
        _whatsappTipDismissed.value = true
        localStorageHelper.dismissWhatsappTip()
    }

    fun dismissWidgetTip() {
        _widgetTipDismissed.value = true
        localStorageHelper.dismissWidgetTip()
    }

    fun setAnalyticsEnabled(enabled: Boolean) {
        _analyticsEnabled.value = enabled
        AnalyticsTracker.setCollectionEnabled(getApplication(), enabled)
    }

    fun setPersistentRateNotifEnabled(enabled: Boolean): Boolean {
        if (enabled && !isUltraUser.value) return false
        _persistentNotifEnabled.value = enabled
        localStorageHelper.setPersistentRateNotifEnabled(enabled)
        PersistentRateNotificationManager.sync(getApplication())
        RateSyncWorker.syncSchedule(getApplication())
        AnalyticsTracker.logAction(
            getApplication(),
            if (enabled) "persistent_notif_enabled" else "persistent_notif_disabled"
        )
        return true
    }

    fun setBcvTomorrowAlertEnabled(enabled: Boolean): Boolean {
        if (enabled && !isUltraUser.value) return false
        _bcvTomorrowAlertEnabled.value = enabled
        localStorageHelper.setBcvTomorrowAlertEnabled(enabled)
        RateSyncWorker.syncSchedule(getApplication())
        AnalyticsTracker.logAction(
            getApplication(),
            if (enabled) "bcv_tomorrow_alert_enabled" else "bcv_tomorrow_alert_disabled"
        )
        return true
    }

    // Selection & Dynamic Calculator state
    var selectedRateKey by mutableStateOf("USD_BCV")
        private set

    var isVesAsInput by mutableStateOf(false)
        private set

    var foreignAmount by mutableStateOf("")
        private set

    var vesAmount by mutableStateOf("")
        private set

    var previewTomorrowBcv by mutableStateOf(false)
        private set

    init {
        VeNumberFormat.defaultMoneyDecimals = localStorageHelper.getAmountDecimals()
        selectedRateKey = localStorageHelper.getDefaultRateKey()
        AnalyticsTracker.applySavedPreference(application)
        _themeMode.value = repository.getLocalTheme()

        val cached = repository.getCachedRatesBundle()
        val hasRealCache = localStorageHelper.hasCachedData()
        val cachedCopRate = RateInfo(
            key = "COP",
            label = "Peso Colombiano",
            symbol = "COP",
            rate = if (cached.copPerUsd > 0.0) cached.usdBcv.rate / cached.copPerUsd else 0.0,
            dateUpdated = cached.copDate,
            isLocalOffline = true
        )
        _uiState.value = TasaVeUiState(
            isLoading = false,
            usdBcv = cached.usdBcv,
            eurBcv = cached.eurBcv,
            usdtParalelo = cached.usdtParalelo,
            nextUsdBcv = cached.nextUsdBcv,
            nextEurBcv = cached.nextEurBcv,
            nextBcvDateIso = cached.nextBcvDateIso,
            copPerUsd = cached.copPerUsd,
            copRate = cachedCopRate,
            isFromCache = true,
            hasRealCache = hasRealCache
        )
        recalculateVES()
        PersistentRateNotificationManager.sync(application)
        RateSyncWorker.syncSchedule(application)
        fetchRates()
    }

    val historyState: StateFlow<List<ConversionHistory>> = repository.history
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun toggleTheme() {
        val nextTheme = if (_themeMode.value == "DARK") "LIGHT" else "DARK"
        _themeMode.value = nextTheme
        repository.saveLocalTheme(nextTheme)
    }

    fun setDebugTier(tier: UserTier) {
        billingManager.setDebugTier(tier)
    }

    fun purchaseUltra(activity: Activity, yearly: Boolean = false, triggerSource: String = "manual") {
        billingManager.launchUltraSubscription(activity, yearly, triggerSource)
    }

    fun restorePurchases() {
        billingManager.restorePurchases()
    }

    fun clearPurchaseStatus() {
        billingManager.clearStatusMessage()
    }

    fun fetchRates(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.fetchRates(forceRefresh)) {
                is TasaVeRatesResult.Success -> {
                    if (result.nextUsdBcv == null) {
                        previewTomorrowBcv = false
                    }
                    _uiState.value = TasaVeUiState(
                        isLoading = false,
                        usdBcv = result.usdBcv,
                        eurBcv = result.eurBcv,
                        usdtParalelo = result.usdtParalelo,
                        nextUsdBcv = result.nextUsdBcv,
                        nextEurBcv = result.nextEurBcv,
                        nextBcvDateIso = result.nextBcvDateIso,
                        copPerUsd = result.copPerUsd,
                        copRate = result.copRate,
                        isFromCache = result.isFromCache,
                        isOfflineError = result.isOfflineError,
                        isPartialOffline = result.isPartialOffline,
                        hasRealCache = result.hasRealCache
                    )
                    recalculateVES()
                    TasaVeRatesWidgetProvider.updateAllWidgets(getApplication())
                    PersistentRateNotificationManager.sync(getApplication())
                    if (!result.isOfflineError) {
                        PersistentRateNotificationManager.showBcvTomorrowAlertIfNew(getApplication())
                    }
                    val status = when {
                        result.isOfflineError && !result.hasRealCache -> "offline_fallback"
                        result.isOfflineError -> "offline_cache"
                        result.isPartialOffline -> "partial_ok"
                        else -> "full_ok"
                    }
                    AnalyticsTracker.logRatesFetchResult(
                        getApplication(),
                        status = status,
                        failedEndpoints = result.failedEndpoints.joinToString(",")
                    )
                }
                is TasaVeRatesResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun ensureHistoricalRatesLoaded() {
        if (!hasLoadedRemoteHistory) {
            hasLoadedRemoteHistory = true
            fetchHistoricalRates(forceRefresh = false)
        }
    }

    fun fetchHistoricalRates(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _isHistoryLoading.value = true
            val merged = repository.fetchHistoricalRates(forceRefresh)
            if (merged.isNotEmpty()) {
                _rateSnapshots.value = merged
            } else {
                _rateSnapshots.value = localStorageHelper.getRateSnapshots()
            }
            _isHistoryLoading.value = false
        }
    }

    fun selectRate(key: String) {
        selectedRateKey = key
        recalculateVES()
        AnalyticsTracker.logConverterRateSelected(getApplication(), key)
    }

    fun setTomorrowBcvPreview(useTomorrow: Boolean) {
        if (useTomorrow && _uiState.value.nextUsdBcv == null) return
        previewTomorrowBcv = useTomorrow
        recalculateVES()
    }

    fun getEffectiveUsdBcv(): RateInfo? {
        val state = _uiState.value
        return if (previewTomorrowBcv && state.nextUsdBcv != null) state.nextUsdBcv else state.usdBcv
    }

    fun getEffectiveEurBcv(): RateInfo? {
        val state = _uiState.value
        return if (previewTomorrowBcv && state.nextEurBcv != null) state.nextEurBcv else state.eurBcv
    }

    fun getEffectiveCopRate(): RateInfo? {
        val state = _uiState.value
        val copPerUsd = state.copPerUsd
        val usd = getEffectiveUsdBcv() ?: return state.copRate
        return if (copPerUsd > 0.0) {
            (state.copRate ?: RateInfo(
                key = "COP",
                label = "Peso Colombiano",
                symbol = "COP",
                rate = usd.rate / copPerUsd,
                dateUpdated = usd.dateUpdated,
                isLocalOffline = state.isFromCache
            )).copy(rate = usd.rate / copPerUsd)
        } else state.copRate
    }

    fun updateForeignAmount(input: String) {
        if (input.isEmpty()) {
            foreignAmount = ""
            vesAmount = ""
            return
        }

        val sanitized = VeNumberFormat.sanitizeEditableInput(
            newRaw = input,
            previousRaw = foreignAmount
        ) ?: return

        foreignAmount = sanitized
        val value = VeNumberFormat.parseFlexibleDouble(sanitized) ?: 0.0
        val rate = getSelectedRateValue()
        vesAmount = if (rate > 0) {
            VeNumberFormat.toCanonicalFixed(value * rate)
        } else {
            ""
        }
        if (value > 0.0 && rate > 0.0 && !hasLoggedFirstConversion) {
            hasLoggedFirstConversion = true
            AnalyticsTracker.logFirstConversion(getApplication(), selectedRateKey, false, previewTomorrowBcv)
        }
    }

    fun updateVesAmount(input: String) {
        if (input.isEmpty()) {
            vesAmount = ""
            foreignAmount = ""
            return
        }

        val sanitized = VeNumberFormat.sanitizeEditableInput(
            newRaw = input,
            previousRaw = vesAmount
        ) ?: return

        vesAmount = sanitized
        val value = VeNumberFormat.parseFlexibleDouble(sanitized) ?: 0.0
        val rate = getSelectedRateValue()
        foreignAmount = if (rate > 0) {
            VeNumberFormat.toCanonicalFixed(value / rate)
        } else {
            ""
        }
        if (value > 0.0 && rate > 0.0 && !hasLoggedFirstConversion) {
            hasLoggedFirstConversion = true
            AnalyticsTracker.logFirstConversion(getApplication(), selectedRateKey, true, previewTomorrowBcv)
        }
    }

    fun swapAmounts() {
        isVesAsInput = !isVesAsInput
        val rate = getSelectedRateValue()
        if (rate <= 0) return

        if (isVesAsInput) {
            val value = parseDouble(vesAmount)
            foreignAmount = if (value != null) {
                VeNumberFormat.toCanonicalFixed(value / rate)
            } else {
                ""
            }
        } else {
            val value = parseDouble(foreignAmount)
            vesAmount = if (value != null) {
                VeNumberFormat.toCanonicalFixed(value * rate)
            } else {
                ""
            }
        }
    }

    fun refreshRemainingFreeScans() {
        _remainingFreeScans.value = localStorageHelper.getRemainingFreeScans()
        _canClaimRewardedScanBonus.value = localStorageHelper.canClaimRewardedScanBonusToday()
    }

    fun grantRewardedScans(extra: Int = UltraMath.REWARDED_SCAN_BONUS): Int {
        val nextRemaining = localStorageHelper.grantRewardedScanBonus(extra)
        _remainingFreeScans.value = nextRemaining
        _canClaimRewardedScanBonus.value = localStorageHelper.canClaimRewardedScanBonusToday()
        AnalyticsTracker.logRewardedAdCompleted(getApplication(), "extra_scans")
        return nextRemaining
    }

    fun getCartTotalUsd(): Double {
        val items = _cartItems.value
        if (items.isEmpty()) return 0.0
        val isUltra = isUltraUser.value
        val iva = isUltra && _cartIvaEnabled.value
        val igtf = isUltra && _cartIgtfEnabled.value
        val usdBcv = getEffectiveUsdBcv()?.rate ?: 1.0
        val eurBcv = getEffectiveEurBcv()?.rate ?: 1.0
        val usdt = _uiState.value.usdtParalelo?.rate ?: 1.0
        return UltraMath.calculateCartSummary(
            items = items,
            applyIva = iva,
            applyIgtf = igtf,
            usdRate = usdBcv,
            eurRate = eurBcv,
            usdtRate = usdt
        ).totalUsd
    }

    fun applyScannedPrice(amount: Double, isVes: Boolean, targetRateKey: String? = null) {
        if (targetRateKey != null) {
            selectedRateKey = targetRateKey
        }
        isVesAsInput = isVes
        val formattedInput = VeNumberFormat.toCanonicalFixed(amount)
        if (isVes) {
            vesAmount = ""
            updateVesAmount(formattedInput)
        } else {
            foreignAmount = ""
            updateForeignAmount(formattedInput)
        }
        if (!isUltraUser.value) {
            _remainingFreeScans.value = localStorageHelper.recordFreeScanUsed()
        }
    }

    // --- Shopping Cart Actions (Free up to 5 items; Ultra unlimited + IVA/IGTF) ---
    fun addCartItem(
        name: String,
        amount: Double,
        isVes: Boolean,
        rateKey: String = "USD_BCV",
        quantity: Int = 1,
        fromScanner: Boolean = false
    ): Boolean {
        if (!UltraMath.canAddCartItem(_cartItems.value.size, isUltraUser.value)) {
            return false
        }

        val usdBcvRate = getEffectiveUsdBcv()?.rate ?: 1.0
        val rate = when (rateKey) {
            "EUR_BCV" -> getEffectiveEurBcv()?.rate
            "USDT" -> _uiState.value.usdtParalelo?.rate
            else -> usdBcvRate
        } ?: getSelectedRateValue().takeIf { it > 0 } ?: 1.0

        val unitUsd = if (isVes) {
            if (usdBcvRate > 0) amount / usdBcvRate else 0.0
        } else {
            if (rateKey == "USD_BCV" || usdBcvRate <= 0.0) amount else (amount * rate) / usdBcvRate
        }
        if (unitUsd <= 0.0) return false

        val nextList = _cartItems.value.toMutableList().apply {
            add(
                0,
                CartItem(
                    id = System.currentTimeMillis(),
                    name = name.ifBlank { "Producto #${size + 1}" },
                    unitPriceUsd = unitUsd,
                    quantity = quantity.coerceAtLeast(1)
                )
            )
        }
        _cartItems.value = nextList
        localStorageHelper.saveCartItems(nextList)
        if (fromScanner && !isUltraUser.value) {
            _remainingFreeScans.value = localStorageHelper.recordFreeScanUsed()
        }
        AnalyticsTracker.logCartItemAdded(
            context = getApplication(),
            method = if (fromScanner) "scanner" else "manual",
            cartSize = nextList.size,
            isUltra = isUltraUser.value
        )
        return true
    }

    fun editCartItem(id: Long, name: String, amount: Double, isVes: Boolean, quantity: Int) {
        val usdBcvRate = getEffectiveUsdBcv()?.rate ?: getSelectedRateValue().takeIf { it > 0 } ?: 1.0
        val unitUsd = if (isVes) {
            if (usdBcvRate > 0) amount / usdBcvRate else 0.0
        } else {
            amount
        }
        if (unitUsd <= 0.0) return

        val nextList = _cartItems.value.map { item ->
            if (item.id == id) {
                item.copy(
                    name = name.ifBlank { item.name },
                    unitPriceUsd = unitUsd,
                    quantity = quantity.coerceAtLeast(1)
                )
            } else {
                item
            }
        }
        _cartItems.value = nextList
        localStorageHelper.saveCartItems(nextList)
    }

    fun updateCartItemQuantity(id: Long, delta: Int) {
        val nextList = _cartItems.value.mapNotNull { item ->
            if (item.id != id) {
                item
            } else {
                val nextQty = item.quantity + delta
                if (nextQty <= 0) null else item.copy(quantity = nextQty)
            }
        }
        _cartItems.value = nextList
        localStorageHelper.saveCartItems(nextList)
    }

    fun removeCartItem(id: Long) {
        val nextList = _cartItems.value.filterNot { it.id == id }
        _cartItems.value = nextList
        localStorageHelper.saveCartItems(nextList)
    }

    fun toggleCartItemChecked(id: Long) {
        val nextList = _cartItems.value.map { item ->
            if (item.id == id) item.copy(isChecked = !item.isChecked) else item
        }
        _cartItems.value = nextList
        localStorageHelper.saveCartItems(nextList)
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        localStorageHelper.saveCartItems(emptyList())
    }

    fun toggleCartIva(): Boolean {
        if (!isUltraUser.value) return false
        val next = !_cartIvaEnabled.value
        _cartIvaEnabled.value = next
        localStorageHelper.setCartIvaEnabled(next)
        return true
    }

    fun toggleCartIgtf(): Boolean {
        if (!isUltraUser.value) return false
        val next = !_cartIgtfEnabled.value
        _cartIgtfEnabled.value = next
        localStorageHelper.setCartIgtfEnabled(next)
        return true
    }

    fun setCartBudget(amount: Double, currency: com.julcer26.tasave.ultra.PaymentDepositCurrency) {
        val next = if (amount.isFinite() && amount > 0.0) {
            com.julcer26.tasave.ultra.CartBudget(amount = amount, currency = currency)
        } else {
            null
        }
        _cartBudget.value = next
        localStorageHelper.saveCartBudget(next)
    }

    fun clearCartBudget() {
        _cartBudget.value = null
        localStorageHelper.saveCartBudget(null)
    }

    fun hasSeenV14TrialPaywall(): Boolean = localStorageHelper.hasSeenV14TrialPaywall()

    fun markV14TrialPaywallShown() {
        localStorageHelper.markV14TrialPaywallShown()
    }

    // --- Payment Profiles (Free: 1 profile; Ultra: unlimited) ---
    fun savePaymentProfile(profile: PaymentMethodProfile): Boolean {
        val current = _paymentProfiles.value.toMutableList()
        val isExisting = profile.id > 0L && current.any { it.id == profile.id }
        if (!isExisting && !UltraMath.canAddPaymentProfile(current.size, isUltraUser.value)) {
            return false
        }

        val finalProfile = if (profile.id <= 0L) {
            profile.copy(id = System.currentTimeMillis())
        } else {
            profile
        }
        val idx = current.indexOfFirst { it.id == finalProfile.id }
        if (idx >= 0) {
            current[idx] = finalProfile
        } else {
            current.add(0, finalProfile)
        }
        _paymentProfiles.value = current
        localStorageHelper.savePaymentProfiles(current)
        selectPaymentProfile(finalProfile.id)
        AnalyticsTracker.logProfileSaved(
            context = getApplication(),
            profileType = finalProfile.type.name,
            totalProfiles = current.size
        )
        return true
    }

    fun deletePaymentProfile(id: Long) {
        val next = _paymentProfiles.value.filterNot { it.id == id }
        _paymentProfiles.value = next
        localStorageHelper.savePaymentProfiles(next)
        if (_selectedPaymentProfileId.value == id) {
            selectPaymentProfile(next.firstOrNull()?.id)
        } else {
            TasaVeRatesWidgetProvider.updateAllWidgets(getApplication())
        }
    }

    fun selectPaymentProfile(id: Long?) {
        _selectedPaymentProfileId.value = id
        localStorageHelper.setSelectedPaymentProfileId(id)
        TasaVeRatesWidgetProvider.updateAllWidgets(getApplication())
    }

    fun savePagoMovilInfo(info: PagoMovilInfo) {
        _pagoMovilInfo.value = info
        localStorageHelper.savePagoMovilInfo(info)
    }

    fun saveCustomBrandName(name: String) {
        val cleaned = name.trim().take(40)
        _customBrandName.value = cleaned
        localStorageHelper.saveCustomBrandName(cleaned)
    }

    fun importCustomBrandLogo(uri: Uri): Boolean {
        val ok = ShareCardGenerator.importCustomBrandLogo(getApplication(), uri)
        if (ok) {
            _customBrandLogoRevision.value += 1L
        }
        return ok
    }

    fun removeCustomBrandLogo() {
        ShareCardGenerator.deleteCustomBrandLogo(getApplication())
        _customBrandLogoRevision.value += 1L
    }

    fun saveConversionToHistory(): Boolean {
        val fVal = parseDouble(foreignAmount) ?: return false
        val vVal = parseDouble(vesAmount) ?: return false
        val rate = getSelectedRateValue()
        if (rate <= 0.0) return false

        val rateObj = getSelectedRateInfo() ?: return false

        val (fromAmount, fromCurrency, toAmount, toCurrency) = if (isVesAsInput) {
            listOf(vVal, "Bs.", fVal, rateObj.symbol)
        } else {
            listOf(fVal, rateObj.symbol, vVal, "Bs.")
        }

        viewModelScope.launch {
            repository.insertHistory(
                ConversionHistory(
                    amountFrom = fromAmount as Double,
                    currencyFrom = fromCurrency as String,
                    amountTo = toAmount as Double,
                    currencyTo = toCurrency as String,
                    rate = rate
                )
            )
        }
        return true
    }

    fun loadConversion(item: ConversionHistory) {
        val matchingRate = when (item.currencyFrom) {
            "$" -> "USD_BCV"
            "€" -> "EUR_BCV"
            "₮" -> "USDT"
            "COP" -> "COP"
            else -> when (item.currencyTo) {
                "$" -> "USD_BCV"
                "€" -> "EUR_BCV"
                "₮" -> "USDT"
                "COP" -> "COP"
                else -> null
            }
        }
        if (matchingRate != null) {
            selectedRateKey = matchingRate
        }

        if (item.currencyFrom == "Bs.") {
            isVesAsInput = true
            vesAmount = VeNumberFormat.toCanonicalFixed(item.amountFrom)
            foreignAmount = VeNumberFormat.toCanonicalFixed(item.amountTo)
        } else {
            isVesAsInput = false
            foreignAmount = VeNumberFormat.toCanonicalFixed(item.amountFrom)
            vesAmount = VeNumberFormat.toCanonicalFixed(item.amountTo)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun updateSpreadAlertConfig(config: com.julcer26.tasave.ultra.SpreadAlertConfig) {
        val safeLow = config.lowThresholdPct.coerceIn(2, 40)
        val safeHigh = config.highThresholdPct.coerceIn((safeLow + 1).coerceAtLeast(5), 60)
        val normalized = config.copy(lowThresholdPct = safeLow, highThresholdPct = safeHigh)
        _spreadAlertConfig.value = normalized
        localStorageHelper.saveSpreadAlertConfig(normalized)
        com.julcer26.tasave.ultra.RateSyncWorker.syncSchedule(getApplication())
    }

    fun addDebtEntry(
        personName: String,
        direction: com.julcer26.tasave.ultra.DebtDirection,
        currency: com.julcer26.tasave.ultra.DebtCurrency,
        amount: Double,
        note: String
    ): Boolean {
        val cleanName = personName.trim()
        if (cleanName.isBlank() || !amount.isFinite() || amount <= 0.0) return false
        val activeCount = _debtLedgerEntries.value.count { !it.isSettled }
        if (!isUltraUser.value && activeCount >= com.julcer26.tasave.ultra.FREE_LEDGER_ACTIVE_LIMIT) {
            return false
        }
        val newEntry = com.julcer26.tasave.ultra.DebtLedgerEntry(
            id = System.currentTimeMillis(),
            personName = cleanName.take(48),
            direction = direction,
            currency = currency,
            originalAmount = amount,
            note = note.trim().take(120)
        )
        val updated = listOf(newEntry) + _debtLedgerEntries.value
        _debtLedgerEntries.value = updated
        localStorageHelper.saveDebtLedgerEntries(updated)
        return true
    }

    fun editDebtEntry(
        entryId: Long,
        personName: String,
        direction: com.julcer26.tasave.ultra.DebtDirection,
        currency: com.julcer26.tasave.ultra.DebtCurrency,
        amount: Double,
        note: String
    ) {
        val cleanName = personName.trim()
        if (cleanName.isBlank() || !amount.isFinite() || amount <= 0.0) return
        val updated = _debtLedgerEntries.value.map { entry ->
            if (entry.id == entryId) {
                val nowSettled = entry.paidOriginal >= amount - 0.005
                entry.copy(
                    personName = cleanName.take(48),
                    direction = direction,
                    currency = currency,
                    originalAmount = amount,
                    note = note.trim().take(120),
                    isSettled = if (nowSettled) true else entry.isSettled
                )
            } else entry
        }
        _debtLedgerEntries.value = updated
        localStorageHelper.saveDebtLedgerEntries(updated)
    }

    fun addDebtPayment(
        entryId: Long,
        amountInput: Double,
        paidInVes: Boolean,
        note: String
    ): Boolean {
        if (!amountInput.isFinite() || amountInput <= 0.0) return false
        val usdBcv = getEffectiveUsdBcv()?.rate ?: _uiState.value.usdBcv?.rate ?: 0.0
        val eurBcv = getEffectiveEurBcv()?.rate ?: _uiState.value.eurBcv?.rate ?: 0.0
        val usdt = _uiState.value.usdtParalelo?.rate ?: 0.0

        val updated = _debtLedgerEntries.value.map { entry ->
            if (entry.id != entryId) {
                entry
            } else {
                val rate = entry.rateFor(usdBcv, eurBcv, usdt).coerceAtLeast(0.0)
                val amountOriginal = when {
                    entry.currency == com.julcer26.tasave.ultra.DebtCurrency.VES -> amountInput
                    paidInVes && rate > 0.0 -> amountInput / rate
                    else -> amountInput
                }
                val amountVes = when {
                    entry.currency == com.julcer26.tasave.ultra.DebtCurrency.VES -> amountInput
                    paidInVes -> amountInput
                    else -> amountInput * rate
                }
                val record = com.julcer26.tasave.ultra.DebtPaymentRecord(
                    id = System.currentTimeMillis(),
                    amountOriginal = amountOriginal,
                    amountVes = amountVes,
                    rateUsed = rate,
                    note = note.trim().take(80)
                )
                val newPayments = entry.payments + record
                val totalPaid = newPayments.sumOf { it.amountOriginal }
                val fullySettled = totalPaid >= entry.originalAmount - 0.005
                entry.copy(
                    payments = newPayments,
                    isSettled = fullySettled,
                    settledAtMs = if (fullySettled) System.currentTimeMillis() else null
                )
            }
        }
        _debtLedgerEntries.value = updated
        localStorageHelper.saveDebtLedgerEntries(updated)
        return true
    }

    fun toggleDebtSettled(entryId: Long) {
        val updated = _debtLedgerEntries.value.map { entry ->
            if (entry.id == entryId) {
                val nextSettled = !entry.isSettled
                entry.copy(
                    isSettled = nextSettled,
                    settledAtMs = if (nextSettled) System.currentTimeMillis() else null
                )
            } else entry
        }
        _debtLedgerEntries.value = updated
        localStorageHelper.saveDebtLedgerEntries(updated)
    }

    fun deleteDebtEntry(entryId: Long) {
        val updated = _debtLedgerEntries.value.filterNot { it.id == entryId }
        _debtLedgerEntries.value = updated
        localStorageHelper.saveDebtLedgerEntries(updated)
    }

    fun recordDailySale(
        amountVes: Double,
        amountUsd: Double,
        itemsSummary: String,
        itemsCount: Int = 1,
        profileLabel: String = ""
    ) {
        if (!amountVes.isFinite() || amountVes <= 0.0) return
        val record = com.julcer26.tasave.ultra.DailySaleRecord(
            id = System.currentTimeMillis(),
            amountVes = amountVes,
            amountUsd = amountUsd.coerceAtLeast(0.0),
            itemsSummary = itemsSummary.trim().take(120),
            itemsCount = itemsCount.coerceAtLeast(1),
            profileLabel = profileLabel.trim().take(48)
        )
        val updated = listOf(record) + _dailySales.value
        _dailySales.value = updated
        localStorageHelper.saveDailySales(updated)
    }

    fun deleteDailySale(saleId: Long) {
        val updated = _dailySales.value.filterNot { it.id == saleId }
        _dailySales.value = updated
        localStorageHelper.saveDailySales(updated)
    }

    fun clearTodaySales() {
        val todayPrefix = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
        val updated = _dailySales.value.filterNot {
            java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date(it.timestampMs)) == todayPrefix
        }
        _dailySales.value = updated
        localStorageHelper.saveDailySales(updated)
    }

    fun getSelectedRateValue(): Double {
        return getSelectedRateInfo()?.rate ?: 0.0
    }

    fun getSelectedRateInfo(): RateInfo? {
        val state = _uiState.value
        return when (selectedRateKey) {
            "USD_BCV" -> getEffectiveUsdBcv()
            "EUR_BCV" -> getEffectiveEurBcv()
            "USDT" -> state.usdtParalelo
            "COP" -> getEffectiveCopRate()
            else -> null
        }
    }

    private fun parseDouble(valueStr: String): Double? {
        return VeNumberFormat.parseFlexibleDouble(valueStr)
    }

    private fun recalculateVES() {
        if (isVesAsInput) {
            val vVal = parseDouble(vesAmount)
            if (vVal != null) {
                val rate = getSelectedRateValue()
                if (rate > 0) {
                    val calculated = vVal / rate
                    foreignAmount = VeNumberFormat.toCanonicalFixed(calculated)
                }
            } else {
                foreignAmount = ""
            }
        } else {
            val fVal = parseDouble(foreignAmount)
            if (fVal != null) {
                val rate = getSelectedRateValue()
                if (rate > 0) {
                    val calculated = fVal * rate
                    vesAmount = VeNumberFormat.toCanonicalFixed(calculated)
                }
            } else {
                vesAmount = ""
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        billingManager.destroy()
    }
}
