package io.alison.commitgenie.service

import com.intellij.openapi.project.Project
import io.alison.commitgenie.model.CommitType
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.mock

class GeminiCommitSuggesterTest {

    private val mockProject: Project = mock()

    @Test
    fun `should throw exception when diff is empty`() {
        val suggester = GeminiCommitSuggester(mockProject)
        
        val exception = assertThrows<GeminiApiException> {
            suggester.suggestCommitType("")
        }
        
        assertEquals("Git diff is empty", exception.message)
    }

    @Test
    fun `should throw exception when diff is blank`() {
        val suggester = GeminiCommitSuggester(mockProject)
        
        val exception = assertThrows<GeminiApiException> {
            suggester.suggestCommitType("   ")
        }
        
        assertEquals("Git diff is empty", exception.message)
    }

    @Test
    fun `should have all required commit types in standard types`() {
        val standardTypes = CommitType.STANDARD_TYPES.map { it.prefix }
        
        // Verify all required commit types are present
        val requiredTypes = listOf("feat", "fix", "docs", "chore", "refactor", "test", "style", "perf", "build", "ci", "revert")
        
        requiredTypes.forEach { requiredType ->
            assertTrue(standardTypes.contains(requiredType), "Standard types should contain $requiredType")
        }
    }

    @Test
    fun `should have proper commit type structure`() {
        CommitType.STANDARD_TYPES.forEach { commitType ->
            // Each commit type should have a non-empty prefix
            assertTrue(commitType.prefix.isNotBlank(), "Commit type prefix should not be blank")
            
            // Each commit type should have a description
            assertTrue(commitType.description.isNotBlank(), "Commit type description should not be blank")
            
            // Prefix should be lowercase
            assertEquals(commitType.prefix, commitType.prefix.lowercase(), "Commit type prefix should be lowercase")
        }
    }

    @Test
    fun `should format prefix correctly`() {
        val commitType = CommitType("feat", "A new feature")
        assertEquals("feat: ", commitType.formattedPrefix())
        
        val commitType2 = CommitType("fix", "A bug fix")
        assertEquals("fix: ", commitType2.formattedPrefix())
    }

    @Test
    fun `GeminiApiException should be properly constructed`() {
        val message = "Test error message"
        val cause = RuntimeException("Cause")
        
        val exception1 = GeminiApiException(message)
        assertEquals(message, exception1.message)
        
        val exception2 = GeminiApiException(message, cause)
        assertEquals(message, exception2.message)
        assertEquals(cause, exception2.cause)
    }

    @Test
    fun `should throw exception when API key is not set and diff is provided`() {
        // This test will only work if both plugin settings and GEMINI_API_KEY are not set
        // If either is set, the test will fail at the API call stage instead
        val suggester = GeminiCommitSuggester(mockProject)
        
        // If no API key is configured, we should get the API key error
        // If it is set, we might get a network error instead
        val exception = assertThrows<GeminiApiException> {
            suggester.suggestCommitType("some valid diff content")
        }
        
        // The exception message should be either about missing API key or network issues
        assertTrue(
            exception.message?.contains("API key is not configured") == true || 
            exception.message?.contains("Network error") == true ||
            exception.message?.contains("Failed to parse") == true,
            "Exception should be related to API key, network, or parsing: ${exception.message}"
        )
    }
}