package com.colourmaster.shahid.free.game.models

import kotlinx.serialization.Serializable

@Serializable
data class TubeState(
    val id: Int,
    val capacity: Int = 4,
    val balls: List<BallItem> = emptyList()
) {
    val isEmpty: Boolean get() = balls.isEmpty()
    val isFull: Boolean get() = balls.size >= capacity
    val availableSpace: Int get() = (capacity - balls.size).coerceAtLeast(0)
    val topBall: BallItem? get() = balls.lastOrNull()

    val isMonochromatic: Boolean
        get() = balls.isNotEmpty() && balls.all { !it.isHidden && it.colorId == balls.first().colorId }

    val topConsecutiveCount: Int
        get() {
            val top = topBall ?: return 0
            if (top.isHidden) return 0
            var count = 0
            for (i in balls.indices.reversed()) {
                val b = balls[i]
                if (!b.isHidden && b.colorId == top.colorId) count++ else break
            }
            return count
        }
}
