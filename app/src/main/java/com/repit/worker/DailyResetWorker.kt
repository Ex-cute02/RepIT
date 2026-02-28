package com.repit.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.repit.core.TimeBank

/**
 * WorkManager worker that resets the TimeBank at midnight.
 * Scheduled as a PeriodicWorkRequest (every 24 hours).
 */
class DailyResetWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        TimeBank.dailyReset()
        return Result.success()
    }
}
