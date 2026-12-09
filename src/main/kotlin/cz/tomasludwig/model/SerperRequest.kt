package cz.tomasludwig.model

import kotlinx.serialization.Serializable

@Serializable
data class SerperRequest(
    val q: String,
    val gl: String = "cz",
    val hl: String = "cs",
    val num: Int = 10,
    val page: Int = 1
)