package io.alison.commitgenie.action

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.command.CommandProcessor
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.openapi.vcs.ui.CommitMessage
import java.awt.KeyboardFocusManager
import javax.swing.JList
import javax.swing.SwingUtilities

class SelectCommitTypeAction : AnAction() {

    private val commitTypes = listOf(
        "feat: A new feature",
        "fix: A bug fix",
        "docs: Documentation only changes",
        "style: Changes that do not affect the meaning of the code",
        "refactor: A code change that neither fixes a bug nor adds a feature",
        "perf: A code change that improves performance",
        "test: Adding missing tests or correcting existing tests",
        "chore: Changes to the build process or auxiliary tools"
    )

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return

        val list = JList(commitTypes.toTypedArray())

        val popup = JBPopupFactory.getInstance()
            .createListPopupBuilder(list)
            .setTitle("Select Commit Type")
            .setItemChosenCallback { selectedValue ->
                handleCommitTypeSelected(selectedValue, project)
            }
            .createPopup()

        popup.showInFocusCenter()
    }

    private fun handleCommitTypeSelected(selectedType: String, project: Project) {
        val focusOwner = KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner ?: return

        val commitMessage = SwingUtilities.getAncestorOfClass(CommitMessage::class.java, focusOwner) as? CommitMessage
            ?: return

        val document = commitMessage.editorField.document
        val commitType = selectedType.substringBefore(":")
        val newText = "$commitType: "

        ApplicationManager.getApplication().runWriteAction {
            CommandProcessor.getInstance().executeCommand(
                project,
                {
                    document.setText(newText)
                },
                "Insert Commit Type",
                null
            )
        }
    }

    override fun update(e: AnActionEvent) {
        val project = e.project
        if (project == null) {
            e.presentation.isEnabled = false
            return
        }

        // Check if we can find a CommitMessage component in the focus hierarchy
        val focusOwner = KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner
        val commitMessage = if (focusOwner != null) {
            SwingUtilities.getAncestorOfClass(CommitMessage::class.java, focusOwner)
        } else null

        e.presentation.isEnabled = commitMessage != null
    }
}