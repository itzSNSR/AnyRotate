package com.example.system

import android.content.Context
import android.content.res.Configuration
import android.hardware.display.DisplayManager
import android.os.Build
import android.provider.Settings
import android.view.Display
import android.view.Surface
import android.view.WindowManager
import com.example.model.RotationMode
import com.example.model.SystemRotationSnapshot

class RotationManager(private val context: Context) {

    enum class NaturalOrientation {
        PORTRAIT,
        LANDSCAPE,
    }

    fun readCurrentSystemSnapshot(): SystemRotationSnapshot? = try {
        val cr = context.contentResolver
        SystemRotationSnapshot(
            accelerometerRotation = Settings.System.getInt(
                cr,
                Settings.System.ACCELEROMETER_ROTATION,
                1,
            ),
            userRotation = Settings.System.getInt(
                cr,
                Settings.System.USER_ROTATION,
                Surface.ROTATION_0,
            ),
        )
    } catch (_: Throwable) {
        null
    }

    fun readCurrentDisplayRotation(): Int {
        val dm = context.getSystemService(DisplayManager::class.java)
        return dm?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
    }

    fun detectNaturalOrientation(): NaturalOrientation {
        val rotation = readCurrentDisplayRotation()
        val configOrientation = context.resources.configuration.orientation
        if (configOrientation != Configuration.ORIENTATION_UNDEFINED) {
            val naturalAngle = rotation == Surface.ROTATION_0 || rotation == Surface.ROTATION_180
            return if (naturalAngle) {
                if (configOrientation == Configuration.ORIENTATION_LANDSCAPE) {
                    NaturalOrientation.LANDSCAPE
                } else {
                    NaturalOrientation.PORTRAIT
                }
            } else {
                if (configOrientation == Configuration.ORIENTATION_LANDSCAPE) {
                    NaturalOrientation.PORTRAIT
                } else {
                    NaturalOrientation.LANDSCAPE
                }
            }
        }

        val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        if (wm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = wm.maximumWindowMetrics.bounds
            val naturalAngle = rotation == Surface.ROTATION_0 || rotation == Surface.ROTATION_180
            val wide = bounds.width() > bounds.height()
            return if (naturalAngle == wide) NaturalOrientation.LANDSCAPE else NaturalOrientation.PORTRAIT
        }
        return NaturalOrientation.PORTRAIT
    }

    fun expectedSurfaceRotation(
        mode: RotationMode,
        naturalOrientation: NaturalOrientation = detectNaturalOrientation(),
    ): Int? = surfaceRotationFor(mode, naturalOrientation)

    fun applySystemSettingForMode(mode: RotationMode): SystemRotationSnapshot? {
        if (!Settings.System.canWrite(context)) return null
        val target = if (mode == RotationMode.AUTO) {
            SystemRotationSnapshot(accelerometerRotation = 1, userRotation = Surface.ROTATION_0)
        } else {
            SystemRotationSnapshot(
                accelerometerRotation = 0,
                userRotation = expectedSurfaceRotation(mode) ?: Surface.ROTATION_0,
            )
        }
        return if (writeSnapshot(target)) target else null
    }

    fun restoreSnapshotSafely(
        original: SystemRotationSnapshot?,
        lastWritten: SystemRotationSnapshot?,
        forceAutoRotateIfMissing: Boolean = false,
    ): Boolean {
        if (!Settings.System.canWrite(context)) return false
        val target = original ?: if (forceAutoRotateIfMissing) {
            SystemRotationSnapshot(accelerometerRotation = 1, userRotation = Surface.ROTATION_0)
        } else {
            return false
        }
        val current = readCurrentSystemSnapshot()
        if (lastWritten != null && current != null && current != lastWritten) {
            return false
        }
        if (current == target) return true
        return writeSnapshot(target)
    }

    fun enableSystemAutoRotate(): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return writeSnapshot(
            SystemRotationSnapshot(accelerometerRotation = 1, userRotation = Surface.ROTATION_0),
        )
    }

    private fun writeSnapshot(snapshot: SystemRotationSnapshot): Boolean = try {
        val cr = context.contentResolver
        Settings.System.putInt(
            cr,
            Settings.System.ACCELEROMETER_ROTATION,
            snapshot.accelerometerRotation,
        )
        if (snapshot.accelerometerRotation == 0) {
            Settings.System.putInt(
                cr,
                Settings.System.USER_ROTATION,
                snapshot.userRotation,
            )
        }
        true
    } catch (_: Throwable) {
        false
    }

    companion object {
        fun surfaceRotationFor(
            mode: RotationMode,
            naturalOrientation: NaturalOrientation,
        ): Int? = when (mode) {
            RotationMode.AUTO -> null
            RotationMode.PORTRAIT -> if (naturalOrientation == NaturalOrientation.PORTRAIT) {
                Surface.ROTATION_0
            } else {
                Surface.ROTATION_270
            }
            RotationMode.REVERSE_PORTRAIT -> if (naturalOrientation == NaturalOrientation.PORTRAIT) {
                Surface.ROTATION_180
            } else {
                Surface.ROTATION_90
            }
            RotationMode.LANDSCAPE -> if (naturalOrientation == NaturalOrientation.PORTRAIT) {
                Surface.ROTATION_90
            } else {
                Surface.ROTATION_0
            }
            RotationMode.REVERSE_LANDSCAPE -> if (naturalOrientation == NaturalOrientation.PORTRAIT) {
                Surface.ROTATION_270
            } else {
                Surface.ROTATION_180
            }
        }

        fun reversePortraitSurfaceRotation(naturalOrientation: NaturalOrientation): Int =
            surfaceRotationFor(RotationMode.REVERSE_PORTRAIT, naturalOrientation) ?: Surface.ROTATION_180

        fun formatDisplayRotation(
            surfaceRotation: Int,
            naturalOrientation: NaturalOrientation = NaturalOrientation.PORTRAIT,
        ): String {
            return if (naturalOrientation == NaturalOrientation.PORTRAIT) {
                when (surfaceRotation) {
                    Surface.ROTATION_0 -> "Portrait (0°)"
                    Surface.ROTATION_90 -> "Landscape (90°)"
                    Surface.ROTATION_180 -> "Reverse Portrait (180°)"
                    Surface.ROTATION_270 -> "Reverse Landscape (270°)"
                    else -> "Unknown"
                }
            } else {
                when (surfaceRotation) {
                    Surface.ROTATION_0 -> "Landscape (0°)"
                    Surface.ROTATION_90 -> "Reverse Portrait (90°)"
                    Surface.ROTATION_180 -> "Reverse Landscape (180°)"
                    Surface.ROTATION_270 -> "Portrait (270°)"
                    else -> "Unknown"
                }
            }
        }
    }
}
