package com.julcer26.tasave.data

import android.content.Context
import android.content.SharedPreferences
import com.julcer26.tasave.BuildConfig
import com.julcer26.tasave.billing.BillingManager
import com.julcer26.tasave.ultra.CartItem
import com.julcer26.tasave.ultra.DailySaleRecord
import com.julcer26.tasave.ultra.DebtCurrency
import com.julcer26.tasave.ultra.DebtDirection
import com.julcer26.tasave.ultra.DebtLedgerEntry
import com.julcer26.tasave.ultra.DebtPaymentRecord
import com.julcer26.tasave.ultra.PagoMovilInfo
import com.julcer26.tasave.ultra.PaymentMethodProfile
import com.julcer26.tasave.ultra.PaymentMethodType
import com.julcer26.tasave.ultra.RateSnapshot
import com.julcer26.tasave.ultra.SpreadAlertConfig
import com.julcer26.tasave.ultra.UltraMath
import com.julcer26.tasave.ultra.UserTier
import com.julcer26.tasave.ultra.VENEZUELAN_BANKS
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class CachedRatesBundle(
    val usdBcv: RateInfo,
    val eurBcv: RateInfo,
    val usdtParalelo: RateInfo,
    val nextUsdBcv: RateInfo? = null,
    val nextEurBcv: RateInfo? = null,
    val nextBcvDateIso: String? = null,
    val copPerUsd: Double = 4320.0,
    val copDate: String = "N/D"
)

