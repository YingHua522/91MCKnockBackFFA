package cn.cyanbukkit.kbffa.text

import cn.cyanbukkit.kbffa.KnockBackFFA
import cn.cyanbukkit.kbffa.cyanlib.launcher.CyanPluginLauncher.cyanPlugin
import cn.cyanbukkit.kbffa.cyanlib.scorebroad.BoardAdapter
import cn.cyanbukkit.kbffa.map.FFAMapTask
import cn.cyanbukkit.kbffa.map.PlayerListener.isLoadingMySQL
import cn.cyanbukkit.kbffa.sql.SQLManager
import cn.cyanbukkit.kbffa.sql.SQLManager.getExpProgressBar
import org.bukkit.entity.Player

object ScoreBoardShow : BoardAdapter {

    val serverIp = if (cyanPlugin.config.getBoolean("isLMC", false)) {
        "lanternmc.cn"
    } else {
        "mc91.top"
    }

    val sb = listOf(
        "§b",
        "§f你的等级: %level%✫",
        "§7",
        "§f进度: §b%total%§r§7/§a%max%",
        "§8[%xp_bar%§8]",
        "§7",
        "§f硬币: §6%coin%",
        "§f击杀: §a%kills%",
        "§7",
        "§f地图: §a%map%",
        "§f地图轮换时间: §a%time%",
        "§7",
        "§e${serverIp}",
    )

    override fun getTitle(): String {
        return "§6§l击退战场"
    }

    override fun getStrings(p: Player): List<String> {
        val uuid =  p.uniqueId.toString()
        val isLoading = isLoadingMySQL.contains(p)
        return sb.map { line ->
            line
                .replace("%level%", if (isLoading) "加载中.." else
                    SQLManager.syncGet(uuid, "level").toString())
                .replace("%total%", if (isLoading) "加载中.." else
                    SQLManager.syncGet(uuid, "exp").toString())
                .replace("%max%", 1000.toString())
                .replace("%xp_bar%", if (isLoading) "加载中.." else
                    getExpProgressBar(uuid))
                .replace("%coin%", if (isLoading) "加载中.." else
                    SQLManager.syncGet(uuid, "coin").toString())
                .replace("%kills%", if (isLoading) "加载中.." else
                     SQLManager.syncGet(uuid, "kills").toString())
                .replace("%map%", if (isLoading) "加载中.." else
                    if (KnockBackFFA.current != null) KnockBackFFA.current!!.name else "NULL?")
                .replace("%time%", if (isLoading) "加载中.." else
                    FFAMapTask.getRemainingTime())
        }
    }

}