package com.nbp.cobblemon_smartphone.util

import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.TextColor

fun Component.withColor(rgb: Int): MutableComponent =
    copy().withStyle { style -> style.withColor(TextColor.fromRgb(rgb)) }
