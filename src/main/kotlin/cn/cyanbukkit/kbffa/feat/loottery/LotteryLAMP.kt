package cn.cyanbukkit.kbffa.feat.loottery

import cn.cyanbukkit.kbffa.cyanlib.launcher.CyanPluginLauncher
import cn.cyanbukkit.kbffa.event.PlayerLotteryEvent
import org.bukkit.Bukkit
import org.bukkit.Sound
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryOpenEvent
import org.bukkit.inventory.Inventory
import org.bukkit.scheduler.BukkitRunnable
import org.bukkit.scheduler.BukkitTask
import java.util.UUID


/*= KBItemSkinSubobject.entries.map { skinType ->
        ItemStack(skinType.material).apply {
            itemMeta = itemMeta.apply {
                displayName = skinType.displayName
                durability = skinType.short
            }
        }
    }.toTypedArray()*/
class LotteryLAMP(
    val p : UUID,
    val inv: Inventory,
    /**
     * 记得最后加个 属性编号
     */
    val awards : MutableList<LotteryData>
    ) : Listener {


       lateinit var runnable: BukkitTask

        init {
            Bukkit.getPluginManager().registerEvents(this, CyanPluginLauncher.cyanPlugin)
            if (Bukkit.getPlayer(p) != null) {
                Bukkit.getPlayer(p).openInventory(inv)
            }
        }


    @EventHandler
    fun onClick(e: InventoryClickEvent) {
        if (isEnd) {
            e.handlers.unregister(this)
            return
        }
        if (e.whoClicked.uniqueId != p) return
        if (e.inventory != inv) return
        e.isCancelled = true
    }


    @EventHandler
    fun onOpen(e: InventoryOpenEvent) {
        if (isEnd) {
            e.handlers.unregister(this)
            return
        }
        if (e.player.uniqueId != p) return
        if (e.inventory != inv) return
        val player = Bukkit.getPlayer(p)
        player?.playSound(player.location, Sound.CLICK, 1f, 1f)
        if (!::runnable.isInitialized) {
            runnable = runLamp().runTaskTimer(CyanPluginLauncher.cyanPlugin, 20, 1)
        }
    }

    @EventHandler
    fun onClose(e: InventoryCloseEvent) {
        if (isEnd) {
            e.handlers.unregister(this)
            return
        }
        if (e.player != p) return
        if (e.inventory != inv) return
        Bukkit.getScheduler().runTaskLater(CyanPluginLauncher.cyanPlugin, Runnable {
            val player = Bukkit.getPlayer(p)
            if (player == null) return@Runnable
            if (!isEnd) {
                player.openInventory(inv)
            }
        }, 20)
    }

    // 跑马灯显示区域的槽位数量
    val displaySlot = 9
    var isEnd = false
    // 跑马灯可能涉及的所有槽位 (0-8)
    private val allSlot = (0..8).toList()
    // 所有的可选物品


    private val phases = listOf(
        intArrayOf(1, 2, 3, 4, 5, 6, 7), // 阶段 0: 初始范围
        intArrayOf(2, 3, 4, 5, 6),       // 阶段 1: 收缩
        intArrayOf(3, 4, 5),             // 阶段 2: 进一步收缩
        intArrayOf(4)                    // 阶段 3: 最终中奖槽位
    )

    val cache = mutableListOf<LotteryData>()

    enum class Step(
        val stopTick: Int,
    ) {
        INITIAL(10),
        SHRINK(5),
        FINAL(5)
    }

    var currentStep = Step.INITIAL

    fun runLamp(): BukkitRunnable {
        val step1Tick = 10L // 初始阶段的移动频率
        val step2Tick = 20L // 初始阶段的移动频率
        val step3Tick = 30L // 初始阶段的移动频率
        var currentOffset = 0 // 记录当前偏移量
        var currentTick = -1 // 记录当前tick
        var slot = 0
        return object : BukkitRunnable() {
            override fun run() {
                val player = Bukkit.getPlayer(p)
                currentTick++
                when (currentStep) {
                    Step.INITIAL -> {
                        // 根据当前速度控制移动频率
                        if (currentTick % step1Tick.toInt() != 0) {
                            return // 不到移动时间，等待下一个tick
                        } // 播放点击音效
                        player.playSound(player.location, Sound.NOTE_BASS, 1f, 1f) // 更换为更合适的音效
                        // 滚动物品：每次移动，currentOffset 增加1，表示 items 列表向左“移动”了一格 即槽位0现在显示的是 items[currentOffset+1] 原来的物品
                        currentOffset = (currentOffset + 1) % awards.size
                        // 更新库存显示
                        if (slot > displaySlot) { // 如果位置点大于默认显示的最大位置点 就不做加载动作
                            for (s in 0 until displaySlot) {
                                val itemIndex = (currentOffset + s) % awards.size
                                inv.setItem(s, awards[itemIndex].item)
                            }
                        } else {
                            // 检测是否哦已经
                            slot = minOf(slot + 1, displaySlot)
                            for (s in 0 until slot) {
                                val itemIndex = (currentOffset + s) % awards.size
                                inv.setItem(s, awards[itemIndex].item)
                            }
                        }
                        // 下一阶段
                        if ((currentTick / step1Tick.toInt()) >= currentStep.stopTick) {
                            // 只有在未达到最大减速阶段且满足减速间隔时才增加速度
                            currentStep = Step.SHRINK
                            currentTick = 0
                        }
                    }
                    Step.SHRINK -> {
                        if (currentTick % step2Tick.toInt() != 0) {
                            return // 不到移动时间，等待下一个tick
                        }
                        for (slot in 0 until displaySlot) {
                            inv.setItem(slot, awards.random().item)
                        }
                        player.playSound(player.location, Sound.NOTE_BASS, 1f, 3f) // 更换为更合适的音效
                        if ((currentTick / step3Tick.toInt()) >= currentStep.stopTick) {
                            currentStep = Step.FINAL
                            currentTick = 0
                        }
                    }
                    Step.FINAL -> {
                        if (currentTick % step3Tick.toInt() != 0) {
                            return // 不到移动时间，等待下一个tick
                        }
                        player.playSound(player.location, Sound.CLICK, 1f, 1f) // 更换为更合适的音效
                        if ((currentTick / step3Tick.toInt()) >= phases.size ) {
                            cancel()
                            isEnd = true
                            player.closeInventory()
                            val award = cache[0]
                            Bukkit.getPluginManager().callEvent(PlayerLotteryEvent(p, award))
                            return
                        } else {
                            inv.clear()
                            cache.clear()
                            phases[(currentTick / step3Tick.toInt())].forEach {
                                val aw = awards.random()
                                cache.add(aw)
                                inv.setItem(it, aw.item)
                            }
                        }
                    }
                }
            }
        }
    }


}