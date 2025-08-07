package cn.cyanbukkit.kbffa.cosmetics.killmessages.sub

import cn.cyanbukkit.kbffa.cosmetics.killmessages.IKillMessage

class Default : IKillMessage() {

    override val information: MutableList<String> = mutableListOf(
        "&7%killed_player%&e把&7%death_player%&e杀死了",
    )
    override val title: String = "§c§l你死了"
}