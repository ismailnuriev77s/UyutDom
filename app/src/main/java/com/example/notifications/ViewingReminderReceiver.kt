package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ViewingReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val requestId = ViewingReminderScheduler.readRequestId(intent)
        val apartmentTitle = ViewingReminderScheduler.readApartmentTitle(intent) ?: return
        val address = ViewingReminderScheduler.readApartmentAddress(intent) ?: return
        val date = ViewingReminderScheduler.readDate(intent) ?: return
        val time = ViewingReminderScheduler.readTime(intent) ?: return

        ViewingNotificationHelper.showViewingReminder(
            context = context,
            requestId = requestId,
            apartmentTitle = apartmentTitle,
            address = address,
            date = date,
            time = time
        )
    }
}
