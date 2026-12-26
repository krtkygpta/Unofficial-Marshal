package com.marshall.motif

import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.marshall.motif.ble.BleManager
import com.marshall.motif.ble.DeviceState
import com.marshall.motif.ble.MarshallGatt
import com.marshall.motif.ble.Protocol
import com.marshall.motif.ui.components.ancModeDrawable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class AncTileService : TileService() {
    private val scope = CoroutineScope(Dispatchers.Main.immediate)
    private var listening: Job? = null

    override fun onStartListening() {
        super.onStartListening()
        listening?.cancel()
        val ble = BleManager.get(this)
        // A status tile must never open a radio connection or compete with playback.
        listening = scope.launch {
            ble.deviceUpdates.map { it.tileStatus() }.distinctUntilChanged().collect { show(it) }
        }
    }

    override fun onStopListening() {
        listening?.cancel()
        super.onStopListening()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun show(status: AncStatus) {
        val tile = qsTile ?: return
        val title = status.name.ifBlank { getString(R.string.anc_tile) }
        val description = "$title · ${status.text}"
        tile.label = if (Build.VERSION.SDK_INT >= 29) title else description
        if (Build.VERSION.SDK_INT >= 29) tile.subtitle = status.text
        tile.contentDescription = description
        tile.state = when (status.mode) {
            Protocol.ANC_ON, Protocol.ANC_TRANSPARENCY -> Tile.STATE_ACTIVE
            Protocol.ANC_OFF -> Tile.STATE_INACTIVE
            else -> Tile.STATE_UNAVAILABLE
        }
        tile.icon = Icon.createWithResource(this, ancModeDrawable(status.mode ?: Protocol.ANC_OFF))
        tile.updateTile()
    }
}

private data class AncStatus(val name: String, val text: String, val mode: Int? = null)

private fun DeviceState.tileStatus(): AncStatus = when {
    connecting -> AncStatus(deviceName, "Connecting…")
    !connected -> AncStatus(deviceName, "Disconnected")
    !has(MarshallGatt.ANC_CONFIG) -> AncStatus(deviceName, "ANC unavailable")
    !ancModeKnown -> AncStatus(deviceName, "Syncing…")
    ancMode == Protocol.ANC_ON -> AncStatus(deviceName, "ANC on", ancMode)
    ancMode == Protocol.ANC_OFF -> AncStatus(deviceName, "ANC off", ancMode)
    ancMode == Protocol.ANC_TRANSPARENCY -> AncStatus(deviceName, "Transparency", ancMode)
    else -> AncStatus(deviceName, "Unknown mode")
}
