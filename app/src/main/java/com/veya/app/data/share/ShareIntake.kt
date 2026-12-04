package com.veya.app.data.share

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShareIntake @Inject constructor() {
    private val _pending = MutableStateFlow<ParsedShareReceipt?>(null)
    val pending: StateFlow<ParsedShareReceipt?> = _pending.asStateFlow()

    fun offer(text: String) {
        val trimmed = text.trim()
        if (trimmed.isBlank()) return
        _pending.value = UpiShareParser.parse(trimmed)
    }

    fun consume(): ParsedShareReceipt? {
        val value = _pending.value
        _pending.value = null
        return value
    }

    fun clear() {
        _pending.value = null
    }
}
