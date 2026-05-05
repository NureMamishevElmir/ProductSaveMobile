package com.productsave.mobile.notifications

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.productsave.mobile.ProductSaveApp
import com.productsave.mobile.data.ApiResult
import java.util.concurrent.TimeUnit

class AlertWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? ProductSaveApp ?: return Result.success()
        val container = app.container

        if (container.tokenStore.current().isNullOrBlank()) return Result.success()

        val measurements = container.measurementRepository.list()
        if (measurements is ApiResult.Failure) return Result.retry()

        val sensors = container.sensorRepository.list()
        val products = container.productRepository.list()

        val alerts = AlertEvaluator.evaluate(
            measurements = (measurements as ApiResult.Success).value,
            sensors = (sensors as? ApiResult.Success)?.value ?: emptyList(),
            products = (products as? ApiResult.Success)?.value ?: emptyList()
        )

        alerts.forEach { AlertNotifier.notify(applicationContext, it) }
        return Result.success()
    }
}

object AlertWorkScheduler {
    private const val WORK_NAME = "productsave_alerts_polling"

    fun schedule(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<AlertWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
