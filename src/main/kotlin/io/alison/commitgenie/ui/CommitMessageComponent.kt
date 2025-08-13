package io.alison.commitgenie.ui

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.ComboBox
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBPanel
import com.intellij.util.ui.JBUI
import io.alison.commitgenie.model.CommitType
import io.alison.commitgenie.service.CommitTypeService
import java.awt.BorderLayout
import java.awt.event.ItemEvent
import javax.swing.DefaultComboBoxModel
import javax.swing.JComponent

/**
 * UI component that displays a dropdown of conventional commit types.
 * This component is designed to be added to the commit dialog.
 */
class CommitMessageComponent(private val project: Project) {
    private var commitTypeService: CommitTypeService? = null
    private val commitTypeComboBox = ComboBox<CommitType>()
    private val panel = JBPanel<JBPanel<*>>(BorderLayout())
    
    // Callback to be set by the commit message handler
    var onCommitTypeSelected: ((CommitType) -> Unit)? = null
    
    init {
        setupUI()
    }
    
    /**
     * Sets up the UI components.
     */
    private fun setupUI() {
        // Create and configure the label
        val label = JBLabel("Commit Type:")
        label.border = JBUI.Borders.empty(0, 0, 0, 5)
        
        // Configure the combo box with fallback commit types
        // Use standard types directly to avoid early service access
        val commitTypes = CommitType.STANDARD_TYPES
        commitTypeComboBox.model = DefaultComboBoxModel(commitTypes.toTypedArray())
        commitTypeComboBox.renderer = CommitTypeListCellRenderer()
        
        // Add item listener to handle selection
        commitTypeComboBox.addItemListener { event ->
            if (event.stateChange == ItemEvent.SELECTED) {
                val selectedType = event.item as? CommitType
                selectedType?.let { onCommitTypeSelected?.invoke(it) }
            }
        }
        
        // Add components to the panel
        panel.add(label, BorderLayout.WEST)
        panel.add(commitTypeComboBox, BorderLayout.CENTER)
        panel.border = JBUI.Borders.empty(5)
        
        // Initialize service safely after UI is set up
        initializeServiceSafely()
    }
    
    /**
     * Safely initializes the commit type service when the platform is ready.
     */
    private fun initializeServiceSafely() {
        try {
            val application = ApplicationManager.getApplication()
            if (application != null) {
                application.invokeLater {
                    try {
                        commitTypeService = CommitTypeService.getInstance(project)
                        // Optionally refresh the combo box with service data if needed
                        // For now, we use the standard types directly which is sufficient
                    } catch (e: Exception) {
                        // Service initialization failed, continue with standard types
                        // This ensures the component still works even if service access fails
                    }
                }
            }
            // If ApplicationManager is not available (e.g., in tests), just continue
            // The component will work with the standard types
        } catch (e: Exception) {
            // ApplicationManager access failed, continue with standard types
            // This ensures the component still works in test environments
        }
    }
    
    /**
     * Returns the root component of this UI.
     */
    fun getComponent(): JComponent = panel
}