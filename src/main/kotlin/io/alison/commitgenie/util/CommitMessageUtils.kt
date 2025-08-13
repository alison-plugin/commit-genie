package io.alison.commitgenie.util

import io.alison.commitgenie.model.CommitType

/**
 * Utility class for handling commit message operations.
 * This class provides common functionality used across multiple components of the plugin.
 */
object CommitMessageUtils {
    
    /**
     * Updates a commit message with a commit type prefix.
     * If the message is empty, it just uses the formatted prefix.
     * If there's already text, it replaces any existing prefix or adds the new one.
     *
     * @param currentText The current commit message text
     * @param commitType The commit type to use for the prefix
     * @return The updated commit message text
     */
    fun updateCommitMessage(currentText: String?, commitType: CommitType): String {
        val text = currentText ?: ""
        
        return if (text.isBlank()) {
            // If the commit message is empty, just use the formatted prefix
            commitType.formattedPrefix()
        } else {
            // If there's already text, replace any existing prefix or add the new one
            val existingPrefixPattern = "^[a-z]+: ".toRegex()
            if (existingPrefixPattern.containsMatchIn(text)) {
                // Replace the existing prefix
                existingPrefixPattern.replaceFirst(text, commitType.formattedPrefix())
            } else {
                // Add the prefix at the beginning
                commitType.formattedPrefix() + text
            }
        }
    }
}