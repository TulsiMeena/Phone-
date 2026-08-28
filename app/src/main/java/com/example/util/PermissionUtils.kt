package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.service.EdgeLightingService

object PermissionUtils {

    fun hasOverlayPermission(context: Context): Boolean {
        return Settings.canDrawOverlays(context)
    }

    fun hasNotificationListenerPermission(context: Context): Boolean {
        return com.example.service.EdgeLightingNotificationListenerService.isNotificationAccessGranted(context)
    }

    fun openNotificationListenerSettings(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            openOverlaySettings(context)
        }
    }

    fun requestOverlayPermission(context: Context) {
        openOverlaySettings(context)
    }

    fun openOverlaySettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val fallbackIntent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            try {
                context.startActivity(fallbackIntent)
            } catch (_: Exception) {
                openAppDetailsSettings(context)
            }
        }
    }

    fun openAppDetailsSettings(context: Context) {
        val appSettingsIntent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}")
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(appSettingsIntent)
        } catch (_: Exception) {}
    }

    fun startService(context: Context) {
        if (!hasOverlayPermission(context)) return
        try {
            val intent = Intent(context, EdgeLightingService::class.java).apply {
                action = EdgeLightingService.ACTION_START
            }
            ContextCompat.startForegroundService(context, intent)
        } catch (_: Exception) {}
    }

    fun stopService(context: Context) {
        try {
            val intent = Intent(context, EdgeLightingService::class.java).apply {
                action = EdgeLightingService.ACTION_STOP
            }
            context.startService(intent)
        } catch (_: Exception) {}
    }
}

