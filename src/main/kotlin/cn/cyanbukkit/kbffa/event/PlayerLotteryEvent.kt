package cn.cyanbukkit.kbffa.event

import cn.cyanbukkit.kbffa.cosmetics.CosmeticsTypeRegister
import cn.cyanbukkit.kbffa.feat.loottery.LotteryData
import org.bukkit.event.Event
import org.bukkit.event.HandlerList
import java.util.UUID

/**
 * 玩家抽奖事件
 * @property player 玩家
 * @property cosType 抽奖类型
 * @property num 抽奖抽到的编号
 */
class PlayerLotteryEvent(
    val player: UUID,
    val award: LotteryData,
) : Event() {


    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
    override fun getHandlers(): HandlerList {
        return handlerList
    }



}