package cz.tomasludwig.model

import kotlinx.serialization.Serializable

@Serializable
data class SerperResponse(
    val organic: List<SerperOrganicResult>
)

@Serializable
data class SerperOrganicResult(
    val position: Int,
    val title: String,
    val link: String,
    val snippet: String = ""
)