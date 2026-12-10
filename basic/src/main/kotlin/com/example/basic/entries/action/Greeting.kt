package com.example.basic.entries.action

import java.util.Locale

/** The greeting text, kept free of server types so it can be unit tested. */
object Greeting {
    const val MAX_LENGTH = 256
    const val PLACEHOLDER = "{player}"

    enum class Style(val id: String, val label: String) {
        PLAIN("plain", "Plain"),
        SHOUT("shout", "Shout");

        companion object {
            fun fromId(id: String): Style = entries.firstOrNull { it.id == id }
                ?: throw IllegalArgumentException("Unknown greeting style '$id'")
        }
    }

    fun render(template: String, playerName: String, style: Style): String {
        val text = template.replace(PLACEHOLDER, playerName)
        return when (style) {
            Style.PLAIN -> text
            Style.SHOUT -> text.uppercase(Locale.ROOT)
        }
    }
}
