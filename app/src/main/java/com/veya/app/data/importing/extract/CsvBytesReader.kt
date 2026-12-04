package com.veya.app.data.importing.extract

import com.veya.app.data.importing.ImportErrorKind
import com.veya.app.data.importing.ImportException
import java.nio.charset.Charset

object CsvBytesReader {
    fun decode(bytes: ByteArray): String {
        val utf8 = runCatching { String(bytes, Charsets.UTF_8) }.getOrNull()
        if (utf8 != null && !utf8.contains('\uFFFD')) return utf8
        val win = runCatching { String(bytes, Charset.forName("windows-1252")) }.getOrNull()
        if (win != null) return win
        throw ImportException(ImportErrorKind.CouldNotOpen, "could not open file")
    }
}
