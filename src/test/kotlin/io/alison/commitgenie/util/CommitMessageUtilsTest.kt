package io.alison.commitgenie.util

import io.alison.commitgenie.model.CommitType
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

/**
 * Tests for the [CommitMessageUtils] utility class.
 * This class contains critical logic for updating commit messages with prefixes.
 */
class CommitMessageUtilsTest {

    /**
     * Test updating an empty commit message.
     */
    @Test
    fun testUpdateCommitMessageWithEmptyText() {
        val commitType = CommitType("feat", "A new feature", "✨")
        val result = CommitMessageUtils.updateCommitMessage("", commitType)
        assertEquals("feat: ", result)
    }

    /**
     * Test updating a null commit message.
     */
    @Test
    fun testUpdateCommitMessageWithNullText() {
        val commitType = CommitType("feat", "A new feature", "✨")
        val result = CommitMessageUtils.updateCommitMessage(null, commitType)
        assertEquals("feat: ", result)
    }

    /**
     * Test updating a blank commit message (whitespace only).
     */
    @Test
    fun testUpdateCommitMessageWithBlankText() {
        val commitType = CommitType("feat", "A new feature", "✨")
        val result = CommitMessageUtils.updateCommitMessage("   ", commitType)
        assertEquals("feat: ", result)
    }

    /**
     * Test updating a commit message with existing text but no prefix.
     */
    @Test
    fun testUpdateCommitMessageWithExistingTextNoPrefix() {
        val commitType = CommitType("feat", "A new feature", "✨")
        val result = CommitMessageUtils.updateCommitMessage("Add new functionality", commitType)
        assertEquals("feat: Add new functionality", result)
    }

    /**
     * Test updating a commit message with existing prefix (same type).
     */
    @Test
    fun testUpdateCommitMessageWithSamePrefix() {
        val commitType = CommitType("feat", "A new feature", "✨")
        val result = CommitMessageUtils.updateCommitMessage("feat: Add new functionality", commitType)
        assertEquals("feat: Add new functionality", result)
    }

    /**
     * Test updating a commit message with different existing prefix.
     */
    @Test
    fun testUpdateCommitMessageWithDifferentPrefix() {
        val commitType = CommitType("feat", "A new feature", "✨")
        val result = CommitMessageUtils.updateCommitMessage("fix: Add new functionality", commitType)
        assertEquals("feat: Add new functionality", result)
    }

    /**
     * Test updating a commit message with multiple prefixes (should only replace the first).
     */
    @Test
    fun testUpdateCommitMessageWithMultiplePrefixes() {
        val commitType = CommitType("feat", "A new feature", "✨")
        val result = CommitMessageUtils.updateCommitMessage("fix: Update docs: for new feature", commitType)
        assertEquals("feat: Update docs: for new feature", result)
    }

    /**
     * Test updating with different commit types.
     */
    @Test
    fun testUpdateCommitMessageWithDifferentCommitTypes() {
        // Test with fix type
        val fixType = CommitType("fix", "A bug fix", "🐛")
        val fixResult = CommitMessageUtils.updateCommitMessage("Resolve issue", fixType)
        assertEquals("fix: Resolve issue", fixResult)

        // Test with docs type
        val docsType = CommitType("docs", "Documentation changes", "📚")
        val docsResult = CommitMessageUtils.updateCommitMessage("Update README", docsType)
        assertEquals("docs: Update README", docsResult)

        // Test with chore type
        val choreType = CommitType("chore", "Maintenance tasks", "🔧")
        val choreResult = CommitMessageUtils.updateCommitMessage("Update dependencies", choreType)
        assertEquals("chore: Update dependencies", choreResult)
    }

    /**
     * Test updating a commit message with text that looks like a prefix but isn't at the start.
     */
    @Test
    fun testUpdateCommitMessageWithPrefixLikeTextInMiddle() {
        val commitType = CommitType("feat", "A new feature", "✨")
        val result = CommitMessageUtils.updateCommitMessage("Update fix: method implementation", commitType)
        assertEquals("feat: Update fix: method implementation", result)
    }

    /**
     * Test updating a commit message with uppercase prefix (should not match).
     */
    @Test
    fun testUpdateCommitMessageWithUppercasePrefix() {
        val commitType = CommitType("feat", "A new feature", "✨")
        val result = CommitMessageUtils.updateCommitMessage("FIX: Add new functionality", commitType)
        assertEquals("feat: FIX: Add new functionality", result)
    }

    /**
     * Test updating a commit message with prefix without space (should not match).
     */
    @Test
    fun testUpdateCommitMessageWithPrefixWithoutSpace() {
        val commitType = CommitType("feat", "A new feature", "✨")
        val result = CommitMessageUtils.updateCommitMessage("fix:Add new functionality", commitType)
        assertEquals("feat: fix:Add new functionality", result)
    }

    /**
     * Test updating with commit type that has no emoji.
     */
    @Test
    fun testUpdateCommitMessageWithCommitTypeNoEmoji() {
        val commitType = CommitType("custom", "Custom type")
        val result = CommitMessageUtils.updateCommitMessage("Some message", commitType)
        assertEquals("custom: Some message", result)
    }

    /**
     * Test edge case with very long commit message.
     */
    @Test
    fun testUpdateCommitMessageWithLongText() {
        val commitType = CommitType("feat", "A new feature", "✨")
        val longMessage = "This is a very long commit message that contains multiple sentences and should be handled correctly by the utility function without any issues."
        val result = CommitMessageUtils.updateCommitMessage(longMessage, commitType)
        assertEquals("feat: $longMessage", result)
    }

    /**
     * Test with commit message containing newlines.
     */
    @Test
    fun testUpdateCommitMessageWithNewlines() {
        val commitType = CommitType("feat", "A new feature", "✨")
        val messageWithNewlines = "Add new feature\n\nThis feature includes:\n- Item 1\n- Item 2"
        val result = CommitMessageUtils.updateCommitMessage(messageWithNewlines, commitType)
        assertEquals("feat: $messageWithNewlines", result)
    }

    /**
     * Test with commit message that has existing prefix with newlines.
     */
    @Test
    fun testUpdateCommitMessageWithExistingPrefixAndNewlines() {
        val commitType = CommitType("feat", "A new feature", "✨")
        val messageWithNewlines = "fix: Add new feature\n\nThis feature includes:\n- Item 1\n- Item 2"
        val result = CommitMessageUtils.updateCommitMessage(messageWithNewlines, commitType)
        val expected = "feat: Add new feature\n\nThis feature includes:\n- Item 1\n- Item 2"
        assertEquals(expected, result)
    }
}