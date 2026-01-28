package com.example.nextgendemo.network

import com.example.nextgendemo.model.Post
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object ApiClient {

    private const val BASE_URL = "https://jsonplaceholder.typicode.com"

    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
                prettyPrint = true
            })
        }
    }

    /**
     * Fetches a list of posts from JSONPlaceholder API
     */
    suspend fun getPosts(limit: Int = 10): List<Post> {
        return client.get("$BASE_URL/posts")
            .body<List<Post>>()
            .take(limit)
    }

    /**
     * Fetches a single post by ID
     */
    suspend fun getPost(id: Int): Post {
        return client.get("$BASE_URL/posts/$id").body()
    }

    /**
     * Closes the HTTP client - call when the app is being destroyed
     */
    fun close() {
        client.close()
    }
}
