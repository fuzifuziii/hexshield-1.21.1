package com.defaulteugene.hexshield.item

import com.defaulteugene.hexshield.entity.EntityShadowArrow
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player as PlayerEntity
import net.minecraft.world.entity.projectile.AbstractArrow as PersistentProjectileEntity
import net.minecraft.world.item.ArrowItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level as World

class ItemShadowArrow(settings: Properties) : ArrowItem(settings) {
    override fun createArrow(world: World, stack: ItemStack, shooter: LivingEntity, ammunition: ItemStack?): PersistentProjectileEntity {
        return EntityShadowArrow(world, shooter)
    }

    override fun inventoryTick(stack: ItemStack, world: World, entity: Entity, slot: Int, selected: Boolean) {
        super.inventoryTick(stack, world, entity, slot, selected)
        if (entity is PlayerEntity && !entity.isCreative)
            stack.count = 0
    }
}
