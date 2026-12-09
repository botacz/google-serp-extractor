
package cz.tomasludwig

import cz.tomasludwig.client.SerperClient
import cz.tomasludwig.client.createHttpClient
import cz.tomasludwig.plugins.configureSerialization
import cz.tomasludwig.plugins.configureExceptionHandling
import cz.tomasludwig.plugins.configureRateLimiting
import cz.tomasludwig.routes.configureRouting
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*

fun main() {
    embeddedServer(
        Netty,
        port = System.getenv("PORT")?.toIntOrNull() ?: 8081,
        host = "0.0.0.0"
    ) {
        module()
    }.start(wait = true)
}

fun Application.module() {
    val apiKey = System.getenv("SERPER_API_KEY")
        ?.takeIf { it.isNotBlank() }
        ?: error("Missing SERPER_API_KEY")

    val httpClient = createHttpClient()
    val searchProvider = SerperClient(httpClient, apiKey)

    monitor.subscribe(ApplicationStopped) {
        httpClient.close()
    }

    configureSerialization()
    configureExceptionHandling()
    configureRateLimiting()
    configureRouting(searchProvider)
}
