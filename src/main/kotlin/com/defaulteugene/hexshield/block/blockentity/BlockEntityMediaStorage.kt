package com.defaulteugene.hexshield.block.blockentity

import at.petrak.hexcasting.api.utils.extractMedia
import at.petrak.hexcasting.common.lib.HexItems
import com.defaulteugene.hexshield.registry.BlockEntities
import com.defaulteugene.hexshield.registry.Blocks
import com.defaulteugene.hexshield.compat.NbtCompound
import com.defaulteugene.hexshield.utils.MathUtil.pretty
import com.mojang.datafixers.util.Pair
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.HolderLookup
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.PacketFlow
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.network.chat.Component
import net.minecraft.world.Container
import net.minecraft.world.WorldlyContainer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntitySelector
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.ChestBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.ChestBlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import java.util.UUID
import kotlin.math.min

class BlockEntityMediaStorage(pos: BlockPos, state: BlockState) : BlockEntity(BlockEntities.mediaStorage, pos, state), Container {
    val slots = arrayListOf<UUID>()
    private val items = hashMapOf<UUID, ItemStack>()
    private val counts = hashMapOf<UUID, Long>()
    var pushBuffer: ItemStack = ItemStack.EMPTY
    var selectedSlot = -1
    var powered: Boolean? = null
        set(value) { if (field != value) { field = value; sync() } }
    private val toDelete = hashSetOf<UUID>()

    fun nextSlot() { selectedSlot = if (selectedSlot >= slots.size - 1) -1 else selectedSlot + 1; sync() }
    private fun currentId(): UUID? = if (selectedSlot in slots.indices) slots[selectedSlot] else null
    fun getCurrentSlotStack() = currentId()?.let { items[it] }
    fun getCurrentSlotCount() = currentId()?.let { counts[it] }
    fun extractStackFromCurrentSlot(): ItemStack? {
        val id = currentId() ?: return null
        val item = items[id] ?: return null
        val count = min(item.maxStackSize.toLong(), counts[id] ?: return null).toInt()
        if (count.toLong() >= (counts[id] ?: 0)) toDelete.add(id)
        return item.copy().also { it.count = count }
    }

    private fun sync() {
        setChanged()
        level?.let { world -> if (!world.isClientSide) world.sendBlockUpdated(blockPos, blockState, blockState, Block.UPDATE_CLIENTS) }
    }

    private fun clearInner() { slots.clear(); items.clear(); counts.clear() }
    private fun totalMedia(): Long = slots.sumOf { id -> extractMedia(items[id]!!, -1L, false, true) * (counts[id] ?: 0) }

