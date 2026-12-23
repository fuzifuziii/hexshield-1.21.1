package com.defaulteugene.hexshield.registry

import com.defaulteugene.hexshield.block.BlockMediaStorage
import com.defaulteugene.hexshield.item.ItemBlockMediaStorage
import net.minecraft.core.registries.Registries
import net.minecraft.world.item.BlockItem
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.SoundType
import net.neoforged.neoforge.registries.RegisterEvent

object Blocks : AbstractRegistry<Block>() {
    val mediaStorage = register("media_storage", BlockMediaStorage(settings()))

    private fun settings() = BlockBehaviour.Properties.of().sound(SoundType.BASALT).strength(2f, 1_000_000f)

    fun initRegistry(event: RegisterEvent) {
        register(event, Registries.BLOCK)
    }

    fun initItems(event: RegisterEvent) {
        event.register(Registries.ITEM) { helper ->
            items.forEach { (id, block) -> helper.register(id, ItemBlockMediaStorage(block, Items.settings())) }
        }
    }
}
