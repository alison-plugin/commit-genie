package io.alison.commitgenie.settings

import com.intellij.openapi.options.Configurable
import com.intellij.openapi.ui.DialogPanel
import com.intellij.ui.components.JBPasswordField
import com.intellij.ui.components.JBTextField
import com.intellij.ui.dsl.builder.*
import javax.swing.JComponent

/**
 * Configurable component for Commit Genie plugin settings.
 * Provides UI for configuring the Gemini API key in the IDE settings.
 */
class CommitGenieConfigurable : Configurable {
    
    private var panel: DialogPanel? = null
    private lateinit var apiKeyField: JBPasswordField
    
    override fun getDisplayName(): String = "Commit Genie"
    
    override fun createComponent(): JComponent {
        val settings = CommitGenieSettings.getInstance()
        
        panel = panel {
            group("AI Configuration") {
                row("Gemini API Key:") {
                    apiKeyField = passwordField()
                        .bindText(settings::geminiApiKey)
                        .comment("Enter your Google Gemini API key for AI-powered commit suggestions")
                        .component
                }
                row {
                    comment("""
                        <html>
                        <p>To use AI-powered commit suggestions, you need a Gemini API key:</p>
                        <ol>
                        <li>Go to <a href="https://makersuite.google.com/app/apikey">Google AI Studio</a></li>
                        <li>Create a new API key</li>
                        <li>Copy and paste it above</li>
                        </ol>
                        <p><b>Note:</b> Your API key is stored locally and never shared.</p>
                        </html>
                    """.trimIndent())
                }
            }
        }
        
        return panel!!
    }
    
    override fun isModified(): Boolean {
        return panel?.isModified() ?: false
    }
    
    override fun apply() {
        panel?.apply()
    }
    
    override fun reset() {
        panel?.reset()
    }
    
    override fun disposeUIResources() {
        panel = null
    }
}