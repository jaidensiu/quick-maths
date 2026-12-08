package com.jaidensiu.quickmaths.platform

private val numberPattern = Regex("-?[0-9]+([.,][0-9]+)?")
private val digitLookalikes = mapOf(
    'O' to '0', 'o' to '0', 'D' to '0',
    'l' to '1', 'I' to '1', 'i' to '1', '|' to '1', '!' to '1',
    'Z' to '2', 'z' to '2',
    'S' to '5', 's' to '5',
    'G' to '6', 'b' to '6',
    'B' to '8',
    'g' to '9', 'q' to '9',
)

fun selectRecognizedNumber(candidates: List<String>): String =
    candidates.firstNotNullOfOrNull { text ->
        val normalized = buildString {
            for (character in text) {
                if (!character.isWhitespace()) {
                    append(digitLookalikes[character] ?: character)
                }
            }
        }
        normalized.takeIf(numberPattern::matches)
    } ?: candidates.firstOrNull()?.filter { it in '0'..'9' }.orEmpty()
