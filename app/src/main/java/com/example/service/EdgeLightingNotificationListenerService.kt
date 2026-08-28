package com.example.service

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.trigger.TriggerManager

class EdgeLightingNotificationListenerService : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn == null) return

        val pkgName = sbn.packageName ?: return

        // Ignore internal or system persistent non-alert notifications
        if (pkgName == packageName) return
        val notif = sbn.notification ?: return

        // Skip ongoing persistent foreground service notifications (like music players or progress bars) unless they are alerts
        val isOngoing = (notif.flags and Notification.FLAG_ONGOING_EVENT) != 0
        if (isOngoing && notif.priority < Notification.PRIORITY_HIGH) {
            return
        }

        val isImportant = notif.priority >= Notification.PRIORITY_HIGH ||
                (notif.category == Notification.CATEGORY_MESSAGE) ||
                (notif.category == Notification.CATEGORY_CALL)

        // Privacy rule: Only pass packageName and priority to TriggerManager, never sensitive text
        TriggerManager.getInstance(applicationContext).handleNotification(pkgName, isImportant)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
    }

    companion object {
        fun isNotificationAccessGranted(context: Context): Boolean {
            val componentName = ComponentName(context, EdgeLightingNotificationListenerService::class.java)
            val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
            return flat != null && flat.contains(componentName.flattenToString())
        }
    }
}
