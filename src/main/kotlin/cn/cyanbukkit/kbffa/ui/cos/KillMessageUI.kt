package cn.cyanbukkit.kbffa.ui.cos

import cn.cyanbukkit.kbffa.cosmetics.CosmeticsTypeRegister
import cn.cyanbukkit.kbffa.cosmetics.killmessages.KillMessageJSONData
import cn.cyanbukkit.kbffa.cosmetics.killmessages.KillMessageSubobject
import cn.cyanbukkit.kbffa.cosmetics.knockbackitem.KBItemSkinSubobject
import cn.cyanbukkit.kbffa.cyanlib.inventory.ClickableItem
import cn.cyanbukkit.kbffa.cyanlib.inventory.content.InventoryContents
import cn.cyanbukkit.kbffa.cyanlib.inventory.content.InventoryProvider
import cn.cyanbukkit.kbffa.sql.SQLPlayerJSON
import cn.cyanbukkit.kbffa.ui.cos.KBItemUI.getPlayerKBItemData
import cn.cyanbukkit.kbffa.ui.cos.KBItemUI.setKBItemSelect
import cn.cyanbukkit.kbffa.ui.itemPut
import cn.cyanbukkit.kbffa.ui.kbItemUI
import cn.cyanbukkit.kbffa.ui.killMessageUI
import cn.cyanbukkit.kbffa.ui.putPrevNext
import com.alibaba.fastjson.JSON
import com.alibaba.fastjson.JSONObject
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.UUID

/**
 * 击杀效果UI
 */
object KillMessageUI : InventoryProvider {

    /**
     * 获取玩家解锁的KB物品皮肤
     */
    fun getPlayerKillMessageData(p: UUID) : KillMessageJSONData {
        val json = SQLPlayerJSON.getJSON(p.toString())
        val killMessage = json.getJSONObject(CosmeticsTypeRegister.KILL_MESSAGE.jsonKey)?: JSONObject()
        // 如果JSON为空，返回默认值
        if (killMessage.isEmpty()) {
            return KillMessageJSONData(
                select = KillMessageSubobject.M1, // 假设这是默认值
                list = mutableListOf(KillMessageSubobject.M1) // 默认列表
            )
        }
        try {
            // 使用FastJSON将JSONObject转换为KillMessageJSONData对象
            return JSON.parseObject(killMessage.toJSONString(), KillMessageJSONData::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            // 发生错误时返回默认值
            return KillMessageJSONData(
                select = KillMessageSubobject.M1, // 假设这是默认值
                list = mutableListOf(KillMessageSubobject.M1) // 默认列表
            )
        }
    }

    // 设置玩家当前选择的KB物品皮肤
    fun setKillMessageSelect(p: UUID, type: KillMessageSubobject) : Boolean {
        val json = getPlayerKillMessageData(p)
        if (json.select.name == type.name) {  // 检查是否已经是选中的皮肤，避免不必要的SQL更新和消息发送
            return false
        }
        json.select = type
        // 将更新后的数据保存回数据库 将KillMessageJSONData对象转换为JSONObject 更新玩家JSON中的KB物品数据
        val playerJson = SQLPlayerJSON.getJSON(p.toString())
        playerJson.put(CosmeticsTypeRegister.KB_ITEM.jsonKey,JSON.toJSON(json) )
        // 保存更新后的玩家数据到数据库
        SQLPlayerJSON.setJSON(p.toString(), playerJson)
        return true
    }

    // 为玩家解锁KB物品皮肤
    fun addKillMessageUnlock(p: UUID, type: KillMessageSubobject) : Boolean {
        val json = getPlayerKillMessageData(p)
        if (json.list.contains(type)) {  // 检查是否已经是选中的皮肤，避免不必要的SQL更新和消息发送
            return false
        }
        json.list.add(type)
        return try {
            val playerJson = SQLPlayerJSON.getJSON(p.toString())
            playerJson.put(CosmeticsTypeRegister.KILL_MESSAGE.jsonKey, JSON.toJSON(json))
            SQLPlayerJSON.setJSON(p.toString(), playerJson)
            true
        } catch (e: Exception) {
            //Bukkit.getLogger().log(Level.SEVERE, "Failed to add KBItem unlock for player $p", e)
            println("Error: Failed to add KBItem unlock for player $p: ${e.message}")
            e.printStackTrace()
            false
        }
    }
    
    
    
    override fun init(
        player: Player,
        contents: InventoryContents
    ) {

        val pagination = contents.pagination()
        val playerData = getPlayerKillMessageData(player.uniqueId)
        // 准备所有可用的皮肤作为 ClickableItem 数组
        val allSkinItems = KillMessageSubobject.entries.map { skinType ->
            val isUnlocked = playerData.list.contains(skinType)
            val isSelected = skinType == playerData.select
            ClickableItem.of(itemPut("亡语",ItemStack(skinType.icon),
                skinType.displayName, isUnlocked, isSelected)) { event ->
                if (isUnlocked) { // 如果已选择，则取消选择；如果未选择，则进行选择
                    if (isSelected) {
                        // 如果想支持取消选择，可以加逻辑这里默认是切换选择，如果已选择则无操作或提示
                        player.sendMessage("§c此皮肤已是您的当前选择。")
                    } else {
                        if (setKillMessageSelect(player.uniqueId, skinType)) {
                            player.sendMessage("§a§l成功选择皮肤: §b${skinType.name}§a！")
                        } else {
                            player.sendMessage("§c你已经选择此皮肤了！")
                        }
                    }// 重新打开当前页，刷新界面状态 (例如更新选中标记)
                    killMessageUI.open(player, pagination.getPage())
                } else {
                    player.sendMessage("§c你尚未解锁此皮肤！")
                }
            }
        }.toTypedArray() // 转换为 ClickableItem[] 数组供 pagination 使用
        // 设置所有物品到 pagination
        pagination.setItems(*allSkinItems)

        putPrevNext(player, contents,  killMessageUI)
    }
}