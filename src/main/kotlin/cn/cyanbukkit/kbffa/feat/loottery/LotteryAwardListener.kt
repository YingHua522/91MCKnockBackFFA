package cn.cyanbukkit.kbffa.feat.loottery

import cn.cyanbukkit.kbffa.cosmetics.CosmeticsTypeRegister.*
import cn.cyanbukkit.kbffa.cosmetics.killeffect.KillEffectSubobject
import cn.cyanbukkit.kbffa.cosmetics.killmessages.KillMessageSubobject
import cn.cyanbukkit.kbffa.cosmetics.knockbackitem.KBItemSkinSubobject
import cn.cyanbukkit.kbffa.event.PlayerLotteryEvent
import cn.cyanbukkit.kbffa.sql.SQLManager
import cn.cyanbukkit.kbffa.ui.cos.KBItemUI
import cn.cyanbukkit.kbffa.ui.cos.KillEffectUI
import cn.cyanbukkit.kbffa.ui.cos.KillMessageUI
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener

/**
 * 奖品处理
 */
object LotteryAwardListener : Listener {

    @EventHandler(priority = EventPriority.HIGHEST)
    fun ontPlayerLotteryEvent(event: PlayerLotteryEvent) {
        val uuid = event.player
        val p = Bukkit.getPlayer(uuid)
        val award = event.award
        when (award.type) {
            KB_ITEM -> {
                val kbItemInfo = KBItemSkinSubobject.entries.find { it.material == award.item.type && it.short == award.item.durability }!!
                if (KBItemUI.addKBItemUnlock(uuid, kbItemInfo)) {
                    p?.sendMessage("§a§l恭喜你获得了 §b${kbItemInfo.displayName}§a！")
                } else {
                    p?.sendMessage("§c你已经拥有此皮肤了！返还500硬币")
                    SQLManager.setData(uuid.toString(), hashMapOf(
                        "coin" to "coin + 500"
                    ))
                }
            }
            KILL_MESSAGE -> {
                val killMessageInfo = KillMessageSubobject.entries.find { it.icon == award.item}!!
                if (KillMessageUI.addKillMessageUnlock(uuid, killMessageInfo)) {
                    p?.sendMessage("§a§l恭喜你获得了 §b${killMessageInfo.displayName}§a！")
                } else {
                    p?.sendMessage("§c你已经拥有此击杀信息了！返还500硬币")
                    SQLManager.setData(uuid.toString(), hashMapOf(
                        "coin" to "coin + 500"
                    ))
                }
            }
            KILL_EFFECT -> {
                val killEffectInfo = KillEffectSubobject.entries.find { it.icon == award.item}!!
                if (KillEffectUI.addKillEffectUnlock(uuid, killEffectInfo)) {
                    p?.sendMessage("§a§l恭喜你获得了 §b${killEffectInfo.displayName}§a！")
                } else {
                    p?.sendMessage("§c你已经拥有此击杀效果了！返还500硬币")
                    SQLManager.setData(uuid.toString(), hashMapOf(
                        "coin" to "coin + 500"
                    ))
                }
            }
        }
    }

}