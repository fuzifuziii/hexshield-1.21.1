package com.defaulteugene.hexshield.casting.actions.sacrificialContract

import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota

class OpSacrificialContract(private val data : String, private val castingCost: Int) : SpellAction {

    override val argc: Int = 0

    override fun execute(args: List<Iota>, ctx: CastingEnvironment): SpellAction.Result
        = SpellAction.Result(DataToggleRenderedSpell(data), castingCost.toLong(), emptyList(), 1)
}
