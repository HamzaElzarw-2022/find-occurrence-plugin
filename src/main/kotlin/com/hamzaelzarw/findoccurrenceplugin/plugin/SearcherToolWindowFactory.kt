package com.hamzaelzarw.findoccurrenceplugin.plugin

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.content.ContentFactory

class SearcherToolWindowFactory : ToolWindowFactory {
    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val searcherToolWindowPanel = SearcherToolWindowPanel()
        val contentFactory = ContentFactory.getInstance()
        val content = contentFactory.createContent(searcherToolWindowPanel, "", false)
        toolWindow.contentManager.addContent(content)
    }
}
