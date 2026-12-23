package com.defaulteugene.hexshield

import at.petrak.hexcasting.common.lib.HexRegistries
import com.defaulteugene.hexshield.casting.ShieldPatterns
import com.defaulteugene.hexshield.mixin.api.IPlayerEntity
import com.defaulteugene.hexshield.registry.*
import net.minecraft.core.registries.Registries
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.ItemStack
import net.minecraft.resources.ResourceKey
import net.neoforged.bus.api.IEventBus
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.registries.DeferredRegister
import net.neoforged.neoforge.registries.RegisterEvent
import net.neoforged.neoforge.event.entity.player.PlayerEvent
import org.slf4j.LoggerFactory
import java.util.function.Supplier

@Mod(Reference.MOD_ID)
class HexShield(eventBus: IEventBus) {
    init {
        eventBus.addListener(RegisterEvent::class.java) { event -> onRegister(event) }
        CREATIVE_TABS.register(eventBus)
        NeoForge.EVENT_BUS.addListener(::onPlayerClone)
        registerDevFeatures()
        HexShieldClient.register(eventBus)
    }

    private fun onRegister(event: RegisterEvent) {
        val key: ResourceKey<*> = event.getRegistryKey()
        if (key == Registries.ITEM) {
            Items.initRegistry(event)
            Blocks.initItems(event)
        } else if (key == Registries.BLOCK) Blocks.initRegistry(event)
        else if (key == Registries.BLOCK_ENTITY_TYPE) BlockEntities.initRegistry(event)
        else if (key == Registries.ENTITY_TYPE) Entities.initRegistry(event)
        else if (key == Registries.MOB_EFFECT) PotionEffects.initRegistry(event)
        else if (key == HexRegistries.ACTION) {
            event.register(HexRegistries.ACTION) { helper ->
                ShieldPatterns.registerPatterns().forEach { (id, entry) -> helper.register(id, entry) }
            }
        }
    }

    private fun onPlayerClone(event: PlayerEvent.Clone) {
        val old = event.original as IPlayerEntity
        val current = event.entity as IPlayerEntity
        current.activeContracts.clear()
        current.activeContracts.addAll(old.activeContracts)
    }

    private fun registerDevFeatures() {
        try {
            val devFeaturesClass = Class.forName("com.defaulteugene.hexshield.dev.DevEnvFeatures")
            devFeaturesClass.getDeclaredMethod("register", IEventBus::class.java).invoke(null, null)
        } catch (_: Exception) {
            // The dev-only source is intentionally absent from production jars.
        }
    }

    companion object {
        val logger = LoggerFactory.getLogger(Reference.MOD_ID)
        private val CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Reference.MOD_ID)
        val creativeTab: CreativeModeTab = CreativeModeTab.builder()
            .title(net.minecraft.network.chat.Component.translatable("itemGroup.hexshield.creative_tab"))
            .icon { ItemStack(Items.itemPhilosopherMediaBattery) }
            .displayItems { _, output ->
                Items.registeredItems.values.forEach { output.accept(it) }
                Blocks.registeredItems.values.forEach { output.accept(it) }
            }
            .build()
        private val REGISTERED_CREATIVE_TAB = CREATIVE_TABS.register("creative_tab", Supplier { creativeTab })
    }
}
