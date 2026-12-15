package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.local.ViewingRequestEntity
import com.example.domain.ViewingDates

/**
 * Schedules a local reminder a little before the booked viewing time.
 * Uses an inexact alarm, so no special SCHEDULE_EXACT_ALARM permission is required.
 */
object ViewingReminderScheduler {
    private const val ACTION_VIEWING_REMINDER = "com.example.notifications.VIEWING_REMINDER"
    private const val EXTRA_REQUEST_ID = "extra_request_id"
    private const val EXTRA_APARTMENT_TITLE = "extra_apartment_title"
    private const val EXTRA_APARTMENT_ADDRESS = "extra_apartment_address"
    private const val EXTRA_DATE = "extra_date"
    private const val EXTRA_TIME = "extra_time"
    private const val REMINDER_OFFSET_MILLIS = 30 * 60 * 1000L

    fun schedule(context: Context, request: ViewingRequestEntity) {
        val viewingAt = ViewingDates.parseDateTime(request.preferredDate, request.preferredTime) ?: return
        val now = System.currentTimeMillis()
        val reminderAt = (viewingAt - REMINDER_OFFSET_MILLIS).coerceAtLeast(now)
        if (viewingAt <= now) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildPendingIntent(context, request)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderAt, pendingIntent)
        } else {
            @Suppress("DEPRECATION")
            alarmManager.set(AlarmManager.RTC_WAKEUP, reminderAt, pendingIntent)
        }
    }

    fun cancel(context: Context, requestId: Long) {
        val intent = Intent(context, ViewingReminderReceiver::class.java).apply {
            action = ACTION_VIEWING_REMINDER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode(requestId),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    private fun buildPendingIntent(context: Context, request: ViewingRequestEntity): PendingIntent {
        val intent = Intent(context, ViewingReminderReceiver::class.java).apply {
            action = ACTION_VIEWING_REMINDER
            putExtra(EXTRA_REQUEST_ID, request.id)
            putExtra(EXTRA_APARTMENT_TITLE, request.apartmentTitle)
            putExtra(EXTRA_APARTMENT_ADDRESS, request.apartmentAddress)
            putExtra(EXTRA_DATE, request.preferredDate)
            putExtra(EXTRA_TIME, request.preferredTime)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode(request.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun requestCode(requestId: Long): Int = requestId.hashCode()

    fun readRequestId(intent: Intent): Long = intent.getLongExtra(EXTRA_REQUEST_ID, 0L)
    fun readApartmentTitle(intent: Intent): String? = intent.getStringExtra(EXTRA_APARTMENT_TITLE)
    fun readApartmentAddress(intent: Intent): String? = intent.getStringExtra(EXTRA_APARTMENT_ADDRESS)
    fun readDate(intent: Intent): String? = intent.getStringExtra(EXTRA_DATE)
    fun readTime(intent: Intent): String? = intent.getStringExtra(EXTRA_TIME)
}
