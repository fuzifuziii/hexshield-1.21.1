package com.defaulteugene.hexshield.registry

import com.defaulteugene.hexshield.entity.statusEffects.sactificialContract.*
import net.minecraft.core.registries.Registries
import net.minecraft.world.effect.MobEffect
import net.neoforged.neoforge.registries.RegisterEvent

object PotionEffects : AbstractRegistry<MobEffect>() {
    val effectVampireContract = register("vampire_contract", VampireContractEffect)
    val effectEpiphanyContract = register("epiphany_contract", EpiphanyContractEffect)
    val effectResistanceContract = register("resistance_contract", ResistanceContractEffect)
    val effectEverwingsContract = register("everwings_contract", EverwingsContractEffect)
    val effectCursedContract = register("cursed_contract", CursedContractEffect)
    val effectRangeContract = register("range_contract", RangeContractEffect)

    fun initRegistry(event: RegisterEvent) = register(event, Registries.MOB_EFFECT)
}
