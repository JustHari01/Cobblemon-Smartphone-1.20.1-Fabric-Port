package com.nbp.cobblemon_smartphone.util

import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundEvent

/** Sound feedback equivalents for Cobblemon 1.20.1, which lacks the later Pokédex events. */
object SmartphoneSoundCompat {
    @JvmField val POKEDEX_CLICK: SoundEvent = SoundEvents.UI_BUTTON_CLICK.value()
    @JvmField val POKEDEX_OPEN: SoundEvent = SoundEvents.UI_BUTTON_CLICK.value()
    @JvmField val POKEDEX_CLOSE: SoundEvent = SoundEvents.UI_BUTTON_CLICK.value()
    @JvmField val POKEDEX_SCAN_OPEN: SoundEvent = SoundEvents.UI_BUTTON_CLICK.value()
    @JvmField val POKEDEX_SCAN_DETAIL: SoundEvent = SoundEvents.EXPERIENCE_ORB_PICKUP
    @JvmField val POKEDEX_SCAN_REGISTER_POKEMON: SoundEvent = SoundEvents.EXPERIENCE_ORB_PICKUP
    @JvmField val POKEDEX_SCAN_LOOP: SoundEvent = SoundEvents.BEACON_AMBIENT
}
