package io.alison.commitgenie.model

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

/**
 * Tests for the [CommitType] class.
 */
class CommitTypeTest {

    /**
     * Test that the formattedPrefix method returns the prefix with a colon and space.
     */
    @Test
    fun testFormattedPrefix() {
        val commitType = CommitType("feat", "A new feature")
        assertEquals("feat: ", commitType.formattedPrefix())
    }

    /**
     * Test that the STANDARD_TYPES list contains the expected types.
     */
    @Test
    fun testStandardTypes() {
        val standardTypes = CommitType.STANDARD_TYPES

        // Check that the list contains the expected number of types
        assertEquals(11, standardTypes.size)

        // Check that the list contains the expected types
        assertTrue(standardTypes.any { it.prefix == "feat" })
        assertTrue(standardTypes.any { it.prefix == "fix" })
        assertTrue(standardTypes.any { it.prefix == "docs" })
        assertTrue(standardTypes.any { it.prefix == "style" })
        assertTrue(standardTypes.any { it.prefix == "refactor" })
        assertTrue(standardTypes.any { it.prefix == "perf" })
        assertTrue(standardTypes.any { it.prefix == "test" })
        assertTrue(standardTypes.any { it.prefix == "build" })
        assertTrue(standardTypes.any { it.prefix == "ci" })
        assertTrue(standardTypes.any { it.prefix == "chore" })
        assertTrue(standardTypes.any { it.prefix == "revert" })

        // Check that the types have the expected descriptions and emojis
        val featType = standardTypes.find { it.prefix == "feat" }
        assertNotNull(featType)
        assertEquals("A new feature", featType?.description)
        assertEquals("✨", featType?.emoji)

        val fixType = standardTypes.find { it.prefix == "fix" }
        assertNotNull(fixType)
        assertEquals("A bug fix", fixType?.description)
        assertEquals("🐛", fixType?.emoji)
    }

    /**
     * Test that the CommitType constructor correctly handles null emoji.
     */
    @Test
    fun testConstructorWithNullEmoji() {
        val commitType = CommitType("custom", "A custom type")
        assertEquals("custom", commitType.prefix)
        assertEquals("A custom type", commitType.description)
        assertNull(commitType.emoji)
    }
}
