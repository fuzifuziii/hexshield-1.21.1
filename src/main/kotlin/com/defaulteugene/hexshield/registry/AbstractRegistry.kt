package com.defaulteugene.hexshield.registry

import com.defaulteugene.hexshield.Reference
import net.minecraft.core.Registry
import net.minecraft.resources.ResourceLocation
import net.neoforged.neoforge.registries.RegisterEvent

abstract class AbstractRegistry<T> {
    protected val items = LinkedHashMap<ResourceLocation, T>()
    val registeredItems: Map<ResourceLocation, T> get() = items

    fun <U : T> register(id: String, item: U): U {
        val key = ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, id)
        require(key !in items) { "Duplicate id $key in ${javaClass.name}" }
        items[key] = item
        return item
    }

    protected fun register(event: RegisterEvent, registry: net.minecraft.resources.ResourceKey<Registry<T>>) {
        event.register(registry) { helper -> items.forEach { (id, value) -> helper.register(id, value) } }
    }
}
