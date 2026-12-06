package com.colourmaster.shahid.free.game.models

import kotlinx.serialization.Serializable

@Serializable
data class BallItem(
    val colorId: Int,
    val isHidden: Boolean = false
)

enum class BallPattern(val symbol: String, val label: String) {
    NONE("", "None"),
    CIRCLE("●", "Dot"),
    TRIANGLE("▲", "Triangle"),
    SQUARE("■", "Square"),
    DIAMOND("◆", "Diamond"),
    STAR("★", "Star"),
    PLUS("✚", "Cross"),
    HEXAGON("⬢", "Hexagon"),
    RING("◎", "Ring"),
    HEART("♥", "Heart"),
    SPADE("♠", "Spade"),
    CLUB("♣", "Club"),
    WAVE("≈", "Wave"),
    BOLT("⚡", "Bolt"),
    MOON("☾", "Moon");

    companion object {
        fun forColorId(colorId: Int): BallPattern {
            val patterns = entries.filter { it != NONE }
            return patterns[colorId.mod(patterns.size)]
        }
    }
}
