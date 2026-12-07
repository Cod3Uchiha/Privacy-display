package com.cod3uchiha.privacydisplay

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView

class SettingsActivity : Activity() {
    private lateinit var root: LinearLayout
    private lateinit var statusText: TextView
    private lateinit var autoSwitch: Switch
    private lateinit var maximumSwitch: Switch
    private lateinit var appSummary: TextView

    private val selectedApps: MutableSet<String>
        get() = PrivacyState.selectedApps(this).toMutableSet()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::root.isInitialized) refreshStatus()
    }

    private fun buildScreen() {
        val scroll = ScrollView(this)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(28))
            setBackgroundColor(0xFFF7F5FA.toInt())
        }
        scroll.addView(root)
        setContentView(scroll)

        addText("Privacy Display", 28f, true, 0xFF1C1B1F.toInt())
        addText("Quick Panel controls and automatic app profiles", 14f, false, 0xFF625F67.toInt(), 8)

        statusText = addText("Privacy Display is off", 16f, true, 0xFF1C1B1F.toInt(), 22)
        addDivider()

        autoSwitch = Switch(this).apply {
            text = "Automatic activation"
            textSize = 16f
            setTextColor(0xFF1C1B1F.toInt())
            isChecked = PrivacyState.isAutoEnabled(this@SettingsActivity)
            setOnCheckedChangeListener { _, checked ->
                PrivacyState.setAutoEnabled(this@SettingsActivity, checked)
                refreshStatus()
            }
        }
        addView(autoSwitch, topMargin = 12)
        addText("When enabled, the app checks the foreground app name and activates the selected profile. Android requires you to enable the companion Accessibility service.", 13f, false, 0xFF625F67.toInt(), 4)

        val accessibilityButton = makeButton("Enable app detection") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        addView(accessibilityButton, topMargin = 8)

        val chooseAppsButton = makeButton("Choose apps") { showAppPicker() }
        addView(chooseAppsButton, topMargin = 8)
        appSummary = addText("No apps selected", 13f, false, 0xFF625F67.toInt(), 4)

        addDivider(22)
        maximumSwitch = Switch(this).apply {
            text = "Maximum privacy mode"
            textSize = 16f
            setTextColor(0xFF1C1B1F.toInt())
            isChecked = PrivacyState.isMaximum(this@SettingsActivity)
            setOnCheckedChangeListener { _, checked ->
                PrivacyState.setMaximum(this@SettingsActivity, checked)
                refreshStatus()
            }
        }
        addView(maximumSwitch, topMargin = 12)
        addText("Stores the maximum-privacy profile selection. The Galaxy S10 display cannot physically narrow its viewing angles through an app; this setting does not create the S26 Ultra's optical effect.", 13f, false, 0xFF625F67.toInt(), 4)

        addDivider(22)
        addText("Quick Panel", 18f, true, 0xFF1C1B1F.toInt())
        addText("Add the Privacy Display tile from the system Quick Settings tile editor. Long-pressing the tile opens this settings screen.", 13f, false, 0xFF625F67.toInt(), 6)
        addText("To add it: swipe down twice → tap Edit (pencil) → find Privacy Display → drag it into the active tiles.", 13f, true, 0xFF49454F.toInt(), 8)
    }

    private fun refreshStatus() {
        if (!::statusText.isInitialized) return
        val active = PrivacyState.isActive(this)
        statusText.text = if (active) "Privacy profile is on" else "Privacy profile is off"
        if (::autoSwitch.isInitialized && autoSwitch.isChecked != PrivacyState.isAutoEnabled(this)) {
            autoSwitch.isChecked = PrivacyState.isAutoEnabled(this)
        }
        if (::maximumSwitch.isInitialized && maximumSwitch.isChecked != PrivacyState.isMaximum(this)) {
            maximumSwitch.isChecked = PrivacyState.isMaximum(this)
        }
        if (::appSummary.isInitialized) {
            val count = PrivacyState.selectedApps(this).size
            appSummary.text = if (count == 0) "No apps selected" else "$count app${if (count == 1) "" else "s"} selected"
        }
    }

    private fun showAppPicker() {
        val pm = packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = pm.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == packageName) return@mapNotNull null
                AppChoice(pkg, info.loadLabel(pm).toString())
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }

        if (apps.isEmpty()) return
        val selected = selectedApps
        val labels = apps.map { it.label }.toTypedArray()
        val checked = BooleanArray(apps.size) { apps[it].packageName in selected }

        AlertDialog.Builder(this)
            .setTitle("Activate for selected apps")
            .setMultiChoiceItems(labels, checked) { _, which, isChecked ->
                val pkg = apps[which].packageName
                if (isChecked) selected.add(pkg) else selected.remove(pkg)
            }
            .setPositiveButton("Save") { _, _ ->
                PrivacyState.setSelectedApps(this, selected)
                PrivacyState.requestTileUpdate(this)
                refreshStatus()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun addText(
        value: String,
        size: Float,
        bold: Boolean,
        color: Int,
        top: Int = 0
    ): TextView {
        val view = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(top), 0, dp(4))
        }
        root.addView(view, LinearLayout.LayoutParams(-1, -2))
        return view
    }

    private fun addDivider(top: Int = 18) {
        val divider = View(this).apply { setBackgroundColor(0xFFE5E1E8.toInt()) }
        val params = LinearLayout.LayoutParams(-1, dp(1))
        params.topMargin = dp(top)
        params.bottomMargin = dp(10)
        root.addView(divider, params)
    }

    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setOnClickListener { action() }
    }

    private fun addView(view: View, topMargin: Int = 0) {
        val params = LinearLayout.LayoutParams(-1, -2)
        params.topMargin = dp(topMargin)
        root.addView(view, params)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private data class AppChoice(val packageName: String, val label: String)
}
