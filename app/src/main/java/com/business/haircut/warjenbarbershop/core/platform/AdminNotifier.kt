package com.business.haircut.warjenbarbershop.core.platform

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

/**
 * Posts local Android notifications for confirmed bookings and completed haircuts.
 */
class AdminNotifier(private val context: Context) {

    private val channelId = "warjen_shop_alerts"

    fun notify(title: String, message: String) {
        runCatching {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            if (nm.getNotificationChannel(channelId) == null) {
                val channel = NotificationChannel(channelId, "WarJen Shop Alerts", NotificationManager.IMPORTANCE_HIGH)
                nm.createNotificationChannel(channel)
            }
            val notif = Notification.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setAutoCancel(true)
                .build()
            nm.notify((System.currentTimeMillis() % 100_000).toInt(), notif)
        }
    }
}
