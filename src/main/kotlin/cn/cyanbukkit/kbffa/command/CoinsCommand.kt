package cn.cyanbukkit.kbffa.command

import cn.cyanbukkit.kbffa.cyanlib.command.ArgumentCommand
import cn.cyanbukkit.kbffa.cyanlib.command.CyanCommand
import cn.cyanbukkit.kbffa.sql.SQLManager
import cn.cyanbukkit.kbffa.sql.SQLPlayerJSON
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender

object CoinsCommand : CyanCommand("coins", "kbffa.admin") {
    override fun mainExecute(
        sender: CommandSender,
        commandLabel: String,
        args: Array<out String>
    ) {
    }


    @ArgumentCommand(name = "add", description = "测试", permission = "kbffa.test")
    fun test(sender: CommandSender, commandLabel: String, args: Array<out String>) {
        try {
            val args1 = args[0]
            val args2 = args[1]
            val player = Bukkit.getPlayer(args1)
            val uuid = player.uniqueId
            SQLManager.setData(uuid.toString(), hashMapOf(
                "coin" to "coin + ${args2.toInt()}"
            ))
            sender.sendMessage("§a成功添加${args2.toInt()}个硬币")
            player.player?.sendMessage("§a你获得了${args2.toInt()}个硬币")
        } catch (e: Exception) {
            sender.sendMessage(e.message)
        }
    }

    @ArgumentCommand(name = "addexp", description = "测试", permission = "kbffa.test")
    fun test2(sender: CommandSender, commandLabel: String, args: Array<out String>) {
        try {
            val args1 = args[0]
            val args2 = args[1]
            val player = Bukkit.getPlayer(args1)
            val uuid = player.uniqueId
            SQLManager.addExp(uuid.toString(), args2.toInt())
        } catch (e: Exception) {
            sender.sendMessage(e.message)
        }
    }


}
