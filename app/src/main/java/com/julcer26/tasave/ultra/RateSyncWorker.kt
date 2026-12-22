package com.julcer26.tasave.ultra

import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.julcer26.tasave.analytics.AnalyticsTracker
import com.julcer26.tasave.data.AppDatabase
import com.julcer26.tasave.data.LocalStorageHelper
import com.julcer26.tasave.data.TasaVeRatesResult
import com.julcer26.tasave.data.TasaVeRepository
import com.julcer26.tasave.quick.PersistentRateNotificationManager
import com.julcer26.tasave.widget.TasaVeRatesWidgetProvider
import java.util.concurrent.TimeUnit

/**
 * Periodically refreshes cached rates in the background whenever the user has
 * any pinned home-screen widget (Free or Ultra), the persistent live-rate
 * notification bar, or the BCV-tomorrow alert enabled.
 */
class RateSyncWorker(
    private val appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val storage = LocalStorageHelper(appContext)
        val needsSync = shouldRunBackgroundSync(appContext, storage)
        if (!needsSync) return Result.success()

        val dao = AppDatabase.getDatabase(appContext).conversionHistoryDao
        val repository = TasaVeRepository(appContext, dao)

        val result = repository.fetchRates(forceRefresh = true)
        if (result !is TasaVeRatesResult.Success || result.isOfflineError) {
            AnalyticsTracker.logWidgetBackgroundSync(appContext, "offline")
            return Result.retry()
        }

        AnalyticsTracker.logWidgetBackgroundSync(
            appContext,
            if (result.isPartialOffline) "partial" else "ok"
        )
        TasaVeRatesWidgetProvider.updateAllWidgets(appContext)
        PersistentRateNotificationManager.sync(appContext)
        PersistentRateNotificationManager.showBcvTomorrowAlertIfNew(appContext)
        PersistentRateNotificationManager.showSpreadAlertIfTriggered(appContext)
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "tasa_ve_rate_sync_work"
        private const val LEGACY_ALERT_WORK_NAME = "tasa_ve_rate_alert_work"
        private const val LEGACY_ALERT_CHANNEL_ID = "tasa_ve_rate_alerts"

        fun shouldRunBackgroundSync(
            context: Context,
            storage: LocalStorageHelper = LocalStorageHelper(context)
        ): Boolean {
            val hasWidgets = TasaVeRatesWidgetProvider.hasAnyPinnedWidgets(context)
            val isUltra = storage.isEffectiveUltraActive()
            val notifOn = isUltra && storage.isPersistentRateNotifEnabled()
            val alertOn = isUltra && storage.isBcvTomorrowAlertEnabled()
            val spreadAlertOn = isUltra && storage.getSpreadAlertConfig().enabled
            return hasWidgets || notifOn || alertOn || spreadAlertOn
        }

        fun syncSchedule(context: Context) {
            val storage = LocalStorageHelper(context)
            val enabled = shouldRunBackgroundSync(context, storage)
            val fastInterval = storage.isEffectiveUltraActive() &&
                (storage.isPersistentRateNotifEnabled() ||
                    storage.isBcvTomorrowAlertEnabled() ||
                    storage.getSpreadAlertConfig().enabled)
            scheduleOrCancel(context, enabled, intervalHours = if (fastInterval) 1L else 2L)
        }

        fun scheduleOrCancel(context: Context, enabled: Boolean, intervalHours: Long = 2L) {
            val workManager = WorkManager.getInstance(context)
            workManager.cancelUniqueWork(LEGACY_ALERT_WORK_NAME)
            cleanupLegacyAlertChannel(context)
            if (enabled) {
                val constraints = Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
                val request = PeriodicWorkRequestBuilder<RateSyncWorker>(
                    intervalHours.coerceAtLeast(1L), TimeUnit.HOURS
                )
                    .setConstraints(constraints)
                    .build()
                workManager.enqueueUniquePeriodicWork(
                    WORK_NAME,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    request
                )
            } else {
                workManager.cancelUniqueWork(WORK_NAME)
            }
        }

        private fun cleanupLegacyAlertChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                runCatching {
                    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    manager?.deleteNotificationChannel(LEGACY_ALERT_CHANNEL_ID)
                }
            }
        }
    }
}
