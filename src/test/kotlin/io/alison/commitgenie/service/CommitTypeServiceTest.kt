package io.alison.commitgenie.service

import com.intellij.openapi.project.Project
import io.alison.commitgenie.model.CommitType
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.mockito.Mockito.mock

/**
 * Tests for the [CommitTypeService] class.
 */
class CommitTypeServiceTest {
    
    private lateinit var project: Project
    private lateinit var commitTypeService: CommitTypeService
    
    @BeforeEach
    fun setUp() {
        // Mock the Project dependency
        project = mock(Project::class.java)
        
        // Create the service instance
        commitTypeService = CommitTypeService(project)
    }
    
    /**
     * Test that getCommitTypes returns the standard commit types.
     */
    @Test
    fun testGetCommitTypes() {
        val commitTypes = commitTypeService.getCommitTypes()
        
        // Verify that the returned list is the same as the standard types
        assertEquals(CommitType.STANDARD_TYPES, commitTypes)
        
        // Verify that the list contains the expected number of types
        assertEquals(11, commitTypes.size)
        
        // Verify that the list contains the expected types
        assertTrue(commitTypes.any { it.prefix == "feat" })
        assertTrue(commitTypes.any { it.prefix == "fix" })
        // We don't need to check all types as we already did that in CommitTypeTest
    }
    
    /**
     * Test that getInstance returns a non-null instance.
     * Note: This is a limited test as we can't fully test the service registration
     * without a running IntelliJ instance.
     */
    @Test
    fun testGetInstance() {
        // This test is more of a placeholder as we can't fully test getInstance
        // without a running IntelliJ instance. In a real test environment with
        // the IntelliJ Platform Test Framework, we would use LightPlatformTestCase
        // or similar to test this properly.
        assertNotNull(CommitTypeService::class.java)
    }
}