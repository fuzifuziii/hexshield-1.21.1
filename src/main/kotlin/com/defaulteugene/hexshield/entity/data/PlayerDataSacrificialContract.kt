package com.defaulteugene.hexshield.entity.data

import com.defaulteugene.hexshield.mixin.api.IPlayerEntity
import com.defaulteugene.hexshield.registry.PotionEffects
import com.google.common.collect.ImmutableMap
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.core.Holder
import net.minecraft.world.entity.player.Player

object PlayerDataSacrificialContract {

    const val VAMPIRE_CONTRACT = "vampire"
    const val EPIPHANY_CONTRACT = "epiphany"
    const val RESISTANCE_CONTRACT = "resistance"
    const val EVERWINGS_CONTRACT = "everwings"
    const val CURSED_CONTRACT = "cursed"
    const val RANGE_CONTRACT = "range"

    val mapContractToEffect : ImmutableMap<String, Holder<MobEffect>>

    fun applyContracts(player: Player) {
        mapContractToEffect.forEach { (name, effect) ->
            run {
                val current = player.getEffect(effect)
                if ((player as IPlayerEntity).isContractActive(name) && (current == null || !current.isInfiniteDuration)) {
                    player.addEffect(MobEffectInstance(effect, -1, 0, true, false, true))
                }
            }
        }

    }

    init {
        val effectsBuilder = ImmutableMap.Builder<String, Holder<MobEffect>>()
        effectsBuilder.put(VAMPIRE_CONTRACT, net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(PotionEffects.effectVampireContract))
        effectsBuilder.put(EPIPHANY_CONTRACT, net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(PotionEffects.effectEpiphanyContract))
        effectsBuilder.put(RESISTANCE_CONTRACT, net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(PotionEffects.effectResistanceContract))
        effectsBuilder.put(EVERWINGS_CONTRACT, net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(PotionEffects.effectEverwingsContract))
        effectsBuilder.put(CURSED_CONTRACT, net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(PotionEffects.effectCursedContract))
        effectsBuilder.put(RANGE_CONTRACT, net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(PotionEffects.effectRangeContract))
        mapContractToEffect = effectsBuilder.build()
    }
}
