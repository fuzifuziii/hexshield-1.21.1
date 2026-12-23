package com.defaulteugene.hexshield.registry

import com.defaulteugene.hexshield.block.blockentity.BlockEntityMediaStorage
import net.minecraft.core.registries.Registries
import net.minecraft.world.level.block.entity.BlockEntityType
import net.neoforged.neoforge.registries.RegisterEvent

object BlockEntities : AbstractRegistry<BlockEntityType<*>>() {
    val mediaStorage = register(
        "media_storage",
        BlockEntityType.Builder.of(::BlockEntityMediaStorage, Blocks.mediaStorage).build(null)
    )

    fun initRegistry(event: RegisterEvent) = register(event, Registries.BLOCK_ENTITY_TYPE)
}
