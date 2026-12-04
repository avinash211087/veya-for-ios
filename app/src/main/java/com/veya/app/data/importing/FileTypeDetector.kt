package com.veya.app.data.importing

object FileTypeDetector {
    const val MAX_BYTES = 25 * 1024 * 1024

    fun detect(bytes: ByteArray): DetectedFileType {
        if (bytes.isEmpty()) return DetectedFileType.Unknown
        if (bytes.size >= 4 &&
            bytes[0] == 0x25.toByte() &&
            bytes[1] == 0x50.toByte() &&
            bytes[2] == 0x44.toByte() &&
            bytes[3] == 0x46.toByte()
        ) {
            return DetectedFileType.Pdf
        }
        // CSV is confirmed by decode attempt later; sniff as text-ish
        val sample = bytes.take(64).toByteArray()
        val text = runCatching { String(sample, Charsets.UTF_8) }.getOrNull().orEmpty()
        if (text.any { it == ',' || it == ';' || it == '\t' || it == '\n' }) {
            return DetectedFileType.Csv
        }
        return DetectedFileType.Unknown
    }

    fun ensureSizeOk(bytes: ByteArray) {
        if (bytes.isEmpty()) {
            throw ImportException(ImportErrorKind.FileEmpty, "file is empty")
        }
        if (bytes.size > MAX_BYTES) {
            throw ImportException(ImportErrorKind.FileTooLarge, "file too large")
        }
    }
}
