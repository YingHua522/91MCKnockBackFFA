package cn.cyanbukkit.kbffa.text

import cn.cyanbukkit.kbffa.map.DefaultKits
import cn.cyanbukkit.kbffa.sql.SQLPlayerJSON
import cn.cyanbukkit.kbffa.ui.cos.KBItemUI
import com.alibaba.fastjson2.JSONObject
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack

object ItemInfo {

    val blackGlass = ItemStack(Material.STAINED_GLASS_PANE).apply {
        itemMeta = itemMeta.apply {
            displayName = "§8⬆ §7背包"
            lore = listOf(
                "§8⬇ §7快捷栏",
            )
        }
    }

    val resetButton = ItemStack(Material.TNT).apply {
        itemMeta = itemMeta.apply {
            displayName = "§c重置物品位置"
            lore = listOf(
                "§7将你的物品栏布局重置为默认状态",
            )
        }
    }

    val saveButton = ItemStack(Material.BLAZE_ROD).apply {
        itemMeta = itemMeta.apply {
            displayName = "§6保存"
        }
    }

    val closeButton = ItemStack(Material.BARRIER).apply {
        itemMeta = itemMeta.apply {
            displayName = "§c关闭"
            lore = listOf(
                "§7点击关闭",
            )
        }
    }


}

/**
 * 获取玩家的物品排列
 */
fun Player.getArrange(): MutableMap<ItemStack, Int> {
    val itemStacks = mutableMapOf<ItemStack, Int>()
    val json = SQLPlayerJSON.getJSON(uniqueId.toString())
    json.getJSONObject("item")?.let { inv ->
        inv.innerMap.forEach { (key, value) ->
            val type = DefaultKits.valueOf(key)
            val item =  if (type == DefaultKits.STICK) { // 皮肤
                val kbItemData = KBItemUI.getPlayerKBItemData(uniqueId)
                val kbItemSkin = kbItemData.select
                ItemStack(kbItemSkin.material, 1, kbItemSkin.short).apply {
                    itemMeta = itemMeta.apply {
                        displayName = kbItemSkin.displayName
                        spigot().isUnbreakable = true
                    }
                    this.addUnsafeEnchantment(org.bukkit.enchantments.Enchantment.KNOCKBACK, 2)
                }
            } else {
                type.item
            }
            itemStacks[item] = value as Int
        }
        return itemStacks
    }
    // 如果不存在"item"键，返回默认排列
    var i = 0
    DefaultKits.entries.forEach  { kit ->
        val type = DefaultKits.valueOf(kit.name)
        val item =  if (type == DefaultKits.STICK) { // 皮肤
            val kbItemData = KBItemUI.getPlayerKBItemData(uniqueId)
            val kbItemSkin = kbItemData.select
            ItemStack(kbItemSkin.material, 1, kbItemSkin.short).apply {
                itemMeta = itemMeta.apply {
                    displayName = kbItemSkin.displayName
                    spigot().isUnbreakable = true
                }
                this.addUnsafeEnchantment(org.bukkit.enchantments.Enchantment.KNOCKBACK, 2)
            }
        } else {
            type.item
        }
        itemStacks[item] = i
        i++
    }
    return itemStacks
}


fun saveArrange(p: Player, inv: Inventory) {
    val itemStacks = mutableMapOf<ItemStack, Int>()
    // 遍历背包内容（0-26槽位）
    list.forEachIndexed { index, slot ->
        inv.getItem(slot)?.let {
            itemStacks[it] = index + 9 // 映射到9-35
        }
    }
    // 遍历快捷栏（36-44槽位）
    slots.forEachIndexed { index, slot ->
        inv.getItem(slot)?.let {
            itemStacks[it] = index // 映射到0-8
        }
    }
    saveItemJSON(p.uniqueId.toString(), itemStacks)
    p.sendMessage(Messages.SAVED)
}

/**
 *
 */
fun saveItemJSON(uuid: String, itemStacks: MutableMap<ItemStack, Int>) {
    val json = SQLPlayerJSON.getJSON(uuid)
    // 修复点：确保item对象不为null
    val item = json.getJSONObject("item") ?: JSONObject()
    itemStacks.forEach { (itemStack, slot) ->
        // 查找匹配的默认物品作为键
        val defaultItem = DefaultKits.entries.find { it.item.type == itemStack.type }
        if (defaultItem != null) {
            item[defaultItem.name] = slot // 保存物品槽位
        }
    }
    json["item"] = item // 更新JSON对象
    SQLPlayerJSON.setJSON(uuid, json)
}


val list = (0..26).toMutableList()
val slots = (36..44).toMutableList()
