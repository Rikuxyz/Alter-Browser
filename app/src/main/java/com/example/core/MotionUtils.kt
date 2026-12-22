package com.example.core

import android.content.Context
import android.provider.Settings

/**
 * Checks Android's system reduced motion preference (animator duration scale == 0).
 */
object MotionUtils {
    fun isSystemReducedMotion(context: Context): Boolean {
        return runCatching {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
            scale == 0f
        }.getOrDefault(false)
    }
}