    fun toItemStack(): ItemStack {
        val stack = ItemStack(Blocks.mediaStorage)
        val tag = NbtCompound()
        writeStorage(tag, requireNotNull(level).registryAccess())
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag))
        return stack
    }

    fun fromItemStack(stack: ItemStack) {
        val tag = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA)?.copyTag() ?: return
        readStorage(tag, requireNotNull(level).registryAccess())
    }

    private fun invalidateSlots() { toDelete.forEach { slots.remove(it); items.remove(it); counts.remove(it) }; toDelete.clear() }
    fun updateBuffer() {
        if (pushBuffer.isEmpty) return
        for (id in slots) if (ItemStack.isSameItemSameComponents(items[id], pushBuffer)) {
            counts[id] = counts.getValue(id) + pushBuffer.count; pushBuffer = ItemStack.EMPTY; sync(); return
        }
        if (slots.size >= 1024) return
        val id = UUID.randomUUID(); slots.add(id); items[id] = pushBuffer.copy().also { it.count = 1 }; counts[id] = pushBuffer.count.toLong(); pushBuffer = ItemStack.EMPTY; sync()
    }

    fun updatePusher() {
        val id = currentId() ?: return
        val stored = items[id] ?: return
        val total = counts[id] ?: return
        val target = getInventoryAt(level ?: return, blockPos.below()) ?: return
        var left = stored.copy().also { it.count = min(it.maxStackSize.toLong(), total).toInt() }
        val initial = left.count
        for (slot in 0 until target.containerSize) {
            if (left.isEmpty || !target.canPlaceItem(slot, left)) continue
            val existing = target.getItem(slot)
            if (existing.isEmpty) { target.setItem(slot, left.copy()); left = ItemStack.EMPTY }
            else if (ItemStack.isSameItemSameComponents(existing, left)) {
                val amount = min(existing.maxStackSize - existing.count, left.count); existing.grow(amount); left.shrink(amount)
            }
        }
        val extracted = initial - left.count
        if (extracted > 0) {
            if (extracted.toLong() >= total) { toDelete.add(id); invalidateSlots() } else counts[id] = total - extracted
            target.setChanged()
            sync()
        }
    }

    companion object {
        fun tick(level: Level, pos: BlockPos, state: BlockState, entity: BlockEntityMediaStorage) {
            if (entity.powered == null) entity.powered = level.hasNeighborSignal(pos)
            entity.invalidateSlots(); entity.updateBuffer(); if (entity.powered == false) entity.updatePusher()
            if (entity.selectedSlot >= entity.slots.size) entity.selectedSlot = -1
        }

        fun applyLensOverlay(lines: MutableList<Pair<ItemStack, Component>>, pos: BlockPos, level: Level) {
            val tile = level.getBlockEntity(pos) as? BlockEntityMediaStorage ?: return
            lines.add(Pair(ItemStack(HexItems.CHARGED_AMETHYST.get()), Component.translatable("block.hexshield.media_storage.total_media", tile.totalMedia().pretty)))
            if (tile.selectedSlot !in tile.slots.indices) {
                lines.add(Pair(ItemStack(net.minecraft.world.level.block.Blocks.CHEST), Component.translatable("block.hexshield.media_storage.page.none")))
                lines.add(Pair(ItemStack(Items.PAPER), Component.translatable("block.hexshield.media_storage.page.count", tile.slots.size)))
                return
            }
            val stack = tile.getCurrentSlotStack()
            lines.add(Pair(stack ?: ItemStack(Items.BARRIER), Component.translatable("block.hexshield.media_storage.stack", stack?.hoverName ?: Component.translatable("block.hexshield.media_storage.unknown").withStyle(ChatFormatting.RED), tile.getCurrentSlotCount())))
            lines.add(Pair(ItemStack(Items.PAPER), Component.translatable("block.hexshield.media_storage.page", tile.selectedSlot + 1, tile.slots.size)))
        }

        fun getInternalStorageTag(stack: ItemStack): NbtCompound? = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA)?.copyTag()

        private fun getInventoryAt(level: Level, pos: BlockPos): Container? {
            val block = level.getBlockState(pos).block
            val be = level.getBlockEntity(pos)
            if (be is Container) return be
            return level.getEntities(null, AABB(pos)).firstOrNull { it is Container && it.isAlive } as? Container
        }
    }

    private fun readStorage(tag: NbtCompound, registries: HolderLookup.Provider) {
        clearInner(); selectedSlot = tag.getInt("SelectedSlot")
        val list = tag.getList("InnerItems", 10)
        for (i in 0 until list.size) {
            val entry = list.getCompound(i)
            val stack = ItemStack.parseOptional(registries, entry)
            val count = entry.getLong("RealCount")
            if (stack.isEmpty || count <= 0 || !entry.hasUUID("SlotUUID")) continue
            val id = entry.getUUID("SlotUUID")
            slots.add(id); counts[id] = count; items[id] = stack
        }
        pushBuffer = ItemStack.parseOptional(registries, tag.getCompound("PushBuffer"))
        // Recompute power from the new position instead of restoring a stale signal.
        powered = null
    }

    private fun writeStorage(tag: NbtCompound, registries: HolderLookup.Provider) {
        tag.putInt("SelectedSlot", selectedSlot)
        val list = net.minecraft.nbt.ListTag()
        for (id in slots) {
            val item = items[id]?.takeUnless { it.isEmpty } ?: continue
            val entry = NbtCompound()
            entry.putUUID("SlotUUID", id)
            entry.putLong("RealCount", counts[id] ?: 0)
            entry.merge(item.save(registries) as NbtCompound)
            list.add(entry)
        }
        tag.put("InnerItems", list)
        tag.put("PushBuffer", pushBuffer.saveOptional(registries))
        powered?.let { tag.putBoolean("IsPowered", it) }
    }

    override fun loadAdditional(tag: NbtCompound, registries: HolderLookup.Provider) { super.loadAdditional(tag, registries); readStorage(tag, registries) }
    override fun saveAdditional(tag: NbtCompound, registries: HolderLookup.Provider) { super.saveAdditional(tag, registries); writeStorage(tag, registries) }
    override fun getUpdateTag(registries: HolderLookup.Provider): NbtCompound = NbtCompound().also { saveAdditional(it, registries) }
    override fun getUpdatePacket(): Packet<ClientGamePacketListener> = ClientboundBlockEntityDataPacket.create(this)

    override fun getContainerSize() = 1
    override fun isEmpty() = pushBuffer.isEmpty
    override fun getItem(slot: Int) = pushBuffer
    override fun removeItem(slot: Int, amount: Int) = pushBuffer.split(amount)
    override fun removeItemNoUpdate(slot: Int) = pushBuffer.also { pushBuffer = ItemStack.EMPTY }
    override fun setItem(slot: Int, stack: ItemStack) { pushBuffer = stack; sync() }
    override fun stillValid(player: Player) = false
    override fun clearContent() { pushBuffer = ItemStack.EMPTY; sync() }
    override fun canPlaceItem(slot: Int, stack: ItemStack) = slot == 0 && !stack.isDamaged && stack.count > 0 && extractMedia(stack, -1L, false, true) > 0
}
