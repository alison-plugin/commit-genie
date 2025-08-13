package io.alison.commitgenie.handler

import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.DefaultActionGroup
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.event.EditorMouseEvent
import com.intellij.openapi.editor.event.EditorMouseListener
import com.intellij.openapi.project.Project
import com.intellij.openapi.vcs.CheckinProjectPanel
import com.intellij.openapi.vcs.changes.CommitContext
import com.intellij.openapi.vcs.checkin.CheckinHandler
import com.intellij.openapi.vcs.checkin.CheckinHandlerFactory
import com.intellij.openapi.vcs.ui.RefreshableOnComponent
import com.intellij.ui.PopupHandler
import io.alison.commitgenie.ui.CommitMessageComponent
import io.alison.commitgenie.util.CommitMessageUtils
import java.awt.event.MouseEvent
import javax.swing.JComponent
import javax.swing.SwingUtilities

/**
 * Factory for creating conventional commit checkin handlers.
 * This class is registered as an extension in plugin.xml.
 */
class ConventionalCommitCheckinHandlerFactory : CheckinHandlerFactory() {
    private val logger by lazy { Logger.getInstance(ConventionalCommitCheckinHandlerFactory::class.java) }

    /**
     * Creates a checkin handler for the given panel.
     */
    override fun createHandler(panel: CheckinProjectPanel, commitContext: CommitContext): CheckinHandler {
        logger.info("[DEBUG_LOG] ConventionalCommitCheckinHandlerFactory.createHandler() called")
        return ConventionalCommitCheckinHandler(panel)
    }

    /**
     * Handler for integrating with the commit dialog.
     * This class adds the commit type dropdown to the commit dialog and injects context menu actions.
     */
    private class ConventionalCommitCheckinHandler(private val panel: CheckinProjectPanel) : CheckinHandler() {
        private val logger by lazy { Logger.getInstance(ConventionalCommitCheckinHandler::class.java) }
        private val project: Project = panel.project

        init {
            // Set up context menu actions for the commit message editor
            // Only do this if we're not in a test environment
            try {
                if (!ApplicationManager.getApplication().isUnitTestMode) {
                    setupCommitMessageContextMenu()
                }
            } catch (e: Exception) {
                logger.warn("[DEBUG_LOG] Failed to setup context menu in init: ${e.message}")
            }
        }

        /**
         * Called before the checkin dialog is shown.
         * This method is used to add our component to the commit dialog.
         */
        override fun beforeCheckin(): CheckinHandler.ReturnResult {
            // We don't need to do anything here, just let the checkin proceed
            return CheckinHandler.ReturnResult.COMMIT
        }

        /**
         * Sets up context menu actions for the commit message editor.
         */
        private fun setupCommitMessageContextMenu() {
            ApplicationManager.getApplication().invokeLater {
                try {
                    // Find the commit message editor
                    val commitMessageEditor = findCommitMessageEditor()
                    if (commitMessageEditor != null) {
                        addContextMenuToEditor(commitMessageEditor)
                        logger.info("[DEBUG_LOG] Context menu actions added to commit message editor")
                    } else {
                        logger.info("[DEBUG_LOG] Commit message editor not found, will retry later")
                        // Retry after a short delay
                        ApplicationManager.getApplication().invokeLater {
                            val retryEditor = findCommitMessageEditor()
                            if (retryEditor != null) {
                                addContextMenuToEditor(retryEditor)
                                logger.info("[DEBUG_LOG] Context menu actions added to commit message editor (retry)")
                            }
                        }
                    }
                } catch (e: Exception) {
                    logger.warn("[DEBUG_LOG] Failed to setup commit message context menu: ${e.message}", e)
                }
            }
        }

        /**
         * Finds the commit message editor in the commit dialog.
         */
        private fun findCommitMessageEditor(): Editor? {
            return try {
                // Look for editor components in the panel hierarchy
                findEditorInComponent(panel as JComponent)
            } catch (e: Exception) {
                logger.warn("[DEBUG_LOG] Error finding commit message editor: ${e.message}")
                null
            }
        }

