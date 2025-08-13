package io.alison.commitgenie

import io.alison.commitgenie.model.CommitType
import io.alison.commitgenie.util.CommitMessageUtils

/**
 * A simple utility class to verify that the plugin's core functionality works correctly.
 * This class can be run directly without using the Gradle test infrastructure.
 */
object PluginVerifier {
    
    /**
     * Main method to run the verifier.
     */
    @JvmStatic
    fun main(args: Array<String>) {
        println("Starting Commit Genie Plugin Verifier...")
        
        // Verify the CommitType model
        verifyCommitTypeModel()
        
        // Verify the CommitMessageUtils
        verifyCommitMessageUtils()
        
        println("All verifications passed!")
    }
    
    /**
     * Verify that the CommitType model works as expected.
     */
    private fun verifyCommitTypeModel() {
        println("Verifying CommitType model...")
        
        // Create a commit type
        val commitType = CommitType("feat", "A new feature", "✨")
        
        // Verify the properties
        assert(commitType.prefix == "feat") { "Expected prefix to be 'feat', but was '${commitType.prefix}'" }
        assert(commitType.description == "A new feature") { "Expected description to be 'A new feature', but was '${commitType.description}'" }
        assert(commitType.emoji == "✨") { "Expected emoji to be '✨', but was '${commitType.emoji}'" }
        
        // Verify the formatted prefix
        assert(commitType.formattedPrefix() == "feat: ") { "Expected formatted prefix to be 'feat: ', but was '${commitType.formattedPrefix()}'" }
        
        // Get the standard commit types
        val standardTypes = CommitType.STANDARD_TYPES
        
        // Verify that there are commit types defined
        assert(standardTypes.isNotEmpty()) { "Expected standard commit types to be non-empty" }
        
        // Verify that the "feat" type is included
        val featType = standardTypes.find { it.prefix == "feat" }
        assert(featType != null) { "Expected to find 'feat' commit type in standard types" }
        assert(featType?.description == "A new feature") { "Expected 'feat' description to be 'A new feature', but was '${featType?.description}'" }
        
        println("CommitType model verification passed!")
    }
    
    /**
     * Verify that the CommitMessageUtils works as expected.
     */
    private fun verifyCommitMessageUtils() {
        println("Verifying CommitMessageUtils...")
        
        // Create a commit type
        val commitType = CommitType("feat", "A new feature", "✨")
        
        // Test with empty message
        val emptyResult = CommitMessageUtils.updateCommitMessage("", commitType)
        assert(emptyResult == "feat: ") { "Expected empty message to become 'feat: ', but was '$emptyResult'" }
        
        // Test with existing message without prefix
        val noPrefix = CommitMessageUtils.updateCommitMessage("Add new feature", commitType)
        assert(noPrefix == "feat: Add new feature") { "Expected message to become 'feat: Add new feature', but was '$noPrefix'" }
        
        // Test with existing message with different prefix
        val withPrefix = CommitMessageUtils.updateCommitMessage("fix: Fix bug", commitType)
        assert(withPrefix == "feat: Fix bug") { "Expected message to become 'feat: Fix bug', but was '$withPrefix'" }
        
        println("CommitMessageUtils verification passed!")
    }
}