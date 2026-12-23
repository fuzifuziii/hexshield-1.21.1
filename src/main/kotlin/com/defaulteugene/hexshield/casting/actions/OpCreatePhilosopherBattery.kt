package com.defaulteugene.hexshield.casting.actions

import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.api.casting.*
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadItem
import at.petrak.hexcasting.common.lib.HexItems
import com.defaulteugene.hexshield.casting.mishaps.MishapNumberOutOfBounds
import com.defaulteugene.hexshield.registry.Items
import com.defaulteugene.hexshield.utils.MediaCastingUtil
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import kotlin.math.pow

object OpCreatePhilosopherBattery : SpellAction {
    override val argc: Int = 2

    override fun execute(args: List<Iota>, ctx: CastingEnvironment): SpellAction.Result {
        val entity = args.getItemEntity(ctx.world, 0, argc)
        val media = args.getDouble(1, argc)

        if (media <= 0 || media > 20)
            throw MishapNumberOutOfBounds(media, 0, 20)

        ctx.assertEntityInRange(entity)

        val mediaForCost = 5 + media / 20 * 15 // turn [0, 20] to [5, 20]

        val costDust = mediaForCost.pow(4)
        val spellCost = (costDust * MediaConstants.DUST_UNIT).toInt()

        MediaCastingUtil.assertEnoughMedia(ctx, spellCost)

        if (entity.item.item != HexItems.BATTERY.get())
            throw MishapBadItem(entity, ItemStack(HexItems.BATTERY.get()).hoverName)

        if (entity.item.count != 1)
            throw MishapBadItem.of(entity, "only_one")

        return SpellAction.Result(Spell(entity, (media * MediaConstants.DUST_UNIT).toInt()), spellCost.toLong(), emptyList(), 1)
    }

    private data class Spell(val itemEntity: ItemEntity, val media: Int) : RenderedSpell {
        override fun cast(ctx: CastingEnvironment) {
            if (!itemEntity.isAlive) return

            val world = itemEntity.level()
            val pos = itemEntity.position()

            itemEntity.kill()

            val resultStack = Items.itemPhilosopherMediaBattery.newStack(media.toLong())
            val entity = ItemEntity(world, pos.x, pos.y, pos.z, resultStack)
            world.addFreshEntity(entity)
        }

    }
}
