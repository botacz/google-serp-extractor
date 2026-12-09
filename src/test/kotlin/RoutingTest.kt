
package cz.tomasludwig.routes

import cz.tomasludwig.client.SearchProvider
import cz.tomasludwig.model.SearchResult
import cz.tomasludwig.plugins.configureSerialization
import cz.tomasludwig.plugins.configureRateLimiting
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.Test
import kotlin.test.assertEquals

class RoutingTest {

    private val fakeProvider = object : SearchProvider {
        override suspend fun search(
            query: String
        ): List<SearchResult> {
            return emptyList()
        }
    }

    @Test
    fun rejectsMissingQuery() = testApplication {
        application {
            configureSerialization()
            configureRateLimiting()
            configureRouting(fakeProvider)
        }

        val response = client.get("/api/search")

        assertEquals(
            HttpStatusCode.BadRequest,
            response.status
        )
    }

    @Test
    fun acceptsValidQuery() = testApplication {
        application {
            configureSerialization()
            configureRateLimiting()
            configureRouting(fakeProvider)
        }

        val response = client.get("/api/search?q=kotlin")

        assertEquals(
            HttpStatusCode.OK,
            response.status
        )
    }
}
