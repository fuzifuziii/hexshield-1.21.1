package com.defaulteugene.hexshield.casting.actions

import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getItemEntity
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadItem
import at.petrak.hexcasting.api.casting.mishaps.MishapBadOffhandItem
import com.defaulteugene.hexshield.utils.SimpleItemPredicate
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionHand
import java.util.function.Supplier
import kotlin.jvm.Throws

class OpCreateCrafting(
    private val inHandPredicate: SimpleItemPredicate,
    private val wrongInHand: Supplier<Component>,
    private val inHandAmount: Int,
    private val inWorldPredicate: SimpleItemPredicate,
    private val wrongInWorld: Supplier<Component>,
    private val inWorldAmount: Int,
    private val craftingResult: Supplier<ItemStack>,
    private val craftingCost: Long = 100L * MediaConstants.DUST_UNIT
) : SpellAction {

    override val argc: Int = 1

    override fun execute(args: List<Iota>, ctx: CastingEnvironment): SpellAction.Result {
        val entity = args.getItemEntity(ctx.world, 0, argc)

        ctx.assertEntityInRange(entity)

        if (!inWorldPredicate.test(entity.item) || entity.item.count < inWorldAmount)
            throw MishapBadItem(entity, wrongInWorld.get())

        // just for assertion
        getItemFromHand(ctx.castingEntity as ServerPlayer)

        return SpellAction.Result(Spell(entity, this), craftingCost, emptyList(), 1)
    }

    private data class Spell(val itemEntity: ItemEntity, val spell: OpCreateCrafting) : RenderedSpell {
        override fun cast(ctx: CastingEnvironment) {
            if (!itemEntity.isAlive) return

            val player = ctx.castingEntity as? ServerPlayer ?: return
            val gloopStack = spell.getItemFromHand(player)

            val world = itemEntity.level()
            val pos = itemEntity.position()

            if (itemEntity.item.count > spell.inWorldAmount) {
                itemEntity.item.shrink(spell.inWorldAmount)
            } else {
                itemEntity.kill()
            }

            gloopStack.shrink(spell.inHandAmount)

            val resultStack = spell.craftingResult.get()
            val entity = ItemEntity(world, pos.x, pos.y, pos.z, resultStack)
            world.addFreshEntity(entity)
        }

    }

    @Throws(MishapBadOffhandItem::class)
    private fun getItemFromHand(player: ServerPlayer): ItemStack {
        val stackInOffHand = player.getItemInHand(InteractionHand.OFF_HAND)
        if (inHandPredicate.test(stackInOffHand) && stackInOffHand.count >= inHandAmount)
            return stackInOffHand

        val stackInMainHand = player.getItemInHand(InteractionHand.MAIN_HAND)
        if (inHandPredicate.test(stackInMainHand) && stackInMainHand.count >= inHandAmount)
            return stackInMainHand

        throw MishapBadOffhandItem(stackInOffHand, wrongInHand.get())
    }
}
