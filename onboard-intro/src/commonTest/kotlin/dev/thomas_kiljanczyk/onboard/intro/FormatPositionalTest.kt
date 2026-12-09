package dev.thomas_kiljanczyk.onboard.intro

import kotlin.test.Test
import kotlin.test.assertEquals

class FormatPositionalTest {

    @Test
    fun fillsPlaceholdersInOrder() {
        assertEquals("2 of 5", "%1${'$'}d of %2${'$'}d".formatPositional(2, 5))
    }

    @Test
    fun honoursReorderedPlaceholders() {
        assertEquals("5 / 2", "%2${'$'}d / %1${'$'}d".formatPositional(2, 5))
    }

    @Test
    fun leavesStringsWithoutPlaceholdersUnchanged() {
        assertEquals("Welcome", "Welcome".formatPositional(2, 5))
    }
}
