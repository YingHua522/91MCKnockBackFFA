package cn.cyanbukkit.kbffa.map

import cn.cyanbukkit.kbffa.KnockBackFFA
import cn.cyanbukkit.kbffa.command.SetLobbyCommand.goLobby
import cn.cyanbukkit.kbffa.cosmetics.knockbackitem.KBItemSkinSubobject
import cn.cyanbukkit.kbffa.cyanlib.ActionBarUtils
import cn.cyanbukkit.kbffa.cyanlib.launcher.CyanPluginLauncher.cyanPlugin
import cn.cyanbukkit.kbffa.map.FFAMapTask.putBlock
import cn.cyanbukkit.kbffa.sql.SQLPlayerJSON
import cn.cyanbukkit.kbffa.sql.SQLManager
import cn.cyanbukkit.kbffa.sql.SQLManager.addExp
import cn.cyanbukkit.kbffa.text.Messages
import cn.cyanbukkit.kbffa.text.getArrange
import cn.cyanbukkit.kbffa.ui.cos.KillEffectUI.getPlayerKillEffectData
import cn.cyanbukkit.kbffa.ui.cos.KillMessageUI.getPlayerKillMessageData
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.GameMode
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.entity.TNTPrimed
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockExplodeEvent
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.event.entity.EntityDamageEvent
import org.bukkit.event.entity.EntityExplodeEvent
import org.bukkit.event.entity.FoodLevelChangeEvent
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.event.player.PlayerDropItemEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerMoveEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.event.weather.WeatherChangeEvent
import org.bukkit.metadata.FixedMetadataValue
import org.bukkit.potion.PotionEffect
import org.bukkit.potion.PotionEffectType

object PlayerListener : org.bukkit.event.Listener {
    /**
     * 连杀数
     */
    val combo = mutableMapOf<Player, Int>()

    /**
     * 最后击杀时间
     */
    val lastKillTime = mutableMapOf<Player, Long>()

    /**
     * 进来的处理传送到默认地点
     * ByteViewer
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    fun onPlayerJoin(event: PlayerJoinEvent) {
        val player = event.player
        player.gameMode = GameMode.SPECTATOR
        // 给缓慢2药水
        player.addPotionEffect(PotionEffect(PotionEffectType.SLOW, 20 * 60 * 5, 3)) // 5 分钟 Slowness II
        isLoadingMySQL.add(player)
        // 传送到默认地点
        Bukkit.getScheduler().runTaskAsynchronously(cyanPlugin) {
            // 初始化数据
            SQLManager.initOPlayer(player.uniqueId.toString())
            SQLPlayerJSON.initOPlayer(player.uniqueId)
        }
    }


    private fun Player.killPlayer(p: Player) {
        // 连杀逻辑
        val currentTime = System.currentTimeMillis()
        val lastTime = lastKillTime[this] ?: 0
        val currentCombo = if (currentTime - lastTime <= 60 * 1000) {
            (combo[this] ?: 0) + 1
        } else {
            1
        }
        combo[this] = currentCombo
        lastKillTime[this] = currentTime
        // 显示灰色连杀信息
        if(currentCombo > 1) {
            this.sendMessage("§8§l${currentCombo} 连杀")
        }
        // 增加击杀数
        SQLManager.setData(this.uniqueId.toString(), hashMapOf(
            "kills" to "kills + 1",
            "coin" to "coin + 10"
        ))
        // 增加经验
        // 增加硬币
        addExp(this.uniqueId.toString(),25)
        val addExpMessage = Component.text(Messages.GIVE_EXP
            .replace("%exp%", "25")
        )
        this.sendMessage(addExpMessage.content())
        val addCoinsMessage = Component.text(Messages.GIVE_COINS
           .replace("%coins%", "10")
        )
        this.sendMessage(addCoinsMessage.content())
        val actionBar = Component.text(Messages.GIVE_MESSAGE_ACTIONBAR
          .replace("%exp%", "25")
          .replace("%coins%", "10")
        )
        ActionBarUtils.sendActionBar(this, actionBar.content())
        Bukkit.getScheduler().runTaskLater(cyanPlugin, {
            p.reSpawn()
        }, 10L)
        getPlayerKillMessageData(this.uniqueId).select.handle.handle(p, this)
    }

    fun Player.reSpawn(isLogin: Boolean = false) {
        this.gameMode = org.bukkit.GameMode.SURVIVAL
        this.foodLevel = 20
        if (!isLogin) {
            this.noDamageTicks = 0
        }
        this.activePotionEffects.forEach { a ->
            this.removePotionEffect(a.type)
        }
        this.health = this.maxHealth
        this.teleport(goLobby())
        this.inventory.clear()
        getArrange().forEach {
            this.inventory.setItem(it.value, it.key)
        }
    }

    /**
     * 离开的处理
     */
    @EventHandler
    fun onPlayerQuit(event: PlayerQuitEvent) {
        KnockBackFFA.scoreBoard.boards.put(event.player.uniqueId, null)
    }

