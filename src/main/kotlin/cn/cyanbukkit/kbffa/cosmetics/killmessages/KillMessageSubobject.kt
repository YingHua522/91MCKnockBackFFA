package cn.cyanbukkit.kbffa.cosmetics.killmessages

import cn.cyanbukkit.kbffa.cosmetics.killmessages.sub.Altman
import cn.cyanbukkit.kbffa.cosmetics.killmessages.sub.Default
import cn.cyanbukkit.kbffa.cosmetics.killmessages.sub.Door
import org.bukkit.Material
import org.bukkit.inventory.ItemStack

enum class KillMessageSubobject(
    val icon : ItemStack,
    val displayName: String,
    val handle: IKillMessage,
) {
    M1(ItemStack(Material.TNT).apply {
        itemMeta = itemMeta.apply {
            displayName = "§b§l默认"
        }
    }, "§b§l默认", Default()),
    M2(ItemStack(Material.ENDER_PEARL).apply {
        itemMeta = itemMeta.apply {
            displayName = "§6§l奥特曼"
        }
    }, "§6§l奥特曼", Altman()),
    M3(ItemStack(Material.POTION).apply {
        itemMeta = itemMeta.apply {
            displayName = "§a一勺料汁"
        }
    }, "§a一勺料汁", Door())
}