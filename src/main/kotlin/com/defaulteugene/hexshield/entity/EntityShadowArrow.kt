package com.defaulteugene.hexshield.entity

import com.defaulteugene.hexshield.mixin.api.ISoulDropEntity
import com.defaulteugene.hexshield.registry.Entities
import com.defaulteugene.hexshield.registry.Items
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.effect.MobEffectInstance as StatusEffectInstance
import net.minecraft.world.effect.MobEffects as StatusEffects
import net.minecraft.world.entity.projectile.AbstractArrow as PersistentProjectileEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.level.Level as World

class EntityShadowArrow: PersistentProjectileEntity {

    constructor(entityType: EntityType<out EntityShadowArrow>, world: World): super(entityType, world)
    constructor(world: World, owner: LivingEntity): super(Entities.shadowArrow, owner, world, ItemStack(Items.shadowArrow), null)
    constructor(world: World, x: Double, y: Double, z: Double): super(Entities.shadowArrow, x, y, z, world, ItemStack(Items.shadowArrow), null)

    override fun getDefaultPickupItem(): ItemStack {
        return ItemStack(Items.shadowArrow)
    }

    override fun onHitEntity(entityHitResult: EntityHitResult) {
        super.onHitEntity(entityHitResult)
        if (entityHitResult.entity is ISoulDropEntity) {
            (entityHitResult.entity as ISoulDropEntity).dropSoul()
        }
    }

    override fun doPostHurtEffects(target: LivingEntity) {
        super.doPostHurtEffects(target)
        val seInstance = StatusEffectInstance(StatusEffects.GLOWING, 200, 3)
        target.addEffect(seInstance)
    }

}
