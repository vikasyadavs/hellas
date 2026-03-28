package com.smarttodo.app.utils

import java.util.regex.Pattern

object PhoneNumberUtils {
    private val phonePatterns = listOf(
        Pattern.compile("\\b(?:\\+?1[-.\\s]?)?\\(?([2-9][0-9]{2})\\)?[-.\\s]?([2-9][0-9]{2})[-.\\s]?([0-9]{4})\\b"),
        Pattern.compile("\\b(?:\\+?91[-.\\s]?)?[6-9][0-9]{9}\\b"),
        Pattern.compile("\\b(?:\\+?44[-.\\s]?7[1-9][0-9]{8})\\b"),
        Pattern.compile("\\b(?:\\+?33[-.\\s]?[1-9][0-9]{8})\\b"),
        Pattern.compile("\\b(?:\\+?49[-.\\s]?[1-9][0-9]{10,11})\\b"),
        Pattern.compile("\\b[2-9][0-9]{8,11}\\b"),
        Pattern.compile("\\b\\d{10,11}\\b")
    )

    fun extractPhoneNumbers(text: String?): List<String> {
        if (text.isNullOrBlank()) return emptyList()

        val phoneNumbers = mutableSetOf<String>()
        val matchers = phonePatterns.map { it.matcher(text) }

        for (matcher in matchers) {
            while (matcher.find()) {
                val number = matcher.group()
                if (isValidPhoneNumber(number)) {
                    phoneNumbers.add(normalizePhoneNumber(number))
                }
            }
        }

        return phoneNumbers.toList()
    }

    private fun isValidPhoneNumber(number: String): Boolean {
        val digits = number.replace(Regex("[^0-9]"), "")
        return digits.length in 7..15
    }

    private fun normalizePhoneNumber(number: String): String {
        return number.replace(Regex("[^0-9+]"), "")
            .replace(Regex("^0+(?!$)"), "")
    }

    fun formatPhoneNumber(number: String): String {
        val digits = number.replace(Regex("[^0-9]"), "")

        return when {
            digits.length == 10 && digits.startsWith("1") -> {
                "+1 (${digits.substring(1, 4)}) ${digits.substring(4, 7)}-${digits.substring(7)}"
            }
            digits.length == 10 -> {
                "(${digits.substring(0, 3)}) ${digits.substring(3, 6)}-${digits.substring(6)}"
            }
            digits.length == 11 && digits.startsWith("1") -> {
                "+1 (${digits.substring(1, 4)}) ${digits.substring(4, 7)}-${digits.substring(7)}"
            }
            digits.startsWith("91") && digits.length == 12 -> {
                "+91 ${digits.substring(2, 7)} ${digits.substring(7)}"
            }
            else -> {
                number
            }
        }
    }
}
