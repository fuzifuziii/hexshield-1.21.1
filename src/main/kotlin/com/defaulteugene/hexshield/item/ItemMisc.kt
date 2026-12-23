package com.defaulteugene.hexshield.item

import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Rarity

class ItemMisc(settings: Properties, rarity: Rarity) : Item(settings.rarity(rarity))
