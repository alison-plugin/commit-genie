package io.alison.commitgenie.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.util.xmlb.XmlSerializerUtil

/**
 * Settings state for Commit Genie plugin.
 * Stores configuration like the Gemini API key.
 */
@State(
    name = "CommitGenieSettings",
    storages = [Storage("commitGenieSettings.xml")]
)
@Service(Service.Level.APP)
class CommitGenieSettings : PersistentStateComponent<CommitGenieSettings> {
    
    /**
     * The Gemini API key for AI-powered commit suggestions.
     */
    var geminiApiKey: String = ""

    override fun getState(): CommitGenieSettings = this

    override fun loadState(state: CommitGenieSettings) {
        XmlSerializerUtil.copyBean(state, this)
    }

    companion object {
        /**
         * Gets the application-level settings instance.
         */
        fun getInstance(): CommitGenieSettings {
            return ApplicationManager.getApplication().getService(CommitGenieSettings::class.java)
        }
    }
}