
package cz.tomasludwig.routes

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import cz.tomasludwig.client.SearchProvider
import io.ktor.server.plugins.ratelimit.*
import io.ktor.server.http.content.*
import io.ktor.server.http.content.*

fun Application.configureRouting(searchProvider: SearchProvider) {
    routing {
        get("/") {
            call.respondResource("static/index.html")
        }

        staticResources("/", "static")

        get("/health") {
            call.respondText("OK")
        }

        rateLimit(RateLimitName("daily-search")) {
            rateLimit(RateLimitName("search")) {
                get("/api/search") {
                    val query = call.request.queryParameters["q"]?.trim()

                    if (query.isNullOrBlank()) {
                        call.respondText(
                            "Missing search query",
                            status = HttpStatusCode.BadRequest
                        )
                    } else if (query.length > 200) {
                        call.respondText(
                            "Search query is too long",
                            status = HttpStatusCode.BadRequest
                        )
                    } else {
                        val results = searchProvider.search(query)

                        call.respond(results)
                    }
                }
            }
        }
    }
}
