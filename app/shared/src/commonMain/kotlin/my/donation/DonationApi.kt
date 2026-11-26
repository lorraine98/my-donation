package my.donation

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

private const val BASE_URL = "http://localhost:8080/api/stories"

object DonationApi {
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    suspend fun listStories(): List<StoryPost> = client.get(BASE_URL).body()

    suspend fun createStory(request: CreateStoryRequest): StoryPost =
        client.post(BASE_URL) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun certify(storyId: String, request: CertifyRequest): StoryPost =
        client.post("$BASE_URL/$storyId/certify") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
}

expect fun pickImageAsBase64(onResult: (String) -> Unit)

expect fun nowTimestamp(): String

expect fun copyToClipboard(text: String)
