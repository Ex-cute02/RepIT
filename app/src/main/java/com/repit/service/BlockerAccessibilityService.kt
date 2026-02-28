package com.repit.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.repit.core.TimeBank
import com.repit.ui.block.BlockScreenActivity

/**
 * AccessibilityService that detects when Instagram enters the foreground.
 * If the user has no remaining time, it launches the block screen overlay.
 * If the user has time, it starts the countdown timer service.
 */
class BlockerAccessibilityService : AccessibilityService() {

    private var instagramInForeground = false

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val packageName = event.packageName?.toString() ?: return

        if (packageName == INSTAGRAM_PACKAGE) {
            if (!instagramInForeground) {
                instagramInForeground = true
                handleInstagramOpened()
            }
        } else {
            if (instagramInForeground) {
                instagramInForeground = false
                handleInstagramClosed()
            }
        }
    }

    private fun handleInstagramOpened() {
        val remaining = TimeBank.getRemainingSeconds()
        if (remaining <= 0) {
            // No time — block immediately
            launchBlockScreen()
        } else {
            // Start countdown timer
            TimerForegroundService.start(this)
        }
    }

    private fun handleInstagramClosed() {
        // Stop the countdown service when user leaves Instagram
        TimerForegroundService.stop(this)
    }

    private fun launchBlockScreen() {
        val intent = Intent(this, BlockScreenActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        startActivity(intent)
    }

    override fun onInterrupt() {
        // Required override
    }

    override fun onDestroy() {
        instagramInForeground = false
        super.onDestroy()
    }

    companion object {
        private const val INSTAGRAM_PACKAGE = "com.instagram.android"
    }
}
