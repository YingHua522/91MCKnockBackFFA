package cn.cyanbukkit.kbffa.cosmetics.killmessages

import cn.cyanbukkit.kbffa.cyanlib.TitleUtils
import cn.cyanbukkit.kbffa.text.Messages.getPlayerFormat
import org.bukkit.Bukkit
import org.bukkit.entity.Player


/**
A 是死亡玩家 B 是选中击杀信息的玩家
B 击杀 A
A 玩家显示B玩家选择的击杀信息的title

例如：B选中了你凉了 则A死亡 title显示B玩选择的击杀信息你凉了
 */
abstract class IKillMessage {

    open val information = mutableListOf(
        " %death_player% §f被 %killed_player% §f推入虚空",
    )

    open val title = "§c§l你死了！"

    open fun handle(death: Player, killer: Player) {
        val message = information.random()
        Bukkit.broadcastMessage(
            message
                .replace("%killed_player%", getPlayerFormat(killer))
                .replace("%death_player%", getPlayerFormat(death))
                .replace("&", "§")
        )
        TitleUtils.sendTitle(death,   title,  "",5, 10, 5)
    }


}