package cz.tomasludwig.client

import cz.tomasludwig.model.SearchResult

interface SearchProvider {
    suspend fun search(query: String): List<SearchResult>
}