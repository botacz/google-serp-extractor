
package cz.tomasludwig.client

import cz.tomasludwig.model.SearchResult
import io.ktor.client.*
import io.ktor.client.engine.mock.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class SerperClientTest {

    @Test
    fun returnsOnlyOrganicResults() = runBlocking {
        val mockEngine = MockEngine {
            respond(
                content = """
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
                """.trimIndent(),
                status = HttpStatusCode.OK,
                headers = headersOf(
                    HttpHeaders.ContentType,
                    "application/json"
                )
            )
        }

        val httpClient = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    encodeDefaults = true
                })
            }
        }

        try {
            val provider = SerperClient(
                httpClient,
                "test-api-key"
            )

            val results = provider.search("kotlin")

            val expected = listOf(
                SearchResult(
                    position = 1,
                    title = "Kotlin",
                    url = "https://kotlinlang.org/",
                    snippet = "Programming language"
                )
            )

            assertEquals(expected, results)
        } finally {
            httpClient.close()
        }
    }
}
