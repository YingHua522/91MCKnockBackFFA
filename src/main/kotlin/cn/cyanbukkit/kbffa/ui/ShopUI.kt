package cn.cyanbukkit.kbffa.ui

import cn.cyanbukkit.kbffa.cyanlib.inventory.ClickableItem
import cn.cyanbukkit.kbffa.cyanlib.inventory.content.InventoryContents
import cn.cyanbukkit.kbffa.cyanlib.inventory.content.InventoryProvider
import cn.cyanbukkit.kbffa.sql.SQLManager
import cn.cyanbukkit.kbffa.text.Messages
import cn.cyanbukkit.kbffa.text.ShopItem
import org.bukkit.Sound
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import kotlin.apply

object ShopUI : InventoryProvider {


    override fun init(
        player: Player,
        contents: InventoryContents
    ) {
        var vertical = 0 // 垂直位置
        var horizontal = 0 // 水平位置
        ShopItem.entries.forEach {
            contents.set(vertical, horizontal, ClickableItem.of(it.getItemStack() ) { e->
                e.isCancelled = true
                val coins = SQLManager.getData(player.uniqueId.toString(), "coin")
                if (coins < it.price) {
                    player.sendMessage(Messages.NO_COINS)
                    player.playSound(player.location, Sound.VILLAGER_NO, 1f, 1f)
                    return@of
                } else {
                    player.inventory.addItem(it.getItemStack())
                    SQLManager.setData(player.uniqueId.toString(), hashMapOf(
                        "exp" to coins - it.price
                    ))
                    player.sendMessage("§a购买成功")
                    player.playSound(player.location, Sound.VILLAGER_YES, 1f, 1f)
                }
            })
            if (horizontal == 8) {
                horizontal = 0
                vertical++
            } else {
                horizontal++
            }
        }
    }
}