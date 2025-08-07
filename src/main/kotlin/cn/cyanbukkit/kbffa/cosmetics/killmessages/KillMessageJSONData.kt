package cn.cyanbukkit.kbffa.cosmetics.killmessages

import com.alibaba.fastjson.annotation.JSONCreator
import com.alibaba.fastjson.annotation.JSONField

data class KillMessageJSONData@JSONCreator constructor (
    @JSONField(name = "select")
    var select : KillMessageSubobject,
    @JSONField(name = "list")
    var list : MutableList<KillMessageSubobject>
)