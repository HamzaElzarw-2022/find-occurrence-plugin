package com.hamzaelzarw.findoccurrenceplugin.search

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.useLines
import kotlin.sequences.forEach
import kotlin.use

/**
 * - Non-blocking directory walking and file reads run on Dispatchers.IO.
 * - Per-file searching is concurrent via `flatMapMerge`.
 * - File read errors are skipped and do not cancel the overall flow.
 * - Simple tests implemented at SearcherTest.kt and SearcherIntegrationTest.kt
 */

fun searchForTextOccurrences(
    stringToSearch: String,
    directory: Path
): Flow<Occurrence> {
    return walkDirectory(directory)
        .flatMapMerge { file ->  // concurrency enabled here
            searchInFile(file, stringToSearch)
        }
}

fun walkDirectory(directory: Path): Flow<Path> = flow {
    require(Files.exists(directory) && Files.isDirectory(directory)) {
        "Provided path must exist and be a directory"
    }

    Files.walk(directory).use { stream ->
        val iterator = stream.iterator()
        while (iterator.hasNext()) {
            val p = iterator.next()
            if (Files.isRegularFile(p)) {
                emit(p)
//                println("DISCOVERED PATH: $p")
            }
        }
    }

//    println("FINISHED DISCOVERY ------------------------------------->")
}.flowOn(Dispatchers.IO)

fun searchInFile(file: Path, stringToSearch: String): Flow<Occurrence> = flow {
//    println("SEARCHING IN FILE: $file")
    try {
        file.useLines { seq ->
            seq.withIndex().forEach { (idx, line) ->
                val offsets = searchInLine(line, stringToSearch)
                for (offset in offsets) {
                    emit(object : Occurrence {
                        override val file: Path = file
                        override val line: Int = idx + 1
                        override val offset: Int = offset + 1
                    })
                }
            }
        }
    } catch (e: Exception) {
//        System.err.println("Error reading file, skipping: $file - ${e.message}")
    }
//    println("FINISHED SEARCHING FILE: $file")
}.flowOn(Dispatchers.IO)

fun searchInLine(line: String, stringToSearch: String): List<Int> {
    val results = mutableListOf<Int>()
    var idx = line.indexOf(stringToSearch, 0)
    while (idx >= 0) {
        results.add(idx)
        idx = line.indexOf(stringToSearch, idx + 1) // allow overlapping matches
    }
    return results
}