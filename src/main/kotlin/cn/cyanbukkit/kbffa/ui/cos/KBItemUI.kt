package cn.cyanbukkit.kbffa.ui.cos

import cn.cyanbukkit.kbffa.cosmetics.CosmeticsTypeRegister
import cn.cyanbukkit.kbffa.cosmetics.knockbackitem.KBItemJSONData
import cn.cyanbukkit.kbffa.cosmetics.knockbackitem.KBItemSkinSubobject
import cn.cyanbukkit.kbffa.cyanlib.inventory.ClickableItem
import cn.cyanbukkit.kbffa.cyanlib.inventory.content.InventoryContents
import cn.cyanbukkit.kbffa.cyanlib.inventory.content.InventoryProvider
import cn.cyanbukkit.kbffa.sql.SQLPlayerJSON
import cn.cyanbukkit.kbffa.ui.itemPut
import cn.cyanbukkit.kbffa.ui.kbItemUI
import cn.cyanbukkit.kbffa.ui.putPrevNext
import com.alibaba.fastjson.JSON
import com.alibaba.fastjson.JSONObject
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.*

object KBItemUI : InventoryProvider {

    /**
     * 获取玩家解锁的KB物品皮肤
     */
    fun getPlayerKBItemData(p: UUID) : KBItemJSONData {
        val json = SQLPlayerJSON.getJSON(p.toString())
        val kbItem = json.getJSONObject(CosmeticsTypeRegister.KB_ITEM.jsonKey)?: JSONObject()
        // 如果JSON为空，返回默认值
        if (kbItem.isEmpty()) {
            return KBItemJSONData(
                select = KBItemSkinSubobject.M1, // 假设这是默认值
                list = mutableListOf(KBItemSkinSubobject.M1) // 默认列表
            )
        }
        try {
            // 使用FastJSON将JSONObject转换为KBItemJSONData对象
            return JSON.parseObject(kbItem.toJSONString(), KBItemJSONData::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            // 发生错误时返回默认值
            return KBItemJSONData(
                select = KBItemSkinSubobject.M1, // 假设这是默认值
                list = mutableListOf(KBItemSkinSubobject.M1) // 默认列表
            )
        }
    }

    // 设置玩家当前选择的KB物品皮肤
    fun setKBItemSelect(p: UUID, type: KBItemSkinSubobject) : Boolean {
        val currentData = getPlayerKBItemData(p)
        if (currentData.select == type) { // Use direct enum comparison
            return false // Already selected
        }
        currentData.select = type
        return try {
            val playerJson = SQLPlayerJSON.getJSON(p.toString())
            playerJson.put(CosmeticsTypeRegister.KB_ITEM.jsonKey, JSON.toJSON(currentData))
            SQLPlayerJSON.setJSON(p.toString(), playerJson) // Save the updated whole player JSON
            true
        } catch (e: Exception) {
            //Bukkit.getLogger().log(Level.SEVERE, "Failed to set KBItem select for player $p", e)
            println("Error: Failed to set KBItem select for player $p: ${e.message}")
            e.printStackTrace()
            false
        }
    }

    // 为玩家解锁KB物品皮肤
    fun addKBItemUnlock(p: UUID, type: KBItemSkinSubobject) : Boolean {
        val currentData = getPlayerKBItemData(p)
        if (currentData.list.contains(type)) {
            return false // Already unlocked
        }
        currentData.list.add(type) // list is already mutable
        return try {
            val playerJson = SQLPlayerJSON.getJSON(p.toString())
            playerJson.put(CosmeticsTypeRegister.KB_ITEM.jsonKey, JSON.toJSON(currentData))
            SQLPlayerJSON.setJSON(p.toString(), playerJson)
            true
        } catch (e: Exception) {
            //Bukkit.getLogger().log(Level.SEVERE, "Failed to add KBItem unlock for player $p", e)
            println("Error: Failed to add KBItem unlock for player $p: ${e.message}")
            e.printStackTrace()
            false
        }
    }

    // 定义物品放置的精确槽位列表 (0-indexed 扁平化槽位索引)
    // 对应界面中的 (行, 列) 0-indexed:
    // 10 -> (1,1), 11 -> (1,2), ..., 16 -> (1,7)
    // 19 -> (2,1), 20 -> (2,2), ..., 25 -> (2,7)
    // 28 -> (3,1), 29 -> (3,2), ..., 34 -> (3,7)


    override fun init(
        player: Player,
        contents: InventoryContents
    ) {
        val pagination = contents.pagination()
        val playerData = getPlayerKBItemData(player.uniqueId)
        // 准备所有可用的皮肤作为 ClickableItem 数组
        val allSkinItems = KBItemSkinSubobject.entries.map { skinType ->
            val isUnlocked = playerData.list.contains(skinType)
            val isSelected = skinType == playerData.select
            ClickableItem.of(itemPut("皮肤", ItemStack(skinType.material),
                skinType.displayName, isUnlocked, isSelected)) { event ->
                if (isUnlocked) { // 如果已选择，则取消选择；如果未选择，则进行选择
                    if (isSelected) {
                        // 如果想支持取消选择，可以加逻辑这里默认是切换选择，如果已选择则无操作或提示
                        player.sendMessage("§c此皮肤已是您的当前选择。")
                    } else {
                        if (setKBItemSelect(player.uniqueId, skinType)) {
                            player.sendMessage("§a§l成功选择皮肤: §b${skinType.name}§a！")
                        } else {
                            player.sendMessage("§c你已经选择此皮肤了！")
                        }
                    }// 重新打开当前页，刷新界面状态 (例如更新选中标记)
                    kbItemUI.open(player, pagination.getPage())
                } else {
                    player.sendMessage("§c你尚未解锁此皮肤！")
                }
            }
        }.toTypedArray() // 转换为 ClickableItem[] 数组供 pagination 使用
        // 设置所有物品到 pagination
        pagination.setItems(*allSkinItems)

        putPrevNext(player, contents,kbItemUI)
    }

}
