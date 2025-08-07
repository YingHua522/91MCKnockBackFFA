package cn.cyanbukkit.kbffa.skill

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerInteractEvent
import java.util.UUID

object SkillListener : Listener {


    val coolDownMap = mutableMapOf<UUID, MutableMap<SkillItem, Long>>()
    val useAmountMap = mutableMapOf<UUID, MutableMap<SkillItem, Int>>()

    @EventHandler
    fun on(event: PlayerInteractEvent) {
        if (event.hasItem()) {
            val item = event.item!!
            val find = SkillItem.entries.find { it.itemStack.isSimilar(item) }
            if (find != null) {
                event.isCancelled = true
                if (coolDownMap[event.player.uniqueId]?.get(find)?.let { System.currentTimeMillis() - it < find.coolDown * 1000L } == true) {
                    event.player.sendMessage("§c§l冷却中")
                    return
                }
                find.skullClass.getDeclaredConstructor().newInstance().run(event.player)
                coolDownMap[event.player.uniqueId]?.let {
                    it[find] = System.currentTimeMillis()
                }
                // 根据使用次数已经到了 find的次数 直接清掉map 并且移除物品
                if (useAmountMap[event.player.uniqueId]?.get(find)?.let { it >= find.canUseAmount } == true) {
                    useAmountMap[event.player.uniqueId]?.remove(find)
                    event.player.inventory.remove(item)
                }
                // 没有到次数 就加1
                else {
                    useAmountMap[event.player.uniqueId]?.let {
                        it[find] = it[find]?.plus(1) ?: 1
                    }
                }
            }
        }
    }


}