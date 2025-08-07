package cn.cyanbukkit.kbffa.cosmetics.killmessages.sub

import cn.cyanbukkit.kbffa.cosmetics.killmessages.IKillMessage

class Door: IKillMessage() {

    override val information = mutableListOf(
        "&7%killed_player%&e把&7%death_player%&e创死了",
        "&7%killed_player%&e用大运车把&7%death_player%&e创死了",
        "&7%death_player%&e被&7%killed_player%&e用大运车给创死了",
    )

    override val title: String = "§6§l你被门夹了了"
}