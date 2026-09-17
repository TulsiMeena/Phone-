package com.example.launcher.util

import android.app.Activity
import android.app.role.RoleManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import com.example.launcher.ui.HomeLauncherActivity

object DefaultLauncherHelper {

    private const val TAG = "DefaultLauncherHelper"

    fun Context.findActivity(): Activity? {
        var current = this
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return null
    }

    /**
     * Checks if 3D Circular Home Launcher is currently the active default launcher on this phone.
     */
    fun isDefaultHome(context: Context): Boolean {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val roleManager = context.getSystemService(RoleManager::class.java)
                if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                    return roleManager.isRoleHeld(RoleManager.ROLE_HOME)
                }
            }

            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
            }
            val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.resolveActivity(
                    homeIntent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            }

            val defaultPackage = resolveInfo?.activityInfo?.packageName
            return defaultPackage == context.packageName
        } catch (_: Exception) {
            return false
        }
    }

    /**
     * Launches the native system default launcher prompt or settings.
     * Uses ActivityResultLauncher if provided (ensures RoleManager receives callingPackage),
     * or Activity.startActivityForResult as fallback.
     */
    fun launchSetDefaultHome(
        context: Context,
        resultLauncher: ActivityResultLauncher<Intent>? = null
    ): Boolean {
        if (isDefaultHome(context)) {
            Toast.makeText(context, "✓ 3D Circular Home Launcher is already active default!", Toast.LENGTH_SHORT).show()
            return true
        }

        // 1. Modern official Android RoleManager prompt (API 29+)
        // MUST be started with startActivityForResult or ActivityResultLauncher to avoid silent cancellation
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                val roleManager = context.getSystemService(RoleManager::class.java)
                if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                    val roleIntent = roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
                    if (resultLauncher != null) {
                        resultLauncher.launch(roleIntent)
                        return true
                    }
                    val activity = context.findActivity()
                    if (activity != null) {
                        activity.startActivityForResult(roleIntent, 9001)
                        return true
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "RoleManager invocation failed: ${e.message}")
            }
        }

        // 2. Direct Home Settings Action
        return openHomeSettings(context)
    }

    /**
     * Direct Settings -> Home App navigation with fallbacks across Android versions & OEMs.
     */
    fun openHomeSettings(context: Context): Boolean {
        // Attempt 1: Direct Android Home App Settings
        try {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                Toast.makeText(
                    context,
                    "Select '3D Circular Home Launcher' as Default Home App",
                    Toast.LENGTH_LONG
                ).show()
                return true
            }
        } catch (e: Exception) {
            Log.w(TAG, "ACTION_HOME_SETTINGS failed: ${e.message}")
        }

        // Attempt 2: Default Apps Settings (Android 8.0+)
        try {
            val intent = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
                if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                Toast.makeText(
                    context,
                    "Go to 'Home app' and choose '3D Circular Home Launcher'",
                    Toast.LENGTH_LONG
                ).show()
                return true
            }
        } catch (e: Exception) {
            Log.w(TAG, "ACTION_MANAGE_DEFAULT_APPS_SETTINGS failed: ${e.message}")
        }

        // Attempt 3: OEM Settings actions (MIUI, ColorOS, HyperOS, EMUI)
        val oemActions = listOf(
            "android.settings.HOME_SETTINGS",
            "android.settings.MANAGE_DEFAULT_APPS_SETTINGS",
            "com.android.settings.PREFERRED_APPLICATIONS"
        )
        for (action in oemActions) {
            try {
                val intent = Intent(action).apply {
                    if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (intent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(intent)
                    Toast.makeText(
                        context,
                        "Select '3D Circular Home Launcher' as Default Home",
                        Toast.LENGTH_LONG
                    ).show()
                    return true
                }
            } catch (_: Exception) {}
        }

        // Attempt 4: App Details page
        try {
            val appDetailsIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(appDetailsIntent)
            Toast.makeText(
                context,
                "Go to 'Default apps' -> 'Home app' and select 3D Circular Home",
                Toast.LENGTH_LONG
            ).show()
            return true
        } catch (e: Exception) {
            Log.w(TAG, "ACTION_APPLICATION_DETAILS_SETTINGS failed: ${e.message}")
        }

        // Attempt 5: System Chooser for Home Category
        try {
            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(homeIntent, "Select 3D Circular Home Launcher").apply {
                if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            return true
        } catch (_: Exception) {}

        // Final fallback: General settings
        try {
            val settingsIntent = Intent(Settings.ACTION_SETTINGS).apply {
                if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(settingsIntent)
            Toast.makeText(context, "Search for 'Default apps' -> 'Home app' to set launcher", Toast.LENGTH_LONG).show()
            return true
        } catch (_: Exception) {}

        return false
    }

    /**
     * Backward-compatible call for any remaining callsites
     */
    fun launchSetDefaultHomeFlow(context: Context): Boolean {
        return launchSetDefaultHome(context, null)
    }
}
