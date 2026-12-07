package com.cod3uchiha.privacydisplay

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class PrivacyTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        syncTile()
    }

    override fun onClick() {
        super.onClick()
        val next = !PrivacyState.isManualEnabled(this)
        PrivacyState.setManualEnabled(this, next)
        syncTile()
    }

    private fun syncTile() {
        qsTile?.let { tile ->
            val active = PrivacyState.isActive(this)
            tile.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            tile.label = "Privacy Display"
            tile.subtitle = if (active) "On" else "Off"
            tile.contentDescription = "Privacy Display ${if (active) "on" else "off"}"
            tile.updateTile()
        }
    }
}
