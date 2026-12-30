package com.example

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ActivityInfo
import android.view.Surface
import android.view.WindowManager
import androidx.test.core.app.ApplicationProvider
import com.example.model.PermissionSnapshot
import com.example.model.RotationMode
import com.example.model.ServiceStatus
import com.example.service.AnyRotateNotificationHelper
import com.example.system.PermissionManager
import com.example.system.ReversePortraitOverlay
import com.example.system.RotationManager
import com.example.system.UpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class AnyRotateUnitTest {

    @Test
    fun allFiveModesMapToCorrectSurfaceAndActivityOrientations() {
        assertEquals("AnyAuto", RotationMode.AUTO.displayName)
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR, RotationMode.AUTO.screenOrientation)
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, RotationMode.PORTRAIT.screenOrientation)
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT, RotationMode.REVERSE_PORTRAIT.screenOrientation)
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE, RotationMode.LANDSCAPE.screenOrientation)
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE, RotationMode.REVERSE_LANDSCAPE.screenOrientation)

        assertNull(RotationManager.surfaceRotationFor(RotationMode.AUTO, RotationManager.NaturalOrientation.PORTRAIT))
        assertEquals(Surface.ROTATION_0, RotationManager.surfaceRotationFor(RotationMode.PORTRAIT, RotationManager.NaturalOrientation.PORTRAIT))
        assertEquals(Surface.ROTATION_180, RotationManager.surfaceRotationFor(RotationMode.REVERSE_PORTRAIT, RotationManager.NaturalOrientation.PORTRAIT))
        assertEquals(Surface.ROTATION_90, RotationManager.surfaceRotationFor(RotationMode.LANDSCAPE, RotationManager.NaturalOrientation.PORTRAIT))
        assertEquals(Surface.ROTATION_270, RotationManager.surfaceRotationFor(RotationMode.REVERSE_LANDSCAPE, RotationManager.NaturalOrientation.PORTRAIT))

        assertEquals(Surface.ROTATION_90, RotationManager.reversePortraitSurfaceRotation(RotationManager.NaturalOrientation.LANDSCAPE))
    }

    @Test
    fun overlayLayoutParamsMatchRequestedModeWithoutBlockingTouch() {
        RotationMode.entries.forEach { mode ->
            val params = ReversePortraitOverlay.createLayoutParams(mode)
            assertEquals(mode.screenOrientation, params.screenOrientation)
            assertEquals(1, params.width)
            assertEquals(1, params.height)
            assertTrue("Alpha must be > 0f so Vivo/Android WMS respects orientation", params.alpha > 0f)
            assertTrue("Alpha must stay below Android 12+ 0.8f touch-pass threshold", params.alpha <= 0.8f)
            assertTrue((params.flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE) != 0)
            assertTrue((params.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE) != 0)
            assertTrue((params.flags and WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED) != 0)
            assertEquals(0, params.flags and WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)
        }
    }

    @Test
    fun vivoManufacturerDetectionMatchesVivoAndIqoo() {
        assertTrue(PermissionManager.isVivoManufacturer("vivo"))
        assertTrue(PermissionManager.isVivoManufacturer("Vivo"))
        assertTrue(PermissionManager.isVivoManufacturer("iQOO"))
        assertFalse(PermissionManager.isVivoManufacturer("Samsung"))
        assertFalse(PermissionManager.isVivoManufacturer(null))
    }

    @Test
    fun displayRotationFormatsClearly() {
        assertEquals("Reverse Portrait (180°)", RotationManager.formatDisplayRotation(Surface.ROTATION_180))
        assertEquals("Portrait (0°)", RotationManager.formatDisplayRotation(Surface.ROTATION_0))
        assertEquals("Landscape (90°)", RotationManager.formatDisplayRotation(Surface.ROTATION_90))
        assertEquals("Reverse Landscape (270°)", RotationManager.formatDisplayRotation(Surface.ROTATION_270))
    }

    @Test
    fun permissionSnapshotRequiresOverlayAndNotifications() {
        assertFalse(PermissionSnapshot().canEnforceReversePortrait)
        assertFalse(PermissionSnapshot(overlayGranted = true, notificationsGranted = false).canEnforceReversePortrait)
        assertFalse(PermissionSnapshot(overlayGranted = false, notificationsGranted = true).canEnforceReversePortrait)
        assertTrue(PermissionSnapshot(overlayGranted = true, notificationsGranted = true).canEnforceReversePortrait)
    }

    @Test
    fun activeNotificationIsPinnedSingleIdAndCancelsCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val helper = AnyRotateNotificationHelper(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val shadowNm = shadowOf(nm)

        // Switching across orientations keeps only a single ongoing, non-clearable notification
        helper.updateActiveNotification(RotationMode.AUTO)
        helper.updateActiveNotification(RotationMode.REVERSE_LANDSCAPE)
        assertEquals(1, shadowNm.allNotifications.size)

        val notification = shadowNm.allNotifications.first()
        assertEquals("AnyRotate – Active", notification.extras.getString(Notification.EXTRA_TITLE))
        assertEquals(RotationMode.REVERSE_LANDSCAPE.displayName, notification.extras.getString(Notification.EXTRA_TEXT))
        assertTrue((notification.flags and Notification.FLAG_ONGOING_EVENT) != 0)
        assertTrue((notification.flags and Notification.FLAG_NO_CLEAR) != 0)
        assertNotNull("deleteIntent must re-pin if dismissed while active", notification.deleteIntent)

        // Deactivating cancels the notification immediately
        helper.cancelActiveNotification()
        assertEquals(0, shadowNm.allNotifications.size)
        assertEquals("Inactive", ServiceStatus.INACTIVE.label)
    }

    @Test
    fun updateCheckerComparesVersionsAccurately() {
        assertTrue(UpdateChecker.isNewerVersion("v1.1", "1.0"))
        assertTrue(UpdateChecker.isNewerVersion("v1.0.1", "1.0"))
        assertTrue(UpdateChecker.isNewerVersion("2.0.0", "1.9.9"))
        assertFalse(UpdateChecker.isNewerVersion("v1.0", "1.0"))
        assertFalse(UpdateChecker.isNewerVersion("v1.0.0", "1.0"))
        assertFalse(UpdateChecker.isNewerVersion("v0.9.5", "1.0"))
    }
}
