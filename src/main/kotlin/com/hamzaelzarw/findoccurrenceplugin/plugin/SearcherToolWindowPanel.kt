package com.hamzaelzarw.findoccurrenceplugin.plugin

import com.hamzaelzarw.findoccurrenceplugin.search.Occurrence
import com.hamzaelzarw.findoccurrenceplugin.search.searchForTextOccurrences
import com.intellij.openapi.project.ProjectManager
import com.intellij.ui.components.JBList
import kotlinx.coroutines.*
import kotlinx.coroutines.swing.Swing
import java.awt.BorderLayout
import java.awt.FlowLayout
import java.nio.file.Path
import javax.swing.*
import kotlin.io.normalize

class SearcherToolWindowPanel : JPanel() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Swing)
    private var searchJob: Job? = null

    private val directoryField = JTextField("/home/hamza/IdeaProjects/server/src", 40)
    private val searchStringField = JTextField("service", 20)
    private val startButton = JButton("Start search")
    private val cancelButton = JButton("Cancel search")
    private val listModel = DefaultListModel<String>()
    private val resultsList = JBList(listModel)

    init {
        layout = BorderLayout()

        val topPanel = JPanel(FlowLayout(FlowLayout.LEFT))
        topPanel.add(JLabel("Directory:"))
        topPanel.add(directoryField)
        topPanel.add(JLabel("Search for:"))
        topPanel.add(searchStringField)
        topPanel.add(startButton)
        topPanel.add(cancelButton)

        add(topPanel, BorderLayout.NORTH)
        add(JScrollPane(resultsList), BorderLayout.CENTER)

        startButton.addActionListener {
            startSearch()
        }

        cancelButton.addActionListener {
            cancelSearch()
        }

        updateButtonStates(false)
    }

    private fun startSearch() {
        val rawDirectory = directoryField.text
        val stringToSearch = searchStringField.text

        if (rawDirectory.isBlank() || stringToSearch.isBlank()) {
            JOptionPane.showMessageDialog(this, "Directory and search string must not be empty.", "Input Error", JOptionPane.ERROR_MESSAGE)
            return
        }

        val directoryPath: Path = run {
            val p = Path.of(rawDirectory)
            if (p.isAbsolute) p
            else {
                val base = ProjectManager.getInstance().openProjects.firstOrNull()?.basePath
                if (base != null) Path.of(base).resolve(p).normalize()
                else p.toAbsolutePath().normalize()
            }
        }

        listModel.clear()
        updateButtonStates(true)

        searchJob = scope.launch {
            try {
                val occurrences = searchForTextOccurrences(stringToSearch, directoryPath)
                occurrences.collect { occurrence ->
                    addResult(occurrence)
                }
            } catch (e: CancellationException) {
                listModel.addElement("Search cancelled.")
                throw e
            } catch (e: Exception) {
                listModel.addElement("Error: ${e.message}")
            } finally {
                withContext(NonCancellable) {
                    updateButtonStates(false)
                }
            }
        }
    }

    private fun cancelSearch() {
        searchJob?.cancel()
    }

    private fun addResult(occurrence: Occurrence) {
        val resultText = "${occurrence.file}:${occurrence.line}:${occurrence.offset}"
        listModel.addElement(resultText)
    }

    private fun updateButtonStates(isSearching: Boolean) {
        startButton.isEnabled = !isSearching
        cancelButton.isEnabled = isSearching
        directoryField.isEnabled = !isSearching
        searchStringField.isEnabled = !isSearching
    }
}
