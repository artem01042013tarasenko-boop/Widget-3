package com.artem.liquidschedule.domain

object ScheduleEngine {
    fun formatMinutes(mins: Int): String {
        val safeMins = mins.coerceAtLeast(0)
        val h = safeMins / 60
        val m = safeMins % 60
        return if (h > 0) "${h} год ${m} хв" else "$m хв"
    }
}
