package com.defaulteugene.hexshield.utils

import at.petrak.hexcasting.api.addldata.ADMediaHolder
import at.petrak.hexcasting.api.advancements.HexAdvancementTriggers
import at.petrak.hexcasting.common.lib.HexDamageTypes
import at.petrak.hexcasting.api.mod.HexConfig
import at.petrak.hexcasting.api.mod.HexStatistics
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.mishaps.Mishap
import at.petrak.hexcasting.api.utils.compareMediaItem
import at.petrak.hexcasting.api.utils.extractMedia
import at.petrak.hexcasting.api.utils.isMediaItem
import at.petrak.hexcasting.api.utils.scanPlayerForMediaStuff
import at.petrak.hexcasting.xplat.IXplatAbstractions
import com.defaulteugene.hexshield.casting.mishaps.MishapCostRequirementUnsatisfied
import net.minecraft.world.entity.player.Player as PlayerEntity
import net.minecraft.server.level.ServerPlayer as ServerPlayerEntity
import java.util.function.Function
import kotlin.jvm.Throws
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

object MediaCastingUtil {

    private val flatMediaHolders : ArrayList<Function<PlayerEntity, List<ADMediaHolder>>> = ArrayList()

    @Throws(MishapCostRequirementUnsatisfied::class)
    fun assertEnoughMedia(context: CastingEnvironment, media: Int) {
        val player = context.castingEntity as? ServerPlayerEntity
            ?: throw MishapCostRequirementUnsatisfied(media)
        assertPlayerHaveMedia(player, media)
    }

    @Throws(MishapCostRequirementUnsatisfied::class)
    fun assertPlayerHaveMedia(player: ServerPlayerEntity, media: Int) {
        if (withdrawMediaDirect(player, media, allowOvercast = true, simulation = true) > 0)
            throw MishapCostRequirementUnsatisfied(media)
    }

    @Throws(MishapCostRequirementUnsatisfied::class)
    /**
     * Withdraws media directly from player
     * @param player withdraw target
     * @param media how much media you want to draw
     * @param allowOvercast is casting from HP allowed
     * @param simulation if false then media won't be withdrawn, just check if we can withdraw
     * @return amount of media that can't be withdrawn
     */
    fun withdrawMediaDirect(player: ServerPlayerEntity, media: Int, allowOvercast: Boolean, simulation: Boolean): Int {
        if (player.isCreative)
            return 0

        if (media <= 0)
            return 0

        var costLeft = media
        val mediaSources = collectMediaHolders(player).sortedWith(Comparator(::compareMediaItem).reversed())

        for (mediaSource in mediaSources) {
            costLeft -= extractMedia(mediaSource, costLeft.toLong(), simulate = simulation).toInt()
            if (costLeft <= 0)
                break
        }

        if (allowOvercast && costLeft > 0) {
            // Cast from HP!
            val mediaToHealth = HexConfig.common().mediaToHealthRate()
            val healthToRemove = max(costLeft.toDouble() / mediaToHealth, 0.5)
            val mediaAbleToCastFromHP = player.health * mediaToHealth

            val mediaToActuallyPayFor = min(mediaAbleToCastFromHP.toInt(), costLeft)

            costLeft -= if (!simulation) {
                Mishap.trulyHurt(player, player.damageSources().source(HexDamageTypes.OVERCAST), healthToRemove.toFloat())

                val actuallyTaken = ceil(mediaAbleToCastFromHP - (player.health * mediaToHealth)).toInt()

                actuallyTaken
            } else {
                mediaToActuallyPayFor
            }
        }

        if (!simulation) {
            // Media expenditure and advancement hooks are handled by the casting environment in 0.12.
        }

        return costLeft
    }

    /**
     * Collects all media holders from player's inventory
     * @param player target player
     * @return list of media holders
     */
    fun collectMediaHolders(player: PlayerEntity): List<ADMediaHolder> {
        if (player is ServerPlayerEntity) return scanPlayerForMediaStuff(player)
        val result: MutableList<ADMediaHolder> = ArrayList()
        for (flatMediaHolder in flatMediaHolders) {
            result.addAll(flatMediaHolder.apply(player))
        }
        return result
    }

    init {
        flatMediaHolders.add {
            it.inventory.items
                .filter(::isMediaItem)
                .mapNotNull(IXplatAbstractions.INSTANCE::findMediaHolder)
        }
        flatMediaHolders.add {
            it.inventory.offhand
                .filter(::isMediaItem)
                .mapNotNull(IXplatAbstractions.INSTANCE::findMediaHolder)
        }
        flatMediaHolders.add {
            it.inventory.armor
                .filter(::isMediaItem)
                .mapNotNull(IXplatAbstractions.INSTANCE::findMediaHolder)
        }
    }
}
