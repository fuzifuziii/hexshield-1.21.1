package com.defaulteugene.hexshield.casting.actions

import at.petrak.hexcasting.api.casting.*
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadLocation
import com.defaulteugene.hexshield.mixin.api.IPersistentProjectile
import com.defaulteugene.hexshield.registry.Items
import net.minecraft.world.entity.projectile.AbstractArrow
import net.minecraft.world.item.ItemStack
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.phys.Vec3

object OpSpectralArrowSummon : SpellAction {
    override val argc = 3

    override fun execute(args: List<Iota>, ctx: CastingEnvironment): SpellAction.Result {
        val spawnPos = args.getVec3(0, argc)
        val motion = args.getVec3(1, argc)
        val critical = args.getBool(2, argc)
        ctx.assertVecInRange(spawnPos)

        val motionLen = motion.length()
        val cost: Long = (500 + 100 * motionLen * motionLen * motionLen * (if (critical) 2 else 1)).toLong()

        try {
            val caster = ctx.castingEntity as? ServerPlayer ?: throw MishapBadLocation(spawnPos)
            return SpellAction.Result(Spell(spawnPos, motion, critical, caster), cost, emptyList(), 1)
        } catch (e: ArithmeticException) {
            throw MishapBadLocation(motion)
        }
    }

    private data class Spell(val spawnPos: Vec3, val motion: Vec3, val critical: Boolean, val caster: ServerPlayer): RenderedSpell {
        override fun cast(ctx: CastingEnvironment) {
            val arrow = Items.shadowArrow

            val arrowEntity = arrow.createArrow(caster.level(), ItemStack(arrow), caster, null)
            arrowEntity.setPos(spawnPos.x, spawnPos.y, spawnPos.z)
            arrowEntity.deltaMovement = motion
            arrowEntity.pickup = AbstractArrow.Pickup.CREATIVE_ONLY
            arrowEntity.isCritArrow = critical

            if (arrowEntity is IPersistentProjectile) {
                arrowEntity.life = 1000
            }

            caster.level().addFreshEntity(arrowEntity)
        }
    }
}
