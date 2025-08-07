package cn.cyanbukkit.kbffa.cosmetics.knockbackitem

import com.alibaba.fastjson.annotation.JSONCreator
import com.alibaba.fastjson.annotation.JSONField

data class KBItemJSONData  @JSONCreator constructor  (
    @JSONField(name = "select")
    var select : KBItemSkinSubobject,
    @JSONField(name = "list")
    var list : MutableList<KBItemSkinSubobject>
)