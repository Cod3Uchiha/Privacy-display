package com.cod3uchiha.privacydisplay

import android.content.ComponentName
import android.content.Context
import android.service.quicksettings.TileService

object PrivacyState {
    private const val PREFS = "privacy_display_settings"
    private const val KEY_MANUAL = "manual_enabled"
    private const val KEY_ACTIVE = "active"
    private const val KEY_AUTO = "auto_enabled"
    private const val KEY_MAX = "maximum_privacy"
    private const val KEY_APPS = "selected_apps"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isActive(context: Context): Boolean = prefs(context).getBoolean(KEY_ACTIVE, false)
    fun isManualEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_MANUAL, false)
    fun isAutoEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_AUTO, false)
    fun isMaximum(context: Context): Boolean = prefs(context).getBoolean(KEY_MAX, false)
    fun setAutoEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit()
            .putBoolean(KEY_AUTO, enabled)
            .putBoolean(KEY_ACTIVE, isManualEnabled(context))
            .apply()
        requestTileUpdate(context)
    }
    fun setMaximum(context: Context, enabled: Boolean) = prefs(context).edit().putBoolean(KEY_MAX, enabled).apply()

    fun selectedApps(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_APPS, emptySet())?.toSet() ?: emptySet()

    fun setSelectedApps(context: Context, apps: Set<String>) {
        prefs(context).edit().putStringSet(KEY_APPS, apps.toSet()).apply()
    }

    fun setManualEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit()
            .putBoolean(KEY_MANUAL, enabled)
            .putBoolean(KEY_ACTIVE, enabled)
            .apply()
        requestTileUpdate(context)
    }

    fun setActive(context: Context, enabled: Boolean) {
        if (isActive(context) == enabled) return
        prefs(context).edit().putBoolean(KEY_ACTIVE, enabled).apply()
        requestTileUpdate(context)
    }

    fun requestTileUpdate(context: Context) {
        runCatching {
            TileService.requestListeningState(
                context,
                ComponentName(context, PrivacyTileService::class.java)
            )
        }
    }
}
