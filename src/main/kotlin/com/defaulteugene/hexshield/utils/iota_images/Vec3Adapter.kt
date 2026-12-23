package com.defaulteugene.hexshield.utils.iota_images

import net.minecraft.network.chat.Component
import net.minecraft.world.phys.Vec3
import java.awt.BasicStroke
import java.awt.Color

class Vec3Adapter(private val vec : Vec3) : AbstractAdapter() {

    override fun getAdditionalInfoColor(): Color = Color.RED
    override fun draw() {
        val prevStroke = graphics.stroke

        graphics.stroke = BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
        graphics.drawLine(128, 896, 896, 128)
        graphics.drawLine(896, 128, 820, 140)
        graphics.drawLine(896, 128, 884, 204)

        graphics.stroke = prevStroke
    }

    override fun postDraw() {
        appendInfo(
            graphics,
            Component.translatable("hexcasting.iota.hexcasting:vec3").string,
            "hexcasting",
            "(${vec.x}, ${vec.y}, ${vec.z})",
            additionDataColor = getAdditionalInfoColor()
        )
    }
}
