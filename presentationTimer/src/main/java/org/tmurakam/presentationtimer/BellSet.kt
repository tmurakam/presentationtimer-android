package org.tmurakam.presentationtimer

/** ベルの数 */
const val NUM_BELLS = 3

/**
 * 名前を付けて保存する、ベルの時刻の組
 *
 * @param times ベルの時刻 (秒)
 * @param target プレゼン終了時刻とするベル番号 (1-3)
 */
data class BellSet(
    val name: String,
    val times: List<Int> = DEFAULT_TIMES,
    val target: Int = DEFAULT_TARGET,
) {
    companion object {
        val DEFAULT_TIMES = listOf(13 * 60, 15 * 60, 20 * 60)
        const val DEFAULT_TARGET = 2
    }
}

/**
 * ベルのセットの一覧と、使っているセット。セットは必ず 1 つ以上ある
 */
data class BellSets(val sets: List<BellSet>, val currentIndex: Int = 0) {
    val current: BellSet
        get() = sets[currentIndex]

    fun select(index: Int): BellSets = copy(currentIndex = index)

    fun update(index: Int, change: (BellSet) -> BellSet): BellSets =
        copy(sets = sets.mapIndexed { i, set -> if (i == index) change(set) else set })

    /** 初期値のセットを末尾に追加する。使うセットは変えない */
    fun add(defaultName: (Int) -> String): BellSets {
        var number = sets.size + 1
        while (sets.any { it.name == defaultName(number) }) number++
        return copy(sets = sets + BellSet(defaultName(number)))
    }

    /** 最後の 1 つと、動作中に使っているセットは削除できない */
    fun canRemove(index: Int, timerRunning: Boolean): Boolean =
        sets.size > 1 && !(timerRunning && index == currentIndex)

    /** セットを削除する。使っているセットなら、1 つ前 (なければ次) のセットに切り替える */
    fun remove(index: Int): BellSets {
        require(sets.size > 1)
        val newCurrent = if (index <= currentIndex) maxOf(currentIndex - 1, 0) else currentIndex
        return BellSets(sets.filterIndexed { i, _ -> i != index }, newCurrent)
    }
}
