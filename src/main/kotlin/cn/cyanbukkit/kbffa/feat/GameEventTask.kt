package cn.cyanbukkit.kbffa.feat

import org.bukkit.Material
import org.bukkit.block.Chest
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import org.bukkit.scheduler.BukkitRunnable
import kotlin.random.Random

object GameEventTask : BukkitRunnable() {

    // 下次时间倒计时
    var nextTime = Random.nextInt(1, 10) * 20 * 60L

    override fun run() {

    }


    /**
     * 箱子放置道具
     */
    fun Chest.putItem() {

    }


    val toolList = listOf(
        //暂时提升击退力度的强化击退棍
        ItemStack(Material.WOOD_SWORD).apply {
            // 击退2
            itemMeta = itemMeta.apply {
                displayName = "§6强化击退棍"
                lore = listOf(
                    "§8???",
                )
                addEnchant(Enchantment.KNOCKBACK, 3, true)
                // 耐久度就剩1
            }
            durability = (durability - 1).toShort()
        }
    )

}