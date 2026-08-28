package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.engine.PerformanceMetrics
import com.example.model.EdgeLightingConfig
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [34])
class GreetingScreenshotTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun home_screen_screenshot() {
        composeTestRule.setContent {
            MyApplicationTheme {
                HomeScreen(
                    config = EdgeLightingConfig(isEnabled = true),
                    hasOverlayPermission = true,
                    showPermissionDialog = false,
                    performanceMetrics = PerformanceMetrics(fps = 60.0f, frameTimeMs = 16.6f),
                    customGradients = emptyList(),
                    onToggleEdgeLighting = {},
                    onRequestPermission = {},
                    onApplyAndStartService = {},
                    onTestScreenFlare = {},
                    onOpenEffectSelector = {},
                    onOpenSettings = {},
                    onOpenGradientEditor = {},
                    onOpenPreview = {},
                    onOpenSmartTriggers = {},
                    onOpenChargingAnimation = {},
                    onOpenBatteryHealth = {},
                    onSelectEffect = {},
                    onApplyPreset = {}
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
    }
}
