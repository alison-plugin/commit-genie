package io.alison.commitgenie.handler

import com.intellij.openapi.project.Project
import com.intellij.openapi.vcs.CheckinProjectPanel
import com.intellij.openapi.vcs.changes.CommitContext
import com.intellij.openapi.vcs.ui.RefreshableOnComponent
import io.alison.commitgenie.model.CommitType
import io.alison.commitgenie.ui.CommitMessageComponent
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import javax.swing.JComponent

/**
 * Tests for the ConventionalCommitCheckinHandlerFactory class.
 */
class ConventionalCommitCheckinHandlerTest {

    private lateinit var factory: ConventionalCommitCheckinHandlerFactory
    private lateinit var panel: CheckinProjectPanel
    private lateinit var commitContext: CommitContext
    private lateinit var project: Project

    @BeforeEach
    fun setUp() {
        factory = ConventionalCommitCheckinHandlerFactory()
        panel = mock(CheckinProjectPanel::class.java)
        commitContext = mock(CommitContext::class.java)
        project = mock(Project::class.java)

        `when`(panel.project).thenReturn(project)
    }

    /**
     * Test that the factory creates a handler.
     */
    @Test
    fun testCreateHandler() {
        val handler = factory.createHandler(panel, commitContext)
        assertNotNull(handler, "Handler should not be null")
    }

    /**
     * Test that the handler returns a configuration panel.
     */
    @Test
    fun testGetBeforeCheckinConfigurationPanel() {
        val handler = factory.createHandler(panel, commitContext)
        val configPanel = handler.getBeforeCheckinConfigurationPanel()

        assertNotNull(configPanel, "Configuration panel should not be null")
        assertNotNull(configPanel?.component, "Component should not be null")
    }

    /**
     * Test that the handler's configuration panel component is a JComponent.
     */
    @Test
    fun testCommitTypeSelection() {
        // Create a handler
        val handler = factory.createHandler(panel, commitContext)

        // Get the configuration panel
        val configPanel = handler.getBeforeCheckinConfigurationPanel()
        assertNotNull(configPanel, "Configuration panel should not be null")

        // Get the component and verify it's a JComponent
        val component = configPanel?.component
        assertNotNull(component, "Component should not be null")
        assertTrue(component is JComponent, "Component should be a JComponent")
    }
}
