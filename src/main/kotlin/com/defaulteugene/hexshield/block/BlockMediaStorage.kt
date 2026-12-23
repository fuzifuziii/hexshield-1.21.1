package com.defaulteugene.hexshield.block

import at.petrak.hexcasting.api.utils.extractMedia
import com.defaulteugene.hexshield.block.blockentity.BlockEntityMediaStorage
import com.defaulteugene.hexshield.registry.BlockEntities
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import com.mojang.serialization.MapCodec

class BlockMediaStorage(properties: Properties) : BaseEntityBlock(properties.noOcclusion()) {
    override fun codec(): MapCodec<out BaseEntityBlock> = CODEC

    override fun newBlockEntity(pos: BlockPos, state: BlockState): BlockEntity = BlockEntityMediaStorage(pos, state)

    override fun setPlacedBy(level: Level, pos: BlockPos, state: BlockState, placer: LivingEntity?, stack: ItemStack) {
        super.setPlacedBy(level, pos, state, placer, stack)
        (level.getBlockEntity(pos) as? BlockEntityMediaStorage)?.fromItemStack(stack)
    }

    override fun getRenderShape(state: BlockState) = RenderShape.MODEL

    override fun getDrops(state: BlockState, builder: net.minecraft.world.level.storage.loot.LootParams.Builder): MutableList<ItemStack> {
        val entity = builder.getOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY) as? BlockEntityMediaStorage
        return mutableListOf(entity?.toItemStack() ?: ItemStack(this))
    }

    override fun getCloneItemStack(level: net.minecraft.world.level.LevelReader, pos: BlockPos, state: BlockState): ItemStack =
        (level.getBlockEntity(pos) as? BlockEntityMediaStorage)?.toItemStack() ?: ItemStack(this)

    override fun useWithoutItem(state: BlockState, level: Level, pos: BlockPos, player: Player, hit: BlockHitResult): InteractionResult {
        if (level.isClientSide) return InteractionResult.SUCCESS
        val entity = level.getBlockEntity(pos) as? BlockEntityMediaStorage ?: return InteractionResult.FAIL
        entity.nextSlot()
        return InteractionResult.CONSUME
    }

    override fun useItemOn(stack: ItemStack, state: BlockState, level: Level, pos: BlockPos, player: Player, hand: InteractionHand, hit: BlockHitResult): ItemInteractionResult {
        if (level.isClientSide) return ItemInteractionResult.SUCCESS
        val entity = level.getBlockEntity(pos) as? BlockEntityMediaStorage ?: return ItemInteractionResult.FAIL
        if (entity.pushBuffer.isEmpty && extractMedia(stack, -1L, drainForBatteries = false, simulate = true) > 0) {
            entity.pushBuffer = stack.copy()
            if (!player.abilities.instabuild) stack.shrink(stack.count)
            entity.setChanged()
            return ItemInteractionResult.CONSUME
        }
        entity.nextSlot()
        return ItemInteractionResult.CONSUME
    }

    override fun <T : BlockEntity> getTicker(level: Level, state: BlockState, type: BlockEntityType<T>): BlockEntityTicker<T>? {
        if (level.isClientSide) return null
        return if (type == BlockEntities.mediaStorage) BlockEntityTicker { world, pos, blockState, entity ->
            BlockEntityMediaStorage.tick(world, pos, blockState, entity as BlockEntityMediaStorage)
        } else null
    }

    override fun neighborChanged(state: BlockState, level: Level, pos: BlockPos, block: net.minecraft.world.level.block.Block, fromPos: BlockPos, moving: Boolean) {
        super.neighborChanged(state, level, pos, block, fromPos, moving)
        if (level.isClientSide) return
        (level.getBlockEntity(pos) as? BlockEntityMediaStorage)?.powered = level.hasNeighborSignal(pos)
    }

    companion object {
        val CODEC: MapCodec<BlockMediaStorage> = simpleCodec(::BlockMediaStorage)
    }
}
