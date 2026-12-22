package com.julcer26.tasave.quick

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.julcer26.tasave.R
import com.julcer26.tasave.data.CachedRatesBundle
import com.julcer26.tasave.data.LocalStorageHelper
import com.julcer26.tasave.ui.VeNumberFormat

data class PersistentRateSummary(
    val title: String,
    val compactLine: String,
    val bigText: String,
    val copyClipboardText: String
)

/**
 * Manages the optional Ultra persistent live-rate notification bar.
 * Strictly opt-in (OFF by default), silent (IMPORTANCE_LOW), and synced
 * when rates update without using a foreground service.
 */
object PersistentRateNotificationManager {

    const val CHANNEL_ID = "tasave_live_rates_bar"
    const val NOTIFICATION_ID = 2002
    const val BCV_ALERT_CHANNEL_ID = "tasave_bcv_tomorrow_alert"
    const val BCV_ALERT_NOTIFICATION_ID = 2003
    const val SPREAD_ALERT_CHANNEL_ID = "tasave_spread_alert"
    const val SPREAD_ALERT_NOTIFICATION_ID = 2004

    fun canShowPersistentNotification(
        isUltraActive: Boolean,
        isOptedIn: Boolean,
        hasPermission: Boolean
    ): Boolean = isUltraActive && isOptedIn && hasPermission

    fun hasNotificationPermission(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
    }

