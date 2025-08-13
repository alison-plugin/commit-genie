package io.alison.commitgenie.service

import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.intellij.util.io.HttpRequests
import io.alison.commitgenie.model.CommitType
import io.alison.commitgenie.settings.CommitGenieSettings
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonArray
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * Service for suggesting commit types using Gemini AI API.
 * This service analyzes git diffs and suggests appropriate conventional commit types.
 */
@Service(Service.Level.PROJECT)
class GeminiCommitSuggester(private val project: Project) {

    private val gson = Gson()
    private val apiUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent"
    
    /**
     * Gets the API key from plugin settings first, then falls back to environment variable.
     */
    private fun getApiKey(): String? {
        return try {
            val settings = CommitGenieSettings.getInstance()
            if (settings?.geminiApiKey?.isNotBlank() == true) {
                settings.geminiApiKey
            } else {
                System.getenv("GEMINI_API_KEY")
            }
        } catch (e: Exception) {
            // Fallback to environment variable if settings service is not available (e.g., in tests)
            System.getenv("GEMINI_API_KEY")
        }
    }

    /**
     * Suggests a commit type based on the provided git diff.
     * 
     * @param diff The git diff string to analyze
     * @return The suggested commit type prefix (e.g., "feat", "fix") or null if suggestion fails
     * @throws GeminiApiException if there's an API-related error
     * @throws IOException if there's a network error
     */
    fun suggestCommitType(diff: String): String? {
        if (diff.isBlank()) {
            throw GeminiApiException("Git diff is empty")
        }

        val apiKey = getApiKey()
        if (apiKey.isNullOrBlank()) {
            throw GeminiApiException("Gemini API key is not configured. Please set it in Settings → Tools → Commit Genie or via GEMINI_API_KEY environment variable.")
        }

        val prompt = buildPrompt(diff)
        val requestBody = buildRequestJson(prompt)

        try {
            val response = HttpRequests.post("$apiUrl?key=$apiKey", "application/json")
                .connect { request ->
                    request.write(requestBody)
                    val responseText = request.readString()
                    gson.fromJson(responseText, JsonObject::class.java)
                }

            val suggestedType = extractCommitType(response)
            return validateCommitType(suggestedType)
        } catch (e: SocketTimeoutException) {
            throw GeminiApiException("Request timed out", e)
        } catch (e: IOException) {
            throw GeminiApiException("Network error: ${e.message}", e)
        } catch (e: Exception) {
            throw GeminiApiException("Failed to parse API response: ${e.message}", e)
        }
    }

    private fun buildPrompt(diff: String): String {
        return """
            Based on the following git diff, suggest the most appropriate conventional commit type from this list: 
            feat, fix, docs, chore, refactor, test, style, perf, build, ci, revert. 
            Only respond with the keyword.
            
            Git diff:
            $diff
        """.trimIndent()
    }

    private fun buildRequestJson(prompt: String): String {
        val requestObj = JsonObject().apply {
            val contentsArray = JsonArray().apply {
                val contentObj = JsonObject().apply {
                    val partsArray = JsonArray().apply {
                        val partObj = JsonObject().apply {
                            addProperty("text", prompt)
                        }
                        add(partObj)
                    }
                    add("parts", partsArray)
                }
                add(contentObj)
            }
            add("contents", contentsArray)
        }
        return gson.toJson(requestObj)
    }

    private fun extractCommitType(response: JsonObject): String? {
        return try {
            response.getAsJsonArray("candidates")
                ?.get(0)?.asJsonObject
                ?.getAsJsonObject("content")
                ?.getAsJsonArray("parts")
                ?.get(0)?.asJsonObject
                ?.get("text")?.asString
                ?.trim()
                ?.lowercase()
        } catch (e: Exception) {
            null
        }
    }

    private fun validateCommitType(suggestedType: String?): String? {
        if (suggestedType.isNullOrBlank()) return null
        
        val validTypes = CommitType.STANDARD_TYPES.map { it.prefix.lowercase() }
        return if (validTypes.contains(suggestedType.lowercase())) {
            suggestedType.lowercase()
        } else {
            null
        }
    }

    companion object {
        /**
         * Gets the GeminiCommitSuggester instance for the given project.
         */
        fun getInstance(project: Project): GeminiCommitSuggester = project.service()
    }
}

/**
 * Exception thrown when there's an error with the Gemini API.
 */
class GeminiApiException(message: String, cause: Throwable? = null) : Exception(message, cause)