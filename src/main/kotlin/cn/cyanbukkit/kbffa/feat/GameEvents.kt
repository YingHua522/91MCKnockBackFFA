package cn.cyanbukkit.kbffa.feat

import cn.cyanbukkit.kbffa.cyanlib.BossBar
import org.bukkit.entity.Player


/**
 * 活动时的BossBar
 */
var bossBarMap = mutableMapOf<BossBar, MutableList<Player>>()



//道具风暴（Power-Up Knockback FFA）
//玩法简介：
//在常规击退FFA的战场里，
// 每隔一段时间会在地图上刷新各类特殊道具箱，玩家争抢后可获得各种增益效果或全新击退物品，制造混乱与惊喜。
//
//玩法要点：
//
//道具箱内容可能包括：
//
//获得单次使用的超级跳跃
//冰冻陷阱（放置用，踩到后冻结3秒）
//防击退药水（一定时间内承受击退效果降低）
//部分道具箱可能于有风险位置（边缘/中央高地），大家需抢占高地或冒险争夺。
//可增加道具CD/限制，避免一边倒，保证平衡与趣味。
//拓展：
//加入“击退武器收集系统”，同一场次收集特定套装可激活隐藏技能，如“范围击退波”等等。
