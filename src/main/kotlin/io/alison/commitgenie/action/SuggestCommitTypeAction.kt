package io.alison.commitgenie.action

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.command.CommandProcessor
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.vcs.ui.CommitMessage
import com.intellij.openapi.vfs.VirtualFileManager
import git4idea.GitUtil
import git4idea.commands.Git
import git4idea.commands.GitCommand
import git4idea.commands.GitLineHandler
import git4idea.repo.GitRepositoryManager
import io.alison.commitgenie.service.GeminiCommitSuggester
import io.alison.commitgenie.service.GeminiApiException
import java.awt.KeyboardFocusManager
import javax.swing.SwingUtilities

class SuggestCommitTypeAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        
        // Check if we're in a git repository
        val repositoryManager = GitRepositoryManager.getInstance(project)
        val repository = repositoryManager.repositories.firstOrNull()
        if (repository == null) {
            Messages.showErrorDialog(project, "No Git repository found in this project.", "Git Repository Required")
            return
        }

        // Get the commit message component
        val focusOwner = KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner
        val commitMessage = SwingUtilities.getAncestorOfClass(CommitMessage::class.java, focusOwner) as? CommitMessage
        if (commitMessage == null) {
            Messages.showErrorDialog(project, "Could not find commit message field.", "Commit Message Field Not Found")
            return
        }

        // Run the suggestion process in background
        ProgressManager.getInstance().run(object : Task.Backgroundable(project, "🔮 Analyzing changes with AI...", true) {
            override fun run(indicator: ProgressIndicator) {
                try {
                    indicator.text = "Retrieving staged changes..."
                    indicator.fraction = 0.2
                    
                    val diff = getStagedDiff(project)
                    if (diff.isBlank()) {
                        ApplicationManager.getApplication().invokeLater {
                            Messages.showInfoMessage(project, "No staged changes found. Please stage your changes first.", "No Staged Changes")
                        }
                        return
                    }

                    indicator.text = "Analyzing changes with AI..."
                    indicator.fraction = 0.5
                    
                    val suggester = GeminiCommitSuggester.getInstance(project)
                    val suggestedType = suggester.suggestCommitType(diff)
                    
                    indicator.text = "Applying suggestion..."
                    indicator.fraction = 0.8
                    
                    if (suggestedType != null) {
                        ApplicationManager.getApplication().invokeLater {
                            insertCommitType(suggestedType, commitMessage, project)
                            Messages.showInfoMessage(
                                project, 
                                "AI suggested commit type: '$suggestedType'", 
                                "🔮 AI Suggestion Applied"
                            )
                        }
                    } else {
                        ApplicationManager.getApplication().invokeLater {
                            Messages.showWarningDialog(
                                project, 
                                "AI could not determine an appropriate commit type from the changes.", 
                                "No Suggestion Available"
                            )
                        }
                    }
                    
                    indicator.fraction = 1.0
                } catch (e: GeminiApiException) {
                    ApplicationManager.getApplication().invokeLater {
                        Messages.showErrorDialog(
                            project, 
                            "AI suggestion failed: ${e.message}", 
                            "AI Suggestion Error"
                        )
                    }
                } catch (e: Exception) {
                    ApplicationManager.getApplication().invokeLater {
                        Messages.showErrorDialog(
                            project, 
                            "An unexpected error occurred: ${e.message}", 
                            "Error"
                        )
                    }
                }
            }
        })
    }

    private fun getStagedDiff(project: Project): String {
        return try {
            val repositoryManager = GitRepositoryManager.getInstance(project)
            val repository = repositoryManager.repositories.firstOrNull() ?: return ""
            
            val handler = GitLineHandler(project, repository.root, GitCommand.DIFF)
            handler.addParameters("--cached")
            handler.setSilent(true)
            
            val result = Git.getInstance().runCommand(handler)
            if (result.success()) {
                result.outputAsJoinedString
            } else {
                ""
            }
        } catch (e: Exception) {
            ""
        }
    }

    private fun insertCommitType(commitType: String, commitMessage: CommitMessage, project: Project) {
        val document = commitMessage.editorField.document
        val currentText = document.text
        
        // Check if there's already a commit type prefix
        val hasExistingPrefix = currentText.matches(Regex("^[a-z]+:\\s*.*"))
        
        val newText = if (hasExistingPrefix) {
            // Replace existing prefix
            currentText.replaceFirst(Regex("^[a-z]+:"), "$commitType:")
        } else {
            // Add new prefix
            if (currentText.isBlank()) {
                "$commitType: "
            } else {
                "$commitType: $currentText"
            }
        }

        ApplicationManager.getApplication().runWriteAction {
            CommandProcessor.getInstance().executeCommand(
                project,
                {
                    document.setText(newText)
                },
                "🔮 Insert AI Suggested Commit Type",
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

        // Check if we have a git repository
        val hasGitRepo = GitRepositoryManager.getInstance(project).repositories.isNotEmpty()
        
        // Check if we can find a CommitMessage component in the focus hierarchy
        val focusOwner = KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner
        val commitMessage = if (focusOwner != null) {
            SwingUtilities.getAncestorOfClass(CommitMessage::class.java, focusOwner)
        } else null

        e.presentation.isEnabled = hasGitRepo && commitMessage != null
    }
}