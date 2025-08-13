package io.alison.commitgenie.ui

import io.alison.commitgenie.model.CommitType
import java.awt.Component
import javax.swing.DefaultListCellRenderer
import javax.swing.JList

/**
 * Custom renderer for displaying commit types in a dropdown list.
 * Shows the commit type prefix, emoji (if available), and description.
 */
class CommitTypeListCellRenderer : DefaultListCellRenderer() {
    override fun getListCellRendererComponent(
        list: JList<*>,
        value: Any?,
        index: Int,
        isSelected: Boolean,
        cellHasFocus: Boolean
    ): Component {
        val component = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus)
        
        if (value is CommitType) {
            val displayText = buildString {
                // Add emoji if available
                value.emoji?.let { append("$it ") }
                
                // Add prefix
                append(value.prefix)
                
                // Add description
                append(" - ")
                append(value.description)
            }
            
            text = displayText
            toolTipText = "Select to insert '${value.formattedPrefix()}' at the beginning of your commit message"
        }
        
        return component
    }
}