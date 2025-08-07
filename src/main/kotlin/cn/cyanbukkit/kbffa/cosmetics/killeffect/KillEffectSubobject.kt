package cn.cyanbukkit.kbffa.cosmetics.killeffect

import cn.cyanbukkit.kbffa.cosmetics.killeffect.effect.DefaultEffect
import cn.cyanbukkit.kbffa.cosmetics.killeffect.effect.FireEffect
import org.bukkit.Material
import org.bukkit.inventory.ItemStack

enum class KillEffectSubobject(
    val icon : ItemStack,
    val displayName: String,
    val handle: IKillEffect,
) {

    M1(ItemStack(Material.BARRIER),"§6默认", DefaultEffect),
    M2(ItemStack(Material.FIREWORK),"§c火焰", FireEffect),


}