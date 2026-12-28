package com.tveasy.app.ui.player

class ServerFailoverController(
    private val serverCount: Int,
    initialIndex: Int = 0,
    var autoFailoverEnabled: Boolean = true
) {
    sealed class FailoverAction {
        data class SwitchTo(val serverIndex: Int) : FailoverAction()
        data object AllServersFailed : FailoverAction()
        data object StayOnCurrent : FailoverAction()
    }

    var currentIndex: Int = if (serverCount > 0) initialIndex.coerceIn(0, serverCount - 1) else 0
        private set

    private val triedIndices = mutableSetOf<Int>()

    init {
        if (serverCount > 0) triedIndices.add(currentIndex)
    }

    fun selectManually(index: Int): Int {
        if (serverCount <= 0) return 0
        currentIndex = index.coerceIn(0, serverCount - 1)
        triedIndices.clear()
        triedIndices.add(currentIndex)
        return currentIndex
    }

    fun resetAll(): Int {
        currentIndex = 0
        triedIndices.clear()
        if (serverCount > 0) triedIndices.add(0)
        return currentIndex
    }

    fun nextServerManual(): Int {
        if (serverCount <= 1) return currentIndex
        currentIndex = (currentIndex + 1) % serverCount
        triedIndices.clear()
        triedIndices.add(currentIndex)
        return currentIndex
    }

    fun prevServerManual(): Int {
        if (serverCount <= 1) return currentIndex
        currentIndex = if (currentIndex - 1 < 0) serverCount - 1 else currentIndex - 1
        triedIndices.clear()
        triedIndices.add(currentIndex)
        return currentIndex
    }

    fun onFailure(isImmediateError: Boolean = true): FailoverAction {
        if (serverCount <= 0) return FailoverAction.AllServersFailed
        if (!autoFailoverEnabled) {
            return if (isImmediateError) FailoverAction.AllServersFailed else FailoverAction.StayOnCurrent
        }

        for (offset in 1 until serverCount) {
            val candidate = (currentIndex + offset) % serverCount
            if (!triedIndices.contains(candidate)) {
                currentIndex = candidate
                triedIndices.add(candidate)
                return FailoverAction.SwitchTo(candidate)
            }
        }
        return FailoverAction.AllServersFailed
    }

    fun markWorking() {
        triedIndices.clear()
        triedIndices.add(currentIndex)
    }
}
