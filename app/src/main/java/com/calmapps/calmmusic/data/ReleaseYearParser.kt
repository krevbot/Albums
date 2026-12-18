package com.calmapps.calmmusic.data

/**
 * Converts common embedded release-date/year strings into a four-digit release year.
 * Returns null for absent or malformed values rather than guessing.
 */
internal object ReleaseYearParser {
    private val leadingYear = Regex("""^(\d{4})(?:$|[-./T ])""")
    private val yearOnly = Regex("""^(\d{4})$""")

    fun parse(value: String?): Int? {
        val normalized = value?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val yearText = yearOnly.matchEntire(normalized)?.groupValues?.get(1)
            ?: leadingYear.find(normalized)?.groupValues?.get(1)
            ?: return null
        return yearText.toIntOrNull()?.takeIf { it in 1000..2999 }
    }
}
