package cn.cyanbukkit.kbffa.command

import cn.cyanbukkit.kbffa.cyanlib.command.ArgumentCommand
import cn.cyanbukkit.kbffa.cyanlib.command.CyanCommand
import cn.cyanbukkit.kbffa.cyanlib.launcher.CyanPluginLauncher.cyanPlugin
import cn.cyanbukkit.kbffa.text.Messages
import cn.cyanbukkit.kbffa.ui.EditorUI
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player


/**
 *
 */
object EditorCommand : CyanCommand(
    "editor"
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
        val gui = Bukkit.createInventory(null, 54, Messages.EDITOR_GUI_TITLE)
        cyanPlugin.server.pluginManager.registerEvents(EditorUI(p = sender as Player, gui), cyanPlugin)
    }


}