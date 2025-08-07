package cn.cyanbukkit.kbffa.cosmetics.killeffect

import com.alibaba.fastjson.annotation.JSONCreator
import com.alibaba.fastjson.annotation.JSONField

data class KillEffectJSONData @JSONCreator constructor (
    @JSONField(name = "select")
    var select : KillEffectSubobject,
    @JSONField(name = "list")
    var list : MutableList<KillEffectSubobject>
)