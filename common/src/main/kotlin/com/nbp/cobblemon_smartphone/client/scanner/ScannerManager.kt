package com.nbp.cobblemon_smartphone.client.scanner

import com.nbp.cobblemon_smartphone.item.SmartphoneColor
import net.minecraft.client.player.LocalPlayer

object ScannerManager {
    var isActive: Boolean = false
        private set

    private var ticksActive: Int = 0
    var wantClose: Boolean = false
        private set

    var color: SmartphoneColor = SmartphoneColor.RED
        private set

    fun activate(type: SmartphoneColor = SmartphoneColor.RED) {
        if (isActive) return
        isActive = true
        ticksActive = 0
        wantClose = false

        color = type
    }

    fun deactivate() {
        if (!isActive) return
        wantClose = true
    }

    fun finishDeactivation() {
        isActive = false
        wantClose = false
        ticksActive = 0
    }

    fun tick(player: LocalPlayer) {
        if (!isActive) return

        if (wantClose) {
            finishDeactivation()
            return
        }

        ticksActive++
        // Cobblemon 1.20.1 has no public scanner usage context. Keep the local scan animation
        // state and input lifecycle; PokeInfo is opened through the smartphone's own screen.
    }

    fun isInUse(): Boolean = isActive && !wantClose
}
