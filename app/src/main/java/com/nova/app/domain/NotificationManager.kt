package com.nova.app.domain

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.nova.app.R
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat

class NovaNotificationManager(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "nova_retention_channel"
        const val CHANNEL_NAME = "Nova Updates"
        const val NOTIFICATION_ID = 1001
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = "Notifications for matches and updates"
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun sendNotification(title: String, message: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // Permission not granted, cannot send notification
                return
            }
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Using system icon for now
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(context)) {
            notify(System.currentTimeMillis().toInt(), builder.build())
        }
    }

    fun sendMatchNotification(name: String, percentage: Int) {
        sendNotification(
            "Eşleşme Var! 🎉",
            "Tebrikler! $name ile %$percentage uyumlusun! Hemen sohbete başla."
        )
    }

    fun sendLimitResetNotification() {
        sendNotification(
            "Hakların Yenilendi 🔄",
            "Günlük kaydırma hakların doldu. Yeni adaylar seni bekliyor!"
        )
    }

    fun sendInactivityNotification() {
        sendNotification(
            "Seni Özledik 👋",
            "Bugün 3 yeni kişi katıldı. Onları kaçırmak istemezsin diye düşündük."
        )
    }
}
