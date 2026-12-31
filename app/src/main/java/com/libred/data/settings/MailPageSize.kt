package com.libred.data.settings

object MailPageSize {
    const val MIN = 20
    const val MAX = 120
    const val STEP = 10
    const val DEFAULT = 50
    const val INTERIOR_STEPS = (MAX - MIN) / STEP - 1

    fun normalize(value: Int): Int =
        ((value + STEP / 2) / STEP * STEP).coerceIn(MIN, MAX)
}
