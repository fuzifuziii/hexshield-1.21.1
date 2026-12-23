package com.defaulteugene.hexshield.item

import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.common.items.magic.ItemMediaHolder
import com.defaulteugene.hexshield.HexShield
import com.defaulteugene.hexshield.utils.ColorOrder
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Item
import net.minecraft.network.chat.Component as Text
import net.minecraft.world.item.Rarity
import net.minecraft.core.NonNullList as DefaultedList
import net.minecraft.world.level.Level as World
import java.text.DecimalFormat

class ItemPhilosopherMediaBattery(settings: Properties) : ItemMediaHolder(settings.rarity(Rarity.EPIC)), ICustomDisplayInfo {

    fun newStack(media: Long): ItemStack {
        if (media <= 0)
            return ItemStack(this)

        return withMedia(ItemStack(this), media, media)
    }

    override fun canProvideMedia(stack: ItemStack): Boolean {
        return true
    }

    override fun canRecharge(stack: ItemStack): Boolean {
        return false
    }

    override fun getMedia(stack: ItemStack): Long {
        return getMaxMedia(stack)
    }

    override fun setMedia(stack: ItemStack, media: Long) {
    }

    override fun isBarVisible(stack: ItemStack): Boolean = false

    override fun appendHoverText(pStack: ItemStack, context: Item.TooltipContext, pTooltipComponents: MutableList<Text>, pIsAdvanced: net.minecraft.world.item.TooltipFlag) {
        val maxMedia = getMaxMedia(pStack)
        if (maxMedia <= 0)
            return

        val capacityString = Text.literal(DUST_AMOUNT_FORMATTER.format((maxMedia / MediaConstants.DUST_UNIT.toFloat()).toDouble()))
            .append(Text.literal(" "))
            .append(Text.translatable("hexshield.misc.literal.inf").string)
            .append(Text.literal(" "))
            .append(Text.translatable("hexshield.misc.unit.dust").string)
            .string

        val capacityComponent = Text.empty()
        for (i in capacityString.indices) {
            capacityComponent.append(ColorOrder.createRainbowText(Text.literal("${capacityString[i]}"), context.level(), i))
        }

        pTooltipComponents.add(Text.translatable("hexshield.tooltip.media_amount", capacityComponent))
    }

    override fun isFoil(stack: ItemStack): Boolean {
        return getMedia(stack) / MediaConstants.DUST_UNIT.toFloat() > 15
    }

    companion object {
        val DUST_AMOUNT_FORMATTER = DecimalFormat("###,###.##")
    }

    override fun getDisplayLabel(stack: ItemStack): String? {
        val media = getMaxMedia(stack)
        if (media <= 0)
            return null
        return Text.translatable("hexshield.misc.literal.inf").string
    }

}
