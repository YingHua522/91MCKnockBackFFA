package cn.cyanbukkit.kbffa.cosmetics.killmessages.sub

import cn.cyanbukkit.kbffa.cosmetics.killmessages.IKillMessage
import cn.cyanbukkit.kbffa.cyanlib.TitleUtils
import cn.cyanbukkit.kbffa.text.Messages.getPlayerFormat
import org.bukkit.Bukkit
import org.bukkit.entity.Player

class Altman : IKillMessage() {

    override val information = mutableListOf(
        "&7%killed_player%&e送了神光棒给&7%death_player%&e没变成功死了",
        "&7%killed_player%&e被&7%death_player%&e用神光棒打死了",
        "&7%killed_player%&e被&7%death_player%&7用神光棒射死了",
        "&7%killed_player%&e请&7%death_player%&e去虚空变身奥特曼",
        "&7%death_player%&e被奥特曼踩死"
    )

    override val title: String = "§6§l你被光射炸了"
}