package cn.cyanbukkit.kbffa.cosmetics.knockbackitem

import org.bukkit.Material

enum class KBItemSkinSubobject(
    val material: Material,
    val short : Short,
    val displayName: String
) {

    // STICK,
    M1(Material.STICK, 0, "§6§l木棍"),
    M2(Material.ARROW, 0,"§6§l箭头"),
    M3(Material.CARROT_STICK, 0, "§6§l胡萝卜棒"),
    M4(Material.ARMOR_STAND, 0, "§6§l盔甲架"),
    M5(Material.BLAZE_ROD, 0, "§6烫死他"),
    M6(Material.LEVER, 0,"？？？"),
    M7(Material.TRIPWIRE_HOOK, 0, "§4§l我要被拉死"),
    M8(Material.REDSTONE_TORCH_ON, 0, "§4§l电死了"),
    M9(Material.TORCH, 0, "§e§l烫死了！"),
    ;

}