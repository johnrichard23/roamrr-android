package com.roamrr.trips

private const val MAX_INVITE_CODE_LENGTH = 8
private val CODE_IN_URL_REGEX = Regex("""(?:join/|code=)([A-Za-z0-9]{6,8})""", RegexOption.IGNORE_CASE)
private val STANDALONE_CODE_REGEX = Regex("""\b([A-Za-z0-9]{6,8})\b""")

/**
 * Extracts a normalized uppercase invite code from raw user input or a pasted Roamrr link.
 */
object InviteCodeParser {
    fun extract(raw: String): String {
        val trimmed = raw.trim()
        val urlCode = CODE_IN_URL_REGEX.find(trimmed)?.groupValues?.get(1)?.uppercase()
        val cleaned = trimmed.uppercase().filter { it.isLetterOrDigit() }

        return when {
            trimmed.isEmpty() -> ""
            urlCode != null -> urlCode
            cleaned.length <= MAX_INVITE_CODE_LENGTH -> cleaned
            else -> STANDALONE_CODE_REGEX
                .findAll(trimmed)
                .lastOrNull()
                ?.groupValues
                ?.get(1)
                ?.uppercase()
                ?: cleaned.take(MAX_INVITE_CODE_LENGTH)
        }
    }

    fun isReady(code: String): Boolean = code.length >= 6
}
