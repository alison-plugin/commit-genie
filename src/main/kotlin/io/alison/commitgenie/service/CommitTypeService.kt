package io.alison.commitgenie.service

import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import io.alison.commitgenie.model.CommitType

/**
 * Service for managing conventional commit types.
 * This service provides access to the available commit types and handles any customization.
 */
@Service(Service.Level.PROJECT)
class CommitTypeService(private val project: Project) {

    /**
     * Returns the list of available commit types.
     * Currently returns the standard types, but could be extended to include custom types.
     */
    fun getCommitTypes(): List<CommitType> = CommitType.STANDARD_TYPES

    companion object {
        /**
         * Gets the CommitTypeService instance for the given project.
         */
        fun getInstance(project: Project): CommitTypeService = project.service()
    }
}