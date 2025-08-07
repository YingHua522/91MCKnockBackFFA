package cn.cyanbukkit.kbffa.text

import cn.cyanbukkit.kbffa.cyanlib.LuckPermsUtil
import org.bukkit.entity.Player

object Messages {

    const val NO_COINS = "§c你没有足够的硬币购买此物品!"
    const val SAVED = "§a保存成功!"
    const val RESET = "§a重置成功!"
    const val GIVE_EXP = "§b+%exp%经验！（击杀奖励）"
    const val GIVE_COINS = "§6+%coins%硬币！（击杀奖励）"
    const val GIVE_MESSAGE_ACTIONBAR = "§b+%exp%经验！ §6+%coins%硬币！"
    const val EDITOR_GUI_TITLE = "编辑物品布局"

    const val MESSAGE_FORMAT = "§f[§6%player%§f] §7%message%"

    fun getPlayerFormat(p: Player) : String {
        return "${LuckPermsUtil.getPrefix(p.uniqueId)}${p.displayName}${LuckPermsUtil.getSuffix(p.uniqueId)}".replace("&", "§")
    }

}