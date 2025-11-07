package com.hamzaelzarw.findoccurrenceplugin.plugin

import com.hamzaelzarw.findoccurrenceplugin.search.Occurrence
import com.hamzaelzarw.findoccurrenceplugin.search.searchForTextOccurrences
import kotlinx.coroutines.*
import kotlinx.coroutines.swing.Swing
import java.awt.BorderLayout
import java.awt.FlowLayout
import java.nio.file.Path
import javax.swing.*

class SearcherToolWindowPanel : JPanel() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Swing)
    private var searchJob: Job? = null

    private val directoryField = JTextField("/home/hamza/IdeaProjects/server/src", 40)
    private val searchStringField = JTextField("service", 20)
    private val startButton = JButton("Start search")
    private val cancelButton = JButton("Cancel search")
    private val listModel = DefaultListModel<String>()
    private val resultsList = JList(listModel)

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
        val directoryPath = directoryField.text
        val stringToSearch = searchStringField.text

        if (directoryPath.isBlank() || stringToSearch.isBlank()) {
            JOptionPane.showMessageDialog(this, "Directory and search string must not be empty.", "Input Error", JOptionPane.ERROR_MESSAGE)
            return
        }

        listModel.clear()
        updateButtonStates(true)

        searchJob = scope.launch {
            try {
                val occurrences = searchForTextOccurrences(stringToSearch, Path.of(directoryPath))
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
