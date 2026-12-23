package com.defaulteugene.hexshield.entity.statusEffects.sactificialContract

import com.defaulteugene.hexshield.item.ICustomDisplayInfo
import com.defaulteugene.hexshield.mixin.api.IPlayerEntity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.effect.MobEffect as StatusEffect
import net.minecraft.world.effect.MobEffectCategory as StatusEffectCategory
import net.minecraft.world.effect.MobEffectInstance as StatusEffectInstance
import net.minecraft.world.effect.MobEffects as StatusEffects
import net.minecraft.server.level.ServerPlayer as ServerPlayerEntity
import net.minecraft.network.chat.Component as Text

object EverwingsContractEffect : StatusEffect(StatusEffectCategory.NEUTRAL, 0), ICustomDisplayInfo {

    override fun getDisplayLabel(effect: StatusEffectInstance): String? {
        return Text.translatable("hexshield.misc.literal.inf").string
    }

    override fun applyEffectTick(entity: LivingEntity, amplifier: Int): Boolean {
        if (entity !is ServerPlayerEntity || entity.level().isClientSide || entity.isCreative || entity.isSpectator) return true

        if (!(entity as IPlayerEntity).tickEverwingsContractCounter(entity.abilities.flying)) {
            entity.abilities.mayfly = false
            entity.abilities.flying = false
            entity.onUpdateAbilities()
            entity.addEffect(StatusEffectInstance(StatusEffects.SLOW_FALLING, 200))
            return true
        }

        if (!entity.abilities.mayfly) {
            entity.abilities.mayfly = true
            entity.onUpdateAbilities()
        }
        return true
    }

    override fun shouldApplyEffectTickThisTick(duration: Int, amplifier: Int): Boolean = true

}
