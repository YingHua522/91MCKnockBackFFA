package cn.cyanbukkit.kbffa.command

import cn.cyanbukkit.kbffa.cyanlib.command.ArgumentCommand
import cn.cyanbukkit.kbffa.cyanlib.command.CyanCommand
import cn.cyanbukkit.kbffa.cyanlib.launcher.CyanPluginLauncher.cyanPlugin
import org.bukkit.Location
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

/**
 * 大厅总管理命令 以及调用
 */
object SetLobbyCommand : CyanCommand("setlobby", "kbffa.setlobby") {

    override fun mainExecute(
        sender: CommandSender,
        commandLabel: String,
        args: Array<out String>
    ) {

    }


    @ArgumentCommand(name = "setlobby")
    fun setLobby(
        sender: CommandSender,
        commandLabel: String,
        args: Array<out String>) {
        if (sender is Player) {
            sender.location.setLobby()
            sender.sendMessage("§a已设置为 §a为 §fLobby §a位置接下来就不需要你在设置了当然脚下的方块就是替换跟踪点了 ")
        }
    }


    @ArgumentCommand(name = "reload")
    fun reload(
        sender: CommandSender,
        commandLabel: String,
        args: Array<out String>) {
        if (sender is Player) {
            cyanPlugin.reloadConfig()
            sender.sendMessage("§a已重载配置文件")
        }
    }


    fun Location.setLobby() {
        cyanPlugin.config.set("SpawnLobby.world", this.world.name)
        cyanPlugin.config.set("SpawnLobby.x", this.x)
        cyanPlugin.config.set("SpawnLobby.y", this.y)
        cyanPlugin.config.set("SpawnLobby.z", this.z)
        cyanPlugin.config.set("SpawnLobby.yaw", this.yaw)
        cyanPlugin.config.set("SpawnLobby.pitch", this.pitch)
        cyanPlugin.saveConfig()
    }


    fun goLobby() : Location {
        cyanPlugin.config.getConfigurationSection("SpawnLobby").apply {
            val world = cyanPlugin.server.getWorld(this.getString("world"))
            val x = this.getDouble("x")
            val y = this.getDouble("y") + 1.0
            val z = this.getDouble("z")
            val yaw = this.getDouble("yaw")
            val pitch = this.getDouble("pitch")
            return Location(world, x, y, z, yaw.toFloat(), pitch.toFloat())
        }
    }

}