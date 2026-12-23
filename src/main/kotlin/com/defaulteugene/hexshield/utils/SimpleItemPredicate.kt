package com.defaulteugene.hexshield.utils

import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.advancements.critereon.MinMaxBounds
import java.util.function.Supplier

class SimpleItemPredicate(val items: Set<Supplier<Item>>, private val amount: MinMaxBounds.Ints) {

    fun test(stack: ItemStack): Boolean {
        return !stack.isEmpty && testItem(stack.item) && amount.matches(stack.count)
    }

    private fun testItem(item: Item): Boolean {
        items.forEach { entry -> run {
            if (entry.get() == item)
                return true
        }}
        return false
    }

}
