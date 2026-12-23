package com.defaulteugene.hexshield.render.entity

import com.defaulteugene.hexshield.Reference
import com.defaulteugene.hexshield.entity.EntityShadowArrow
import net.minecraft.client.renderer.entity.ArrowRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.resources.ResourceLocation

class RenderShadowArrow(context: EntityRendererProvider.Context) : ArrowRenderer<EntityShadowArrow>(context) {

    override fun getTextureLocation(entity: EntityShadowArrow): ResourceLocation = texture

    companion object {
        val texture: ResourceLocation = ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "textures/entity/projectiles/shadow_arrow.png")
    }
}
