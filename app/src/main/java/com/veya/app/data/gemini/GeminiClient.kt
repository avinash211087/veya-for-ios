package com.veya.app.data.gemini

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Plain OkHttp Gemini calls. API key goes in `x-goog-api-key` — never in the URL.
 */
@Singleton
class GeminiClient(
    private val readKey: () -> String?,
    private val client: OkHttpClient,
    private val baseUrl: String,
) {
    @Inject
    constructor(keyStore: GeminiKeyStore) : this(
        readKey = { keyStore.readKey() },
        client = defaultHttpClient(),
        baseUrl = DEFAULT_BASE_URL,
    )

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    private val mediaType = "application/json; charset=utf-8".toMediaType()

    /**
     * Lists generateContent-capable models for the saved key.
     * API key goes in `x-goog-api-key` — never in the URL.
     */
    suspend fun listModels(): GeminiResult<List<String>> = withContext(Dispatchers.IO) {
        val apiKey = readKey()
            ?: return@withContext GeminiResult.Err("Add a Gemini API key in AI settings.")
        val request = Request.Builder()
            .url("$baseUrl/models")
            .header("x-goog-api-key", apiKey)
            .get()
            .build()
        try {
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val err = runCatching {
                        json.decodeFromString(GeminiListModelsResponse.serializer(), raw).error?.message
                    }.getOrNull()
                    return@withContext GeminiResult.Err(
                        err ?: "Couldn't list models (${response.code}).",
                    )
                }
                val parsed = json.decodeFromString(GeminiListModelsResponse.serializer(), raw)
                val names = parsed.models
                    .filter { info ->
                        info.supportedGenerationMethods.isEmpty() ||
                            info.supportedGenerationMethods.any {
                                it.equals("generateContent", ignoreCase = true)
                            }
                    }
                    .map { GeminiModelResolver.normalizeName(it.name) }
                    .filter { it.isNotBlank() }
                GeminiResult.Ok(names)
            }
        } catch (e: java.net.SocketTimeoutException) {
            GeminiResult.Err("That took too long. Try again.", timedOut = true)
        } catch (e: IOException) {
            GeminiResult.Err("Couldn't reach Gemini. Check your connection and try again.")
        }
    }

    /**
     * Resolves the best available model: listModels when the key works,
     * otherwise the sensible default.
     */
    suspend fun resolveBestModel(): String {
        return when (val listed = listModels()) {
            is GeminiResult.Ok -> GeminiModelResolver.pickBest(listed.value)
            is GeminiResult.Err -> GeminiModelResolver.DEFAULT_MODEL
        }
    }

    suspend fun generateJson(
        model: String,
        prompt: String,
    ): GeminiResult<String> = withContext(Dispatchers.IO) {
        val apiKey = readKey()
            ?: return@withContext GeminiResult.Err("Add a Gemini API key in AI settings.")
        val safeModel = model.ifBlank { GeminiModelResolver.DEFAULT_MODEL }
        val body = GeminiGenerateRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
        )
        val payload = json.encodeToString(GeminiGenerateRequest.serializer(), body)
        val request = Request.Builder()
            .url("$baseUrl/models/$safeModel:generateContent")
            .header("x-goog-api-key", apiKey)
            .header("Content-Type", "application/json")
            .post(payload.toRequestBody(mediaType))
            .build()
        try {
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val err = runCatching {
                        json.decodeFromString(GeminiGenerateResponse.serializer(), raw).error?.message
                    }.getOrNull()
                    return@withContext GeminiResult.Err(
                        err ?: "Gemini returned ${response.code}. Check your key and try again.",
                    )
                }
                val parsed = json.decodeFromString(GeminiGenerateResponse.serializer(), raw)
                val text = parsed.candidates
                    .firstOrNull()
                    ?.content
                    ?.parts
                    ?.firstOrNull()
                    ?.text
                    ?.trim()
                    .orEmpty()
                if (text.isBlank()) {
                    GeminiResult.Err("Gemini returned an empty answer.")
                } else {
                    GeminiResult.Ok(stripCodeFences(text))
                }
            }
        } catch (e: java.net.SocketTimeoutException) {
            GeminiResult.Err("That took too long. Try again.", timedOut = true)
        } catch (e: IOException) {
            GeminiResult.Err("Couldn't reach Gemini. Check your connection and try again.")
        }
    }

    fun decodeVoice(jsonText: String): GeminiResult<VoiceParseResult> =
        runCatching {
            GeminiResult.Ok(json.decodeFromString(VoiceParseResult.serializer(), jsonText))
        }.getOrElse {
            GeminiResult.Err("I couldn't read that voice result. Try again.")
        }

    fun decodePlan(jsonText: String): GeminiResult<QueryPlan> =
        runCatching {
            GeminiResult.Ok(json.decodeFromString(QueryPlan.serializer(), jsonText))
        }.getOrElse {
            GeminiResult.Err("I couldn't work that out — try asking about a category, merchant or date range.")
        }

    private fun stripCodeFences(text: String): String {
        val trimmed = text.trim()
        if (!trimmed.startsWith("```")) return trimmed
        return trimmed
            .removePrefix("```json")
            .removePrefix("```JSON")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
    }

    companion object {
        const val DEFAULT_BASE_URL = "https://generativelanguage.googleapis.com/v1beta"

        fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .callTimeout(20, TimeUnit.SECONDS)
            .build()
    }
}
