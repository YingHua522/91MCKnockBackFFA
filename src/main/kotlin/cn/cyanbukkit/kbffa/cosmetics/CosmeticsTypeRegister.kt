package cn.cyanbukkit.kbffa.cosmetics

import cn.cyanbukkit.kbffa.cosmetics.killeffect.KillEffectJSONData
import cn.cyanbukkit.kbffa.cosmetics.killmessages.KillMessageJSONData
import cn.cyanbukkit.kbffa.cosmetics.knockbackitem.KBItemJSONData
import cn.cyanbukkit.kbffa.cyanlib.inventory.SmartInventory
import cn.cyanbukkit.kbffa.cyanlib.inventory.content.SlotPos
import cn.cyanbukkit.kbffa.ui.kbItemUI
import cn.cyanbukkit.kbffa.ui.killEffectUI
import cn.cyanbukkit.kbffa.ui.killMessageUI
import org.bukkit.Material
import org.bukkit.inventory.ItemStack

enum class CosmeticsTypeRegister(
    val jsonKey: String, // 对应json的key
    val itemStack: ItemStack, // 物品
    val slots: SlotPos,
    val clazz: SmartInventory,
    val java: Class<*>,
) {


    KB_ITEM(
        "kbitem", ItemStack(Material.STICK).apply {
            itemMeta = itemMeta.apply {
                displayName = "§e§l击退物品"
                lore = listOf(
                    "§7点击查看解锁与设置"
                )
            }
        }, SlotPos.of(1,1),kbItemUI, KBItemJSONData::class.java
    ),
    KILL_MESSAGE("killmessage", ItemStack(Material.BOOK).apply {
        itemMeta = itemMeta.apply {
            displayName = "§e§l击杀消息"
            lore = listOf(
                "§7点击查看解锁与设置"
            )
        }
    }, SlotPos.of(1,3),killMessageUI, KillMessageJSONData::class.java),
    KILL_EFFECT("killeffect", ItemStack(Material.IRON_SWORD).apply {
        itemMeta = itemMeta.apply {
            displayName = "§e§l击杀效果"
            lore = listOf(
                "§7点击查看解锁与设置"
            )
        }
    }, SlotPos.of(1,5),killEffectUI, KillEffectJSONData::class.java)
}