package com.defaulteugene.hexshield.utils.iota_images

import net.minecraft.network.chat.Component
import java.awt.Color
import java.awt.Font

object GarbageAdapter : AbstractAdapter() {

    override fun getFieldColor(): Color = Color.RED
    override fun getMainInfoColor(): Color = Color.RED
    override fun getAdditionalInfoColor(): Color = Color.RED

    override fun draw() {
        val prevFont = graphics.font

        graphics.font = Font(prevFont.fontName, prevFont.style, 768)
        graphics.color = getAdditionalInfoColor()
        val width = graphics.fontMetrics.stringWidth("X")
        graphics.drawString("X", 512 - width / 2, 1024 - 256)

        graphics.font = prevFont
    }

    override fun postDraw() {
        appendInfo(
            graphics,
            Component.translatable("hexcasting.spelldata.unknown").string,
            "hexcasting",
            "",
            getAdditionalInfoColor(),
            getAdditionalInfoColor()
        )
    }
}
