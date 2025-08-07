package cn.cyanbukkit.kbffa.cosmetics.killeffect

import org.bukkit.entity.Player

/**
 *需要实现Message 去返回指定的消息文字格式所以需要实现这个
 */
interface IKillEffect {

    /**
     * 击打一下会调用这个方法
     */
    fun attachToPlayer(p: Player)

    /**
     * 通过哦
     */
    fun finalAttackToDeath(p: Player)

}