class LocalStorageHelper(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("tasa_ve_preferences", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_USD_BCV_RATE = "usd_bcv_rate"
        private const val KEY_USD_BCV_RATE_EXACT = "usd_bcv_rate_exact"
        private const val KEY_USD_BCV_DATE = "usd_bcv_date"
        private const val KEY_USD_BCV_EFFECTIVE = "usd_bcv_effective"
        private const val KEY_USD_BCV_CHANGE_PCT = "usd_bcv_change_pct"

        private const val KEY_EUR_BCV_RATE = "eur_bcv_rate"
        private const val KEY_EUR_BCV_RATE_EXACT = "eur_bcv_rate_exact"
        private const val KEY_EUR_BCV_DATE = "eur_bcv_date"
        private const val KEY_EUR_BCV_EFFECTIVE = "eur_bcv_effective"
        private const val KEY_EUR_BCV_CHANGE_PCT = "eur_bcv_change_pct"

        private const val KEY_USDT_RATE = "usdt_rate"
        private const val KEY_USDT_RATE_EXACT = "usdt_rate_exact"
        private const val KEY_USDT_DATE = "usdt_date"

        private const val KEY_NEXT_USD_BCV_EXACT = "next_usd_bcv_exact"
        private const val KEY_NEXT_EUR_BCV_EXACT = "next_eur_bcv_exact"
        private const val KEY_NEXT_BCV_DATE_ISO = "next_bcv_date_iso"

        private const val KEY_LAST_CACHED_TIME = "last_cached_time"
        private const val KEY_THEME = "theme"
        private const val KEY_IS_ULTRA_USER = "is_ultra_user"
        private const val KEY_SCAN_DATE = "scanner_last_date"
        private const val KEY_SCAN_COUNT_TODAY = "scanner_count_today"
        private const val KEY_SCAN_BONUS_TODAY = "scanner_bonus_today"
        private const val KEY_SCAN_BONUS_CLAIMS_TODAY = "scanner_bonus_claims_today"
        private const val KEY_AD_FREE_PASS_CLAIMED_DATE = "ad_free_pass_claimed_date"
        private const val KEY_BCV_TOMORROW_ALERT_ENABLED = "bcv_tomorrow_alert_enabled"
        private const val KEY_LAST_ALERTED_BCV_DATE_ISO = "last_alerted_bcv_date_iso"
        private const val KEY_SPREAD_ALERT_ENABLED = "ultra_spread_alert_enabled"
        private const val KEY_SPREAD_ALERT_LOW_PCT = "ultra_spread_alert_low_pct"
        private const val KEY_SPREAD_ALERT_HIGH_PCT = "ultra_spread_alert_high_pct"
        private const val KEY_SPREAD_ALERT_LAST_TS = "ultra_spread_alert_last_ts"
        private const val KEY_SPREAD_ALERT_LAST_DIR = "ultra_spread_alert_last_dir"
        private const val KEY_DEBT_LEDGER_JSON = "debt_ledger_entries_json"
        private const val KEY_DAILY_SALES_JSON = "ultra_daily_sales_json"
        private const val KEY_DISMISSED_WHATSAPP_TIP = "dismissed_whatsapp_tip"
        private const val KEY_DISMISSED_WIDGET_TIP = "dismissed_widget_tip"
        private const val KEY_V14_TRIAL_PAYWALL_SHOWN = "v14_trial_paywall_shown"

        // Ultra local persistence keys
        private const val KEY_CART_ITEMS_JSON = "ultra_cart_items_json"
        private const val KEY_CART_IVA = "ultra_cart_iva"
        private const val KEY_CART_IGTF = "ultra_cart_igtf"
        private const val KEY_CART_BUDGET_AMOUNT = "cart_budget_amount"
        private const val KEY_CART_BUDGET_CURRENCY = "cart_budget_currency"
        private const val KEY_RATE_SNAPSHOTS_JSON = "ultra_rate_snapshots_json"
        private const val KEY_PM_BANK = "ultra_pm_bank"
        private const val KEY_PM_DOC = "ultra_pm_doc"
        private const val KEY_PM_PHONE = "ultra_pm_phone"
        private const val KEY_PAYMENT_PROFILES_JSON = "ultra_payment_profiles_json"
        private const val KEY_SELECTED_PAYMENT_PROFILE_ID = "ultra_selected_payment_profile_id"
        private const val KEY_REMOTE_HISTORY_JSON = "ultra_remote_history_json"
        private const val KEY_REMOTE_HISTORY_TS = "ultra_remote_history_ts"
        private const val KEY_SUDEBAN_CALENDAR_JSON = "sudeban_calendar_remote_json"
        private const val KEY_SUDEBAN_CALENDAR_TS = "sudeban_calendar_remote_ts"
        private const val KEY_DEBUG_TIER = "debug_tier_override"
        private const val KEY_APP_LAUNCH_COUNT = "app_launch_count"
        private const val KEY_AD_FREE_PASS_UNTIL_MS = "rewarded_ad_free_until_ms"
        private const val KEY_CUSTOM_BRAND_NAME = "ultra_custom_brand_name"
        private const val KEY_WIDGET_CALC_RATE = "widget_calc_rate_key"
        private const val KEY_WIDGET_CALC_IS_VES = "widget_calc_is_ves"
        private const val KEY_WIDGET_CALC_INPUT = "widget_calc_input"
        private const val KEY_ULTRA_WIDGET_TAB = "ultra_widget_active_tab"
        private const val KEY_ULTRA_WIDGET_PROFILE_IDX = "ultra_widget_profile_idx"

        private const val KEY_COP_PER_USD = "cop_per_usd_exact"
        private const val KEY_COP_DATE = "cop_date"
        private const val KEY_ANALYTICS_ENABLED = "analytics_enabled"
        private const val KEY_PERSISTENT_RATE_NOTIF_ENABLED = "persistent_rate_notif_enabled"
        private const val KEY_HIDE_SENSITIVE_DATA = "hide_sensitive_data"

        const val MAX_FREE_SCANS_PER_DAY = 3

        private const val CACHE_EXPIRATION_MS = 4 * 60 * 60 * 1000L // 4 Hours
        private const val HISTORY_CACHE_EXPIRATION_MS = 6 * 60 * 60 * 1000L // 6 Hours

        // Fallbacks logic in case of absolute empty first run and no network
        const val FALLBACK_USD = 850.00
        const val FALLBACK_EUR = 950.00
        const val FALLBACK_USDT = 1000.00
        const val FALLBACK_COP_PER_USD = 4320.0
    }

    fun isCacheExpired(): Boolean {
        val lastCached = prefs.getLong(KEY_LAST_CACHED_TIME, 0L)
        val elapsed = System.currentTimeMillis() - lastCached
        return elapsed > CACHE_EXPIRATION_MS
    }

    fun hasCachedData(): Boolean {
        return prefs.contains(KEY_USD_BCV_RATE) || prefs.contains(KEY_USD_BCV_RATE_EXACT)
    }

    fun saveRates(
        usd: Double,
        usdDate: String,
        eur: Double,
        eurDate: String,
        usdt: Double,
        usdtDate: String,
        usdEffectiveIso: String? = null,
        eurEffectiveIso: String? = null,
        usdChangePct: Double? = null,
        eurChangePct: Double? = null,
        nextUsd: Double? = null,
        nextEur: Double? = null,
        nextBcvDateIso: String? = null,
        copPerUsd: Double? = null,
        copDate: String? = null
    ) {
        prefs.edit().apply {
            putFloat(KEY_USD_BCV_RATE, usd.toFloat())
            putString(KEY_USD_BCV_RATE_EXACT, usd.toString())
            putString(KEY_USD_BCV_DATE, usdDate)
            if (usdEffectiveIso != null) putString(KEY_USD_BCV_EFFECTIVE, usdEffectiveIso) else remove(KEY_USD_BCV_EFFECTIVE)
            if (usdChangePct != null) putString(KEY_USD_BCV_CHANGE_PCT, usdChangePct.toString()) else remove(KEY_USD_BCV_CHANGE_PCT)

            putFloat(KEY_EUR_BCV_RATE, eur.toFloat())
            putString(KEY_EUR_BCV_RATE_EXACT, eur.toString())
            putString(KEY_EUR_BCV_DATE, eurDate)
            if (eurEffectiveIso != null) putString(KEY_EUR_BCV_EFFECTIVE, eurEffectiveIso) else remove(KEY_EUR_BCV_EFFECTIVE)
            if (eurChangePct != null) putString(KEY_EUR_BCV_CHANGE_PCT, eurChangePct.toString()) else remove(KEY_EUR_BCV_CHANGE_PCT)

            putFloat(KEY_USDT_RATE, usdt.toFloat())
            putString(KEY_USDT_RATE_EXACT, usdt.toString())
            putString(KEY_USDT_DATE, usdtDate)

            if (copPerUsd != null && copPerUsd > 0.0) {
                putString(KEY_COP_PER_USD, copPerUsd.toString())
                if (!copDate.isNullOrBlank()) putString(KEY_COP_DATE, copDate)
            }

            if (nextUsd != null && nextUsd > 0.0 && nextEur != null && nextEur > 0.0 && !nextBcvDateIso.isNullOrBlank()) {
                putString(KEY_NEXT_USD_BCV_EXACT, nextUsd.toString())
                putString(KEY_NEXT_EUR_BCV_EXACT, nextEur.toString())
                putString(KEY_NEXT_BCV_DATE_ISO, nextBcvDateIso)
            } else {
                remove(KEY_NEXT_USD_BCV_EXACT)
                remove(KEY_NEXT_EUR_BCV_EXACT)
                remove(KEY_NEXT_BCV_DATE_ISO)
            }

            putLong(KEY_LAST_CACHED_TIME, System.currentTimeMillis())
            apply()
        }
        appendRateSnapshot(usd, eur, usdt)
    }

    private fun readExactDouble(exactKey: String, legacyFloatKey: String?, fallback: Double): Double {
        val exact = prefs.getString(exactKey, null)?.toDoubleOrNull()
        if (exact != null && exact > 0.0) return exact
        if (legacyFloatKey != null && prefs.contains(legacyFloatKey)) {
            return prefs.getFloat(legacyFloatKey, fallback.toFloat()).toDouble()
        }
        return fallback
    }

    fun getRates(): Triple<RateInfo, RateInfo, RateInfo> {
        val bundle = getAllCachedRates()
        return Triple(bundle.usdBcv, bundle.eurBcv, bundle.usdtParalelo)
    }

    fun getAllCachedRates(): CachedRatesBundle {
        val usd = readExactDouble(KEY_USD_BCV_RATE_EXACT, KEY_USD_BCV_RATE, FALLBACK_USD)
        val usdDate = prefs.getString(KEY_USD_BCV_DATE, "N/D") ?: "N/D"
        val usdEff = prefs.getString(KEY_USD_BCV_EFFECTIVE, null)
        val usdPct = prefs.getString(KEY_USD_BCV_CHANGE_PCT, null)?.toDoubleOrNull()

        val eur = readExactDouble(KEY_EUR_BCV_RATE_EXACT, KEY_EUR_BCV_RATE, FALLBACK_EUR)
        val eurDate = prefs.getString(KEY_EUR_BCV_DATE, "N/D") ?: "N/D"
        val eurEff = prefs.getString(KEY_EUR_BCV_EFFECTIVE, null)
        val eurPct = prefs.getString(KEY_EUR_BCV_CHANGE_PCT, null)?.toDoubleOrNull()

        val usdt = readExactDouble(KEY_USDT_RATE_EXACT, KEY_USDT_RATE, FALLBACK_USDT)
        val usdtDate = prefs.getString(KEY_USDT_DATE, "N/D") ?: "N/D"

        val copPerUsd = readExactDouble(KEY_COP_PER_USD, null, FALLBACK_COP_PER_USD)
        val copDate = prefs.getString(KEY_COP_DATE, "N/D") ?: "N/D"

        val isLocalOffline = !hasCachedData()

        val usdInfo = RateInfo("USD_BCV", "Dólar BCV", "$", usd, usdDate, isLocalOffline, usdEff, usdPct)
        val eurInfo = RateInfo("EUR_BCV", "Euro BCV", "€", eur, eurDate, isLocalOffline, eurEff, eurPct)
        val usdtInfo = RateInfo("USDT", "USDT Binance", "₮", usdt, usdtDate, isLocalOffline)

        val nextDateIso = prefs.getString(KEY_NEXT_BCV_DATE_ISO, null)
        val nextUsdVal = prefs.getString(KEY_NEXT_USD_BCV_EXACT, null)?.toDoubleOrNull()
        val nextEurVal = prefs.getString(KEY_NEXT_EUR_BCV_EXACT, null)?.toDoubleOrNull()
        val todayCaracas = todayCaracasIsoDate()

        val validNext = nextDateIso != null &&
            nextDateIso > todayCaracas &&
            nextUsdVal != null && nextUsdVal > 0.0 &&
            nextEurVal != null && nextEurVal > 0.0

        val nextUsdInfo = if (validNext) {
            RateInfo("USD_BCV", "Dólar BCV", "$", nextUsdVal!!, usdDate, isLocalOffline, nextDateIso, usdPct)
        } else null
        val nextEurInfo = if (validNext) {
            RateInfo("EUR_BCV", "Euro BCV", "€", nextEurVal!!, eurDate, isLocalOffline, nextDateIso, eurPct)
        } else null

        return CachedRatesBundle(
            usdBcv = usdInfo,
            eurBcv = eurInfo,
            usdtParalelo = usdtInfo,
            nextUsdBcv = nextUsdInfo,
            nextEurBcv = nextEurInfo,
            nextBcvDateIso = if (validNext) nextDateIso else null,
            copPerUsd = copPerUsd,
            copDate = copDate
        )
    }

    private fun todayCaracasIsoDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("America/Caracas")
        return sdf.format(Date())
    }

    fun getTheme(): String {
        return prefs.getString(KEY_THEME, "DARK") ?: "DARK"
    }

    fun saveTheme(theme: String) {
        prefs.edit().putString(KEY_THEME, theme).apply()
    }

    fun isUltraUser(): Boolean = prefs.getBoolean(KEY_IS_ULTRA_USER, false)

    fun setUltraUser(isUltra: Boolean) {
        prefs.edit().putBoolean(KEY_IS_ULTRA_USER, isUltra).apply()
    }

    fun getDebugTierOverride(): String = prefs.getString(KEY_DEBUG_TIER, "ULTRA") ?: "ULTRA"

    fun setDebugTierOverride(tier: String) {
        prefs.edit().putString(KEY_DEBUG_TIER, tier).apply()
    }

    private fun todayDateKey(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    fun getRemainingFreeScans(): Int {
        val today = todayDateKey()
        val savedDate = prefs.getString(KEY_SCAN_DATE, null)
        if (savedDate != today) {
            return MAX_FREE_SCANS_PER_DAY
        }
        val used = prefs.getInt(KEY_SCAN_COUNT_TODAY, 0)
        val bonus = prefs.getInt(KEY_SCAN_BONUS_TODAY, 0)
        return ((MAX_FREE_SCANS_PER_DAY + bonus) - used).coerceAtLeast(0)
    }

    fun recordFreeScanUsed(): Int {
        val today = todayDateKey()
        val savedDate = prefs.getString(KEY_SCAN_DATE, null)
        val currentUsed = if (savedDate == today) prefs.getInt(KEY_SCAN_COUNT_TODAY, 0) else 0
        val currentBonus = if (savedDate == today) prefs.getInt(KEY_SCAN_BONUS_TODAY, 0) else 0
        val totalAllowed = MAX_FREE_SCANS_PER_DAY + currentBonus
        val nextUsed = (currentUsed + 1).coerceAtMost(totalAllowed)
        prefs.edit()
            .putString(KEY_SCAN_DATE, today)
            .putInt(KEY_SCAN_COUNT_TODAY, nextUsed)
            .putInt(KEY_SCAN_BONUS_TODAY, currentBonus)
            .apply()
        return (totalAllowed - nextUsed).coerceAtLeast(0)
    }

    fun canClaimRewardedScanBonusToday(): Boolean {
        val today = todayDateKey()
        val savedDate = prefs.getString(KEY_SCAN_DATE, null)
        if (savedDate != today) return true
        val claims = prefs.getInt(KEY_SCAN_BONUS_CLAIMS_TODAY, 0)
        return claims < 1
    }

    fun grantRewardedScanBonus(extraScans: Int = UltraMath.REWARDED_SCAN_BONUS): Int {
        val today = todayDateKey()
        val savedDate = prefs.getString(KEY_SCAN_DATE, null)
        val currentUsed = if (savedDate == today) prefs.getInt(KEY_SCAN_COUNT_TODAY, 0) else 0
        val currentBonus = if (savedDate == today) prefs.getInt(KEY_SCAN_BONUS_TODAY, 0) else 0
        val currentClaims = if (savedDate == today) prefs.getInt(KEY_SCAN_BONUS_CLAIMS_TODAY, 0) else 0
        if (currentClaims >= 1) {
            return ((MAX_FREE_SCANS_PER_DAY + currentBonus) - currentUsed).coerceAtLeast(0)
        }
        val nextBonus = currentBonus + extraScans.coerceAtLeast(1)
        prefs.edit()
            .putString(KEY_SCAN_DATE, today)
            .putInt(KEY_SCAN_COUNT_TODAY, currentUsed)
            .putInt(KEY_SCAN_BONUS_TODAY, nextBonus)
            .putInt(KEY_SCAN_BONUS_CLAIMS_TODAY, currentClaims + 1)
            .apply()
        return ((MAX_FREE_SCANS_PER_DAY + nextBonus) - currentUsed).coerceAtLeast(0)
    }

    // --- Cart Persistence ---
    fun getCartItems(): List<CartItem> {
        val raw = prefs.getString(KEY_CART_ITEMS_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        CartItem(
                            id = obj.getLong("id"),
                            name = obj.getString("name"),
                            unitPriceUsd = obj.getDouble("unitPriceUsd"),
                            quantity = obj.optInt("quantity", 1),
                            isChecked = obj.optBoolean("isChecked", false)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveCartItems(items: List<CartItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("unitPriceUsd", item.unitPriceUsd)
                    put("quantity", item.quantity)
                    put("isChecked", item.isChecked)
                }
            )
        }
        prefs.edit().putString(KEY_CART_ITEMS_JSON, arr.toString()).apply()
    }

    fun isCartIvaEnabled(): Boolean = prefs.getBoolean(KEY_CART_IVA, false)
    fun setCartIvaEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_CART_IVA, enabled).apply()
    }

    fun isCartIgtfEnabled(): Boolean = prefs.getBoolean(KEY_CART_IGTF, false)
    fun setCartIgtfEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_CART_IGTF, enabled).apply()
    }

    fun getCartBudget(): com.julcer26.tasave.ultra.CartBudget? {
        val rawAmount = prefs.getString(KEY_CART_BUDGET_AMOUNT, null)?.toDoubleOrNull() ?: return null
        if (!rawAmount.isFinite() || rawAmount <= 0.0) return null
        val curName = prefs.getString(KEY_CART_BUDGET_CURRENCY, null)
        val currency = runCatching {
            com.julcer26.tasave.ultra.PaymentDepositCurrency.valueOf(curName ?: "USD")
        }.getOrDefault(com.julcer26.tasave.ultra.PaymentDepositCurrency.USD)
        return com.julcer26.tasave.ultra.CartBudget(amount = rawAmount, currency = currency)
    }

    fun saveCartBudget(budget: com.julcer26.tasave.ultra.CartBudget?) {
        if (budget == null || !budget.amount.isFinite() || budget.amount <= 0.0) {
            prefs.edit()
                .remove(KEY_CART_BUDGET_AMOUNT)
                .remove(KEY_CART_BUDGET_CURRENCY)
                .apply()
        } else {
            prefs.edit()
                .putString(KEY_CART_BUDGET_AMOUNT, budget.amount.toString())
                .putString(KEY_CART_BUDGET_CURRENCY, budget.currency.name)
                .apply()
        }
    }

    fun getSudebanCalendarJson(): String? = prefs.getString(KEY_SUDEBAN_CALENDAR_JSON, null)

    fun isSudebanCalendarStale(ttlMs: Long = 24L * 60L * 60L * 1000L): Boolean {
        val lastTs = prefs.getLong(KEY_SUDEBAN_CALENDAR_TS, 0L)
        return lastTs <= 0L || (System.currentTimeMillis() - lastTs) > ttlMs
    }

    fun saveSudebanCalendarJson(json: String) {
        prefs.edit()
            .putString(KEY_SUDEBAN_CALENDAR_JSON, json)
            .putLong(KEY_SUDEBAN_CALENDAR_TS, System.currentTimeMillis())
            .apply()
    }

    fun hasSeenV14TrialPaywall(): Boolean = prefs.getBoolean(KEY_V14_TRIAL_PAYWALL_SHOWN, false)

    fun markV14TrialPaywallShown() {
        prefs.edit().putBoolean(KEY_V14_TRIAL_PAYWALL_SHOWN, true).apply()
    }

    // --- Rate Snapshots for Local Chart ---
    fun getRateSnapshots(): List<RateSnapshot> {
        return parseSnapshotsJson(prefs.getString(KEY_RATE_SNAPSHOTS_JSON, null))
    }

    private fun parseSnapshotsJson(raw: String?): List<RateSnapshot> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        RateSnapshot(
                            timestampMs = obj.getLong("ts"),
                            label = obj.getString("label"),
                            usdBcv = obj.getDouble("usd"),
                            eurBcv = obj.getDouble("eur"),
                            usdt = obj.getDouble("usdt")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeSnapshotsJson(items: List<RateSnapshot>): String {
        val arr = JSONArray()
        items.forEach { snap ->
            arr.put(
                JSONObject().apply {
                    put("ts", snap.timestampMs)
                    put("label", snap.label)
                    put("usd", snap.usdBcv)
                    put("eur", snap.eurBcv)
                    put("usdt", snap.usdt)
                }
            )
        }
        return arr.toString()
    }

    private fun appendRateSnapshot(usd: Double, eur: Double, usdt: Double) {
        val existing = getRateSnapshots().toMutableList()
        val now = System.currentTimeMillis()
        val label = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(now))
        val last = existing.lastOrNull()
        val changed = last == null ||
            kotlin.math.abs(last.usdBcv - usd) > 0.01 ||
            kotlin.math.abs(last.eurBcv - eur) > 0.01 ||
            kotlin.math.abs(last.usdt - usdt) > 0.01 ||
            (now - last.timestampMs) > 60 * 60 * 1000L

        if (!changed) return

        existing.add(RateSnapshot(now, label, usd, eur, usdt))
        val trimmed = if (existing.size > 72) existing.takeLast(72) else existing
        prefs.edit().putString(KEY_RATE_SNAPSHOTS_JSON, encodeSnapshotsJson(trimmed)).apply()
    }

    fun isRemoteHistoryExpired(): Boolean {
        val last = prefs.getLong(KEY_REMOTE_HISTORY_TS, 0L)
        return (System.currentTimeMillis() - last) > HISTORY_CACHE_EXPIRATION_MS
    }

    fun getRemoteHistorySnapshots(): List<RateSnapshot> {
        return parseSnapshotsJson(prefs.getString(KEY_REMOTE_HISTORY_JSON, null))
    }

    fun saveRemoteHistorySnapshots(items: List<RateSnapshot>) {
        prefs.edit()
            .putString(KEY_REMOTE_HISTORY_JSON, encodeSnapshotsJson(items))
            .putLong(KEY_REMOTE_HISTORY_TS, System.currentTimeMillis())
            .apply()
    }

    // --- Pago Móvil, Bank Account, Zelle & Binance Pay Multi-Profile Storage ---
    fun getPaymentProfiles(): List<PaymentMethodProfile> {
        val raw = prefs.getString(KEY_PAYMENT_PROFILES_JSON, null)
        if (!raw.isNullOrBlank()) {
            return try {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val typeStr = obj.optString("type", PaymentMethodType.PAGO_MOVIL.name)
                        val type = runCatching { PaymentMethodType.valueOf(typeStr) }
                            .getOrDefault(PaymentMethodType.PAGO_MOVIL)
                        add(
                            PaymentMethodProfile(
                                id = obj.getLong("id"),
                                alias = obj.optString("alias", ""),
                                type = type,
                                bankCode = obj.optString("bankCode", "0134"),
                                bankName = obj.optString("bankName", "Banesco"),
                                docPrefix = obj.optString("docPrefix", "V"),
                                docNumber = obj.optString("docNumber", ""),
                                phonePrefix = obj.optString("phonePrefix", "0414"),
                                phoneNumber = obj.optString("phoneNumber", ""),
                                accountNumber = obj.optString("accountNumber", ""),
                                accountHolder = obj.optString("accountHolder", ""),
                                digitalIdentifier = obj.optString("digitalIdentifier", "")
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }

        // Legacy migration from single PagoMovilInfo if any
        val legacy = getPagoMovilInfo()
        if (legacy.bank.isNotBlank() || legacy.documentId.isNotBlank() || legacy.phone.isNotBlank()) {
            val matchedBank = VENEZUELAN_BANKS.firstOrNull {
                it.name.contains(legacy.bank, ignoreCase = true) || legacy.bank.contains(it.code)
            }
            val cleanDoc = legacy.documentId.trim()
            val docPrefix = if (cleanDoc.isNotEmpty() && cleanDoc[0].uppercaseChar() in listOf('V', 'E', 'J', 'G', 'P', 'C')) {
                cleanDoc[0].uppercaseChar().toString()
            } else "V"
            val docNum = cleanDoc.filter { it.isDigit() }
            val phoneDigits = legacy.phone.filter { it.isDigit() }
            val phonePrefix = if (phoneDigits.length >= 4) phoneDigits.take(4) else "0414"
            val phoneNum = if (phoneDigits.length > 4) phoneDigits.drop(4) else phoneDigits

            val migrated = listOf(
                PaymentMethodProfile(
                    id = 1L,
                    alias = "Principal",
                    type = PaymentMethodType.PAGO_MOVIL,
                    bankCode = matchedBank?.code ?: "0134",
                    bankName = matchedBank?.name ?: legacy.bank.ifBlank { "Banesco" },
                    docPrefix = docPrefix,
                    docNumber = docNum,
                    phonePrefix = phonePrefix,
                    phoneNumber = phoneNum
                )
            )
            savePaymentProfiles(migrated)
            setSelectedPaymentProfileId(1L)
            return migrated
        }
        return emptyList()
    }

    fun savePaymentProfiles(profiles: List<PaymentMethodProfile>) {
        val arr = JSONArray()
        profiles.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("alias", p.alias)
                    put("type", p.type.name)
                    put("bankCode", p.bankCode)
                    put("bankName", p.bankName)
                    put("docPrefix", p.docPrefix)
                    put("docNumber", p.docNumber)
                    put("phonePrefix", p.phonePrefix)
                    put("phoneNumber", p.phoneNumber)
                    put("accountNumber", p.accountNumber)
                    put("accountHolder", p.accountHolder)
                    put("digitalIdentifier", p.digitalIdentifier)
                }
            )
        }
        prefs.edit().putString(KEY_PAYMENT_PROFILES_JSON, arr.toString()).apply()
    }

    fun getSelectedPaymentProfileId(): Long? {
        val id = prefs.getLong(KEY_SELECTED_PAYMENT_PROFILE_ID, -1L)
        return if (id <= 0L) null else id
    }

    fun setSelectedPaymentProfileId(id: Long?) {
        val editor = prefs.edit().putLong(KEY_SELECTED_PAYMENT_PROFILE_ID, id ?: -1L)
        if (id != null) {
            val idx = getPaymentProfiles().indexOfFirst { it.id == id }
            if (idx >= 0) {
                editor.putInt(KEY_ULTRA_WIDGET_PROFILE_IDX, idx)
            }
        }
        editor.apply()
    }

    fun resolveActivePaymentProfileIndex(
        profiles: List<PaymentMethodProfile> = getPaymentProfiles()
    ): Int {
        if (profiles.isEmpty()) return 0
        val selectedId = getSelectedPaymentProfileId()
        if (selectedId != null) {
            val idxById = profiles.indexOfFirst { it.id == selectedId }
            if (idxById >= 0) return idxById
        }
        return getUltraWidgetProfileIndex().coerceIn(0, profiles.lastIndex)
    }

    // Legacy single Pago Móvil support
    fun getPagoMovilInfo(): PagoMovilInfo = PagoMovilInfo(
        bank = prefs.getString(KEY_PM_BANK, "") ?: "",
        documentId = prefs.getString(KEY_PM_DOC, "") ?: "",
        phone = prefs.getString(KEY_PM_PHONE, "") ?: ""
    )

    fun savePagoMovilInfo(info: PagoMovilInfo) {
        prefs.edit()
            .putString(KEY_PM_BANK, info.bank.trim())
            .putString(KEY_PM_DOC, info.documentId.trim())
            .putString(KEY_PM_PHONE, info.phone.trim())
            .apply()
    }

    fun getAppLaunchCount(): Int = prefs.getInt(KEY_APP_LAUNCH_COUNT, 0)

    fun incrementAndGetAppLaunchCount(): Int {
        val next = getAppLaunchCount() + 1
        prefs.edit().putInt(KEY_APP_LAUNCH_COUNT, next).apply()
        return next
    }

    fun getAdFreePassUntilMs(): Long = prefs.getLong(KEY_AD_FREE_PASS_UNTIL_MS, 0L)

    fun canClaimAdFreePassToday(): Boolean {
        val today = todayDateKey()
        return prefs.getString(KEY_AD_FREE_PASS_CLAIMED_DATE, null) != today
    }

    fun grantAdFreePassHours(hours: Int = 4, nowMs: Long = System.currentTimeMillis()): Long {
        val until = maxOf(getAdFreePassUntilMs(), nowMs) + hours * 3_600_000L
        prefs.edit()
            .putLong(KEY_AD_FREE_PASS_UNTIL_MS, until)
            .putString(KEY_AD_FREE_PASS_CLAIMED_DATE, todayDateKey())
            .apply()
        return until
    }

    fun isAdFreePassActive(nowMs: Long = System.currentTimeMillis()): Boolean {
        return getAdFreePassUntilMs() > nowMs
    }

    fun getCustomBrandName(): String {
        return prefs.getString(KEY_CUSTOM_BRAND_NAME, "") ?: ""
    }

    fun saveCustomBrandName(name: String) {
        val cleaned = name.trim().take(40)
        prefs.edit().putString(KEY_CUSTOM_BRAND_NAME, cleaned).apply()
    }

    fun getWidgetCalcRateKey(): String = prefs.getString(KEY_WIDGET_CALC_RATE, "USD_BCV") ?: "USD_BCV"

    fun isWidgetCalcVesInput(): Boolean = prefs.getBoolean(KEY_WIDGET_CALC_IS_VES, false)

    fun getWidgetCalcInput(): String = prefs.getString(KEY_WIDGET_CALC_INPUT, "1") ?: "1"

    fun saveWidgetCalcState(rateKey: String, isVesInput: Boolean, input: String) {
        prefs.edit()
            .putString(KEY_WIDGET_CALC_RATE, rateKey)
            .putBoolean(KEY_WIDGET_CALC_IS_VES, isVesInput)
            .putString(KEY_WIDGET_CALC_INPUT, input)
            .apply()
    }

    fun isEffectiveUltraActive(): Boolean {
        val dbgTier = runCatching { UserTier.valueOf(getDebugTierOverride()) }
            .getOrDefault(UserTier.ULTRA)
        return BillingManager.resolveEffectiveUltraEntitlement(
            purchasedUltra = isUltraUser(),
            isDebugBuild = BuildConfig.DEBUG,
            debugTier = dbgTier
        )
    }

    fun getUltraWidgetTab(): String = prefs.getString(KEY_ULTRA_WIDGET_TAB, "CALC") ?: "CALC"

    fun setUltraWidgetTab(tab: String) {
        prefs.edit().putString(KEY_ULTRA_WIDGET_TAB, tab).apply()
    }

    fun getUltraWidgetProfileIndex(): Int = prefs.getInt(KEY_ULTRA_WIDGET_PROFILE_IDX, 0)

    fun setUltraWidgetProfileIndex(index: Int) {
        val safeIdx = index.coerceAtLeast(0)
        val profiles = getPaymentProfiles()
        val matchedId = profiles.getOrNull(safeIdx)?.id
        val editor = prefs.edit().putInt(KEY_ULTRA_WIDGET_PROFILE_IDX, safeIdx)
        if (matchedId != null) {
            editor.putLong(KEY_SELECTED_PAYMENT_PROFILE_ID, matchedId)
        }
        editor.apply()
    }

    fun isAnalyticsEnabled(): Boolean = prefs.getBoolean(KEY_ANALYTICS_ENABLED, true)

    fun setAnalyticsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ANALYTICS_ENABLED, enabled).apply()
    }

    fun isPersistentRateNotifEnabled(): Boolean =
        prefs.getBoolean(KEY_PERSISTENT_RATE_NOTIF_ENABLED, false)

    fun setPersistentRateNotifEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PERSISTENT_RATE_NOTIF_ENABLED, enabled).apply()
    }

    fun isBcvTomorrowAlertEnabled(): Boolean =
        prefs.getBoolean(KEY_BCV_TOMORROW_ALERT_ENABLED, false)

    fun setBcvTomorrowAlertEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BCV_TOMORROW_ALERT_ENABLED, enabled).apply()
    }

    fun getLastAlertedBcvDateIso(): String? =
        prefs.getString(KEY_LAST_ALERTED_BCV_DATE_ISO, null)

    fun setLastAlertedBcvDateIso(iso: String) {
        prefs.edit().putString(KEY_LAST_ALERTED_BCV_DATE_ISO, iso).apply()
    }

    fun isWhatsappTipDismissed(): Boolean =
        prefs.getBoolean(KEY_DISMISSED_WHATSAPP_TIP, false)

    fun dismissWhatsappTip() {
        prefs.edit().putBoolean(KEY_DISMISSED_WHATSAPP_TIP, true).apply()
    }

    fun isWidgetTipDismissed(): Boolean =
        prefs.getBoolean(KEY_DISMISSED_WIDGET_TIP, false)

    fun dismissWidgetTip() {
        prefs.edit().putBoolean(KEY_DISMISSED_WIDGET_TIP, true).apply()
    }

    fun isHideSensitiveData(): Boolean =
        prefs.getBoolean(KEY_HIDE_SENSITIVE_DATA, false)

    fun setHideSensitiveData(hidden: Boolean) {
        prefs.edit().putBoolean(KEY_HIDE_SENSITIVE_DATA, hidden).apply()
    }

    // --- Spread Traffic Light Alert Config (Ultra) ---
    fun getSpreadAlertConfig(): SpreadAlertConfig {
        return SpreadAlertConfig(
            enabled = prefs.getBoolean(KEY_SPREAD_ALERT_ENABLED, false),
            lowThresholdPct = prefs.getInt(KEY_SPREAD_ALERT_LOW_PCT, 10).coerceIn(2, 40),
            highThresholdPct = prefs.getInt(KEY_SPREAD_ALERT_HIGH_PCT, 18).coerceIn(5, 60)
        )
    }

    fun saveSpreadAlertConfig(config: SpreadAlertConfig) {
        prefs.edit()
            .putBoolean(KEY_SPREAD_ALERT_ENABLED, config.enabled)
            .putInt(KEY_SPREAD_ALERT_LOW_PCT, config.lowThresholdPct.coerceIn(2, 40))
            .putInt(KEY_SPREAD_ALERT_HIGH_PCT, config.highThresholdPct.coerceIn(5, 60))
            .apply()
    }

    fun getLastSpreadAlertTsMs(): Long = prefs.getLong(KEY_SPREAD_ALERT_LAST_TS, 0L)

    fun getLastSpreadAlertDir(): String = prefs.getString(KEY_SPREAD_ALERT_LAST_DIR, "") ?: ""

    fun markSpreadAlertSent(direction: String, nowMs: Long = System.currentTimeMillis()) {
        prefs.edit()
            .putLong(KEY_SPREAD_ALERT_LAST_TS, nowMs)
            .putString(KEY_SPREAD_ALERT_LAST_DIR, direction)
            .apply()
    }

    // --- Debt & Change Ledger ("Cuaderno de Cobros y Vueltos") ---
    fun getDebtLedgerEntries(): List<DebtLedgerEntry> {
        val raw = prefs.getString(KEY_DEBT_LEDGER_JSON, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val dir = runCatching {
                        DebtDirection.valueOf(obj.optString("direction", DebtDirection.OWED_TO_ME.name))
                    }.getOrDefault(DebtDirection.OWED_TO_ME)
                    val cur = runCatching {
                        DebtCurrency.valueOf(obj.optString("currency", DebtCurrency.USD_BCV.name))
                    }.getOrDefault(DebtCurrency.USD_BCV)
                    val payArr = obj.optJSONArray("payments")
                    val payments = buildList {
                        if (payArr != null) {
                            for (j in 0 until payArr.length()) {
                                val pObj = payArr.getJSONObject(j)
                                add(
                                    DebtPaymentRecord(
                                        id = pObj.optLong("id", j.toLong() + 1L),
                                        amountOriginal = pObj.optDouble("amountOriginal", 0.0),
                                        amountVes = pObj.optDouble("amountVes", 0.0),
                                        rateUsed = pObj.optDouble("rateUsed", 0.0),
                                        note = pObj.optString("note", ""),
                                        timestampMs = pObj.optLong("timestampMs", System.currentTimeMillis())
                                    )
                                )
                            }
                        }
                    }
                    add(
                        DebtLedgerEntry(
                            id = obj.getLong("id"),
                            personName = obj.optString("personName", "").trim(),
                            direction = dir,
                            currency = cur,
                            originalAmount = obj.optDouble("originalAmount", 0.0).coerceAtLeast(0.0),
                            note = obj.optString("note", ""),
                            payments = payments,
                            isSettled = obj.optBoolean("isSettled", false),
                            createdAtMs = obj.optLong("createdAtMs", System.currentTimeMillis()),
                            settledAtMs = if (obj.has("settledAtMs") && !obj.isNull("settledAtMs")) {
                                obj.optLong("settledAtMs")
                            } else null
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveDebtLedgerEntries(entries: List<DebtLedgerEntry>) {
        val arr = JSONArray()
        entries.forEach { entry ->
            val payArr = JSONArray()
            entry.payments.forEach { p ->
                payArr.put(
                    JSONObject().apply {
                        put("id", p.id)
                        put("amountOriginal", p.amountOriginal)
                        put("amountVes", p.amountVes)
                        put("rateUsed", p.rateUsed)
                        put("note", p.note)
                        put("timestampMs", p.timestampMs)
                    }
                )
            }
            arr.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("personName", entry.personName)
                    put("direction", entry.direction.name)
                    put("currency", entry.currency.name)
                    put("originalAmount", entry.originalAmount)
                    put("note", entry.note)
                    put("payments", payArr)
                    put("isSettled", entry.isSettled)
                    put("createdAtMs", entry.createdAtMs)
                    if (entry.settledAtMs != null) {
                        put("settledAtMs", entry.settledAtMs)
                    }
                }
            )
        }
        prefs.edit().putString(KEY_DEBT_LEDGER_JSON, arr.toString()).apply()
    }

    // --- Daily Sales Log ("Registro de Ventas del Día") ---
    fun getDailySales(): List<DailySaleRecord> {
        val raw = prefs.getString(KEY_DAILY_SALES_JSON, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        DailySaleRecord(
                            id = obj.getLong("id"),
                            amountVes = obj.optDouble("amountVes", 0.0),
                            amountUsd = obj.optDouble("amountUsd", 0.0),
                            itemsSummary = obj.optString("itemsSummary", ""),
                            itemsCount = obj.optInt("itemsCount", 1),
                            profileLabel = obj.optString("profileLabel", ""),
                            timestampMs = obj.optLong("timestampMs", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveDailySales(sales: List<DailySaleRecord>) {
        val trimmed = sales.take(200)
        val arr = JSONArray()
        trimmed.forEach { s ->
            arr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("amountVes", s.amountVes)
                    put("amountUsd", s.amountUsd)
                    put("itemsSummary", s.itemsSummary)
                    put("itemsCount", s.itemsCount)
                    put("profileLabel", s.profileLabel)
                    put("timestampMs", s.timestampMs)
                }
            )
        }
        prefs.edit().putString(KEY_DAILY_SALES_JSON, arr.toString()).apply()
    }

    fun getDefaultRateKey(): String = prefs.getString("pref_default_rate_key", "USD_BCV") ?: "USD_BCV"

    fun setDefaultRateKey(key: String) {
        val valid = if (key in listOf("USD_BCV", "EUR_BCV", "USDT")) key else "USD_BCV"
        prefs.edit().putString("pref_default_rate_key", valid).apply()
    }

    fun getAmountDecimals(): Int = prefs.getInt("pref_amount_decimals", 2).let {
        if (it in listOf(0, 2, 4)) it else 2
    }

    fun setAmountDecimals(decimals: Int) {
        val valid = if (decimals in listOf(0, 2, 4)) decimals else 2
        prefs.edit().putInt("pref_amount_decimals", valid).apply()
    }
}
