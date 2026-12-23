package com.defaulteugene.hexshield.registry

import at.petrak.hexcasting.api.misc.MediaConstants
import com.defaulteugene.hexshield.item.ItemMisc
import com.defaulteugene.hexshield.item.ItemPhilosopherMediaBattery
import com.defaulteugene.hexshield.item.ItemShadowArrow
import com.defaulteugene.hexshield.item.ItemSimpleMediaProvider
import net.minecraft.core.registries.Registries
import net.minecraft.world.item.Item
import net.minecraft.world.item.Rarity
import net.neoforged.neoforge.registries.RegisterEvent

object Items : AbstractRegistry<Item>() {
    val itemPhilosopherMediaBattery = register("philosopher_battery", ItemPhilosopherMediaBattery(unstackable()))
    val wardenShard = register("wardenyst", ItemSimpleMediaProvider(settings(), MediaConstants.CRYSTAL_UNIT * 8L, 500, Rarity.UNCOMMON))
    val dragonShard = register("dragonyst", ItemSimpleMediaProvider(settings(), MediaConstants.CRYSTAL_UNIT * 64L, 400, Rarity.EPIC))
    val wardenSoul = register("warden_soul", ItemMisc(settings(), Rarity.UNCOMMON))
    val dragonSoul = register("dragon_soul", ItemMisc(settings(), Rarity.EPIC))
    val shadowArrow = register("shadow_arrow", ItemShadowArrow(settings()))

    fun settings() = Item.Properties()
    private fun unstackable() = settings().stacksTo(1)
    fun initRegistry(event: RegisterEvent) = register(event, Registries.ITEM)
}
