package com.nbp.cobblemon_smartphone.network.packet

import com.nbp.cobblemon_smartphone.item.SmartphoneColor
import com.nbp.cobblemon_smartphone.util.smartphoneResource
import net.minecraft.network.FriendlyByteBuf

/**
 * Server's authorization for the client to open the PokeInfo screen. The screen itself is
 * client-side only, so the server cannot open it directly — it validates the request and signals
 * the client to proceed.
 */
class OpenPokeInfoScreenPacket(val color: SmartphoneColor = SmartphoneColor.BLACK) : CobblemonSmartphoneNetworkPacket<OpenPokeInfoScreenPacket> {
    companion object {
        val ID = smartphoneResource("open_pokeinfo_screen")
        fun decode(buffer: FriendlyByteBuf): OpenPokeInfoScreenPacket = OpenPokeInfoScreenPacket(buffer.readEnum(SmartphoneColor::class.java))
    }

    override val id = ID

    override fun encode(buffer: FriendlyByteBuf) {
        buffer.writeEnum(color)
    }
}
