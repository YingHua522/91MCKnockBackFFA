package cn.cyanbukkit.kbffa.map

import cn.cyanbukkit.kbffa.KnockBackFFA
import cn.cyanbukkit.kbffa.command.SetLobbyCommand.goLobby
import cn.cyanbukkit.kbffa.cyanlib.launcher.CyanPluginLauncher.cyanPlugin
import cn.cyanbukkit.kbffa.map.PlayerListener.reSpawn
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.scheduler.BukkitRunnable

object FFAMapTask : BukkitRunnable() {
    // 倒计时时间 秒为单位
    var cooldownTime = 300

    val putBlock = mutableListOf<BlockTierTask>()

    override fun run() {
        cooldownTime--
        if(cooldownTime<=0){
            nextMap()
        }
        // 随机事件
    }

    fun start() {
        KnockBackFFA.current = KnockBackFFA.list.random()
        runTaskTimer(cyanPlugin, 0, 20)
    }

    fun nextMap() {
        cooldownTime = 300
        putBlock.forEach {
            it.block.type = Material.AIR
            it.cancel()
        }
        KnockBackFFA.current = KnockBackFFA.list.random()
        KnockBackFFA.current!!.putInWorld(goLobby().block)
        Bukkit.getOnlinePlayers().forEach {
            it.reSpawn()
            it.playSound(it.location, Sound.CHEST_CLOSE, 1f, 1f)
        }
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "citizens reload")
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "citizens reload")
    }

    fun getRemainingTime(): String {
        // 秒 转分:秒
        return "${cooldownTime / 60}:${cooldownTime % 60}"
    }

}