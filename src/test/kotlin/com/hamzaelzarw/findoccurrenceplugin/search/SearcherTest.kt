package com.hamzaelzarw.findoccurrenceplugin.search

import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.nio.file.Path

class SearcherTest {

    private lateinit var tempDir: Path

    @BeforeEach
    fun setup() {
        tempDir = Files.createTempDirectory("searchTest")
    }

    @AfterEach
    fun teardown() {
        tempDir.toFile().deleteRecursively()
    }

    @Test
    fun testSearchForTextOccurrences() = runTest {
        val file1 = Files.createFile(tempDir.resolve("file1.txt"))
        Files.write(file1, listOf("hello world", "hello again"))

        val file2 = Files.createFile(tempDir.resolve("file2.txt"))
        Files.write(file2, listOf("another file", "world hello"))

        val occurrences = searchForTextOccurrences("hello", tempDir).toList()

        assertEquals(3, occurrences.size)

        val occurrence1 = occurrences.find { it.file == file1 && it.line == 1 }
        assertEquals(1, occurrence1?.offset)

        val occurrence2 = occurrences.find { it.file == file1 && it.line == 2 }
        assertEquals(1, occurrence2?.offset)

        val occurrence3 = occurrences.find { it.file == file2 && it.line == 2 }
        assertEquals(7, occurrence3?.offset)
    }
}