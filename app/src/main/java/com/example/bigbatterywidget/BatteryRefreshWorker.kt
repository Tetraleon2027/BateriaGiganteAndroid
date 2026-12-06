package com.example.bigbatterywidget

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class BatteryRefreshWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {
    override fun doWork(): Result {
        BatteryWidgetProvider.updateWidgets(applicationContext)
        return Result.success()
    }
}
