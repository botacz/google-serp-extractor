
package cz.tomasludwig.plugins

import cz.tomasludwig.model.ErrorResponse
import io.ktor.client.plugins.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import java.io.IOException

fun Application.configureExceptionHandling() {
    install(StatusPages) {

        exception<HttpRequestTimeoutException> { call, cause ->
            call.application.log.warn("Search request timed out", cause)

            call.respond(
                HttpStatusCode.GatewayTimeout,
                ErrorResponse("Search provider timed out")
            )
        }

        exception<ResponseException> { call, cause ->
            call.application.log.warn(
                "Search provider returned ${cause.response.status}"
            )

            call.respond(
                HttpStatusCode.BadGateway,
                ErrorResponse("Search provider returned an error")
            )
        }

        exception<IOException> { call, cause ->
            call.application.log.warn("Network error", cause)

            call.respond(
                HttpStatusCode.BadGateway,
                ErrorResponse("Search provider is unavailable")
            )
        }

        exception<SerializationException> { call, cause ->
            call.application.log.error("Invalid JSON response", cause)

            call.respond(
                HttpStatusCode.BadGateway,
                ErrorResponse("Invalid search provider response")
            )
        }

        exception<Exception> { call, cause ->
            if (cause is CancellationException) {
                throw cause
            }

            call.application.log.error("Unexpected error", cause)

            call.respond(
                HttpStatusCode.InternalServerError,
                ErrorResponse("Internal server error")
            )
        }
    }
}
