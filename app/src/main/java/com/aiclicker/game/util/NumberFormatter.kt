package com.aiclicker.game.util

import java.util.Locale
import kotlin.math.abs

object NumberFormatter {
    private val suffixes = listOf("", "K", "M", "B", "T", "Qa", "Qi", "Sx", "Sp", "Oc")

    fun format(value: Double, decimalsForSmall: Int = 0): String {
        val absValue = abs(value)
        if (absValue < 1_000.0) {
            return if (decimalsForSmall > 0) {
                String.format(Locale.US, "%.${decimalsForSmall}f", value)
            } else {
                String.format(Locale.US, "%.0f", value)
            }
        }

        var scaled = value
        var suffixIndex = 0
        while (abs(scaled) >= 1_000.0 && suffixIndex < suffixes.lastIndex) {
            scaled /= 1_000.0
            suffixIndex++
        }

        return if (abs(scaled) >= 1_000.0) {
            String.format(Locale.US, "%.2e", value)
        } else {
            String.format(Locale.US, "%.2f%s", scaled, suffixes[suffixIndex])
        }
    }
}
