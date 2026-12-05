package com.example.clearscript

import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class QrHealthTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply {
            label = "Health QR"
            subtitle = "Offline Card"
            state = Tile.STATE_ACTIVE
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val intent = Intent(this, EmergencyQrActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivityAndCollapse(intent)
    }
}