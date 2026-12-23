package com.defaulteugene.hexshield.utils.iota_images

import net.minecraft.network.chat.Component
import java.awt.Color
import java.awt.Font

class NumberAdapter(private val num: Double) : AbstractAdapter() {

    override fun getAdditionalInfoColor(): Color = Color.MAGENTA

    override fun draw() {
        val prevFont = graphics.font

        graphics.font = Font(prevFont.fontName, prevFont.style, 256)
        graphics.color = getAdditionalInfoColor()
        val num = String.format("%.2f", num)
        val width = graphics.fontMetrics.stringWidth(num)
        graphics.drawString(num, 512 - width / 2, 512 + 64)

        graphics.font = prevFont
    }

    override fun postDraw() {
        appendInfo(
            graphics,
            Component.translatable("hexcasting.iota.hexcasting:double").string,
            "hexcasting",
            "",
            additionDataColor = Color.BLUE
        )
    }
}
