package com.hamzaelzarw.findoccurrenceplugin.search

import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.nio.file.Path

class SearcherIntegrationTest {

    @Test
    fun printOccurrences() = runTest {
        val time = kotlin.system.measureTimeMillis {
            val path = Path.of("/home/hamza/IdeaProjects/server/src")
            val stringToSearch = "service"

            val occurrences = searchForTextOccurrences(stringToSearch, path)
            occurrences.collect { occ -> println("${occ.file}:${occ.line}:${occ.offset}") }
        }

        println("FINISHED in $time ms")
    }
}