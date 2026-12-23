package com.defaulteugene.hexshield.compat

import net.minecraft.core.NonNullList
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.world.Container
import net.minecraft.world.WorldlyContainer
import net.minecraft.world.item.ItemStack

typealias NbtCompound = CompoundTag
typealias NbtList = ListTag
typealias Inventory = Container
typealias SidedInventory = WorldlyContainer

object Inventories {
    fun readNbt(tag: CompoundTag, inventory: NonNullList<ItemStack>) = Unit
    fun writeNbt(tag: CompoundTag, inventory: NonNullList<ItemStack>) = Unit
    fun splitStack(inventory: MutableList<ItemStack>, slot: Int, amount: Int): ItemStack = net.minecraft.world.ContainerHelper.removeItem(inventory, slot, amount)
    fun removeStack(inventory: MutableList<ItemStack>, slot: Int): ItemStack = net.minecraft.world.ContainerHelper.takeItem(inventory, slot)
}
