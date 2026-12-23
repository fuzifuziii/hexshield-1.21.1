package com.defaulteugene.hexshield.item

import com.defaulteugene.hexshield.block.blockentity.BlockEntityMediaStorage
import net.minecraft.network.chat.Component
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.level.block.Block

class ItemBlockMediaStorage(block: Block, properties: Item.Properties) : BlockItem(block, properties) {
    override fun appendHoverText(stack: ItemStack, context: Item.TooltipContext, tooltip: MutableList<Component>, flag: TooltipFlag) {
        super.appendHoverText(stack, context, tooltip, flag)
        val inner = BlockEntityMediaStorage.getInternalStorageTag(stack)?.getList("InnerItems", 10) ?: return
        tooltip.add(Component.translatable("block.hexshield.media_storage.desc", inner.size))
    }
}
