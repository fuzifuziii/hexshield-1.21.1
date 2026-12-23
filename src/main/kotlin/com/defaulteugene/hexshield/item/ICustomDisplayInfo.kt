package com.defaulteugene.hexshield.item

import net.minecraft.world.effect.MobEffectInstance as StatusEffectInstance
import net.minecraft.world.item.ItemStack

interface ICustomDisplayInfo {
    fun getDisplayLabel(stack: ItemStack): String? = null
    fun getDisplayLabel(effect: StatusEffectInstance): String? = null
}
