package cn.cyanbukkit.kbffa.ui

import cn.cyanbukkit.kbffa.cyanlib.inventory.ClickableItem
import cn.cyanbukkit.kbffa.cyanlib.inventory.SmartInventory
import cn.cyanbukkit.kbffa.cyanlib.inventory.content.InventoryContents
import cn.cyanbukkit.kbffa.text.ItemInfo
import cn.cyanbukkit.kbffa.ui.cos.KBItemUI
import cn.cyanbukkit.kbffa.ui.cos.KillEffectUI
import cn.cyanbukkit.kbffa.ui.cos.KillMessageUI
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/***
 * 注册菜单
 */
val cosUIBuilder: SmartInventory = SmartInventory.builder()
    .id("kb")
    .title("§6§l装饰菜单")
    .size(6,9)
    .provider(CosmeticsUI)
    .build()

val kbItemUI: SmartInventory = SmartInventory.builder()
    .id("kbitem")
    .title("§6§l击退棒子皮肤")
    .size(6,9)
    .provider(KBItemUI)
    .build()

val killMessageUI: SmartInventory = SmartInventory.builder()
    .id("killmessage")
    .title("§6§l亡语")
    .size(6,9)
    .provider(KillMessageUI)
    .build()

val killEffectUI: SmartInventory = SmartInventory.builder()
    .id("killmessage")
    .title("§6§l亡语")
    .size(6,9)
    .provider(KillEffectUI)
    .build()

val shopUI: SmartInventory = SmartInventory.builder()
    .title("§a§l商店")
    .size(6,9)
    .provider(ShopUI)
    .build()



fun itemPut(prefix: String, material: ItemStack, displayName: String, isUnlocked: Boolean, isSelected : Boolean) : ItemStack {
    return ItemStack(material).apply {
        itemMeta = itemMeta.apply {
            this.displayName = if (isUnlocked) "§a§l${prefix}: $displayName" else "§c§l${prefix}: $displayName §7(未解锁)"
            val l = mutableListOf<String>()
            l.add("") // 空行用于美观
            if (isUnlocked) {
                l.add("§a>> 你已解锁此皮肤！")
                if (isSelected) {
                    l.add("§a§l当前已选择 √")
                } else {
                    l.add("§e点击选择此皮肤")
                }
            } else {
                l.add("§c未解锁此皮肤！")
                l.add("§7§o通过§b抽奖§o获得") // 根据你的获取方式修改
            }
            lore = l
        }
    }
}


const val ITEMS_PER_PAGE = 21 // 每页显示的物品数量


val cosSlots = listOf(
    10, 11, 12, 13, 14, 15, 16, // 第一行
    19, 20, 21, 22, 23, 24, 25, // 第二行
    28, 29, 30, 31, 32, 33, 34 // 第三行
)

fun putPrevNext(player: Player, contents: InventoryContents, inventory: SmartInventory ) {
    // 设置每页显示多少物品
    contents.pagination().setItemsPerPage(ITEMS_PER_PAGE)
    // 手动将当前页的物品放置到预定义的槽位中
    // 这比使用 iterator 更灵活，因为你可以精确控制每个物品的位置
    val pageItems = contents.pagination().getPageItems()
    for (i in cosSlots.indices) {
        val flatIndex = cosSlots[i]
        val row = flatIndex / 9 // Calculate row from flat index
        val column = flatIndex % 9 // Calculate column from flat index
        if (i < pageItems.size) {
            contents.set(row, column, pageItems[i]) // Corrected: passing row and column
        } else {
            contents.set(row, column, ClickableItem.empty(ItemStack(ItemInfo.blackGlass).apply {
                itemMeta.apply {
                    displayName = " "
                }
            })) // Corrected: passing row and column
        }
    }
    if (!contents.pagination().isFirst()) {
        contents.set(5, 0, ClickableItem.of(ItemStack(Material.ARROW).apply {
            itemMeta.apply {
                displayName = "§a§l« 上一页"
            }
        }) {
            inventory.open(player, contents.pagination().previous().getPage())
        })
    } else {
        contents.set(5, 0, ClickableItem.empty(ItemStack(Material.BARRIER).apply {
            itemMeta.apply {
                displayName = "§7§l已经是第一页了"
            }
        }))
    }

    if (!contents.pagination().isLast()) {
        contents.set(5, 8, ClickableItem.of(ItemStack(Material.ARROW).apply {
            itemMeta.apply {
                displayName = "§a§l下一页 »"
            }
        }) {
            inventory.open(player, contents.pagination().next().getPage())
        })
    } else {
        contents.set(5, 8, ClickableItem.empty(ItemStack(Material.BARRIER).apply {
            itemMeta.apply {
                displayName = "§7§l已经是最后一页了"
            }
        }))
    }
}