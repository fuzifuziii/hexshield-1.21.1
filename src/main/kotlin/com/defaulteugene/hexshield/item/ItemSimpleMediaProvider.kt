package com.defaulteugene.hexshield.item

import at.petrak.hexcasting.common.items.magic.ItemMediaHolder
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Rarity

class ItemSimpleMediaProvider(settings: Item.Properties, private val mediaAmt: Long, private val priority: Int, private val rarity: Rarity, private val enchanted: Boolean = false)
    : ItemMediaHolder(settings.rarity(rarity)) {

    override fun canProvideMedia(stack: ItemStack) = true
    override fun canRecharge(stack: ItemStack) = false
    override fun getMedia(stack: ItemStack) = mediaAmt * stack.count
    override fun getMaxMedia(stack: ItemStack) = mediaAmt * stack.count
    override fun setMedia(stack: ItemStack, media: Long) {}

    override fun withdrawMedia(stack: ItemStack, amount: Long, simulate: Boolean): Long {
        if (stack.isEmpty || amount == 0L) return 0L
        val count = if (amount < 0) stack.count.toLong()
            else ((amount - 1) / mediaAmt + 1).coerceAtMost(stack.count.toLong())
        if (!simulate) stack.shrink(count.toInt())
        return count * mediaAmt
    }

    override fun isFoil(stack: ItemStack) = enchanted || super.isFoil(stack)
    override fun getConsumptionPriority(stack: ItemStack): Int = priority
}
