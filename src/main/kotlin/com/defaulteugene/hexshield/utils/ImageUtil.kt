package com.defaulteugene.hexshield.utils

import at.petrak.hexcasting.api.casting.iota.*
import at.petrak.hexcasting.api.item.HexHolderItem
import at.petrak.hexcasting.api.item.IotaHolderItem
import com.defaulteugene.hexshield.utils.iota_images.*
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import java.awt.Color
import java.awt.Font
import java.awt.Graphics2D
import java.awt.image.BufferedImage

object ImageUtil {
    class IotaWrapper(val iota: Iota?, val type: IotaType<*>?) {
        companion object {
            val OPEN_BRACE = IotaWrapper(null, null)
            val CLOSE_BRACE = IotaWrapper(null, null)
        }
    }

    fun getIotas(stack: net.minecraft.world.item.ItemStack): List<Iota>? = when (val item = stack.item) {
        is HexHolderItem -> item.getHex(stack, null)
        is IotaHolderItem -> listOfNotNull(item.readIota(stack))
        else -> null
    }

    fun unwrap(iota: Iota, braces: Boolean = true): List<IotaWrapper> {
        if (iota !is ListIota) return listOf(IotaWrapper(iota, iota.type))
        val inner = iota.list.flatMap { unwrap(it, true) }
        return if (braces) listOf(IotaWrapper.OPEN_BRACE) + inner + IotaWrapper.CLOSE_BRACE else inner
    }

    fun iotaToImage(wrapper: IotaWrapper): BufferedImage {
        if (wrapper === IotaWrapper.OPEN_BRACE) return BraceAdapter.left.createImage()
        if (wrapper === IotaWrapper.CLOSE_BRACE) return BraceAdapter.right.createImage()
        val iota = wrapper.iota ?: return IotaIsNullAdapter(wrapper.type!!).createImage()
        return when (iota) {
            is EntityIota -> EntityAdapter.createImage()
            is GarbageIota, is NullIota -> GarbageAdapter.createImage()
            is BooleanIota -> BooleanAdapter.adapt(iota.bool).createImage()
            is DoubleIota -> NumberAdapter(iota.double).createImage()
            is PatternIota -> HexPatternAdapter(iota.pattern).createImage()
            is Vec3Iota -> Vec3Adapter(iota.vec3).createImage()
            else -> UnknownAdapter(iota.type).createImage()
        }
    }

    fun combineImages(minInRow: Int, images: Array<BufferedImage>): BufferedImage {
        if (images.isEmpty()) return BufferedImage(1024, 1024, BufferedImage.TYPE_INT_ARGB)
        val width = minOf(maxOf(1, minInRow), images.size)
        val height = (images.size + width - 1) / width
        val combined = BufferedImage(1024 * width, 1024 * height, BufferedImage.TYPE_INT_ARGB)
        val graphics = combined.createGraphics()
        graphics.color = Color.WHITE
        graphics.fillRect(0, 0, combined.width, combined.height)
        images.forEachIndexed { i, image -> graphics.drawImage(image, (i % width) * 1024, (i / width) * 1024, null) }
        graphics.dispose()
        return combined
    }

    fun withCaption(source: BufferedImage, caption: String?): BufferedImage {
        val extra = if (caption.isNullOrBlank()) 0 else 150
        val result = BufferedImage(source.width, source.height + extra, BufferedImage.TYPE_INT_ARGB)
        val graphics = result.createGraphics()
        graphics.color = Color.WHITE
        graphics.fillRect(0, 0, result.width, result.height)
        graphics.drawImage(source, 0, extra, null)
        if (extra > 0) {
            graphics.color = Color(0x42, 0x28, 0x80)
            graphics.font = Font(Font.SANS_SERIF, Font.BOLD, 64)
            val text = caption!!
            graphics.drawString(text, (result.width - graphics.fontMetrics.stringWidth(text)) / 2, 100)
        }
        graphics.dispose()
        return result
    }

    fun drawArrowLine(g: Graphics2D, x1: Int, y1: Int, x2: Int, y2: Int, d: Int, h: Int) {
        val dx = x2 - x1
        val dy = y2 - y1
        val length = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).coerceAtLeast(1.0)
        val ux = dx / length
        val uy = dy / length
        val bx = x2 - ux * d
        val by = y2 - uy * d
        val px = -uy * h
        val py = ux * h
        g.drawLine(x1, y1, x2, y2)
        g.fillPolygon(intArrayOf(x2, (bx + px).toInt(), (bx - px).toInt()), intArrayOf(y2, (by + py).toInt(), (by - py).toInt()), 3)
    }
}
