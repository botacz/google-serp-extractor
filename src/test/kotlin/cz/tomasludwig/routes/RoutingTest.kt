
package cz.tomasludwig.routes

import cz.tomasludwig.client.SearchProvider
import cz.tomasludwig.model.SearchResult
import cz.tomasludwig.model.ErrorResponse
import cz.tomasludwig.plugins.configureSerialization
import cz.tomasludwig.plugins.configureRateLimiting
import cz.tomasludwig.plugins.configureExceptionHandling
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.testing.*
import kotlinx.serialization.json.Json
import java.io.IOException
import kotlin.test.*

class RoutingTest {

    private val expectedResults = listOf(
        SearchResult(
            position = 1,
            title = "Kotlin",
            url = "https://kotlinlang.org/",
            snippet = "Programming language"
        ),
        SearchResult(
            position = 2,
            title = "Ktor",
            url = "https://ktor.io/",
            snippet = "Kotlin framework"
        )
    )

    private class FakeSearchProvider(
        private val results: List<SearchResult> = emptyList(),
        private val failure: Exception? = null
    ) : SearchProvider {

        val queries = mutableListOf<String>()

        override suspend fun search(
            query: String
        ): List<SearchResult> {
            queries.add(query)

            failure?.let { throw it }

            return results
        }
    }

    private fun Application.configureTestApp(
        provider: SearchProvider
    ) {
        configureSerialization()
        configureExceptionHandling()
        configureRateLimiting()
        configureRouting(provider)
    }

    @Test
    fun rejectsMissingQuery() = testApplication {
        val provider = FakeSearchProvider()

        application {
            configureTestApp(provider)
        }

        val response = client.get("/api/search")

        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertEquals("Missing search query", response.bodyAsText())
        assertTrue(provider.queries.isEmpty())
    }

    @Test
    fun rejectsBlankQuery() = testApplication {
        val provider = FakeSearchProvider()

        application {
            configureTestApp(provider)
        }

        val response = client.get("/api/search") {
            parameter("q", "   ")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertTrue(provider.queries.isEmpty())
    }

    @Test
    fun rejectsTooLongQuery() = testApplication {
        val provider = FakeSearchProvider()

        application {
            configureTestApp(provider)
        }

        val response = client.get("/api/search") {
            parameter("q", "a".repeat(201))
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertEquals("Search query is too long", response.bodyAsText())
        assertTrue(provider.queries.isEmpty())
    }

    @Test
    fun acceptsMaximumLengthQuery() = testApplication {
        val provider = FakeSearchProvider()
        val query = "a".repeat(200)

        application {
            configureTestApp(provider)
        }

        val response = client.get("/api/search") {
            parameter("q", query)
        }

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(listOf(query), provider.queries)
    }

    @Test
    fun returnsCorrectJsonResponse() = testApplication {
        val provider = FakeSearchProvider(expectedResults)

        application {
            configureTestApp(provider)
        }

        val response = client.get("/api/search?q=kotlin")

        assertEquals(HttpStatusCode.OK, response.status)

        assertEquals(
            ContentType.Application.Json,
            response.contentType()?.withoutParameters()
        )

        val actualResults = Json.decodeFromString<List<SearchResult>>(
            response.bodyAsText()
        )

        assertEquals(expectedResults, actualResults)
        assertEquals(listOf("kotlin"), provider.queries)
    }

    @Test
    fun trimsQueryBeforeSearching() = testApplication {
        val provider = FakeSearchProvider()

        application {
            configureTestApp(provider)
        }

        val response = client.get("/api/search") {
            parameter("q", "   kotlin   ")
        }

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(listOf("kotlin"), provider.queries)
    }

    @Test
    fun returnsEmptyResults() = testApplication {
        val provider = FakeSearchProvider()

        application {
            configureTestApp(provider)
        }

        val response = client.get("/api/search?q=kotlin")

        assertEquals(HttpStatusCode.OK, response.status)

        val results = Json.decodeFromString<List<SearchResult>>(
            response.bodyAsText()
        )

        assertTrue(results.isEmpty())
    }

    @Test
    fun rejectsExcessiveRequests() = testApplication {
        val provider = FakeSearchProvider()

        application {
            configureTestApp(provider)
        }

        repeat(5) {
            val response = client.get("/api/search?q=kotlin")

            assertEquals(HttpStatusCode.OK, response.status)
        }

        val response = client.get("/api/search?q=kotlin")

        assertEquals(
            HttpStatusCode.TooManyRequests,
            response.status
        )

        assertEquals(5, provider.queries.size)
    }

    @Test
    fun handlesUnavailableSearchProvider() = testApplication {
        val provider = FakeSearchProvider(
            failure = IOException("Simulated network failure")
        )

        application {
            configureTestApp(provider)
        }

        val response = client.get("/api/search?q=kotlin")

        assertEquals(HttpStatusCode.BadGateway, response.status)

        val error = Json.decodeFromString<ErrorResponse>(
            response.bodyAsText()
        )

        assertEquals(
            "Search provider is unavailable",
            error.message
        )
    }

    @Test
    fun returnsHealthyStatus() = testApplication {
        val provider = FakeSearchProvider()

        application {
            configureTestApp(provider)
        }

        val response = client.get("/health")

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("OK", response.bodyAsText())
        assertTrue(provider.queries.isEmpty())
    }
}
