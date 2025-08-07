package cn.cyanbukkit.kbffa.sql

import cn.cyanbukkit.kbffa.cyanlib.MySQLFunction
import cn.cyanbukkit.kbffa.cyanlib.launcher.CyanPluginLauncher.cyanPlugin
import cn.cyanbukkit.kbffa.map.PlayerListener.isLoadingMySQL
import cn.cyanbukkit.kbffa.map.PlayerListener.reSpawn
import cn.cyanbukkit.kbffa.sql.SQLManager.mySQLDataBase
import com.alibaba.fastjson.JSONObject
import org.bukkit.Bukkit
import org.bukkit.scheduler.BukkitRunnable
import java.util.*

object SQLPlayerJSON {

    private const val TABLE_NAME = "kbFFa_players_data"

    /**
     * 初始化表
     */
    fun init() {
        mySQLDataBase.connection.use { conn ->
            conn.createStatement().executeUpdate(
                """
                    ${MySQLFunction.CREATE_TABLE_PREFIX.sql} $TABLE_NAME (
                        `uuid` varchar(255) NOT NULL,
                        `data` TEXT NOT NULL,
                        PRIMARY KEY (`uuid`)
                    ) 
                """.trimIndent()
            )
        }
    }


    fun initOPlayer(uuid: UUID) {
        // 创建一个 HashMap 来存储要插入的数据
        val keyAndValues = hashMapOf<String, Any>(
            "uuid" to uuid.toString(),
            "data" to "{}"
        )
        val tr =  mySQLDataBase.connection.use { conn ->
            conn.prepareStatement(MySQLFunction.insert(keyAndValues, TABLE_NAME)).executeUpdate()
        }
        object : BukkitRunnable() {
            override fun run() {

                val p = Bukkit.getPlayer(uuid)
                if (p != null && tr == 0) {
                    isLoadingMySQL.remove(p)
                    p.reSpawn(true)
                    cancel()
                } else {
                    print("$uuid 不存在执行结果 $tr ")
                }
            }
        }.runTaskTimer(cyanPlugin, 0,10)
    }

    fun getJSON(uuid: String): JSONObject {
         mySQLDataBase.connection.use { conn ->
            conn.createStatement().executeQuery("""
                                SELECT * FROM $TABLE_NAME WHERE uuid = '$uuid'
                            """.trimIndent()
            ).use { stmt ->
                if (stmt.next()) {
                    val json = JSONObject.parseObject(stmt.getString("data"))
                    return json
                }
            }
        }
        return  JSONObject()
    }

    fun setJSON(uuid: String, json: JSONObject) {
        mySQLDataBase.connection.use { conn ->
            conn.createStatement().executeUpdate("""
                                INSERT INTO $TABLE_NAME (uuid, data) VALUES ('$uuid', '${json.toJSONString()}')
                                ON DUPLICATE KEY UPDATE data = '${json.toJSONString()}'
                            """.trimIndent()
            )
        }
    }


}