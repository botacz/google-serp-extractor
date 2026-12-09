
package cz.tomasludwig.client

import cz.tomasludwig.model.SearchResult
import cz.tomasludwig.model.SerperRequest
import cz.tomasludwig.model.SerperResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

class SerperClient(
    private val client: HttpClient,
    private val apiKey: String
) : SearchProvider {

    override suspend fun search(query: String): List<SearchResult> {
        val response: SerperResponse = client.post(
            "https://google.serper.dev/search"
        ) {
            header("X-API-KEY", apiKey)
            contentType(ContentType.Application.Json)

            setBody(SerperRequest(q = query))
        }.body()

        return response.organic.map { item ->
            SearchResult(
                position = item.position,
                title = item.title,
                url = item.link,
                snippet = item.snippet
            )
        }
    }
}
