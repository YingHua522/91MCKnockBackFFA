package cn.cyanbukkit.kbffa.map

import cn.cyanbukkit.kbffa.map.Stage.Companion.getNext
import cn.cyanbukkit.kbffa.map.Stage.NONE
import cn.cyanbukkit.kbffa.map.Stage.ORANGE
import cn.cyanbukkit.kbffa.map.Stage.ORIGIN
import cn.cyanbukkit.kbffa.map.Stage.PINK
import cn.cyanbukkit.kbffa.map.Stage.RED
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.scheduler.BukkitRunnable

class BlockTierTask(
    val block: Block
) : BukkitRunnable() {
    var tage = ORIGIN
    var time = 0
    override fun run() {
        when (tage) {
            ORIGIN -> {
            }

            PINK -> {
                if (block.type != Material.WOOL) {
                    block.type = Material.WOOL
                }
                if (block.data != 6.toByte()) {
                    block.data = 6.toByte()
                }
            }

            ORANGE -> {
                if (block.type != Material.WOOL) {
                    block.type = Material.WOOL
                }
                if (block.data != 1.toByte()) {
                    block.data = 1.toByte()
                }
            }

            RED -> {
                if (block.type != Material.WOOL) {
                    block.type = Material.WOOL
                }
                if (block.data != 14.toByte()) {
                    block.data = 14.toByte()
                }
            }

            NONE -> {
                block.type = Material.AIR
                cancel()
                return
            }
        }
        time++
        if (time >= tage.waitTicks) {
            tage = getNext(tage.number)
            time = 0
        }
    }
}