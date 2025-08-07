package cn.cyanbukkit.kbffa

import cn.cyanbukkit.kbffa.command.SetLobbyCommand
import cn.cyanbukkit.kbffa.command.CosmeticsCommand
import cn.cyanbukkit.kbffa.command.EditorCommand
import cn.cyanbukkit.kbffa.command.ShopCommand
import cn.cyanbukkit.kbffa.command.CoinsCommand
import cn.cyanbukkit.kbffa.cosmetics.CosmeticsTypeRegister
import cn.cyanbukkit.kbffa.cosmetics.killeffect.KillEffectJSONData
import cn.cyanbukkit.kbffa.cosmetics.killeffect.KillEffectSubobject
import cn.cyanbukkit.kbffa.cosmetics.killmessages.KillMessageJSONData
import cn.cyanbukkit.kbffa.cosmetics.killmessages.KillMessageSubobject
import cn.cyanbukkit.kbffa.cosmetics.knockbackitem.KBItemJSONData
import cn.cyanbukkit.kbffa.cosmetics.knockbackitem.KBItemSkinSubobject
import cn.cyanbukkit.kbffa.cyanlib.launcher.CyanPluginLauncher.cyanPlugin
import cn.cyanbukkit.kbffa.cyanlib.scorebroad.BoardManager
import cn.cyanbukkit.kbffa.feat.loottery.LotteryAwardListener
import cn.cyanbukkit.kbffa.feat.loottery.LotteryData
import cn.cyanbukkit.kbffa.map.FFAMapTask
import cn.cyanbukkit.kbffa.map.PlayerListener
import cn.cyanbukkit.kbffa.map.WorldEditManager
import cn.cyanbukkit.kbffa.skill.SkillListener
import cn.cyanbukkit.kbffa.sql.SQLPlayerJSON
import cn.cyanbukkit.kbffa.sql.SQLManager
import cn.cyanbukkit.kbffa.text.ScoreBoardShow
import org.bukkit.Bukkit
import org.bukkit.inventory.ItemStack
import java.io.File


object KnockBackFFA {

    val list = mutableListOf<WorldEditManager>()
    lateinit var scoreBoard: BoardManager
    var current: WorldEditManager? = null
    val awards = mutableListOf<LotteryData>()

    /**
     * 加载世所有世界模板
     */
    fun load() {
        val mapFolder = File(cyanPlugin.dataFolder, "map")
        if (mapFolder.exists()) {
            mapFolder.listFiles()?.forEach {
                if (it.isFile && it.name.endsWith(".schematic")) {
                    list.add(WorldEditManager(it, it.nameWithoutExtension))
                }
            }
        } else {
            mapFolder.mkdirs()
        }
        Bukkit.getConsoleSender().sendMessage("创建添加一堆物品")
        CosmeticsTypeRegister.entries.forEach { a ->
            when (a.java) {
                KBItemJSONData::class.java -> {
                    KBItemSkinSubobject.entries.forEach { b ->
                        val item = ItemStack(b.material, 1, b.short)
                        item.itemMeta = item.itemMeta.apply {
                            displayName = b.displayName
                        }
                        awards.add(LotteryData(item, CosmeticsTypeRegister.KB_ITEM))
                    }
                }
                KillMessageJSONData::class.java -> {
                    KillMessageSubobject.entries.forEach { b ->
                        awards.add(LotteryData(b.icon, CosmeticsTypeRegister.KILL_MESSAGE))
                    }
                }

                KillEffectJSONData::class.java -> {
                    KillEffectSubobject.entries.forEach { b ->
                        awards.add(LotteryData(b.icon, CosmeticsTypeRegister.KILL_MESSAGE))
                    }
                }
            }
        }
    }



    fun onEnable() {
        cyanPlugin.saveDefaultConfig()
        SQLManager.init()
        SQLPlayerJSON.init()
        load()
        scoreBoard = BoardManager(cyanPlugin, ScoreBoardShow)
        SetLobbyCommand.register()
        EditorCommand.register()
        ShopCommand.register()
        CoinsCommand.register()
        CosmeticsCommand.register()

        // ==================
        // 监听玩家的各种事件和地图
        // ==================
        cyanPlugin.server.pluginManager.registerEvents(
            PlayerListener,
            cyanPlugin
        )
        cyanPlugin.server.pluginManager.registerEvents(
            LotteryAwardListener,
            cyanPlugin
        )
        cyanPlugin.server.pluginManager.registerEvents(
            SkillListener,
            cyanPlugin
        )
        if (list.isEmpty()) {
            cyanPlugin.logger.severe("没有找到任何地图，请检查地图文件是否正确")
            return
        } else {
            FFAMapTask.start()
        }
    }

}