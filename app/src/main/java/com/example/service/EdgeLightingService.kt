package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.charging.ChargingManager
import com.example.data.EdgeLightingPreferences
import com.example.view.EdgeLightingOverlayView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

private data class ChargingObservationData(
    val isCharging: Boolean,
    val chargingConfig: com.example.model.ChargingAnimationConfig,
    val sessionState: com.example.model.ChargingSessionState,
    val adaptiveBrightness: Float,
    val thermalProfile: com.example.model.ChargingThermalProfile
)

class EdgeLightingService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var windowManager: WindowManager? = null
    private var overlayView: EdgeLightingOverlayView? = null
    private var isViewAttached = false

    private lateinit var preferences: EdgeLightingPreferences
    private lateinit var chargingManager: ChargingManager

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    // Battery optimization: Stop rendering while screen is off
                    overlayView?.stopAnimation()
                }
                Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT -> {
                    if (preferences.getConfig().isEnabled) {
                        overlayView?.startAnimation()
                    }
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        preferences = EdgeLightingPreferences.getInstance(this)
        chargingManager = ChargingManager.getInstance(this)
        windowManager = getSystemService(Context.WINDOW_SERVICE) as? WindowManager

        createNotificationChannel()
        registerScreenStateReceiver()
        observePreferences()
        observeChargingState()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: ACTION_START

        if (action == ACTION_STOP) {
            preferences.setEnabled(false)
            stopSelf()
            return START_NOT_STICKY
        }

        if (!Settings.canDrawOverlays(this)) {
            preferences.setEnabled(false)
            stopSelf()
            return START_NOT_STICKY
        }

        startForegroundNotification()
        setupOverlayView()

        return START_STICKY
    }

    private fun startForegroundNotification() {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            } else {
                0
            }
            startForeground(NOTIFICATION_ID, notification, fgsType)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val stopIntent = Intent(this, EdgeLightingService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Edge Lighting Active")
            .setContentText("Displaying edge lighting overlay. Tap to customize.")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(openAppPendingIntent)
            .addAction(0, "Turn Off", stopPendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Edge Lighting Overlay",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Foreground notification while edge lighting is running"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun setupOverlayView() {
        if (overlayView == null) {
            overlayView = EdgeLightingOverlayView(this).apply {
                setConfig(preferences.getConfig(), preferences.customGradientsFlow.value)
            }
        }

        if (!isViewAttached && windowManager != null && overlayView != null) {
            try {
                val layoutParams = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                            WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED or
                            WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS,
                    PixelFormat.TRANSLUCENT
                ).apply {
                    gravity = Gravity.TOP or Gravity.START
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        layoutInDisplayCutoutMode =
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                    }
                }

                windowManager?.addView(overlayView, layoutParams)
                isViewAttached = true
                overlayView?.startAnimation()
            } catch (_: Exception) {
                isViewAttached = false
            }
        }
    }

    private fun removeOverlayView() {
        if (isViewAttached && windowManager != null && overlayView != null) {
            try {
                overlayView?.stopAnimation()
                windowManager?.removeView(overlayView)
            } catch (_: Exception) {
                // View already detached
            } finally {
                isViewAttached = false
            }
        }
    }

    private fun observePreferences() {
        serviceScope.launch {
            combine(
                preferences.configFlow,
                preferences.customGradientsFlow,
                activeTriggerConfigFlow
            ) { config, gradients, triggerConfig ->
                Triple(config, gradients, triggerConfig)
            }.collect { (config, gradients, triggerConfig) ->
                val effectiveConfig = triggerConfig ?: if (config.isEnabled) config else null

                // If charging is currently active, charging mode takes visual precedence
                if (chargingManager.isChargingActive.value) {
                    if (!isViewAttached) {
                        setupOverlayView()
                    }
                    return@collect
                }

                if (effectiveConfig == null) {
                    removeOverlayView()
                    stopSelf()
                } else {
                    if (!isViewAttached) {
                        setupOverlayView()
                    }
                    overlayView?.setChargingMode(false)
                    overlayView?.setConfig(effectiveConfig, gradients)
                }
            }
        }
    }

    private fun observeChargingState() {
        serviceScope.launch {
            combine(
                chargingManager.isChargingActive,
                chargingManager.chargingConfig,
                chargingManager.sessionState,
                chargingManager.adaptiveBrightnessFactor,
                chargingManager.activeThermalProfile
            ) { isCharging, chargingConfig, sessionState, adaptiveBrightness, thermalProfile ->
                ChargingObservationData(isCharging, chargingConfig, sessionState, adaptiveBrightness, thermalProfile)
            }.collect { data ->
                if (data.isCharging && data.chargingConfig.isEnabled) {
                    if (!isViewAttached) {
                        setupOverlayView()
                    }
                    overlayView?.setChargingMode(
                        true,
                        data.chargingConfig,
                        data.sessionState,
                        data.adaptiveBrightness,
                        data.thermalProfile
                    )
                } else {
                    overlayView?.setChargingMode(false)
                    // If normal edge lighting is not enabled, remove overlay
                    if (!preferences.getConfig().isEnabled && activeTriggerConfigFlow.value == null) {
                        removeOverlayView()
                        stopSelf()
                    } else {
                        overlayView?.setConfig(preferences.getConfig(), preferences.customGradientsFlow.value)
                    }
                }
            }
        }

        serviceScope.launch {
            chargingManager.fullBatteryCelebrationTrigger.collect { isCelebration ->
                if (isCelebration) {
                    overlayView?.triggerChargingCelebration()
                }
            }
        }

        serviceScope.launch {
            chargingManager.targetReachedTrigger.collect { isTargetReached ->
                if (isTargetReached) {
                    val config = chargingManager.protectionConfig.value
                    overlayView?.triggerTargetCelebration(
                        effect = config.targetEffect,
                        colorMode = config.targetColorMode,
                        customColor = config.customTargetColorHex
                    )
                }
            }
        }
    }

    private fun registerScreenStateReceiver() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        registerReceiver(screenReceiver, filter)
    }

    override fun onDestroy() {
        try {
            unregisterReceiver(screenReceiver)
        } catch (_: Exception) {}

        removeOverlayView()
        overlayView = null
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START = "com.example.service.ACTION_START"
        const val ACTION_STOP = "com.example.service.ACTION_STOP"
        private const val CHANNEL_ID = "edge_lighting_overlay_channel"
        private const val NOTIFICATION_ID = 1001

        private val activeTriggerConfigFlow = kotlinx.coroutines.flow.MutableStateFlow<com.example.model.EdgeLightingConfig?>(null)

        fun applyTriggerConfig(config: com.example.model.EdgeLightingConfig?) {
            activeTriggerConfigFlow.value = config
        }
    }
}
