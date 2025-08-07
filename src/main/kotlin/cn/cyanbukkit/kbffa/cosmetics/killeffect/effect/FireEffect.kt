package cn.cyanbukkit.kbffa.cosmetics.killeffect.effect

import cn.cyanbukkit.kbffa.cosmetics.killeffect.IKillEffect
import org.bukkit.entity.Player

object FireEffect : IKillEffect {
    /**
     * 攻击人就会有火焰效果哦
     */
    override fun attachToPlayer(p: Player) {
    }

    /**
     * 打死人会有火焰效果哦
     */
    override fun finalAttackToDeath(p: Player) {
    }
}