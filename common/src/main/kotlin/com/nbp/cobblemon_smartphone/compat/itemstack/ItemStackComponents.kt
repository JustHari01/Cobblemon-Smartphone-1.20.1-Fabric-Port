package com.nbp.cobblemon_smartphone.compat.itemstack

import net.minecraft.nbt.CompoundTag
import net.minecraft.world.item.ItemStack

/**
 * Small 1.20.1 equivalent for the ItemStack data components used by the newer source.
 * The payloads are isolated in this mod's NBT namespace so unrelated item data is preserved.
 */
object DataComponents {
    @JvmField val CUSTOM_DATA = CustomDataKey
    @JvmField val DYED_COLOR = DyedColorKey
}

object CustomDataKey
object DyedColorKey

class CustomData private constructor(private val value: CompoundTag) {
    fun copyTag(): CompoundTag = value.copy()

    companion object {
        fun of(tag: CompoundTag): CustomData = CustomData(tag.copy())
    }
}

data class DyedItemColor(private val value: Int, val showInTooltip: Boolean = true) {
    fun rgb(): Int = value
}

private const val CUSTOM_DATA_TAG = "cobblemon_smartphone:custom_data"
private const val DYED_COLOR_TAG = "cobblemon_smartphone:dyed_color"

fun ItemStack.get(component: CustomDataKey): CustomData? {
    val stackTag = tag ?: return null
    if (!stackTag.contains(CUSTOM_DATA_TAG, CompoundTag.TAG_COMPOUND.toInt())) return null
    return CustomData.of(stackTag.getCompound(CUSTOM_DATA_TAG))
}

fun ItemStack.set(component: CustomDataKey, value: CustomData) {
    getOrCreateTag().put(CUSTOM_DATA_TAG, value.copyTag())
}

fun ItemStack.remove(component: CustomDataKey) {
    val stackTag = tag ?: return
    stackTag.remove(CUSTOM_DATA_TAG)
    if (stackTag.isEmpty) this.tag = null
}

fun ItemStack.get(component: DyedColorKey): DyedItemColor? {
    val stackTag = tag ?: return null
    if (!stackTag.contains(DYED_COLOR_TAG, CompoundTag.TAG_INT.toInt())) return null
    return DyedItemColor(stackTag.getInt(DYED_COLOR_TAG))
}

fun ItemStack.set(component: DyedColorKey, value: DyedItemColor) {
    getOrCreateTag().putInt(DYED_COLOR_TAG, value.rgb())
}

fun ItemStack.remove(component: DyedColorKey) {
    val stackTag = tag ?: return
    stackTag.remove(DYED_COLOR_TAG)
    if (stackTag.isEmpty) this.tag = null
}
