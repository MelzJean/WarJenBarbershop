package com.business.haircut.warjenbarbershop.core.platform

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.core.content.ContextCompat
import com.business.haircut.warjenbarbershop.R

/**
 * Posts local Android notifications for confirmed bookings and completed haircuts.
 */
class AdminNotifier(private val context: Context) {

    private val channelId = "warjen_shop_alerts"
    private val largeLogoBitmap: Bitmap? by lazy { renderBrandLogoBitmap() }

    fun notify(title: String, message: String) {
        runCatching {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            if (nm.getNotificationChannel(channelId) == null) {
                val channel = NotificationChannel(channelId, "WarJen Shop Alerts", NotificationManager.IMPORTANCE_HIGH)
                nm.createNotificationChannel(channel)
            }
            val builder = Notification.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_warjen_notification)
                .setColor(0xFFD9A85E.toInt())
                .setContentTitle(title)
                .setContentText(message)
                .setAutoCancel(true)
            largeLogoBitmap?.let(builder::setLargeIcon)
            nm.notify((System.currentTimeMillis() % 100_000).toInt(), builder.build())
        }
    }

    private fun renderBrandLogoBitmap(): Bitmap? = runCatching {
        val drawable = ContextCompat.getDrawable(context, R.drawable.ic_warjen_logo) ?: return null
        val sizePx = 128
        Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888).also { bmp ->
            val canvas = Canvas(bmp)
            drawable.setBounds(0, 0, sizePx, sizePx)
            drawable.draw(canvas)
        }
    }.getOrNull()
}
