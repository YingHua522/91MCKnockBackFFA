package cn.cyanbukkit.kbffa.feat.loottery

import cn.cyanbukkit.kbffa.cosmetics.CosmeticsTypeRegister
import org.bukkit.inventory.ItemStack

data class LotteryData(
    val item : ItemStack,
    val type : CosmeticsTypeRegister,
)
