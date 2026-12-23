package com.defaulteugene.hexshield.entity.statusEffects.sactificialContract

import com.defaulteugene.hexshield.item.ICustomDisplayInfo
import net.minecraft.world.effect.MobEffect as StatusEffect
import net.minecraft.world.effect.MobEffectCategory as StatusEffectCategory
import net.minecraft.world.effect.MobEffectInstance as StatusEffectInstance
import net.minecraft.network.chat.Component as Text

object RangeContractEffect : StatusEffect(StatusEffectCategory.NEUTRAL, 0), ICustomDisplayInfo {
    init {
        addAttributeModifier(at.petrak.hexcasting.common.lib.HexAttributes.AMBIT_RADIUS,
            net.minecraft.resources.ResourceLocation.parse("hexshield:freedom_range"), 3.0,
            net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
    }

    override fun getDisplayLabel(effect: StatusEffectInstance): String? {
        return Text.translatable("hexshield.misc.literal.inf").string
    }
}
