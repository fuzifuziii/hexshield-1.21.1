package com.defaulteugene.hexshield.utils.iota_images

import at.petrak.hexcasting.api.casting.math.HexPattern
import com.defaulteugene.hexshield.utils.ImageUtil
import net.minecraft.network.chat.Component
import net.minecraft.world.phys.Vec2
import java.awt.Color
import java.awt.Font

/** Lightweight rendering retained for the optional hexdump utility. */
class HexPatternAdapter(private val pattern: HexPattern) : AbstractAdapter() {
    override fun draw() {
        val points = pattern.toLines(1f, Vec2.ZERO)
        if (points.size < 2) return
        val minX = points.minOf { it.x }
        val minY = points.minOf { it.y }
        val width = (points.maxOf { it.x } - minX).coerceAtLeast(0.001f)
        val height = (points.maxOf { it.y } - minY).coerceAtLeast(0.001f)
        val scale = 800f / maxOf(width, height)
        val offsetX = (1024f - width * scale) / 2f
        val offsetY = (1024f - height * scale) / 2f
        val oldStroke = graphics.stroke
        graphics.stroke = java.awt.BasicStroke(12f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND)
        for (i in 0 until points.lastIndex) {
            val a = points[i]
            val b = points[i + 1]
            val ax = ((a.x - minX) * scale + offsetX).toInt()
            val ay = ((a.y - minY) * scale + offsetY).toInt()
            val bx = ((b.x - minX) * scale + offsetX).toInt()
            val by = ((b.y - minY) * scale + offsetY).toInt()
            graphics.color = Color.getHSBColor(1f - i.toFloat() / points.lastIndex, 1f, 1f)
            ImageUtil.drawArrowLine(graphics, ax, ay, bx, by, 24, 16)
        }
        graphics.stroke = oldStroke
    }

    override fun postDraw() {
        appendInfo(graphics, Component.translatable("hexcasting.iota.hexcasting:pattern").string, "hexcasting", pattern.toChatString(), additionDataColor = Color.WHITE)
    }
}
