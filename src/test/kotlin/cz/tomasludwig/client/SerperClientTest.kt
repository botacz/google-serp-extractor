
package cz.tomasludwig.client

import cz.tomasludwig.model.SearchResult
import io.ktor.client.*
import io.ktor.client.engine.mock.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.*
import kotlin.test.*

class SerperClientTest {

    private fun createMockClient(
        engine: MockEngine
    ): HttpClient {
        return HttpClient(engine) {
            expectSuccess = true

            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    encodeDefaults = true
                })
            }
        }
    }

    private suspend fun searchWithResponse(
        responseJson: String
    ): List<SearchResult> {

        val engine = MockEngine {
            respond(
                content = responseJson,
                status = HttpStatusCode.OK,
                headers = headersOf(
                    HttpHeaders.ContentType,
                    "application/json"
                )
            )
        }

        val httpClient = createMockClient(engine)

        try {
            val provider = SerperClient(
                httpClient,
                "test-api-key"
            )

            return provider.search("kotlin")
        } finally {
            httpClient.close()
        }
    }

    @Test
    fun returnsOnlyOrganicResults() = runBlocking {
        val results = searchWithResponse(
            """
            {
                "ads": [
                    {
                        "title": "Advertisement"
                    }
                ],
                "organic": [
                    {
                        "position": 1,
                        "title": "Kotlin",
                        "link": "https://kotlinlang.org/",
                        "snippet": "Programming language"
                    }
                ]
            }
            """.trimIndent()
        )

        val expected = listOf(
            SearchResult(
                position = 1,
                title = "Kotlin",
                url = "https://kotlinlang.org/",
                snippet = "Programming language"
            )
        )

        assertEquals(expected, results)
    }

    @Test
    fun returnsEmptyOrganicResults() = runBlocking {
        val results = searchWithResponse(
            """
            {
                "organic": []
            }
            """.trimIndent()
        )

        assertTrue(results.isEmpty())
    }

    @Test
    fun preservesResultOrder() = runBlocking {
        val results = searchWithResponse(
            """
            {
                "organic": [
                    {
                        "position": 1,
                        "title": "First result",
                        "link": "https://example.com/first",
                        "snippet": "First description"
                    },
                    {
                        "position": 2,
                        "title": "Second result",
                        "link": "https://example.com/second",
                        "snippet": "Second description"
                    },
                    {
                        "position": 3,
                        "title": "Third result",
                        "link": "https://example.com/third",
                        "snippet": "Third description"
                    }
                ]
            }
            """.trimIndent()
        )

        assertEquals(3, results.size)

        assertEquals(
            listOf(1, 2, 3),
            results.map { it.position }
        )

        assertEquals(
            listOf(
                "First result",
                "Second result",
                "Third result"
            ),
            results.map { it.title }
        )
    }

    @Test
    fun handlesMissingSnippet() = runBlocking {
        val results = searchWithResponse(
            """
            {
                "organic": [
                    {
                        "position": 1,
                        "title": "Kotlin",
                        "link": "https://kotlinlang.org/"
                    }
                ]
            }
            """.trimIndent()
        )

        assertEquals(1, results.size)
        assertEquals("", results.first().snippet)
    }

    @Test
    fun sendsCorrectSearchRequest() = runBlocking {

        var requestCount = 0

        val engine = MockEngine { request ->

            requestCount++

            assertEquals(
                HttpMethod.Post,
                request.method
            )

            assertEquals(
                "https://google.serper.dev/search",
                request.url.toString()
            )

            assertEquals(
                "test-api-key",
                request.headers["X-API-KEY"]
            )

            assertEquals(
                ContentType.Application.Json,
                request.body.contentType?.withoutParameters()
            )

            val body = request.body.toByteArray().decodeToString()

            val json = Json.parseToJsonElement(body).jsonObject

            assertEquals(
                "kotlin programming",
                json.getValue("q").jsonPrimitive.content
            )

            assertEquals(
                "cz",
                json.getValue("gl").jsonPrimitive.content
            )

            assertEquals(
                "cs",
                json.getValue("hl").jsonPrimitive.content
            )

            assertEquals(
                10,
                json.getValue("num").jsonPrimitive.int
            )

            assertEquals(
                1,
                json.getValue("page").jsonPrimitive.int
            )

            respond(
                content = """{"organic": []}""",
                status = HttpStatusCode.OK,
                headers = headersOf(
                    HttpHeaders.ContentType,
                    "application/json"
                )
            )
        }

        val httpClient = createMockClient(engine)

        try {
            val provider = SerperClient(
                httpClient,
                "test-api-key"
            )

            provider.search("kotlin programming")

            assertEquals(1, requestCount)

        } finally {
            httpClient.close()
        }
    }
}
