package com.example.system

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.os.Build
import android.provider.Settings
import android.view.Display
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import com.example.model.RotationMode

/**
 * Attaches a transparent 1x1 non-interactive TYPE_APPLICATION_OVERLAY anchor window with
 * the requested ActivityInfo screenOrientation constant (Portrait 0°, Reverse Portrait 180°,
 * Landscape 90°, Reverse Landscape 270°).
 *
 * Key Vivo / Funtouch OS & Android 12-16 reliability fixes:
 * - Uses a display-bound WindowContext on API 30+ so the overlay token stays valid after
 *   the launching Activity closes via Back or Home.
 * - Uses params.alpha = 0.01f (non-zero, yet far below Android 12's 0.8f untrusted-touch
 *   threshold) and view.alpha = 1f with Color.TRANSPARENT background so WindowManagerService
 *   never treats the overlay as an invisible/ignored zero-alpha window once the app leaves
 *   the foreground.
 * - Drops FLAG_LAYOUT_NO_LIMITS and includes FLAG_HARDWARE_ACCELERATED for consistent
 *   orientation arbitration over launchers and portrait-locked apps.
 * - Provides reattach() to push the overlay back to top Z-order if an OEM temporarily
 *   overrides display rotation.
 */
class ReversePortraitOverlay(private val context: Context) {

    private val overlayContext: Context = createOverlayWindowContext(context)
    private val windowManager: WindowManager =
        overlayContext.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    private var overlayView: View? = null
    private var currentMode: RotationMode? = null

    val isAttached: Boolean
        get() = overlayView != null

    val activeMode: RotationMode?
        get() = currentMode

    fun applyMode(mode: RotationMode): Result<Unit> {
        if (!Settings.canDrawOverlays(context)) {
            detach()
            return Result.failure(SecurityException("Display over other apps permission is not granted."))
        }

        val params = createLayoutParams(mode)
        val existing = overlayView
        if (existing != null) {
            return try {
                windowManager.updateViewLayout(existing, params)
                currentMode = mode
                Result.success(Unit)
            } catch (_: Throwable) {
                detach()
                attachNewView(params, mode)
            }
        }
        return attachNewView(params, mode)
    }

    /**
     * Forces a fresh remove + add cycle so WindowManager places the overlay back on top of
     * other TYPE_APPLICATION_OVERLAY windows and re-evaluates display orientation.
     */
    fun reattach(mode: RotationMode): Result<Unit> {
        if (!Settings.canDrawOverlays(context)) {
            detach()
            return Result.failure(SecurityException("Display over other apps permission is not granted."))
        }
        detach()
        return attachNewView(createLayoutParams(mode), mode)
    }

    private fun attachNewView(params: WindowManager.LayoutParams, mode: RotationMode): Result<Unit> {
        val view = View(overlayContext).apply {
            setBackgroundColor(Color.TRANSPARENT)
            alpha = 1f
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            isFocusable = false
            isClickable = false
        }
        return try {
            windowManager.addView(view, params)
            overlayView = view
            currentMode = mode
            Result.success(Unit)
        } catch (t: Throwable) {
            overlayView = null
            currentMode = null
            Result.failure(t)
        }
    }

    fun detach() {
        val view = overlayView ?: run {
            currentMode = null
            return
        }
        overlayView = null
        currentMode = null
        runCatching { windowManager.removeViewImmediate(view) }
            .onFailure { runCatching { windowManager.removeView(view) } }
    }

    companion object {
        const val OVERLAY_WINDOW_ALPHA = 0.01f

        private fun createOverlayWindowContext(baseContext: Context): Context {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                try {
                    val dm = baseContext.getSystemService(DisplayManager::class.java)
                    val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
                    if (display != null) {
                        return baseContext.createWindowContext(
                            display,
                            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                            null,
                        )
                    }
                } catch (_: Throwable) {
                    // Fallback to base context when window context creation is unavailable
                }
            }
            return baseContext
        }

        fun createLayoutParams(mode: RotationMode): WindowManager.LayoutParams {
            val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            }

            return WindowManager.LayoutParams(
                1,
                1,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                PixelFormat.TRANSLUCENT,
            ).apply {
                title = "AnyRotateOverlay"
                gravity = Gravity.TOP or Gravity.START
                x = 0
                y = 0
                alpha = OVERLAY_WINDOW_ALPHA
                screenOrientation = mode.screenOrientation
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
        }

        fun createReversePortraitLayoutParams(): WindowManager.LayoutParams =
            createLayoutParams(RotationMode.REVERSE_PORTRAIT)
    }
}
