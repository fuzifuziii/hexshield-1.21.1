package com.defaulteugene.hexshield.utils.iota_images

import at.petrak.hexcasting.api.casting.iota.IotaType
import net.minecraft.ChatFormatting
import java.awt.BasicStroke
import java.awt.Color

class IotaIsNullAdapter(private val type : IotaType<*>) : AbstractAdapter() {

    override fun getFieldColor(): Color = Color(ChatFormatting.DARK_RED.color ?: 0x8B0000)
    override fun getAdditionalInfoColor(): Color = Color(ChatFormatting.DARK_RED.color ?: 0x8B0000)

    override fun draw() {
        val prevStroke = graphics.stroke

        graphics.stroke = BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
        graphics.color = getAdditionalInfoColor()
        graphics.drawOval(256, 256, 512, 512)
        graphics.drawLine(256, 1024-256, 1024-256, 256)

        graphics.stroke = prevStroke
    }

    override fun postDraw() {
        if (type == null) {
            // this case is unreachable, but...
            appendInfo(graphics, "???", "", "", additionDataColor = getAdditionalInfoColor())
        } else {
            appendInfo(graphics, type.toString(), "", "", additionDataColor = getAdditionalInfoColor())
        }
    }
}
