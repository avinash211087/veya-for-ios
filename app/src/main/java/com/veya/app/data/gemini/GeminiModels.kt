package com.veya.app.data.gemini

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeminiGenerateRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig? = GeminiGenerationConfig(),
)

@Serializable
data class GeminiContent(
    val parts: List<GeminiPart>,
)

@Serializable
data class GeminiPart(
    val text: String,
)

@Serializable
data class GeminiGenerationConfig(
    val temperature: Double = 0.2,
    @SerialName("responseMimeType") val responseMimeType: String = "application/json",
)

@Serializable
data class GeminiGenerateResponse(
    val candidates: List<GeminiCandidate> = emptyList(),
    val error: GeminiErrorBody? = null,
)

@Serializable
data class GeminiCandidate(
    val content: GeminiContent? = null,
)

@Serializable
data class GeminiErrorBody(
    val message: String? = null,
    val code: Int? = null,
)

/** Voice entry structured fields (§8). */
@Serializable
data class VoiceParseResult(
    val amount: String? = null,
    val direction: String? = null,
    val merchant: String? = null,
    val category: String? = null,
    val date: String? = null,
    val note: String? = null,
)

/**
 * Ask Veya query plan — schema-only from Gemini, executed locally.
 */
@Serializable
data class QueryPlan(
    val metric: String,
    val filters: QueryPlanFilters = QueryPlanFilters(),
    val groupBy: String? = null,
    val limit: Int? = null,
)

@Serializable
data class QueryPlanFilters(
    val dateFrom: String? = null,
    val dateTo: String? = null,
    val categories: List<String> = emptyList(),
    val merchants: List<String> = emptyList(),
    val accounts: List<String> = emptyList(),
    val direction: String? = null,
)

sealed class GeminiResult<out T> {
    data class Ok<T>(val value: T) : GeminiResult<T>()
    data class Err(val message: String, val timedOut: Boolean = false) : GeminiResult<Nothing>()
}

@Serializable
data class GeminiListModelsResponse(
    val models: List<GeminiModelInfo> = emptyList(),
    val error: GeminiErrorBody? = null,
)

@Serializable
data class GeminiModelInfo(
    val name: String = "",
    val supportedGenerationMethods: List<String> = emptyList(),
)
