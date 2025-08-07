package cn.cyanbukkit.kbffa.command

import cn.cyanbukkit.kbffa.cyanlib.command.ArgumentCommand
import cn.cyanbukkit.kbffa.cyanlib.command.CyanCommand
import cn.cyanbukkit.kbffa.ui.cosUIBuilder
import org.bukkit.command.CommandSender

/**
 *
 */
object CosmeticsCommand : CyanCommand("cosmetics") {
    override fun mainExecute(
        sender: CommandSender?,
        commandLabel: String?,
        args: Array<out String?>?
    ) {
    }

    @ArgumentCommand(name = "open")
    fun open(sender: CommandSender, commandLabel: String, args: Array<out String>) {
        cosUIBuilder.open(sender as org.bukkit.entity.Player)
    }


}