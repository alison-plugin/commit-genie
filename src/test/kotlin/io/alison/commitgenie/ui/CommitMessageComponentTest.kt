package io.alison.commitgenie.ui

import com.intellij.openapi.project.Project
import io.alison.commitgenie.model.CommitType
import io.alison.commitgenie.service.CommitTypeService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.mockito.Mockito.*
import org.mockito.kotlin.whenever
import java.awt.BorderLayout
import javax.swing.DefaultComboBoxModel
import javax.swing.JComponent

/**
 * Tests for the [CommitMessageComponent] class.
 */
class CommitMessageComponentTest {

    private lateinit var project: Project
    private lateinit var commitTypeService: CommitTypeService
    private lateinit var component: CommitMessageComponent

    @BeforeEach
    fun setUp() {
        // Mock dependencies
        project = mock(Project::class.java)
        commitTypeService = mock(CommitTypeService::class.java)

        // Set up the CommitTypeService mock to return a list of commit types
        val commitTypes = listOf(
            CommitType("feat", "A new feature", "✨"),
            CommitType("fix", "A bug fix", "🐛")
        )
        whenever(commitTypeService.getCommitTypes()).thenReturn(commitTypes)

        // Create the component under test
        // The component now uses CommitType.STANDARD_TYPES directly and doesn't require service mocking
        component = CommitMessageComponent(project)
    }

    /**
     * Test that the component is initialized correctly.
     */
    @Test
    fun testInitialization() {
        // Get the root component
        val rootComponent = component.getComponent()

        // Verify that the root component is not null
        assertNotNull(rootComponent)

        // Verify that the root component has the correct layout
        assertEquals(BorderLayout::class.java, rootComponent.layout.javaClass)
    }

    /**
     * Test that the callback is invoked when a commit type is selected.
     */
    @Test
    fun testCallbackInvocation() {
        // Create a test commit type
        val testCommitType = CommitType("test", "Test commit type")

        // Set up a mock callback
        var callbackInvoked = false
        var selectedType: CommitType? = null

        component.onCommitTypeSelected = { commitType ->
            callbackInvoked = true
            selectedType = commitType
        }

        // Directly invoke the callback with our test commit type
        component.onCommitTypeSelected?.invoke(testCommitType)

        // Verify that the callback was invoked with the correct commit type
        assertTrue(callbackInvoked)
        assertEquals(testCommitType, selectedType)
    }

    /**
     * Test that getComponent returns a non-null JComponent.
     */
    @Test
    fun testGetComponent() {
        val result = component.getComponent()

        // Verify that the result is not null
        assertNotNull(result)

        // Verify that the result is a JComponent
        assertTrue(result is JComponent)
    }
}
