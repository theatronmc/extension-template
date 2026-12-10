package com.example.luckperms

import java.util.Locale

/**
 * Group names as this example accepts them: trimmed, lower case, letters, digits, `_` and `-`.
 * LuckPerms stores group names in lower case and grants membership as the `group.<name>` node.
 */
object GroupName {
    const val MAX_LENGTH = 36
    private val allowed = Regex("[a-z0-9_-]{1,$MAX_LENGTH}")

    /** The normalized name, or null when [raw] is not a usable group name. */
    fun parse(raw: String): String? = raw.trim().lowercase(Locale.ROOT).takeIf(allowed::matches)

    fun permissionNode(name: String): String = "group.$name"
}
