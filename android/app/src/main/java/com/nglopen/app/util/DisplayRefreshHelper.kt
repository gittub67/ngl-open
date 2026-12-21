package com.nglopen.app.util

import android.app.Activity
import android.os.Build
import kotlin.math.abs

object DisplayRefreshHelper {
    val supportedOptions = listOf(60, 75, 90, 120)

    fun getDeviceMaxRefreshRate(activity: Activity): Float {
        val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            activity.display
        } else {
            @Suppress("DEPRECATION")
            activity.windowManager.defaultDisplay
        } ?: return 60f

        return display.supportedModes.maxOfOrNull { it.refreshRate } ?: display.refreshRate
    }

    fun applyPreferredFps(activity: Activity, targetFps: Int) {
        val window = activity.window ?: return
        val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            activity.display
        } else {
            @Suppress("DEPRECATION")
            activity.windowManager.defaultDisplay
        } ?: return

        val desired = targetFps.toFloat()
        val modes = display.supportedModes
        val bestMode = modes
            .filter { it.refreshRate <= desired + 1f }
            .minByOrNull { abs(it.refreshRate - desired) }
            ?: modes.maxByOrNull { it.refreshRate }

        val lp = window.attributes
        lp.preferredRefreshRate = desired
        if (bestMode != null) {
            lp.preferredDisplayModeId = bestMode.modeId
        }
        window.attributes = lp
    }
}
