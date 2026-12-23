package com.defaulteugene.hexshield.compat

import com.defaulteugene.hexshield.registry.Items
import dev.emi.emi.api.EmiEntrypoint
import dev.emi.emi.api.EmiPlugin
import dev.emi.emi.api.EmiRegistry
import dev.emi.emi.api.recipe.EmiInfoRecipe
import dev.emi.emi.api.recipe.EmiWorldInteractionRecipe
import dev.emi.emi.api.stack.EmiStack
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.level.ItemLike

/** Spell-created items have no crafting-table recipe. Show their actual acquisition instead. */
@EmiEntrypoint
class HexShieldEmiPlugin : EmiPlugin {
    override fun register(registry: EmiRegistry) {
        fun acquisition(id: String, item: ItemLike, vararg text: String) {
            registry.addRecipe(EmiInfoRecipe(listOf(EmiStack.of(item)),
                text.map { key ->
                    Component.literal(Component.translatable(key).string
                        .replace("<br>", "\n")
                        .replace(Regex("\\$\\([^)]*\\)"), "")
                        .replace("/$", ""))
                }, ResourceLocation.parse("hexshield:acquisition/$id")))
        }
        acquisition("warden_soul", Items.wardenSoul, "hexshield.page.strongest_souls.3")
        acquisition("dragon_soul", Items.dragonSoul, "hexshield.page.strongest_souls.4")
        acquisition("wardenyst", Items.wardenShard, "hexshield.page.mobithysts.crafting.wardenyst", "hexshield.page.mobithysts.wardenyst")
        acquisition("dragonyst", Items.dragonShard, "hexshield.page.mobithysts.crafting.dragonyst", "hexshield.page.mobithysts.dragonyst")
        acquisition("philosopher_battery", Items.itemPhilosopherMediaBattery,
            "hexshield.page.create_philosopher_battery.0", "hexshield.page.create_philosopher_battery.2")
        acquisition("shadow_arrow", Items.shadowArrow, "hexshield.page.spectralarrow.0")

        // These are spell transformations, not additional crafting-table recipes.
        fun spellRecipe(id: String, soul: ItemLike, material: ItemLike, output: ItemLike, dust: Int) {
            registry.addRecipe(EmiWorldInteractionRecipe.builder()
                .id(ResourceLocation.parse("hexshield:spell/$id"))
                .leftInput(EmiStack.of(soul))
                .rightInput(EmiStack.of(material, 8), false)
                .output(EmiStack.of(output)) { slot ->
                    slot.appendTooltip(Component.translatable("hexcasting.action.hexshield:$id"))
                        .appendTooltip(Component.translatable("hexshield.emi.spell_cost", dust))
                }
                .build())
        }
        BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse("hexgloop:gloop")).ifPresent { gloop ->
            spellRecipe("craft_wardenyst", Items.wardenSoul, gloop, Items.wardenShard, 100)
        }
        spellRecipe("craft_dragonyst", Items.dragonSoul, Items.wardenShard, Items.dragonShard, 1000)
    }
}
