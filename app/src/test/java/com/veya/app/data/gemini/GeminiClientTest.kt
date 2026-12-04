package com.veya.app.data.gemini

import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

class GeminiClientTest {

    private lateinit var server: MockWebServer
    private lateinit var http: OkHttpClient

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        http = OkHttpClient.Builder()
            .connectTimeout(2, TimeUnit.SECONDS)
            .readTimeout(2, TimeUnit.SECONDS)
            .callTimeout(2, TimeUnit.SECONDS)
            .build()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun client(key: String? = "test-api-key"): GeminiClient {
        val root = server.url("/v1beta/").toString().trimEnd('/')
        return GeminiClient(
            readKey = { key },
            client = http,
            baseUrl = root,
        )
    }

    @Test
    fun generateJsonWithoutKeyFailsGracefully() = runTest {
        val result = client(key = null).generateJson("gemini-2.0-flash", "hi")
        assertTrue(result is GeminiResult.Err)
        assertEquals(
            "Add a Gemini API key in AI settings.",
            (result as GeminiResult.Err).message,
        )
        assertEquals(0, server.requestCount)
    }

    @Test
    fun generateJsonPutsKeyInHeaderNotUrl() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """{"candidates":[{"content":{"parts":[{"text":"{\"ok\":true}"}]}}]}""",
                ),
        )
        val result = client().generateJson("gemini-2.0-flash", """Return JSON {"ok":true} only.""")
        assertTrue(result is GeminiResult.Ok)
        assertEquals("""{"ok":true}""", (result as GeminiResult.Ok).value)

        val recorded = server.takeRequest()
        assertEquals("test-api-key", recorded.getHeader("x-goog-api-key"))
        assertTrue(recorded.path!!.contains("generateContent"))
        assertTrue(!recorded.path!!.contains("test-api-key"))
        assertTrue(!recorded.requestUrl.toString().contains("test-api-key"))
    }

    @Test
    fun listModelsAndResolveBest() = runTest {
        val body = """
            {
              "models": [
                {"name":"models/gemini-1.5-pro","supportedGenerationMethods":["generateContent"]},
                {"name":"models/gemini-2.0-flash","supportedGenerationMethods":["generateContent"]},
                {"name":"models/embedding","supportedGenerationMethods":["embedContent"]}
              ]
            }
        """.trimIndent()
        server.enqueue(MockResponse().setResponseCode(200).setBody(body))
        server.enqueue(MockResponse().setResponseCode(200).setBody(body))

        val listed = client().listModels()
        assertTrue(listed is GeminiResult.Ok)
        assertEquals(
            listOf("gemini-1.5-pro", "gemini-2.0-flash"),
            (listed as GeminiResult.Ok).value,
        )
        assertEquals("gemini-2.0-flash", client().resolveBestModel())
    }

    @Test
    fun httpErrorSurfacesFriendlyMessage() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(400)
                .setBody("""{"error":{"message":"API key not valid"}}"""),
        )
        val result = client().generateJson("gemini-2.0-flash", "hi")
        assertTrue(result is GeminiResult.Err)
        assertEquals("API key not valid", (result as GeminiResult.Err).message)
    }

    @Test
    fun decodeVoiceAndPlanValidateJson() {
        val gemini = client()
        val voice = gemini.decodeVoice(
            """{"amount":"250","direction":"debit","merchant":"Haldiram","category":"Food & Dining","date":"2026-11-01","note":"lunch"}""",
        )
        assertTrue(voice is GeminiResult.Ok)
        assertEquals("Haldiram", (voice as GeminiResult.Ok).value.merchant)

        val bad = gemini.decodePlan("not-json")
        assertTrue(bad is GeminiResult.Err)
    }
}
