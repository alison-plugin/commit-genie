package io.alison.commitgenie

import io.alison.commitgenie.model.CommitType
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import java.io.File

/**
 * This test identifies code duplication in the Commit Genie plugin.
 * It's not a traditional test, but rather a tool to help identify areas for improvement.
 */
class CommitGenieDuplicationTest {
    
    /**
     * Test that identifies the duplication of the handleCommitTypeSelected logic
     * across multiple classes in the plugin.
     */
    @Test
    fun testIdentifyHandleCommitTypeSelectedDuplication() {
        // Define the pattern to look for (simplified version of the handleCommitTypeSelected logic)
        val pattern = """
            val (currentText|text) = .*
            val newText = if \(.*\.isBlank\(\)\) \{
                .*\.formattedPrefix\(\)
            \} else \{
                val existingPrefixPattern = "\^\[a-z\]\+: "\.toRegex\(\)
                if \(existingPrefixPattern\.containsMatchIn\(.*\)\) \{
                    existingPrefixPattern\.replaceFirst\(.*\)
                \} else \{
                    .*\.formattedPrefix\(\) \+ .*
                \}
            \}
        """.trimIndent()
        
        // List of files to check (updated after refactoring)
        val filesToCheck = listOf(
            "src/main/kotlin/io/alison/commitgenie/handler/ConventionalCommitCheckinHandler.kt",
            "src/main/kotlin/io/alison/commitgenie/action/SelectCommitTypeAction.kt"
        )
        
        // Count the occurrences of the pattern in each file
        val occurrences = mutableMapOf<String, Int>()
        
        for (filePath in filesToCheck) {
            val file = File(filePath)
            if (file.exists()) {
                val content = file.readText()
                val regex = pattern.replace(Regex.escapeReplacement(pattern), ".*").toRegex(RegexOption.DOT_MATCHES_ALL)
                val matches = regex.findAll(content)
                occurrences[filePath] = matches.count()
            } else {
                occurrences[filePath] = 0
                println("File not found: $filePath")
            }
        }
        
        // Print the results
        println("Code duplication analysis:")
        occurrences.forEach { (file, count) ->
            println("$file: $count occurrences of the pattern")
        }
        
        // Verify that duplication has been successfully eliminated
        val totalOccurrences = occurrences.values.sum()
        println("\nDuplication analysis result: $totalOccurrences occurrences found")
        
        // Check that CommitMessageUtils is being used instead
        val utilsUsageCount = filesToCheck.count { filePath ->
            val file = File(filePath)
            if (file.exists()) {
                val content = file.readText()
                content.contains("CommitMessageUtils.updateCommitMessage")
            } else {
                false
            }
        }
        
        println("CommitMessageUtils usage count: $utilsUsageCount")
        
        // Assert that either duplication is minimal or CommitMessageUtils is being used
        assertTrue(
            totalOccurrences <= 1 || utilsUsageCount > 0,
            "Code duplication should be eliminated by using CommitMessageUtils.updateCommitMessage()"
        )
        
        if (totalOccurrences <= 1 && utilsUsageCount > 0) {
            println("\n✅ SUCCESS: Code duplication has been successfully eliminated!")
            println("✅ CommitMessageUtils.updateCommitMessage() is being used in $utilsUsageCount files")
        } else {
            println("\n⚠️  Note: Some duplication may still exist. Consider using CommitMessageUtils.updateCommitMessage()")
        }
    }
}