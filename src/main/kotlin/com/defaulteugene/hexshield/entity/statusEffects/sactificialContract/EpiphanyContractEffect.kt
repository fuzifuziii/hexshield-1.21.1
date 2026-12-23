package com.defaulteugene.hexshield.entity.statusEffects.sactificialContract

import com.defaulteugene.hexshield.item.ICustomDisplayInfo
import net.minecraft.world.effect.MobEffect as StatusEffect
import net.minecraft.world.effect.MobEffectCategory as StatusEffectCategory
import net.minecraft.world.effect.MobEffectInstance as StatusEffectInstance
import net.minecraft.network.chat.Component as Text

object EpiphanyContractEffect : StatusEffect(StatusEffectCategory.NEUTRAL, 0), ICustomDisplayInfo {
    init {
        addAttributeModifier(at.petrak.hexcasting.common.lib.HexAttributes.GRID_ZOOM,
            net.minecraft.resources.ResourceLocation.parse("hexshield:epiphany_zoom"), 1.0 / 3.0,
            net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_BASE)
        addAttributeModifier(at.petrak.hexcasting.common.lib.HexAttributes.SCRY_SIGHT,
            net.minecraft.resources.ResourceLocation.parse("hexshield:epiphany_sight"), 1.0,
            net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE)
    }

    override fun getDisplayLabel(effect: StatusEffectInstance): String? {
        return Text.translatable("hexshield.misc.literal.inf").string
    }
}
