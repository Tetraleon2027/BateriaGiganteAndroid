
package com.example.bigbatterywidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.BatteryManager
import android.widget.RemoteViews
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class BatteryWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        manager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateWidgets(context)
        scheduleRefresh(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        when (intent.action) {
            ACTION_REFRESH,
            Intent.ACTION_POWER_CONNECTED,
            Intent.ACTION_POWER_DISCONNECTED,
            Intent.ACTION_BATTERY_LOW,
            Intent.ACTION_BATTERY_OKAY -> updateWidgets(context)
        }
    }

    override fun onEnabled(context: Context) {
        scheduleRefresh(context)
    }

    override fun onDisabled(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(REFRESH_WORK)
    }

    companion object {
        const val REFRESH_WORK = "battery_widget_refresh"
        const val ACTION_REFRESH =
            "com.example.bigbatterywidget.ACTION_REFRESH"

        fun updateWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(
                context,
                BatteryWidgetProvider::class.java
            )
            val ids = manager.getAppWidgetIds(component)

            if (ids.isEmpty()) return

            val battery = context.registerReceiver(
                null,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            )

            val level = battery?.getIntExtra(
                BatteryManager.EXTRA_LEVEL, -1
            ) ?: -1

            val scale = battery?.getIntExtra(
                BatteryManager.EXTRA_SCALE, 100
            ) ?: 100

            val percent = if (level >= 0 && scale > 0) {
                level * 100 / scale
            } else {
                0
            }

            val status = battery?.getIntExtra(
                BatteryManager.EXTRA_STATUS, -1
            ) ?: -1

            val plugged = battery?.getIntExtra(
                BatteryManager.EXTRA_PLUGGED, 0
            ) ?: 0

            val charging =
                status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL ||
                plugged != 0

            val color = when {
                percent <= 15 -> Color.rgb(244, 76, 76)
                percent <= 40 -> Color.rgb(255, 190, 55)
                else -> Color.rgb(32, 200, 120)
            }

            ids.forEach { id ->
                val views = RemoteViews(
                    context.packageName,
                    R.layout.battery_widget
                )

                views.setTextViewText(
                    R.id.widget_percent,
                    "$percent%"
                )

                views.setTextColor(
                    R.id.widget_percent,
                    color
                )

                views.setProgressBar(
                    R.id.widget_progress,
                    100,
                    percent,
                    false
                )

                views.setTextViewText(
                    R.id.widget_status,
                    when {
                        status == BatteryManager.BATTERY_STATUS_FULL ->
                            "Carga completa"
                        charging -> "Cargando"
                        percent <= 15 -> "Batería baja"
                        else -> "Sin cargar"
                    }
                )

                val refreshIntent = Intent(
                    context,
                    BatteryWidgetProvider::class.java
                ).apply {
                    action = ACTION_REFRESH
                }

                val refreshPendingIntent = PendingIntent.getBroadcast(
                    context,
                    id,
                    refreshIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
                )

                views.setOnClickPendingIntent(
                    R.id.widget_refresh,
                    refreshPendingIntent
                )

                manager.updateAppWidget(id, views)
            }
        }

        private fun scheduleRefresh(context: Context) {
            val request =
                PeriodicWorkRequestBuilder<BatteryRefreshWorker>(
                    15, TimeUnit.MINUTES
                ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                REFRESH_WORK,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }
    }
}
