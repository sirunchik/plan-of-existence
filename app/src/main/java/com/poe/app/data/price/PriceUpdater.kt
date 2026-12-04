package com.poe.app.data.price

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.poe.app.PoeApp
import com.poe.app.data.model.PriceOverrideEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Обновляет цены в Room из удалённого PriceSource.
 * При любой ошибке (сеть, файл) — тихо остаёмся на встроенном снапшоте и повторим позже.
 */
class PriceUpdater(
    private val source: PriceSource,
    private val app: PoeApp
) {
    suspend fun updateNow(): Boolean {
        val settings = app.container.prefs.current()
        return try {
            val file = source.fetchPrices(settings.pricesUrl)
            val overrides = mutableListOf<PriceOverrideEntity>()
            for ((storeId, products) in file.stores) {
                for ((productId, price) in products) {
                    overrides += PriceOverrideEntity(storeId, productId, price)
                }
            }
            if (overrides.isNotEmpty()) {
                app.container.db.priceOverrideDao().upsertAll(overrides)
            }
            val stamp = file.updatedAt.ifBlank {
                SimpleDateFormat("yyyy-MM-dd HH:mm", Locale("ru")).format(Date())
            }
            app.container.prefs.setPricesUpdatedAt(stamp)
            true
        } catch (e: Exception) {
            // Офлайн-first: работаем на встроенном снапшоте из assets
            false
        }
    }
}

class PriceUpdateWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as PoeApp
        val ok = app.container.priceUpdater.updateNow()
        return if (ok) Result.success() else Result.retry()
    }

    companion object {
        private const val PERIODIC_WORK = "price_update_periodic"
        private const val INITIAL_WORK = "price_update_initial"

        private val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        /** Периодическое обновление раз в 7 дней. */
        fun schedulePeriodic(context: Context) {
            val request = PeriodicWorkRequestBuilder<PriceUpdateWorker>(7, TimeUnit.DAYS)
                .setConstraints(constraints)
                .setBackoffCriteria(
                    androidx.work.BackoffPolicy.EXPONENTIAL,
                    6, TimeUnit.HOURS
                )
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC_WORK, ExistingPeriodicWorkPolicy.KEEP, request
            )
        }

        /** Одноразовое обновление при первом запуске после установки. */
        fun scheduleInitial(context: Context) {
            val request = OneTimeWorkRequestBuilder<PriceUpdateWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(
                    androidx.work.BackoffPolicy.EXPONENTIAL,
                    1, TimeUnit.HOURS
                )
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                INITIAL_WORK, ExistingWorkPolicy.KEEP, request
            )
        }

        /** Ручное обновление из настроек (заменяет текущее ожидающее). */
        fun runManual(context: Context) {
            val request = OneTimeWorkRequestBuilder<PriceUpdateWorker>()
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                "price_update_manual_${System.currentTimeMillis()}",
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}
