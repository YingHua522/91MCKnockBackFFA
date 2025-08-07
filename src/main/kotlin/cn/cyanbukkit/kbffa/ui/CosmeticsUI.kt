package cn.cyanbukkit.kbffa.ui

import cn.cyanbukkit.kbffa.KnockBackFFA.awards
import cn.cyanbukkit.kbffa.cosmetics.CosmeticsTypeRegister
import cn.cyanbukkit.kbffa.cyanlib.inventory.ClickableItem
import cn.cyanbukkit.kbffa.cyanlib.inventory.content.InventoryContents
import cn.cyanbukkit.kbffa.cyanlib.inventory.content.InventoryProvider
import cn.cyanbukkit.kbffa.feat.loottery.LotteryLAMP
import cn.cyanbukkit.kbffa.sql.SQLManager
import cn.cyanbukkit.kbffa.text.ItemInfo
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

object CosmeticsUI : InventoryProvider {

    override fun init(
        player: Player,
        contents: InventoryContents
    ) {
        CosmeticsTypeRegister.entries.forEach { a->
            contents.set(a.slots, ClickableItem.of(a.itemStack) {
                a.clazz.open(player)
            })
        }
        // 抽奖
        contents.set(5, 4, ClickableItem.of(ItemStack(Material.TRIPWIRE_HOOK).apply {
            itemMeta = itemMeta.apply {
                displayName = "§6§l抽奖"
                lore = listOf(
                    "§7点击抽奖",
                    "§7消耗§61000§7硬币"
                )
            }
        }) {
            val coins  = SQLManager.getData(player.uniqueId.toString(), "coin")
            if (coins < 1000) {
                player.sendMessage("§c§l你没有足够的硬币")
                player.playSound(player.location, Sound.ENDERMAN_TELEPORT, 1f, 1f)
            } else {
                SQLManager.setData(player.uniqueId.toString(), hashMapOf(
                    "coin" to "coin - 1000"
                ))
                player.sendMessage("§a§l成功支持1000硬币去抽奖")
                LotteryLAMP(
                    player.uniqueId,
                    Bukkit.createInventory(null, 9, "§6§l抽奖"),
                    awards
                )
            }

        })
    }

}