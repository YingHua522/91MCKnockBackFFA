package cn.cyanbukkit.kbffa.sql

import cn.cyanbukkit.kbffa.cyanlib.MySQLFunction
import cn.cyanbukkit.kbffa.cyanlib.launcher.CyanPluginLauncher.cyanPlugin
import cn.cyanbukkit.kbffa.event.PlayerUpdateLevelEvent
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.bukkit.Bukkit
import java.util.UUID

object SQLManager {

    data class OPlayer(
        val uuid: UUID,
        var kills: Int,
        var deaths: Int,
        var level: Int,
        var exp: Int,
        var coin: Int,
    )

    val oPlayers = mutableMapOf<UUID, OPlayer>()


    lateinit var mySQLDataBase: HikariDataSource
    private const val TABLE_NAME = "kbFFa_players"

    fun init() {
        val hikConfig = HikariConfig().apply {
            this.driverClassName = cyanPlugin.config.getString("MySQL.driver")
            this.jdbcUrl = cyanPlugin.config.getString("MySQL.url")
            this.username = cyanPlugin.config.getString("MySQL.username")
            this.password = cyanPlugin.config.getString("MySQL.password")
        }
        mySQLDataBase = HikariDataSource(hikConfig)
        // 测试连接
        mySQLDataBase.connection.use { conn ->
            conn.createStatement().executeUpdate(
                """
                CREATE TABLE IF NOT EXISTS $TABLE_NAME ( 
                    `uuid` varchar(255) NOT NULL,
                    `kills` integer NULL,
                    `deaths` integer NULL,
                    `coin` integer NULL,
                    `level` int NULL,
                    `exp` int NULL,
                    PRIMARY KEY (`uuid`)
                )
            """.trimIndent()
            )
        }
        // 异步加载数据到内存
        Bukkit.getScheduler().runTaskTimerAsynchronously(
            cyanPlugin,
            {
                val sql = MySQLFunction.SELECT_ALL.sql.replace("%table%", TABLE_NAME)
                mySQLDataBase.connection.use { conn ->
                    conn.createStatement().executeQuery(sql).use { rs ->
                        while (rs.next()) {
                            val uuid = rs.getString("uuid")
                            val kills = rs.getInt("kills")
                            val deaths = rs.getInt("deaths")
                            val coins = rs.getInt("coin")
                            val level = rs.getInt("level")
                            val exp = rs.getInt("exp")
                            oPlayers[UUID.fromString(uuid)] = OPlayer(
                                UUID.fromString(uuid),
                                kills,
                                deaths,
                                level,
                                exp,
                                coins
                            )
                        }
                    }
                }
            }, 0, 100L
        )
    }


    fun getData(uuid: String, colo: String): Int {
        return mySQLDataBase.connection.use { conn ->
            conn.createStatement().executeQuery(MySQLFunction.find(TABLE_NAME, "uuid = '$uuid'"))
                .use { rs ->
                    if (rs.next()) {
                        rs.getInt(colo)
                    } else {
                        0
                    }
                }
        }
    }


    /**
     * 初始化数据库
     */
    fun initOPlayer(uuid: String) {
        // 创建一个 HashMap 来存储要插入的数据
        val keyAndValues = hashMapOf<String, Any>(
            "uuid" to uuid,
            "kills" to 0,
            "deaths" to 0,
            "level" to 1,
            "exp" to 0,
            "coin" to 0
        )
        return mySQLDataBase.connection.use { conn ->
            conn.createStatement().executeUpdate(
                // 传入 keyAndValues 和 tableName 调用 insert 方法
                MySQLFunction.insert(keyAndValues, TABLE_NAME)
            )
        }
    }


    /**
     * setKills
     */
    fun setData(uuid: String, maps: HashMap<String, Any>) {
        return mySQLDataBase.connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeUpdate(
                    "${
                        MySQLFunction.update(
                            TABLE_NAME,
                            maps, "uuid = '$uuid'"
                        )
                    }"
                )
            }
        }
    }

    /**
     * add exp
     */
    fun addExp(uuid: String, exp: Int): Boolean {
        val nowExp = getData(uuid, "exp") // 现在的经验
        val nowLevel = getData(uuid, "level") // 现在的等级
        println("${uuid}: $nowExp $nowLevel")
        val newExp = nowExp + exp // 新的经验值
        println("${uuid}: $newExp 这是个新的值")

        if (newExp >= 1000) {
            // 计算新的等级
            val newLevel = nowLevel + (newExp / 1000)
            // 计算剩余经验值（减去已升级消耗的经验）
            val finalExp = newExp % 1000
            println("${uuid}: $newExp 大于等于1000 $finalExp 最终修改，要加的新的等级是 $newLevel")

            setData(
                uuid, hashMapOf(
                    "exp" to finalExp,
                    "level" to newLevel
                )
            )

            cyanPlugin.server.pluginManager.callEvent(
                PlayerUpdateLevelEvent(
                    UUID.fromString(uuid),
                    oldLevel = nowLevel,
                    newLevel = newLevel
                )
            )
            return true
        } else {
            setData(
                uuid, hashMapOf(
                    "exp" to newExp
                )
            )
            return false
        }
    }



    fun syncGet(uuid: String, key: String): Any {
        return oPlayers[UUID.fromString(uuid)]?.let {
            when (key) {
                "kills" -> it.kills
                "deaths" -> it.deaths
                "level" -> it.level
                "exp" -> it.exp
                "coin" -> it.coin
                else -> throw IllegalArgumentException("Invalid key: $key")
            }
        } ?: "0"
    }


    /**
     * 生成经验进度条
     * @param currentExp 当前经验值
     * @param totalExp 总经验值
     * @return 格式化的进度条字符串，包含10个方块，§b为已获得部分，§7为未获得部分
     */
    fun getExpProgressBar(uuid: String): String {
        var num = syncGet(uuid, "exp")
        num = num as? Int ?: 0
        val currentExp = (num as Int).toDouble()
        val totalExp = 500.toDouble()
        val progress = (currentExp / totalExp).coerceIn(0.0, 1.0)
        val filledBlocks = (progress * 10).toInt()
        return "§b" + "■".repeat(filledBlocks) + "§7" + "■".repeat(10 - filledBlocks)
    }


}