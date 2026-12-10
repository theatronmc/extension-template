package com.example.basic.entries.action

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.Locale

class GreetingTest {
    @Test
    fun `replaces every placeholder with the player name`() {
        assertEquals("Hi Alex, welcome back Alex", Greeting.render("Hi {player}, welcome back {player}", "Alex", Greeting.Style.PLAIN))
    }

    @Test
    fun `keeps a greeting without placeholder as written`() {
        assertEquals("Good morning", Greeting.render("Good morning", "Alex", Greeting.Style.PLAIN))
    }

    @Test
    fun `shout uppercases independently of the server locale`() {
        val serverLocale = Locale.getDefault()
        Locale.setDefault(Locale.forLanguageTag("tr-TR"))
        try {
            assertEquals("WELCOME, IRIS!", Greeting.render("Welcome, {player}!", "iris", Greeting.Style.SHOUT))
        } finally {
            Locale.setDefault(serverLocale)
        }
    }

    @Test
    fun `reads styles by their stored id`() {
        assertEquals(Greeting.Style.SHOUT, Greeting.Style.fromId("shout"))
        assertThrows<IllegalArgumentException> { Greeting.Style.fromId("SHOUT") }
    }
}
