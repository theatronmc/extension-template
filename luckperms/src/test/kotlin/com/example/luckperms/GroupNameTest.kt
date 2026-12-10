package com.example.luckperms

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class GroupNameTest {
    @Test
    fun `normalizes case and surrounding spaces`() {
        assertEquals("vip", GroupName.parse("  VIP "))
        assertEquals("quest_helper-2", GroupName.parse("Quest_Helper-2"))
    }

    @Test
    fun `refuses empty, dotted, spaced and overlong names`() {
        assertNull(GroupName.parse(""))
        assertNull(GroupName.parse("two words"))
        assertNull(GroupName.parse("group.vip"))
        assertNull(GroupName.parse("a".repeat(GroupName.MAX_LENGTH + 1)))
    }

    @Test
    fun `membership is the group permission node`() {
        assertEquals("group.vip", GroupName.permissionNode("vip"))
    }
}
