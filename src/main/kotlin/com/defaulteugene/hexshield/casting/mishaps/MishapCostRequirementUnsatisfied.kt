package com.defaulteugene.hexshield.casting.mishaps

import at.petrak.hexcasting.api.pigment.FrozenPigment
import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.GarbageIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.Mishap
import at.petrak.hexcasting.api.utils.asTranslatedComponent
import com.defaulteugene.hexshield.utils.MathUtil.pretty
import at.petrak.hexcasting.api.utils.TreeList
import net.minecraft.network.chat.Component
import net.minecraft.world.item.DyeColor
import net.minecraft.ChatFormatting

class MishapCostRequirementUnsatisfied(private val media: Int)
    : Mishap() {
    override fun accentColor(ctx: CastingEnvironment, errorCtx: Context): FrozenPigment
        = dyeColor(DyeColor.PURPLE)

    override fun errorMessage(ctx: CastingEnvironment, errorCtx: Context): Component
        = "hexshield.mishap.not_enough_media".asTranslatedComponent(
            Component.literal(media.pretty).withStyle(ChatFormatting.YELLOW),
            Component.literal((media / MediaConstants.DUST_UNIT).pretty).withStyle(ChatFormatting.YELLOW)
        ).withStyle(ChatFormatting.RED)

    override fun execute(ctx: CastingEnvironment, errorCtx: Context, stack: TreeList<Iota>): TreeList<Iota> = stack.appended(GarbageIota())
}
