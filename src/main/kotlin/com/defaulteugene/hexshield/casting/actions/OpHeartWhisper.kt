package com.defaulteugene.hexshield.casting.actions

import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getEntity
import at.petrak.hexcasting.api.casting.iota.Iota
import net.minecraft.world.entity.Entity
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel

object OpHeartWhisper : SpellAction {
    override val argc = 1

    override fun execute(args: List<Iota>, ctx: CastingEnvironment): SpellAction.Result {
        val entity = args.getEntity(ctx.world, 0, argc)
        ctx.assertEntityInRange(entity)

        return SpellAction.Result(Spell(entity), 0, emptyList(), 1)
    }

    private data class Spell(val target: Entity): RenderedSpell {
        override fun cast(ctx: CastingEnvironment) {
            val world = target.level()
            val rand = world.random

            if (world !is ServerLevel)
                return

            world.sendParticles(
                ParticleTypes.HEART,
                target.x, target.y + 1, target.z,
                4 + rand.nextInt(4),
                rand.nextDouble(), rand.nextDouble() / 2, rand.nextDouble(),
                .0
            )
        }
    }
}
