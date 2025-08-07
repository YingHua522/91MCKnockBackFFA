package cn.cyanbukkit.kbffa.map

import cn.cyanbukkit.kbffa.skill.SkillItem
import com.sk89q.worldedit.CuboidClipboard
import com.sk89q.worldedit.Vector
import com.sk89q.worldedit.WorldEdit
import com.sk89q.worldedit.bukkit.BukkitUtil
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.block.Chest
import java.io.File

/**
 * we控制器
 */
class WorldEditManager(
    val schemaFile : File,
    val name: String,
) {
    val  clipboard: CuboidClipboard = CuboidClipboard.loadSchematic(schemaFile)

    fun putInWorld(block: Block) {
        val world = block.world
        // WorldEdit 6.0 使用不同的方式创建EditSession
        val worldEditWorld = BukkitUtil.getLocalWorld(world)
        val editSession = WorldEdit.getInstance().editSessionFactory.getEditSession(worldEditWorld, -1)
        try {
            // 在 6.0 中，直接使用 clipboard 的 paste 方法
            clipboard.paste(editSession, Vector(block.x, block.y, block.z),
                false) // false 表示不忽略空气块
            editSession.flushQueue() // 确保所有更改都被应用
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    /**
     * 刷箱子
     * 在 block 的 z 和 y 随机一个位置 范围在30 格内 但是
     * 他的y轴中不能是虚空如果是虚空就换个位置
     * 然后放置空箱子箱子里面放置一个随机的物品
     */
    fun putBox(block: Block) {
        val world = block.world

        // 定义最大尝试次数，防止无限循环
        val maxAttempts = 20
        var attempts = 0
        while (attempts < maxAttempts) {
            attempts++
            // 在30格范围内随机x和z坐标
            val randomX = block.x + (Math.random() * 60 - 30).toInt()
            val randomZ = block.z + (Math.random() * 60 - 30).toInt()
            // 获取该位置最高非空气方块y坐标
            val highestY = world.getHighestBlockYAt(randomX, randomZ)
            // 检查是否在虚空（y <= 0）
            if (highestY <= 0) continue
            // 在最高方块上方1格放置箱子
            val boxLocation = Location(world, randomX.toDouble(), highestY + 1.0, randomZ.toDouble())
            // 放置箱子
            boxLocation.block.type = Material.CHEST
            // 确保放置的是箱子（防止被其他插件取消）
            if (boxLocation.block.type != Material.CHEST) continue

            // 获取箱子方块状态
            val chest = boxLocation.block.state as Chest

            // 随机选择一个物品放入箱子
            val randomItem = SkillItem.entries.random().itemStack.clone()
            chest.blockInventory.addItem(randomItem)

            // 更新箱子状态
            chest.update()

            // 成功放置后退出循环
            return
        }

        // 如果尝试多次都失败，记录警告
        println("无法在30格范围内找到合适位置放置箱子")
    }


}