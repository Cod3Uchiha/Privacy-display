package com.cod3uchiha.privacydisplay

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/**
 * Watches only the foreground package name. It does not request or read window content.
 * The user must explicitly enable this service in Android Accessibility settings.
 */
class AppMonitorAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        if (!PrivacyState.isAutoEnabled(this)) return

        val packageName = event.packageName?.toString() ?: return
        val shouldActivate = packageName in PrivacyState.selectedApps(this)
        PrivacyState.setActive(this, PrivacyState.isManualEnabled(this) || shouldActivate)
    }

    override fun onInterrupt() = Unit
}
