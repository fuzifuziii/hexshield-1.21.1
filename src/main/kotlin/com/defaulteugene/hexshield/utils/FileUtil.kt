package com.defaulteugene.hexshield.utils

import net.minecraft.client.Minecraft
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

object FileUtil {

    fun saveImageToScreenshots(image: BufferedImage, name: String) {
        val dir = getOrCreateDirectoryForImage()
        ImageIO.write(image, "png", dir.resolve("$name.png"))
    }

    fun getOrCreateDirectoryForImage(): File {
        val dir = Minecraft.getInstance().gameDirectory.resolve("screenshots").resolve("hexdump")
        dir.mkdirs()
        return dir
    }

}