    /**
     * 玩家移动
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    fun onPlayerMove(event: PlayerMoveEvent) {
        val player = event.player
        if (isLoadingMySQL.contains(player)) {
            player.teleport(event.from)
            return
        }
        val to = event.to
        if (to.y <= 0) {
            player.gameMode = org.bukkit.GameMode.SPECTATOR
            event.isCancelled = true
            player.teleport(to.add(0.0, 10.0, 0.0))
            val killer = player.killer
            if (killer != null) {
                killer.killPlayer(player)
            } else {
                player.reSpawn()
            }
        }
    }

    @EventHandler
    fun onPlayerDamage(event: EntityDamageEvent) {
        // 检查是否为摔落伤害
        if (event.cause == EntityDamageEvent.DamageCause.FALL) {
            // 取消摔落伤害
            event.isCancelled = true
            return
        }
        val p = if (event.entity is Player) {
            event.entity as Player
        } else {
            return
        }
        getPlayerKillEffectData(p.uniqueId).select.handle.attachToPlayer(p)
    }

    /**
     *  加载数据
     */
    val isLoadingMySQL = mutableListOf<Player>()

    /**
     * 玩家死亡
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    fun onPlayerDeath(event: PlayerDeathEvent) {
        val player = event.entity
        if (isLoadingMySQL.contains(player)) {
            player.spigot().respawn()
            player.gameMode = GameMode.SPECTATOR
            return
        }
        // 死亡时重置连杀
        combo.remove(player)
        lastKillTime.remove(player)
        val killer = player.killer
        player.gameMode = GameMode.SPECTATOR
        player.health = 20.0
        event.deathMessage = null
        event.drops.clear()
        if (killer != null) {
            getPlayerKillEffectData(player.uniqueId).select.handle.finalAttackToDeath(player)
            killer.killPlayer(player)
        } else {
            player.reSpawn()
        }
    }

    @EventHandler
    fun onFeed(event: FoodLevelChangeEvent) {
        event.isCancelled = true
    }

    /**
     * 放置方块
     */
    @EventHandler
    fun onBlockPlace(event: BlockPlaceEvent) {
        // 高于90的高度不允许放置方块
        if (event.block.location.y > (goLobby().y - 10)) {
            event.isCancelled = true
            return
        }
        if (KBItemSkinSubobject.entries.firstOrNull { it.material == event.itemInHand.type } != null) {
            event.player.sendMessage("§c不能把打人的东西放地上:(")
            event.isCancelled = true
            return
        }
        if (event.block.type == Material.TNT) {
            // 移除展开的TNT（以防方块残留）
            event.block.location.block.type = Material.AIR
            // 在那个位置生成点燃的TNT
            val loc: Location = event.block.location.add(0.5, 0.0, 0.5) // 中心点
            val player: Player = event.player
            val tnt: TNTPrimed = player.world.spawn(loc, TNTPrimed::class.java)
            tnt.fuseTicks = 60 // 60 tick = 3 秒（20 tick = 1秒）
            return
        }
        if(!event.isCancelled) {
            val a = BlockTierTask(event.block)
            a.runTaskTimer(cyanPlugin, 0, 20)
            putBlock.add(a)
        }
    }





    /**
     * 方块挖掉
     */
    @EventHandler
    fun onBlockBreak(event: BlockBreakEvent) {
        event.isCancelled = true // 都不允许挖
    }

    private val update = """
        §a▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬
                                    
                                        §6§l你升级了！%new%
                                
        §a▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬
    """.trimIndent()



    /**
     * 禁止乱扔垃圾
     */
    @EventHandler
    fun onDrop(e: PlayerDropItemEvent) {
        e.isCancelled = true
    }


    /**
     * 饥饿值
     */
    @EventHandler
    fun onLevel(e: FoodLevelChangeEvent) {
        if (e.foodLevel != 20) {
            e.isCancelled = true
            e.foodLevel = 20
        }
    }

    /**
     * 禁止世界下雨
     */
    @EventHandler
    fun onWeatherChange(e: WeatherChangeEvent) {
        if (e.toWeatherState()) {
            e.isCancelled = true
            e.world.weatherDuration = 0
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onEntityExplode(e: EntityExplodeEvent) {
        e.blockList().clear() // 清空爆炸影响的方块
        // e.isCancelled = true // 这样会直接取消爆炸（连音效都没）
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onBlockExplode(e: BlockExplodeEvent) {
        e.blockList().clear()
    }


}