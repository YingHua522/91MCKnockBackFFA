package cn.cyanbukkit.kbffa.map

import org.bukkit.Material
import org.bukkit.inventory.ItemStack

enum class DefaultKits(
    val item : ItemStack,
    val slot : Int
) {

    STICK(ItemStack(Material.STICK).apply {
        itemMeta = itemMeta.apply {
            displayName = "§b木棍"
            spigot().isUnbreakable = true
        }
        this.addUnsafeEnchantment(org.bukkit.enchantments.Enchantment.KNOCKBACK, 2)
    }, 0),

    SWORD(ItemStack(Material.WOOD_SWORD).apply {
        itemMeta = itemMeta.apply {
            displayName = "§b剑"
            spigot().isUnbreakable = true
        }
        this.addUnsafeEnchantment(org.bukkit.enchantments.Enchantment.PROTECTION_FIRE, 1)
    }, 1),

    BLOCK(ItemStack(Material.SANDSTONE,64).apply {
        itemMeta = itemMeta.apply {
            spigot().isUnbreakable = true
        }
    },2)


}