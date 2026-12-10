package com.example.basic.entries.action

import com.example.basic.Flow
import com.example.basic.entries.event.PlayerJoins
import com.example.basic.string
import com.apeyron.theatron.extensions.sdk.DescriptorBuilder
import com.apeyron.theatron.extensions.sdk.runtime.EntryRegistrar
import com.apeyron.theatron.extensions.sdk.runtime.ExecutionOutcome

/**
 * Sends the player a greeting. The greeting is typed in the node or connected from another string
 * output; the player name comes from a connected string output such as [PlayerJoins]' name.
 */
object GreetPlayer {
    const val ID = "example:greet-player"
    private const val GREETING = "example:greeting"

    fun describe(extension: DescriptorBuilder) = extension.entry(ID, "action", "Greet the player", Flow.id) {
        text("greeting", "Greeting", maxLength = Greeting.MAX_LENGTH, default = "Welcome, {player}!", required = false)
        enumChoice(
            key = "style",
            label = "Style",
            choices = Greeting.Style.entries.associateTo(linkedMapOf()) { it.id to it.label },
            default = Greeting.Style.PLAIN.id,
        )
        consumes(GREETING, "string")
        consumes(PlayerJoins.PLAYER_NAME, "string")
        port("in", "input", label = "Greet")
        port("greeting", "input", "value", "string", context = GREETING, literalField = "greeting", label = "Greeting")
        port("name", "input", "value", "string", context = PlayerJoins.PLAYER_NAME, label = "Player name")
        port("out", "output", label = "Greeted")
    }

    fun register(entries: EntryRegistrar) = entries.action(ID) { context ->
        val player = context.playerId ?: return@action ExecutionOutcome.Failed("example.no-player", "There is no player to greet")
        val message = Greeting.render(
            template = context.string(GREETING),
            playerName = context.string(PlayerJoins.PLAYER_NAME),
            style = Greeting.Style.fromId(context.configuration()["style"].asString),
        )
        context.contracts.require(Flow).message(player, message)
        ExecutionOutcome.Completed("out")
    }
}