    fun formatPersistentRates(bundle: CachedRatesBundle): PersistentRateSummary {
        val usd = bundle.usdBcv.rate
        val eur = bundle.eurBcv.rate
        val usdt = bundle.usdtParalelo.rate
        val nextUsd = bundle.nextUsdBcv?.rate

        val usdStr = if (usd > 0.0) VeNumberFormat.formatRate(usd, 2) else "--"
        val eurStr = if (eur > 0.0) VeNumberFormat.formatRate(eur, 2) else "--"
        val usdtStr = if (usdt > 0.0) VeNumberFormat.formatRate(usdt, 2) else "--"
        val usdExact = if (usd > 0.0) VeNumberFormat.formatRate(usd, 4) else "--"
        val eurExact = if (eur > 0.0) VeNumberFormat.formatRate(eur, 4) else "--"

        val title = "Tasa VE • BCV Bs. $usdStr"
        val compactLine = "USD $usdStr • EUR $eurStr • USDT $usdtStr"

        val lines = mutableListOf(
            "USD BCV: Bs. $usdExact",
            "EUR BCV: Bs. $eurExact",
            "USDT Binance: Bs. $usdtStr"
        )
        if (nextUsd != null && nextUsd > 0.0) {
            val nextLabel = bundle.nextBcvDateIso?.takeIf { it.isNotBlank() } ?: "Próx."
            lines += "BCV Mañana ($nextLabel): Bs. ${VeNumberFormat.formatRate(nextUsd, 4)}"
        }

        val bigText = lines.joinToString("\n")
        val copyText = buildString {
            appendLine("Tasas del día • Tasa VE")
            lines.forEach { appendLine("• $it") }
        }.trim()

        return PersistentRateSummary(
            title = title,
            compactLine = compactLine,
            bigText = bigText,
            copyClipboardText = copyText
        )
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Notificación flotante (Ultra)",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Notificación fija con tasas, calculadora flotante y copia tu Pago Móvil."
                    setShowBadge(false)
                    enableVibration(false)
                    setSound(null, null)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun sync(context: Context) {
        val storage = LocalStorageHelper(context)
        val shouldShow = canShowPersistentNotification(
            isUltraActive = storage.isEffectiveUltraActive(),
            isOptedIn = storage.isPersistentRateNotifEnabled(),
            hasPermission = hasNotificationPermission(context)
        )

        val nm = NotificationManagerCompat.from(context)
        if (!shouldShow) {
            nm.cancel(NOTIFICATION_ID)
            return
        }

        ensureChannel(context)
        val summary = formatPersistentRates(storage.getAllCachedRates())

        val copyRatesPendingIntent = PendingIntent.getActivity(
            context,
            301,
            QuickCalcActivity.createIntent(context, QuickCalcActivity.MODE_COPY_RATES),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val calcPendingIntent = PendingIntent.getActivity(
            context,
            302,
            QuickCalcActivity.createIntent(context, QuickCalcActivity.MODE_CALC),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val copyPmPendingIntent = PendingIntent.getActivity(
            context,
            303,
            QuickCalcActivity.createIntent(context, QuickCalcActivity.MODE_COPY_PM),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle(summary.title)
            .setContentText(summary.compactLine)
            .setStyle(NotificationCompat.BigTextStyle().bigText(summary.bigText))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(calcPendingIntent)
            .addAction(0, "Copiar tasas", copyRatesPendingIntent)
            .addAction(0, "Calc. rápida", calcPendingIntent)
            .addAction(0, "Pago Móvil", copyPmPendingIntent)
            .build()

        try {
            nm.notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission may have been revoked between check and notify
        }
    }

    fun showBcvTomorrowAlertIfNew(context: Context): Boolean {
        val storage = LocalStorageHelper(context)
        if (!storage.isEffectiveUltraActive()) return false
        if (!storage.isBcvTomorrowAlertEnabled()) return false
        if (!hasNotificationPermission(context)) return false

        val bundle = storage.getAllCachedRates()
        val nextUsd = bundle.nextUsdBcv ?: return false
        val nextDateIso = bundle.nextBcvDateIso?.takeIf { it.isNotBlank() } ?: return false
        if (nextUsd.rate <= 0.0) return false
        if (storage.getLastAlertedBcvDateIso() == nextDateIso) return false

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            if (manager != null && manager.getNotificationChannel(BCV_ALERT_CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    BCV_ALERT_CHANNEL_ID,
                    "Nueva tasa BCV mañana (Ultra)",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Aviso puntual cuando el BCV publica la tasa oficial del siguiente día hábil."
                }
                manager.createNotificationChannel(channel)
            }
        }

        val shortDate = com.julcer26.tasave.data.TasaVeRepository.formatIsoShortDate(nextDateIso)
        val usdStr = VeNumberFormat.formatRate(nextUsd.rate, 4)
        val eurVal = bundle.nextEurBcv?.rate
        val eurPart = if (eurVal != null && eurVal > 0.0) {
            " • EUR: Bs. ${VeNumberFormat.formatRate(eurVal, 4)}"
        } else ""
        val pct = nextUsd.changePercent
        val pctPart = if (pct != null && pct != 0.0) {
            val sign = if (pct > 0) "+" else ""
            " ($sign${VeNumberFormat.formatPercent(pct, 2)}%)"
        } else ""

        val openIntent = android.content.Intent(context, com.julcer26.tasave.MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            304,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, BCV_ALERT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle("Nueva tasa BCV ($shortDate): Bs. $usdStr$pctPart")
            .setContentText("USD BCV: Bs. $usdStr$eurPart")
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(BCV_ALERT_NOTIFICATION_ID, notification)
            storage.setLastAlertedBcvDateIso(nextDateIso)
            com.julcer26.tasave.analytics.AnalyticsTracker.logBcvTomorrowAlertSent(context)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun showSpreadAlertIfTriggered(context: Context): Boolean {
        val storage = LocalStorageHelper(context)
        if (!storage.isEffectiveUltraActive()) return false
        val config = storage.getSpreadAlertConfig()
        if (!config.enabled) return false
        if (!hasNotificationPermission(context)) return false

        val bundle = storage.getAllCachedRates()
        val bcv = bundle.usdBcv.rate
        val usdt = bundle.usdtParalelo.rate
        if (bcv <= 0.0 || usdt <= 0.0) return false

        val spreadPct = ((usdt - bcv) / bcv) * 100.0
        val direction = when {
            spreadPct <= config.lowThresholdPct -> "LOW"
            spreadPct >= config.highThresholdPct -> "HIGH"
            else -> return false
        }

        val now = System.currentTimeMillis()
        val cooldownMs = 12L * 60L * 60L * 1000L
        if (storage.getLastSpreadAlertDir() == direction && (now - storage.getLastSpreadAlertTsMs()) < cooldownMs) {
            return false
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            if (manager != null && manager.getNotificationChannel(SPREAD_ALERT_CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    SPREAD_ALERT_CHANNEL_ID,
                    "Alertas de brecha BCV/USDT (Ultra)",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Aviso cuando la brecha cambiaria cruza tu umbral personalizado."
                }
                manager.createNotificationChannel(channel)
            }
        }

        val spreadStr = VeNumberFormat.formatPercent(spreadPct, 1)
        val title = if (direction == "LOW") {
            "Brecha baja hoy ($spreadStr%)"
        } else {
            "Brecha alta hoy ($spreadStr%)"
        }
        val body = if (direction == "LOW") {
            "Bajó de tu límite (${config.lowThresholdPct}%). BCV Bs. ${VeNumberFormat.formatRate(bcv, 2)} vs USDT Bs. ${VeNumberFormat.formatRate(usdt, 2)}."
        } else {
            "Superó tu límite (${config.highThresholdPct}%). Pagar a BCV usando USDT rinde más hoy."
        }

        val openIntent = android.content.Intent(context, com.julcer26.tasave.MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            305,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, SPREAD_ALERT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(SPREAD_ALERT_NOTIFICATION_ID, notification)
            storage.markSpreadAlertSent(direction, now)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
