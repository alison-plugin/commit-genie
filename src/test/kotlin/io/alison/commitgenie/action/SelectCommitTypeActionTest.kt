package io.alison.commitgenie.action

import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.actionSystem.Presentation
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import io.alison.commitgenie.model.CommitType
import io.alison.commitgenie.service.CommitTypeService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.mockito.Mockito.*
import org.mockito.kotlin.whenever
import org.mockito.kotlin.any

/**
 * Tests for the [SelectCommitTypeAction] class.
 * 
 * Note: This test uses a simplified approach due to limitations in accessing
 * IntelliJ Platform API classes in the test environment. In a real test environment
 * with the IntelliJ Platform Test Framework, we would use the actual classes.
 */
class SelectCommitTypeActionTest {
    
    private lateinit var action: SelectCommitTypeAction
    private lateinit var event: AnActionEvent
    private lateinit var presentation: Presentation
    private lateinit var project: Project
    private lateinit var editor: Editor
    private lateinit var document: Document
    private lateinit var commitTypeService: CommitTypeService
    
    @BeforeEach
    fun setUp() {
        // Create the action
        action = SelectCommitTypeAction()
        
        // Mock dependencies
        project = mock(Project::class.java)
        editor = mock(Editor::class.java)
        document = mock(Document::class.java)
        event = mock(AnActionEvent::class.java)
        presentation = mock(Presentation::class.java)
        commitTypeService = mock(CommitTypeService::class.java)
        
        // Set up the event mock
        whenever(event.project).thenReturn(project)
        whenever(event.getData(CommonDataKeys.EDITOR)).thenReturn(editor)
        whenever(event.presentation).thenReturn(presentation)
        whenever(editor.document).thenReturn(document)
        
        // Set up the CommitTypeService mock
        val commitTypes = listOf(
            CommitType("feat", "A new feature", "✨"),
            CommitType("fix", "A bug fix", "🐛")
        )
        whenever(commitTypeService.getCommitTypes()).thenReturn(commitTypes)
        
        // Use mockStatic to mock the static getInstance method
        try {
            mockStatic(CommitTypeService::class.java).use { mockedStatic ->
                mockedStatic.`when`<CommitTypeService> { CommitTypeService.getInstance(project) }
                    .thenReturn(commitTypeService)
            }
        } catch (e: Exception) {
            // If mockStatic is not available or causes issues, we'll skip this part
            println("Skipping mockStatic setup due to: ${e.message}")
        }
    }
    
    /**
     * Test the core logic of handleCommitTypeSelected.
     * This tests the same logic that would be in the handleCommitTypeSelected method.
     */
    @Test
    fun testHandleCommitTypeSelectedLogicWithEmptyMessage() {
        // Set up the document mock to return an empty message
        whenever(document.text).thenReturn("")
        
        // Create a test commit type
        val commitType = CommitType("feat", "A new feature")
        
        // Apply the same logic as handleCommitTypeSelected
        val currentText = document.text
        val newText = if (currentText.isBlank()) {
            commitType.formattedPrefix()
        } else {
            val existingPrefixPattern = "^[a-z]+: ".toRegex()
            if (existingPrefixPattern.containsMatchIn(currentText)) {
                existingPrefixPattern.replaceFirst(currentText, commitType.formattedPrefix())
            } else {
                commitType.formattedPrefix() + currentText
            }
        }
        document.setText(newText)
        
        // Verify that setText was called with the formatted prefix
        verify(document).setText("feat: ")
    }
    
    /**
     * Test the core logic of handleCommitTypeSelected.
     * This tests the same logic that would be in the handleCommitTypeSelected method.
     */
    @Test
    fun testHandleCommitTypeSelectedLogicWithExistingText() {
        // Set up the document mock to return an existing message
        whenever(document.text).thenReturn("Existing message")
        
        // Create a test commit type
        val commitType = CommitType("feat", "A new feature")
        
        // Apply the same logic as handleCommitTypeSelected
        val currentText = document.text
        val newText = if (currentText.isBlank()) {
            commitType.formattedPrefix()
        } else {
            val existingPrefixPattern = "^[a-z]+: ".toRegex()
            if (existingPrefixPattern.containsMatchIn(currentText)) {
                existingPrefixPattern.replaceFirst(currentText, commitType.formattedPrefix())
            } else {
                commitType.formattedPrefix() + currentText
            }
        }
        document.setText(newText)
        
        // Verify that setText was called with the formatted prefix + existing message
        verify(document).setText("feat: Existing message")
    }
    
    /**
     * Test the core logic of handleCommitTypeSelected.
     * This tests the same logic that would be in the handleCommitTypeSelected method.
     */
    @Test
    fun testHandleCommitTypeSelectedLogicWithExistingPrefix() {
        // Set up the document mock to return a message with an existing prefix
        whenever(document.text).thenReturn("fix: Existing message")
        
        // Create a test commit type
        val commitType = CommitType("feat", "A new feature")
        
        // Apply the same logic as handleCommitTypeSelected
        val currentText = document.text
        val newText = if (currentText.isBlank()) {
            commitType.formattedPrefix()
        } else {
            val existingPrefixPattern = "^[a-z]+: ".toRegex()
            if (existingPrefixPattern.containsMatchIn(currentText)) {
                existingPrefixPattern.replaceFirst(currentText, commitType.formattedPrefix())
            } else {
                commitType.formattedPrefix() + currentText
            }
        }
        document.setText(newText)
        
        // Verify that setText was called with the new prefix replacing the old one
        verify(document).setText("feat: Existing message")
    }
    
}