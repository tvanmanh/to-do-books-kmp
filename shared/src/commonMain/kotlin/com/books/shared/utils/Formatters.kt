package com.books.shared.utils

import com.books.shared.bridge.formatter.PlatformFormatters
import com.books.shared.constants.AppConstants
import com.books.shared.rsc.strings.StringsApp
import kotlin.math.absoluteValue
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/**
 * Shared formatting helpers used by presentation modules for deterministic UI text.
 */
object Formatters {
    /**
     * Formats a decimal currency value as a US dollar string without relying on platform locale APIs.
     */
    fun currency(value: Double): String {
        val cents = (value * 100).roundToLong()
        val sign = if (cents < 0) "-" else ""
        val absoluteCents = cents.absoluteValue
        val dollars = absoluteCents / 100
        val remainder = (absoluteCents % 100).toString().padStart(2, '0')
        return "$sign$$dollars.$remainder"
    }

    /**
     * Formats a nullable epoch timestamp through the active platform formatter.
     */
    fun timestamp(value: Long?): String = PlatformFormatters.timestamp(value)

    /**
     * Maps a call priority number into the label shown on contact cards.
     */
    fun priority(value: Int): String = when (value) {
        AppConstants.FIRST_PAGE -> StringsApp.warm
        2 -> StringsApp.callSortLabel("PRIORITY")
        3 -> StringsApp.hot
        else -> StringsApp.followUp
    }

    /**
     * Formats a rating with one decimal place using stable shared rounding rules.
     */
    fun rating(value: Double): String {
        val scaled = (value * 10).roundToInt()
        val whole = scaled / 10
        val remainder = scaled.absoluteValue % 10
        return "$whole.$remainder"
    }
}
