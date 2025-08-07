package cn.cyanbukkit.kbffa.ui

import cn.cyanbukkit.kbffa.map.DefaultKits
import cn.cyanbukkit.kbffa.map.PlayerListener.reSpawn
import cn.cyanbukkit.kbffa.text.*
import cn.cyanbukkit.kbffa.text.ItemInfo.blackGlass
import cn.cyanbukkit.kbffa.text.ItemInfo.closeButton
import cn.cyanbukkit.kbffa.text.ItemInfo.resetButton
import cn.cyanbukkit.kbffa.text.ItemInfo.saveButton
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryOpenEvent
import org.bukkit.event.player.PlayerDropItemEvent
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack


class EditorUI(
    val p: Player,
    val inv: Inventory
) : Listener {
    
    var isClose = false
    
    init {
        // 初始化物品排列
        p.getArrange().forEach { (item, slot) ->
            when (slot) {
                in 0..8 -> inv.setItem(slots[slot], item)
                in 9..35 -> inv.setItem(slot - 9, item)
            }
        }
        // 设置背景物品
        (27..35).forEach { inv.setItem(it, blackGlass) }
        inv.setItem(48, resetButton)
        inv.setItem(49, closeButton)
        inv.setItem(50, saveButton)
        p.openInventory(inv)
    }


    private val eventList = mutableListOf<Event>()

    @EventHandler
    fun closed(e: InventoryCloseEvent) {
        eventList.add(e)
        isClose = true
        eventList.forEach {
            it.handlers.unregister(this)
        }
    }


    @EventHandler
    fun onOpen(e: InventoryOpenEvent) {
        eventList.add(e)
        if (isClose) {
            eventList.forEach {
                it.handlers.unregister(this)
            }
        }
    }

    @EventHandler
    fun onMoveSlot(e: InventoryClickEvent) {
        eventList.add(e)
        if (isClose) {
            eventList.forEach {
                it.handlers.unregister(this)
            }
        }
        if (e.whoClicked == p) {
            if (e.clickedInventory == null) {
                return
            }
            if (e.clickedInventory != inv) {
                return
            }
            // 检查点击位置是否在允许的槽位内
            val isInKitSlots = e.slot in list || e.slot in slots
            // 获取当前光标物品
            val cursorItem = e.cursor
            // 检查光标物品是否属于 default 物品组
            val isDefaultItem = cursorItem != null && DefaultKits.entries.any { it.item.type == cursorItem.type }

            // 若光标有物品，且物品不属于 default 物品组，或者点击位置不在允许的槽位内，则取消操作
            if (cursorItem != null && cursorItem.type != Material.AIR) {
                when {
                    !isDefaultItem -> {
                        e.isCancelled = true
                        p.sendMessage("§c不能把别的东西放进去！")
                        return
                    }
                    !isInKitSlots -> {
                        e.isCancelled = true
                        p.sendMessage("§c不准移出这些物品！")
                        return
                    }
                }
            }

            // 检查当前物品是否是允许的
            // 如果尝试在前9格放入非允许物品，或者尝试移出物品，则取消操作
            when (e.currentItem) {
                blackGlass -> {
                    e.isCancelled = true
                    p.playSound(p.location, org.bukkit.Sound.NOTE_BASS, 1f, 1f)
                }
                closeButton -> {
                    e.isCancelled = true
                    p.closeInventory()
                    p.playSound(p.location, org.bukkit.Sound.CLICK, 1f, 1f)
                }
                saveButton -> {
                    e.isCancelled = true
                    saveArrange(p,e.inventory)
                    p.closeInventory()
                    p.reSpawn()
                    p.playSound(p.location, org.bukkit.Sound.CLICK, 1f, 1f)
                }
                resetButton -> {
                    e.isCancelled = true
                    saveItemJSON(p.uniqueId.toString(),
                        mutableMapOf<ItemStack, Int>().apply {
                            DefaultKits.entries.forEach  { kit ->
                                this[kit.item] = kit.slot
                            }
                        }
                    )
                    p.sendMessage(Messages.RESET)
                    p.playSound(p.location, org.bukkit.Sound.NOTE_BASS, 2F, 1f)
                    p.closeInventory()
                    p.reSpawn()
                }
                else -> {
                    // 其他情况处理
                }
            }
        }
    }



    @EventHandler
    fun onDropItem(e: PlayerDropItemEvent) {
        if (e.player != p) return
        if (isClose) eventList.forEach { it.handlers.unregister(this) }
        if (p.openInventory.topInventory == inv) {
            e.isCancelled = true
            p.sendMessage("§c不能在此界面丢弃物品！")
        }
    }



}