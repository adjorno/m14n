package com.ifochka.m14n.rest.discovery

// Everything except letters and digits may differ: "Don’t Speak" finds "Don't Speak", "feat." finds "Featuring".
class SearchText(
    text: String,
) {
    private val words = WORD.findAll(text.take(MAX_LENGTH)).map { it.value }.toList()

    val wholePattern: String = words.joinToString("%")
    val pattern: String = "%$wholePattern%"

    // The database index needs three letters in a row. Shorter texts would read all songs.
    val hasLongWord: Boolean = words.any { it.length >= INDEXED_LENGTH }

    init {
        require(wholePattern.isNotEmpty()) { "The title and the artist need at least one letter or digit" }
    }

    private companion object {
        const val MAX_LENGTH = 100
        const val INDEXED_LENGTH = 3
        val WORD = Regex("[\\p{L}\\p{N}]+")
    }
}
