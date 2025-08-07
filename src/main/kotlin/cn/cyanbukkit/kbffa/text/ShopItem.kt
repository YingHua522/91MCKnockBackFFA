package cn.cyanbukkit.kbffa.text

import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack

enum class ShopItem(
    val item: String,
    val material: Material,
    val amount: Int,
    val price: Int,
    val enchantment: MutableMap<Enchantment, Int>,
) {

    WEB("蜘蛛网", Material.WEB, 1,20, mutableMapOf() ),
    TNT("TNT", Material.TNT, 1,80, mutableMapOf() ),
    BLOCK("方块", Material.SANDSTONE, 64,20, mutableMapOf() ),
    KB("击退棒", Material.STICK, 1,50, mutableMapOf(
        Enchantment.KNOCKBACK to 3,
    ))
    ;
    fun getItemStack(): ItemStack {
        val itemStack = ItemStack(material, amount)
        itemStack.itemMeta = itemStack.itemMeta.apply {
            if (enchantment.isNotEmpty()) {
                enchantment.forEach { (enchantment, level) ->
                    addEnchant(enchantment, level, true)
                }
            }
            displayName = "§a$item"
            lore = listOf(
                "§7",
                "§7价格: §6$price",
                "§7",
                "§e点击购买",
            )
        }
        return itemStack
    }




}