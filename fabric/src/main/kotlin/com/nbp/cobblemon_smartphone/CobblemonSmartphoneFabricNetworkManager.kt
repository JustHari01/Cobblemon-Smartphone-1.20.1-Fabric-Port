package com.nbp.cobblemon_smartphone

import com.cobblemon.mod.common.NetworkManager
import com.cobblemon.mod.fabric.net.CobblemonFabricNetworkManager
import com.nbp.cobblemon_smartphone.network.CobblemonSmartphoneNetwork

object CobblemonSmartphoneFabricNetworkManager : NetworkManager by CobblemonFabricNetworkManager {
    override fun registerClientBound() = CobblemonSmartphoneNetwork.registerClientBound()

    override fun registerServerBound() = CobblemonSmartphoneNetwork.registerServerBound()
}