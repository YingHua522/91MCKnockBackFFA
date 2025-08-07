package cn.cyanbukkit.kbffa.event

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.HandlerList
import java.util.UUID

class PlayerUpdateLevelEvent(
    val player: UUID,
    val oldLevel: Int,
    val newLevel: Int
) : Event() {

    fun getPlayer(): Player {
        return Bukkit.getPlayer(player)
    }


    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
    override fun getHandlers(): HandlerList {
        return handlerList
    }

}
