package com.defaulteugene.hexshield.entity.statusEffects.sactificialContract

import com.defaulteugene.hexshield.item.ICustomDisplayInfo
import net.minecraft.world.entity.ai.attributes.AttributeModifier as EntityAttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes as EntityAttributes
import net.minecraft.world.effect.MobEffect as StatusEffect
import net.minecraft.world.effect.MobEffectCategory as StatusEffectCategory
import net.minecraft.world.effect.MobEffectInstance as StatusEffectInstance
import net.minecraft.network.chat.Component as Text

object VampireContractEffect : StatusEffect(StatusEffectCategory.NEUTRAL, 0), ICustomDisplayInfo {

    override fun getDisplayLabel(effect: StatusEffectInstance): String? {
        return Text.translatable("hexshield.misc.literal.inf").string
    }

    init {
        addAttributeModifier(EntityAttributes.ATTACK_DAMAGE, net.minecraft.resources.ResourceLocation.parse("hexshield:vampire_contract"), 1.5, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE)
    }
}
