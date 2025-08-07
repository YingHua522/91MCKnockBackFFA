package cn.cyanbukkit.kbffa.skill

import cn.cyanbukkit.kbffa.skill.value.RespawnItem
import org.bukkit.Material
import org.bukkit.event.block.Action
import org.bukkit.inventory.ItemStack
import kotlin.jvm.java

/**
 * 技能物品
 */
enum class SkillItem(
    val itemStack: ItemStack,
    val canUseAmount:  Int,
    val coolDown: Int,
    val useAction: UseType,
    val skullClass : Class<out AbstractSkillItem>
) {

    /**
     * 虚空复活
     */
    RESPAWN_SKULL(
        ItemStack(Material.QUARTZ).apply {
            itemMeta = itemMeta.apply {
                displayName = "§c§l虚空复活"
                lore = listOf(
                    "§7§l左键点击使用",
                    "§7§l使用次数: §c$1 次"
                )
                spigot().isUnbreakable = true
            }
        },
        1,
        100,
        UseType.RIGHT_CLICK,
        RespawnItem::class.java
    ),



}



enum class UseType {
    LEFT_CLICK,
    RIGHT_CLICK,
    SHIFT_LEFT_CLICK,
    HAS_THIS_ITEM
}