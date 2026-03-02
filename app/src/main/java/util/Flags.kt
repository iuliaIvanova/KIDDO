package com.example.parentingsupport.util

fun iso2ToFlagEmoji(iso2: String): String {
    val code = iso2.trim().uppercase()
    if (code.length != 2) return ""
    val first = Character.codePointAt(code, 0) - 'A'.code + 0x1F1E6
    val second = Character.codePointAt(code, 1) - 'A'.code + 0x1F1E6
    return String(Character.toChars(first)) + String(Character.toChars(second))
}