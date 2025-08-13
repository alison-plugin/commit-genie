package io.alison.commitgenie.ui

import io.alison.commitgenie.model.CommitType
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.mockito.Mockito.mock
import javax.swing.JList

/**
 * Tests for the [CommitTypeListCellRenderer] class.
 */
class CommitTypeListCellRendererTest {
    
    private lateinit var renderer: CommitTypeListCellRenderer
    private lateinit var list: JList<*>
    
    @BeforeEach
    fun setUp() {
        renderer = CommitTypeListCellRenderer()
        list = mock(JList::class.java)
    }
    
    /**
     * Test that the renderer correctly formats a commit type with an emoji.
     */
    @Test
    fun testRenderCommitTypeWithEmoji() {
        val commitType = CommitType("feat", "A new feature", "✨")
        
        val component = renderer.getListCellRendererComponent(
            list, commitType, 0, false, false
        )
        
        // Verify that the component is the renderer itself
        assertSame(renderer, component)
        
        // Verify that the text is correctly formatted
        assertEquals("✨ feat - A new feature", renderer.text)
        
        // Verify that the tooltip is correctly set
        assertEquals("Select to insert 'feat: ' at the beginning of your commit message", renderer.toolTipText)
    }
    
    /**
     * Test that the renderer correctly formats a commit type without an emoji.
     */
    @Test
    fun testRenderCommitTypeWithoutEmoji() {
        val commitType = CommitType("custom", "A custom type")
        
        val component = renderer.getListCellRendererComponent(
            list, commitType, 0, false, false
        )
        
        // Verify that the component is the renderer itself
        assertSame(renderer, component)
        
        // Verify that the text is correctly formatted (no emoji)
        assertEquals("custom - A custom type", renderer.text)
        
        // Verify that the tooltip is correctly set
        assertEquals("Select to insert 'custom: ' at the beginning of your commit message", renderer.toolTipText)
    }
    
    /**
     * Test that the renderer handles non-CommitType values gracefully.
     */
    @Test
    fun testRenderNonCommitType() {
        val nonCommitType = "Not a commit type"
        
        val component = renderer.getListCellRendererComponent(
            list, nonCommitType, 0, false, false
        )
        
        // Verify that the component is the renderer itself
        assertSame(renderer, component)
        
        // The renderer should delegate to the superclass for non-CommitType values,
        // which would set the text to the toString() of the value
        assertEquals("Not a commit type", renderer.text)
        
        // The tooltip should not be set for non-CommitType values
        assertNull(renderer.toolTipText)
    }
}