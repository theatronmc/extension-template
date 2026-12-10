package com.example.luckperms.entries.condition

import com.example.luckperms.Flow
import com.example.luckperms.GroupName
import com.example.luckperms.string
import com.apeyron.theatron.extensions.sdk.DescriptorBuilder
import com.apeyron.theatron.extensions.sdk.runtime.EntryRegistrar
import net.luckperms.api.LuckPerms

/**
 * True when the player is in the group, directly or through inheritance. False, rather than a
 * failure, when there is no player, the group name is invalid or LuckPerms has not loaded the player.
 */
object InGroup {
    const val ID = "example:in-group"
    private const val GROUP = "example:in-group.group"

    fun describe(extension: DescriptorBuilder) = extension.entry(ID, "condition", "Player is in group", Flow.id) {
        text("group", "Group", maxLength = GroupName.MAX_LENGTH, required = false)
        consumes(GROUP, "string")
        port("group", "input", "value", "string", context = GROUP, literalField = "group", label = "Group")
        port("result", "output", "condition", "boolean", label = "In the group")
    }

    fun register(entries: EntryRegistrar, luckPerms: () -> LuckPerms) = entries.condition(ID) { context ->
        val player = context.playerId ?: return@condition false
        val group = GroupName.parse(context.string(GROUP)) ?: return@condition false
        val user = luckPerms().userManager.getUser(player) ?: return@condition false
        user.cachedData.permissionData.checkPermission(GroupName.permissionNode(group)).asBoolean()
    }
}
