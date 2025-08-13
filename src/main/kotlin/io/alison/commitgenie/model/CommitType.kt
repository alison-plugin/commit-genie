package io.alison.commitgenie.model

/**
 * Represents a conventional commit type with its prefix, description, and optional scope.
 *
 * @property prefix The commit type prefix (e.g., "feat", "fix")
 * @property description A human-readable description of the commit type
 * @property emoji Optional emoji to display alongside the commit type
 */
data class CommitType(
    val prefix: String,
    val description: String,
    val emoji: String? = null
) {
    /**
     * Returns the formatted commit type prefix with a colon and space.
     * For example, "feat" becomes "feat: "
     */
    fun formattedPrefix(): String = "$prefix: "

    companion object {
        /**
         * Standard conventional commit types as defined by the Conventional Commits specification.
         * See: https://www.conventionalcommits.org/
         */
        val STANDARD_TYPES = listOf(
            CommitType("feat", "A new feature", "✨"),
            CommitType("fix", "A bug fix", "🐛"),
            CommitType("docs", "Documentation only changes", "📚"),
            CommitType("style", "Changes that do not affect the meaning of the code", "💎"),
            CommitType("refactor", "A code change that neither fixes a bug nor adds a feature", "♻️"),
            CommitType("perf", "A code change that improves performance", "🚀"),
            CommitType("test", "Adding missing tests or correcting existing tests", "🧪"),
            CommitType("build", "Changes that affect the build system or external dependencies", "🔧"),
            CommitType("ci", "Changes to CI configuration files and scripts", "👷"),
            CommitType("chore", "Other changes that don't modify src or test files", "🧹"),
            CommitType("revert", "Reverts a previous commit", "⏪")
        )
    }
}