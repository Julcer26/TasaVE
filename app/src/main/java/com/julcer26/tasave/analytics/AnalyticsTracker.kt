package com.julcer26.tasave.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.julcer26.tasave.data.LocalStorageHelper

/**
 * Privacy-respecting anonymous usage analytics wrapper.
 * Logs only screen/feature interaction names (never amounts, names, or payment profile data).
 * Safely no-ops when Firebase is not yet initialized (e.g. unit tests or missing google-services.json)
 * or when the user disables anonymous statistics in Settings.
 */
object AnalyticsTracker {

    private fun getAnalyticsIfReady(context: Context): FirebaseAnalytics? {
        return runCatching {
            if (FirebaseApp.getApps(context).isEmpty()) return null
            FirebaseAnalytics.getInstance(context)
        }.getOrNull()
    }

    fun setCollectionEnabled(context: Context, enabled: Boolean) {
        LocalStorageHelper(context).setAnalyticsEnabled(enabled)
        runCatching {
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                FirebaseAnalytics.getInstance(context).setAnalyticsCollectionEnabled(enabled)
            }
        }
    }

    fun applySavedPreference(context: Context) {
        val enabled = LocalStorageHelper(context).isAnalyticsEnabled()
        runCatching {
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                FirebaseAnalytics.getInstance(context).setAnalyticsCollectionEnabled(enabled)
            }
        }
    }

    fun syncUserProperties(context: Context, isUltra: Boolean, isDark: Boolean) {
        val analytics = getAnalyticsIfReady(context) ?: return
        runCatching {
            analytics.setUserProperty("user_tier", if (isUltra) "ultra" else "free")
            analytics.setUserProperty("app_theme", if (isDark) "dark" else "light")
        }
    }

    fun logTabOpened(context: Context, tabName: String) {
        logEvent(context, "tasave_tab_opened", mapOf("tab_name" to tabName))
    }

    fun logUtilToolOpened(context: Context, toolName: String) {
        logEvent(context, "tasave_util_opened", mapOf("tool_name" to toolName))
    }

    fun logConverterRateSelected(context: Context, rateKey: String) {
        logEvent(context, "tasave_rate_selected", mapOf("rate_key" to rateKey))
    }

    fun logCalendarOpened(context: Context) {
        logEvent(context, "tasave_calendar_opened")
    }

    fun logCalendarDaySelected(context: Context, isHoliday: Boolean) {
        logEvent(
            context,
            "tasave_calendar_day_selected",
            mapOf("is_bank_holiday" to if (isHoliday) "true" else "false")
        )
    }

    fun logScannerOpened(context: Context, source: String) {
        logEvent(context, "tasave_scanner_opened", mapOf("source" to source))
    }

    fun logPlansOpened(context: Context, isUltra: Boolean, triggerSource: String = "manual") {
        logEvent(
            context,
            "paywall_viewed",
            mapOf(
                "current_tier" to if (isUltra) "ultra" else "free",
                "trigger_source" to triggerSource
            )
        )
    }

    fun logPaywallPlanSelected(context: Context, period: String, hasFreeTrial: Boolean) {
        logEvent(
            context,
            "paywall_plan_selected",
            mapOf(
                "period" to period,
                "has_free_trial" to if (hasFreeTrial) "true" else "false"
            )
        )
    }

    fun logUltraPurchaseClicked(context: Context, billingPeriod: String, triggerSource: String = "manual") {
        logEvent(
            context,
            "tasave_ultra_cta_clicked",
            mapOf("period" to billingPeriod, "trigger_source" to triggerSource)
        )
    }

    fun logUltraPurchaseStarted(context: Context, productId: String, triggerSource: String) {
        logEvent(
            context,
            "ultra_purchase_started",
            mapOf("product_id" to productId, "trigger_source" to triggerSource)
        )
    }

    fun logUltraPurchaseCompleted(context: Context, productId: String, triggerSource: String) {
        logEvent(
            context,
            "ultra_purchase_completed",
            mapOf("product_id" to productId, "trigger_source" to triggerSource)
        )
    }

    fun logUltraPurchaseFailed(context: Context, productId: String, responseCode: Int, triggerSource: String) {
        logEvent(
            context,
            "ultra_purchase_failed",
            mapOf(
                "product_id" to productId,
                "billing_response_code" to responseCode.toString(),
                "trigger_source" to triggerSource
            )
        )
    }

    fun logPromoRedeemClicked(context: Context, surface: String) {
        logEvent(context, "promo_redeem_clicked", mapOf("surface" to surface))
    }

    fun logFirstConversion(context: Context, rateKey: String, isVesInput: Boolean, isTomorrowBcv: Boolean) {
        logEvent(
            context,
            "app_first_conversion",
            mapOf(
                "rate_key" to rateKey,
                "direction" to if (isVesInput) "ves_to_fx" else "fx_to_ves",
                "is_tomorrow_bcv" to if (isTomorrowBcv) "true" else "false"
            )
        )
    }

    fun logConverterCopied(context: Context, rateKey: String, isVesInput: Boolean) {
        logEvent(
            context,
            "converter_result_copied",
            mapOf(
                "rate_key" to rateKey,
                "direction" to if (isVesInput) "ves_to_fx" else "fx_to_ves"
            )
        )
    }

    fun logConverterShared(context: Context, rateKey: String, format: String, withLink: Boolean) {
        logEvent(
            context,
            "converter_shared",
            mapOf(
                "rate_key" to rateKey,
                "format" to format,
                "with_link" to if (withLink) "true" else "false"
            )
        )
    }

    fun logClipboardPasteUsed(context: Context, surface: String, detectedRateKey: String) {
        logEvent(
            context,
            "clipboard_paste_used",
            mapOf("surface" to surface, "detected_rate_key" to detectedRateKey)
        )
    }

    fun logScannerPriceApplied(context: Context, source: String, mode: String, remainingFreeScans: Int) {
        logEvent(
            context,
            "scanner_price_applied",
            mapOf(
                "source" to source,
                "mode" to mode,
                "remaining_free_scans" to remainingFreeScans.toString()
            )
        )
    }

    fun logCartItemAdded(context: Context, method: String, cartSize: Int, isUltra: Boolean) {
        logEvent(
            context,
            "cart_item_added",
            mapOf(
                "method" to method,
                "cart_size" to cartSize.toString(),
                "is_ultra" to if (isUltra) "true" else "false"
            )
        )
    }

    fun logCartShared(
        context: Context,
        format: String,
        itemsCount: Int,
        hasIva: Boolean,
        hasIgtf: Boolean,
        hasProfile: Boolean
    ) {
        logEvent(
            context,
            "cart_shared",
            mapOf(
                "format" to format,
                "items_count" to itemsCount.toString(),
                "has_iva" to if (hasIva) "true" else "false",
                "has_igtf" to if (hasIgtf) "true" else "false",
                "has_profile" to if (hasProfile) "true" else "false"
            )
        )
    }

    fun logProfileSaved(context: Context, profileType: String, totalProfiles: Int) {
        logEvent(
            context,
            "profile_saved",
            mapOf("profile_type" to profileType, "total_profiles" to totalProfiles.toString())
        )
    }

    fun logProfileCopiedQuick(context: Context, surface: String, profileType: String) {
        logEvent(
            context,
            "profile_copied_quick",
            mapOf("surface" to surface, "profile_type" to profileType)
        )
    }

    fun logWidgetPinned(context: Context, widgetType: String) {
        logEvent(context, "widget_pinned", mapOf("widget_type" to widgetType))
    }

    fun logWidgetBackgroundSync(context: Context, result: String) {
        logEvent(
            context,
            "widget_background_sync",
            mapOf("result" to result, "trigger" to "worker")
        )
    }

    fun logBcvTomorrowAlertSent(context: Context) {
        logEvent(context, "bcv_tomorrow_alert_sent")
    }

    fun logRewardedAdCompleted(context: Context, rewardType: String) {
        logEvent(context, "rewarded_ad_completed", mapOf("reward_type" to rewardType))
    }

    fun logInterstitialShown(context: Context, placement: String) {
        logEvent(context, "interstitial_shown", mapOf("placement" to placement))
    }

    fun logRatesFetchResult(context: Context, status: String, failedEndpoints: String = "") {
        val params = mutableMapOf("status" to status)
        if (failedEndpoints.isNotBlank()) params["failed_endpoints"] = failedEndpoints
        logEvent(context, "rates_fetch_result", params)
    }

    fun logShareCard(context: Context, cardType: String, hasCustomBrand: Boolean) {
        logEvent(
            context,
            "tasave_share_card",
            mapOf(
                "card_type" to cardType,
                "custom_brand" to if (hasCustomBrand) "true" else "false"
            )
        )
    }

    fun logAction(context: Context, actionName: String) {
        logEvent(context, "tasave_action", mapOf("action_name" to actionName))
    }

    private fun logEvent(
        context: Context,
        eventName: String,
        params: Map<String, String> = emptyMap()
    ) {
        if (!LocalStorageHelper(context).isAnalyticsEnabled()) return
        val analytics = getAnalyticsIfReady(context) ?: return
        runCatching {
            val bundle = Bundle().apply {
                params.forEach { (k, v) -> putString(k, v) }
            }
            analytics.logEvent(eventName, bundle)
        }
    }
}
