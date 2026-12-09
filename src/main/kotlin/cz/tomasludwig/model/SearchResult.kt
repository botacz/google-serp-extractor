package cz.tomasludwig.model

import kotlinx.serialization.Serializable

@Serializable
data class SearchResult(
    val position: Int,
    val title: String,
    val url: String,
    val snippet: String
)