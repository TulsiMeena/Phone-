package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.charging.BatteryHealthRepository
import com.example.data.EdgeLightingPreferences
import com.example.model.BatteryProtectionConfig
import com.example.model.ChargingSessionSummary
import com.example.model.GlowPreset
import com.example.model.SmartChargingMode
import com.example.model.SmartChargingTarget
import com.example.model.SpeedPreset
import com.example.model.ThicknessPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun readStringFromContext() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Edge Lighting", appName)
    }

    @Test
    fun testPreferencesSaveAndLoad() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = EdgeLightingPreferences.getInstance(context)

        val current = prefs.getConfig()
        val modified = current.copy(
            isEnabled = true,
            colorHex = 0xFFFF4081,
            brightness = 0.95f,
            thickness = ThicknessPreset.THICK,
            glow = GlowPreset.GLOW_75,
            speed = SpeedPreset.DOUBLE
        )
        prefs.updateConfig(modified)

        val updated = prefs.getConfig()
        assertTrue(updated.isEnabled)
        assertEquals(0xFFFF4081, updated.colorHex)
        assertEquals(0.95f, updated.brightness, 0.01f)
        assertEquals(ThicknessPreset.THICK, updated.thickness)
        assertEquals(GlowPreset.GLOW_75, updated.glow)
        assertEquals(SpeedPreset.DOUBLE, updated.speed)
    }

    @Test
    fun testBatteryHealthRepository() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = BatteryHealthRepository.getInstance(context)

        val initialConfig = repo.protectionConfig.value
        assertEquals(SmartChargingTarget.PCT_85, initialConfig.smartTarget)

        val newConfig = initialConfig.copy(
            smartChargingMode = SmartChargingMode.BATTERY_CARE,
            smartTarget = SmartChargingTarget.PCT_85,
            notifyTargetReached = true
        )
        repo.updateProtectionConfig(newConfig)
        assertEquals(SmartChargingMode.BATTERY_CARE, repo.protectionConfig.value.smartChargingMode)
        assertEquals(SmartChargingTarget.PCT_85, repo.protectionConfig.value.smartTarget)

        // Test saving charging session
        val session = ChargingSessionSummary(
            id = "test_session_1",
            startTimeMs = System.currentTimeMillis() - 3600000,
            endTimeMs = System.currentTimeMillis(),
            startBatteryPct = 20,
            endBatteryPct = 80,
            durationMinutes = 60,
            plugType = com.example.model.ChargingPlugType.AC,
            maxTemperatureCelsius = 35.5f,
            averageVoltageMv = 4150,
            maxCurrentUa = 2100000,
            targetReached = true
        )
        repo.addChargingSession(session)
        assertTrue(repo.chargingHistory.value.any { it.id == "test_session_1" })

        // Export JSON verification
        val json = repo.exportHistoryAsJson()
        assertTrue(json.contains("test_session_1"))

        // Export CSV verification
        val csv = repo.exportHistoryAsCsv()
        assertTrue(csv.contains("Start Time"))
        assertTrue(csv.contains("AC Power"))
    }
}
