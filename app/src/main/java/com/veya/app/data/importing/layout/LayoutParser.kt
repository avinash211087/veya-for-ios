package com.veya.app.data.importing.layout

import com.veya.app.data.importing.ExtractedDocument
import com.veya.app.data.importing.ParseResult

interface LayoutParser {
    val name: String
    fun recognises(document: ExtractedDocument): Boolean
    fun parse(document: ExtractedDocument): ParseResult
}

interface CsvLayoutParser {
    val name: String
    fun recognises(headerLine: String): Boolean
    fun parse(csvText: String): ParseResult
}
