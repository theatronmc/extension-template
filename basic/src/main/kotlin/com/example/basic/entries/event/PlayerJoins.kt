package com.example.basic.entries.event

import com.example.basic.Flow
import com.apeyron.theatron.extensions.sdk.DescriptorBuilder
import com.apeyron.theatron.extensions.sdk.runtime.EntryRegistrar
import com.apeyron.theatron.extensions.sdk.runtime.EntryValue
import com.apeyron.theatron.extensions.sdk.runtime.EventOccurrence

/** Starts a flow when a player joins and hands the player's name to the next nodes as a string. */
object PlayerJoins {
    const val ID = "example:player-joins"
    const val PLAYER_NAME = "example:player_name"

    fun describe(extension: DescriptorBuilder) = extension.entry(ID, "event", "Player joins (example)", Flow.id) {
        produces(PLAYER_NAME, "string")
        port("out", "output", label = "When a player joins")
        port("name", "output", "value", "string", context = PLAYER_NAME, label = "Player name")
    }

    fun register(entries: EntryRegistrar) = entries.event(ID) { context, emit ->
        context.contracts.require(Flow).onJoin { player, name ->
            emit(EventOccurrence(player, "out", mapOf(PLAYER_NAME to EntryValue.StringValue(name))))
        }
    }
}
