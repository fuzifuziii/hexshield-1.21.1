package com.defaulteugene.hexshield

import at.petrak.hexcasting.api.client.ScryingLensOverlayRegistry
import com.defaulteugene.hexshield.block.BlockMediaStorage
import com.defaulteugene.hexshield.block.blockentity.BlockEntityMediaStorage
import com.defaulteugene.hexshield.command.client.CommandHexDump
import com.defaulteugene.hexshield.registry.Entities
import com.defaulteugene.hexshield.render.entity.RenderShadowArrow
import com.mojang.datafixers.util.Pair
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent
import net.neoforged.neoforge.client.event.EntityRenderersEvent
import net.neoforged.neoforge.common.NeoForge

object HexShieldClient {
    fun register(eventBus: IEventBus) {
        eventBus.addListener(EntityRenderersEvent.RegisterRenderers::class.java) { event ->
            event.registerEntityRenderer(Entities.shadowArrow, ::RenderShadowArrow)
        }
        eventBus.addListener(FMLClientSetupEvent::class.java) {
            ScryingLensOverlayRegistry.addPredicateDisplayer(
                { state: BlockState, _: BlockPos?, _: Player?, _: Level?, _: Direction? -> state.block is BlockMediaStorage },
                { lines: MutableList<Pair<ItemStack, Component>>, _: BlockState?, pos: BlockPos, _: Player?, world: Level, _: Direction? ->
                    BlockEntityMediaStorage.applyLensOverlay(lines, pos, world)
                }
            )
        }
        NeoForge.EVENT_BUS.addListener(RegisterClientCommandsEvent::class.java) { event ->
            event.dispatcher.register(CommandHexDump.getBuilder())
        }
    }
}
