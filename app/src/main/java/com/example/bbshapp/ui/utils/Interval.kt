package com.example.bbshapp.ui.utils

class Interval<T : Comparable<T>>(
    val start: T,
    val end: T,
    private val inclusiveStart: Boolean = true,
    private val inclusiveEnd: Boolean = false
) {
    fun contains(value: T): Boolean {
        val lowerBound = if (inclusiveStart) value >= start else value > start
        val upperBound = if (inclusiveEnd) value <= end else value < end
        return lowerBound && upperBound
    }

    override fun toString(): String {
        val left = if (inclusiveStart) "[" else "("
        val right = if (inclusiveEnd) "]" else ")"
        return "$left$start, $end$right"
    }
}
