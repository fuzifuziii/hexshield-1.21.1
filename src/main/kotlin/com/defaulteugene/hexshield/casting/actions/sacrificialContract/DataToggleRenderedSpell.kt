package com.defaulteugene.hexshield.casting.actions.sacrificialContract

import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import com.defaulteugene.hexshield.Reference
import com.defaulteugene.hexshield.mixin.api.IPlayerEntity
import net.minecraft.network.chat.Component
import net.minecraft.ChatFormatting

class DataToggleRenderedSpell(private val contractId: String) : RenderedSpell {
    override fun cast(ctx: CastingEnvironment) {
        val caster = ctx.castingEntity
        val beenActive = (caster as IPlayerEntity).isContractActive(contractId)
        (caster as IPlayerEntity).setContractActive(contractId, !beenActive)

        val text = Component.translatable(
            "%s.contract.%s.%s".format(
                Reference.MOD_ID,
                contractId,
                !beenActive
            )
        )

        caster.sendSystemMessage(text.withStyle(if (beenActive) ChatFormatting.RED else ChatFormatting.GREEN))
    }
}
