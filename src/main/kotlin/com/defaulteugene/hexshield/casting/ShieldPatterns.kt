package com.defaulteugene.hexshield.casting

import at.petrak.hexcasting.api.casting.ActionRegistryEntry
import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern
import com.defaulteugene.hexshield.Reference
import com.defaulteugene.hexshield.casting.actions.*
import com.defaulteugene.hexshield.casting.actions.sacrificialContract.OpSacrificialContract
import net.minecraft.resources.ResourceLocation
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.advancements.critereon.MinMaxBounds
import com.defaulteugene.hexshield.registry.Items
import com.defaulteugene.hexshield.utils.SimpleItemPredicate
import com.defaulteugene.hexshield.entity.data.PlayerDataSacrificialContract as Contracts
import at.petrak.hexcasting.api.misc.MediaConstants
import java.util.function.Supplier

object ShieldPatterns {
    fun registerPatterns(): Map<ResourceLocation, ActionRegistryEntry> {
        val result = LinkedHashMap<ResourceLocation, ActionRegistryEntry>()
        fun add(angles: String, direction: HexDir, name: String, action: Action) {
            result[ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, name)] =
                ActionRegistryEntry(HexPattern.fromAngleString(angles, direction), action)
        }

        add("eeewwwdwwweee", HexDir.NORTH_EAST, "heartwhisper", OpHeartWhisper)
        add("wdewewedwewwadeeed", HexDir.NORTH_WEST, "spectralarrow", OpSpectralArrowSummon)
        add("qdewedqwwwwwwawwwwwawwwwwqaqqa", HexDir.NORTH_WEST, "philosopher_battery", OpCreatePhilosopherBattery)
        val gloop = Supplier<Item> { BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("hexgloop", "gloop")) }
        add("wewewdeqadawwwwadaqedwewewwwqwwdewqawdwwdwaqwedwwqw", HexDir.NORTH_WEST, "craft_wardenyst", OpCreateCrafting(
            SimpleItemPredicate(setOf(gloop), MinMaxBounds.Ints.atLeast(8)),
            { ItemStack(gloop.get()).displayName.copy().append("x8") }, 8,
            SimpleItemPredicate(setOf(Supplier<Item> { Items.wardenSoul }), MinMaxBounds.Ints.atLeast(1)),
            { ItemStack(Items.wardenSoul).displayName }, 1, { ItemStack(Items.wardenShard) }
        ))
        add("dqwqdweqeeaedadadeaeeqeedqaeeaqd", HexDir.NORTH_EAST, "craft_dragonyst", OpCreateCrafting(
            SimpleItemPredicate(setOf(Supplier<Item> { Items.wardenShard }), MinMaxBounds.Ints.atLeast(8)),
            { ItemStack(Items.wardenShard).displayName.copy().append("x8") }, 8,
            SimpleItemPredicate(setOf(Supplier<Item> { Items.dragonSoul }), MinMaxBounds.Ints.atLeast(1)),
            { ItemStack(Items.dragonSoul).displayName }, 1, { ItemStack(Items.dragonShard) },
             craftingCost = 1000L * MediaConstants.DUST_UNIT
        ))
        add("wedqdew", HexDir.SOUTH_WEST, "multiple_modify_in_place", OpMultipleModifyInPlace)
        add("wwwqwqwqwqwww", HexDir.SOUTH_WEST, "vampire_contract", OpSacrificialContract(Contracts.VAMPIRE_CONTRACT, 2000_0000))
        add("qqqqqawwdwewewewewewqawwqwwqwwqwwqwwqww", HexDir.WEST, "epiphany_contract", OpSacrificialContract(Contracts.EPIPHANY_CONTRACT, 5000_0000))
        add("wwweqwdwwwwdwqewwdwweqdwdqedeqaqeadaadaeqdaadadadaadqeadadad", HexDir.NORTH_WEST, "resistance_contract", OpSacrificialContract(Contracts.RESISTANCE_CONTRACT, 2000_0000))
        add("qaqdewwqwaqdadadawwwwadadadqawqwwe", HexDir.NORTH_EAST, "everwings_contract", OpSacrificialContract(Contracts.EVERWINGS_CONTRACT, 2000_0000))
        add("wwwwwwaqwwwwwdwqawwewqawdwqawwade", HexDir.NORTH_EAST, "cursed_contract", OpSacrificialContract(Contracts.CURSED_CONTRACT, 2000_0000))
        add("awawwawwwawwwwawwwwwawwwwwwawwwwww", HexDir.SOUTH_WEST, "range_contract", OpSacrificialContract(Contracts.RANGE_CONTRACT, 5000_0000))
        return result
    }
}
