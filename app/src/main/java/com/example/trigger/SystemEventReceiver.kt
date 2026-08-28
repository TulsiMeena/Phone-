package com.example.trigger

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.telephony.TelephonyManager
import com.example.model.TriggerType

class SystemEventReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return

        val triggerManager = TriggerManager.getInstance(context)

        when (intent.action) {
            Intent.ACTION_POWER_CONNECTED -> {
                triggerManager.handleChargingState(isCharging = true, chargeType = "Cable / Wireless")
            }

            Intent.ACTION_POWER_DISCONNECTED -> {
                triggerManager.handleChargingState(isCharging = false)
            }

            Intent.ACTION_BATTERY_CHANGED -> {
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL

                if (level >= 0 && scale > 0) {
                    val batteryPct = (level * 100) / scale
                    triggerManager.handleBatteryLevel(batteryPct, isCharging)
                }
            }

            Intent.ACTION_BATTERY_LOW -> {
                triggerManager.handleBatteryLevel(15, isCharging = false)
            }

            Intent.ACTION_SCREEN_ON -> {
                triggerManager.handleScreenEvent(TriggerType.SCREEN_ON)
            }

            Intent.ACTION_USER_PRESENT -> {
                triggerManager.handleScreenEvent(TriggerType.SCREEN_UNLOCK)
            }

            TelephonyManager.ACTION_PHONE_STATE_CHANGED -> {
                val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)
                if (state == TelephonyManager.EXTRA_STATE_RINGING) {
                    val incomingNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER) ?: "Incoming"
                    triggerManager.handleIncomingCall(incomingNumber)
                } else if (state == TelephonyManager.EXTRA_STATE_IDLE) {
                    triggerManager.stopActiveSession(status = "Call Ended")
                }
            }
        }
    }
}
