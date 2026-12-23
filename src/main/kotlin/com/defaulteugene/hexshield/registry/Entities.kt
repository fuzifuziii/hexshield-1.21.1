package com.defaulteugene.hexshield.registry

import com.defaulteugene.hexshield.entity.EntityShadowArrow
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.neoforged.neoforge.registries.RegisterEvent

object Entities : AbstractRegistry<EntityType<*>>() {
    val shadowArrow = register(
        "shadow_arrow",
        EntityType.Builder.of(::EntityShadowArrow, MobCategory.MISC).sized(0.5f, 0.5f).build("hexshield:shadow_arrow")
    )

    fun initRegistry(event: RegisterEvent) = register(event, Registries.ENTITY_TYPE)
}
