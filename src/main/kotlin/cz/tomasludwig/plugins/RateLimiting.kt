package cz.tomasludwig.plugins

import io.ktor.server.application.*
import io.ktor.server.plugins.ratelimit.*
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds

fun Application.configureRateLimiting() {
    install(RateLimit) {
        register(RateLimitName("search")) {
            rateLimiter(
                limit = 5,
                refillPeriod = 30.seconds
            )
        }
        register(RateLimitName("daily-search")) {
            rateLimiter(
                limit = 100,
                refillPeriod = 24.hours
            )
        }
    }
}