        /**
         * Recursively searches for an Editor component in the given JComponent hierarchy.
         */
        private fun findEditorInComponent(component: JComponent): Editor? {
            // Check if this component has an editor
            val editor = component.getClientProperty("editor") as? Editor
            if (editor != null) {
                return editor
            }

            // Recursively search child components
            for (child in component.components) {
                if (child is JComponent) {
                    val childEditor = findEditorInComponent(child)
                    if (childEditor != null) {
                        return childEditor
                    }
                }
            }
            return null
        }

        /**
         * Adds context menu actions to the given editor.
         */
        private fun addContextMenuToEditor(editor: Editor) {
            val actionManager = ActionManager.getInstance()
            
            // Get our actions
            val selectAction = actionManager.getAction("io.alison.commitgenie.action.SelectCommitTypeAction")
            val suggestAction = actionManager.getAction("io.alison.commitgenie.action.SuggestCommitTypeAction")
            
            if (selectAction != null && suggestAction != null) {
                // Create a popup handler that adds our actions to the context menu
                val popupHandler = object : PopupHandler() {
                    override fun invokePopup(comp: java.awt.Component, x: Int, y: Int) {
                        val actionGroup = DefaultActionGroup().apply {
                            addSeparator("Commit Genie")
                            add(selectAction)
                            add(suggestAction)
                            addSeparator()
                        }
                        
                        val popupMenu = actionManager.createActionPopupMenu("CommitMessageEditor", actionGroup)
                        popupMenu.component.show(comp, x, y)
                    }
                }
                
                // Add the popup handler to the editor component
                editor.contentComponent.addMouseListener(popupHandler)
                logger.info("[DEBUG_LOG] Popup handler added to editor component")
            } else {
                logger.warn("[DEBUG_LOG] Could not find actions: selectAction=$selectAction, suggestAction=$suggestAction")
            }
        }

        /**
         * Returns the UI component to be displayed in the commit dialog.
         * This method is called by the IntelliJ Platform to get the component to add to the commit dialog.
         */
        override fun getBeforeCheckinConfigurationPanel(): RefreshableOnComponent? {
            logger.info("[DEBUG_LOG] ConventionalCommitCheckinHandler.getBeforeCheckinConfigurationPanel() called")
            
            return object : RefreshableOnComponent {
                private var commitMessageComponent: CommitMessageComponent? = null

                override fun getComponent(): JComponent {
                    logger.info("[DEBUG_LOG] RefreshableOnComponent.getComponent() called")
                    
                    return try {
                        // Try to create the full component with service
                        if (commitMessageComponent == null) {
                            commitMessageComponent = CommitMessageComponent(project)
                            commitMessageComponent?.onCommitTypeSelected = { commitType ->
                                val currentText = panel.commitMessage
                                val newText = CommitMessageUtils.updateCommitMessage(currentText, commitType)
                                panel.commitMessage = newText
                            }
                        }
                        val component = commitMessageComponent!!.getComponent()
                        logger.info("[DEBUG_LOG] Full component created: ${component.javaClass.simpleName}")
                        component
                    } catch (e: Exception) {
                        // Fallback to simple component if service initialization fails
                        logger.info("[DEBUG_LOG] Service initialization failed, using fallback: ${e.message}")
                        val panel = javax.swing.JPanel()
                        panel.add(javax.swing.JLabel("✨ Commit Genie (Service unavailable)"))
                        logger.info("[DEBUG_LOG] Fallback component created: ${panel.javaClass.simpleName}")
                        panel
                    }
                }

                @Deprecated("Deprecated in parent interface")
                override fun refresh() {
                    // Optional: update UI if needed
                }

                override fun saveState() {
                    // Optional: persist settings
                }

                override fun restoreState() {
                    // Optional: restore settings
                }
            }
        }
    }
}
