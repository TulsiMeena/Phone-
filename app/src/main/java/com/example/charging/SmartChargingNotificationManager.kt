package com.example.charging

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.model.SmartNotificationConfig
import java.util.concurrent.ConcurrentHashMap

class SmartChargingNotificationManager private constructor(private val context: Context) {

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
    private val lastNotificationTimestamps = ConcurrentHashMap<String, Long>()

    companion object {
        const val CHANNEL_ID = "channel_smart_charging_alerts"
        const val CHANNEL_NAME = "Smart Charging & Battery Alerts"

        const val NOTIF_ID_TARGET_REACHED = 2001
        const val NOTIF_ID_INTERRUPTED = 2002
        const val NOTIF_ID_HIGH_TEMP = 2003
        const val NOTIF_ID_FULL_CHARGE = 2004

        @Volatile
        private var INSTANCE: SmartChargingNotificationManager? = null

        fun getInstance(context: Context): SmartChargingNotificationManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SmartChargingNotificationManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Informative alerts for battery targets, temperatures, and charging events"
                enableLights(true)
                enableVibration(true)
            }
            notificationManager?.createNotificationChannel(channel)
        }
    }

    private fun canPostNotification(eventType: String, cooldownMinutes: Int): Boolean {
        val lastTime = lastNotificationTimestamps[eventType] ?: 0L
        val now = System.currentTimeMillis()
        val cooldownMs = cooldownMinutes * 60 * 1000L
        if (now - lastTime < cooldownMs) {
            return false
        }
        lastNotificationTimestamps[eventType] = now
        return true
    }

    fun resetCooldownForNewSession() {
        lastNotificationTimestamps.clear()
    }

    fun notifyTargetReached(batteryPct: Int, targetPct: Int, config: SmartNotificationConfig) {
        if (!config.enabled || !config.notifyTargetReached) return
        if (!canPostNotification("target_reached_$targetPct", config.cooldownMinutes)) return

        sendNotification(
            id = NOTIF_ID_TARGET_REACHED,
            title = "🎯 Smart Target Reached ($batteryPct%)",
            message = "Battery reached your configured $targetPct% target. Disconnect the charger manually when ready."
        )
    }

    fun notifyChargingInterrupted(batteryPct: Int, config: SmartNotificationConfig) {
        if (!config.enabled || !config.notifyChargingInterrupted) return
        if (!canPostNotification("charging_interrupted", config.cooldownMinutes)) return

        sendNotification(
            id = NOTIF_ID_INTERRUPTED,
            title = "🔌 Charging Interrupted",
            message = "Charging stopped unexpectedly at $batteryPct%."
        )
    }

    fun notifyHighTemperature(tempCelsius: Float, config: SmartNotificationConfig) {
        if (!config.enabled || !config.notifyHighTemperature) return
        if (!canPostNotification("high_temp", config.cooldownMinutes)) return

        sendNotification(
            id = NOTIF_ID_HIGH_TEMP,
            title = "🌡️ Elevated Battery Temperature",
            message = "Battery temperature is reported at %.1f°C. Visual effects scaled down for thermal protection.".format(tempCelsius)
        )
    }

    fun notifyChargingCompleted(config: SmartNotificationConfig) {
        if (!config.enabled || !config.notifyChargingCompleted) return
        if (!canPostNotification("charging_completed", config.cooldownMinutes)) return

        sendNotification(
            id = NOTIF_ID_FULL_CHARGE,
            title = "🔋 Battery Fully Charged (100%)",
            message = "Your device has reached full charge. You can safely disconnect your charger."
        )
    }

    private fun sendNotification(id: Int, title: String, message: String) {
        try {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
            )

            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_charging)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)

            NotificationManagerCompat.from(context).notify(id, builder.build())
        } catch (_: SecurityException) {
            // Permission not granted on Android 13+; graceful no-op
        } catch (_: Throwable) {}
    }
}
