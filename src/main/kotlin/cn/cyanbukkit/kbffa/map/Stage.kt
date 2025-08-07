package cn.cyanbukkit.kbffa.map

enum class Stage(
    val number: Int = 0,
    val waitTicks: Int = 0,
) {
    ORIGIN(0,15),
    PINK(1,10),
    ORANGE(2,5),
    RED(3,5),
    NONE(4,0);

    companion object {
        /**
         * 获取阶段
         */
        fun getStage(number: Int): Stage {
            return Stage.entries.find { it.number == number } ?: NONE
        }

        /**
         * 获取下一个阶段
         */
        fun getNext(number: Int): Stage {
            return Stage.entries.find { it.number == number + 1 }?: NONE
        }


    }

}