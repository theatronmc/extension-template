package com.example.luckperms.entries.action

import com.example.luckperms.Flow
import com.example.luckperms.GroupName
import com.example.luckperms.string
import com.apeyron.theatron.extensions.sdk.DescriptorBuilder
import com.apeyron.theatron.extensions.sdk.runtime.EntryRegistrar
import com.apeyron.theatron.extensions.sdk.runtime.ExecutionOutcome
import net.luckperms.api.LuckPerms
import net.luckperms.api.node.types.InheritanceNode

/** Adds the player to an existing LuckPerms group and waits until LuckPerms has saved it. */
object AddToGroup {
    const val ID = "example:add-to-group"
    private const val GROUP = "example:add-to-group.group"

    fun describe(extension: DescriptorBuilder) = extension.entry(ID, "action", "Add player to group", Flow.id) {
        text("group", "Group", maxLength = GroupName.MAX_LENGTH, required = false)
        consumes(GROUP, "string")
        port("in", "input", label = "Add to the group")
        port("group", "input", "value", "string", context = GROUP, literalField = "group", label = "Group")
        port("out", "output", label = "Added")
    }

    fun register(entries: EntryRegistrar, luckPerms: () -> LuckPerms) = entries.action(ID) { context ->
        val player = context.playerId
            ?: return@action ExecutionOutcome.Failed("example.no-player", "There is no player to add to the group")
        val raw = context.string(GROUP)
        val group = GroupName.parse(raw)
            ?: return@action ExecutionOutcome.Failed("example.invalid-group", "'$raw' is not a group name")
        val api = luckPerms()
        if (api.groupManager.getGroup(group) == null) {
            return@action ExecutionOutcome.Failed("example.unknown-group", "LuckPerms has no group '$group'")
        }
        context.awaitCompletion(api.userManager.modifyUser(player) { user ->
            user.data().add(InheritanceNode.builder(group).build())
        })
        ExecutionOutcome.Completed("out")
    }
}
