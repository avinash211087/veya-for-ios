package com.veya.app.data.importing

/**
 * Groups character boxes into lines and cells (brief §7.2).
 * Same line when centres are within 60% of text height; a gap > ~0.9× height starts a new cell.
 */
object LineGrouper {

    fun group(chars: List<CharBox>, page: Int): List<TextLine> {
        if (chars.isEmpty()) return emptyList()
        val sorted = chars.sortedWith(compareByDescending<CharBox> { it.y + it.height / 2f }.thenBy { it.x })
        val lines = mutableListOf<MutableList<CharBox>>()
        for (ch in sorted) {
            val centreY = ch.y + ch.height / 2f
            val line = lines.lastOrNull()
            if (line == null) {
                lines += mutableListOf(ch)
                continue
            }
            val ref = line.first()
            val refH = ref.height.coerceAtLeast(1f)
            val refCentre = ref.y + ref.height / 2f
            if (kotlin.math.abs(centreY - refCentre) <= refH * 0.6f) {
                line += ch
            } else {
                lines += mutableListOf(ch)
            }
        }
        return lines.map { lineChars ->
            val ordered = lineChars.sortedBy { it.x }
            val cells = mutableListOf<TextCell>()
            var buf = StringBuilder()
            var startX = ordered.first().x
            var lastRight = ordered.first().x
            var height = ordered.first().height
            var y = ordered.first().y
            fun flush() {
                val text = buf.toString().trim()
                if (text.isNotEmpty()) {
                    cells += TextCell(text = text, x = startX, y = y, width = lastRight - startX, height = height)
                }
                buf = StringBuilder()
            }
            ordered.forEachIndexed { index, ch ->
                if (index == 0) {
                    buf.append(ch.text)
                    startX = ch.x
                    lastRight = ch.x + ch.width
                    height = ch.height
                    y = ch.y
                    return@forEachIndexed
                }
                val gap = ch.x - lastRight
                val refH = height.coerceAtLeast(1f)
                if (gap > refH * 0.9f) {
                    flush()
                    startX = ch.x
                    buf.append(ch.text)
                } else if (ch.text == " " || gap > refH * 0.15f) {
                    if (buf.isNotEmpty() && buf.last() != ' ') buf.append(' ')
                    if (ch.text != " ") buf.append(ch.text)
                } else {
                    buf.append(ch.text)
                }
                lastRight = ch.x + ch.width
                height = maxOf(height, ch.height)
            }
            flush()
            TextLine(cells = cells, page = page, y = y)
        }
    }

    /** Convenience for plain text fixtures: one cell per tab/pipe-separated column. */
    fun fromPlainLines(lines: List<String>, page: Int = 1, startY: Float = 700f): List<TextLine> {
        return lines.mapIndexed { index, raw ->
            val parts = when {
                raw.contains('\t') -> raw.split('\t')
                raw.contains('|') -> raw.split('|').map { it.trim() }
                else -> listOf(raw)
            }
            var x = 40f
            val cells = parts.map { part ->
                val cell = TextCell(text = part, x = x, y = startY - index * 14f, width = part.length * 6f, height = 12f)
                x += cell.width + 24f
                cell
            }
            TextLine(cells = cells, page = page, y = startY - index * 14f)
        }
    }
}
