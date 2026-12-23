package com.defaulteugene.hexshield.command.client

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.arguments.StringArgumentType
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.network.chat.Component
import net.minecraft.client.Minecraft
import net.minecraft.world.InteractionHand
import com.defaulteugene.hexshield.utils.FileUtil
import com.defaulteugene.hexshield.utils.ImageUtil
import java.text.SimpleDateFormat
import java.util.Date

/** Client-side utility command; the old Fabric-only image dumper is being ported separately. */
object CommandHexDump {
    private fun execute(filename: String?): Int {
        val client = Minecraft.getInstance()
        val player = client.player ?: return 0
        var stack = player.getItemInHand(InteractionHand.MAIN_HAND)
        var iotas = ImageUtil.getIotas(stack)
        if (iotas.isNullOrEmpty()) {
            stack = player.getItemInHand(InteractionHand.OFF_HAND)
            iotas = ImageUtil.getIotas(stack)
        }
        if (iotas.isNullOrEmpty()) {
            player.displayClientMessage(Component.translatable("hexshield.misc.hexdump.iota_not_found"), false)
            return 0
        }
        val wrappers = iotas.flatMap { ImageUtil.unwrap(it) }
        val image = ImageUtil.withCaption(ImageUtil.combineImages(4, wrappers.map(ImageUtil::iotaToImage).toTypedArray()), filename)
        val name = filename ?: if (stack.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME)) stack.hoverName.string else "UNKNOWN"
        val stamp = SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(Date())
        val outputName = "$name $stamp"
        FileUtil.saveImageToScreenshots(image, outputName)
        player.displayClientMessage(Component.translatable("hexshield.misc.hexdump.success", "$outputName.png"), false)
        return 0
    }

    fun getBuilder(): LiteralArgumentBuilder<CommandSourceStack> = Commands.literal("hexdump")
        .then(Commands.argument("filename", StringArgumentType.string())
            .executes { context -> execute(StringArgumentType.getString(context, "filename")) })
        .executes { execute(null) }
}
