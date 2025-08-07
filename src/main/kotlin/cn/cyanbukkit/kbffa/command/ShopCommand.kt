package cn.cyanbukkit.kbffa.command

import cn.cyanbukkit.kbffa.cyanlib.command.ArgumentCommand
import cn.cyanbukkit.kbffa.cyanlib.command.CyanCommand
import cn.cyanbukkit.kbffa.ui.shopUI
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

object ShopCommand : CyanCommand(
    "shop"
) {
    override fun mainExecute(
        sender: CommandSender,
        commandLabel: String,
        args: Array<out String>
    ) {

    }


    @ArgumentCommand(name = "open")
    fun open(
        sender: CommandSender,
        commandLabel: String,
        args: Array<out String>
    ) {
        shopUI.open(sender as Player)
    }
}