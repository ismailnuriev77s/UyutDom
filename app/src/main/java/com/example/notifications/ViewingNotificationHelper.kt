package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object ViewingNotificationHelper {
    private const val CHANNEL_ID = "viewing_reminders_channel"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = context.getString(R.string.notification_channel_name)
            val descriptionText = context.getString(R.string.notification_channel_desc)
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showViewingConfirmation(
        context: Context,
        requestId: Long,
        apartmentTitle: String,
        address: String,
        date: String,
        time: String
    ) {
        show(
            context = context,
            requestId = requestId,
            title = "Просмотр запланирован: $date в $time",
            apartmentTitle = apartmentTitle,
            address = address,
            date = date,
            time = time
        )
    }

    fun showViewingReminder(
        context: Context,
        requestId: Long,
        apartmentTitle: String,
        address: String,
        date: String,
        time: String
    ) {
        show(
            context = context,
            requestId = requestId,
            title = "Напоминание о просмотре: $date в $time",
            apartmentTitle = apartmentTitle,
            address = address,
            date = date,
            time = time
        )
    }

    private fun show(
        context: Context,
        requestId: Long,
        title: String,
        apartmentTitle: String,
        address: String,
        date: String,
        time: String
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            requestId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText("$apartmentTitle • $address")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$title. Квартира «$apartmentTitle» ($address), $date в $time.")
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(requestId.toInt(), notification)
        } catch (_: SecurityException) {
            // Permission may have been revoked at runtime
        }
    }
}
