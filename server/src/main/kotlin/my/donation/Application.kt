package my.donation

import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

object StoryRepository {
    private val stories = ConcurrentHashMap<String, StoryPost>()
    private val lock = ReentrantLock()

    init {
        listOf(
            StoryPost(
                id = UUID.randomUUID().toString(),
                author = "김민수",
                title = "어려운 이웃을 돕고 싶어요",
                content = "독거노인 분들께 따뜻한 한 끼를 전하는 활동에 동참해 주세요.",
                accountInfo = "국민은행 123-456-789012",
                totalDonated = 150000L,
                certifications = emptyList(),
            ),
            StoryPost(
                id = UUID.randomUUID().toString(),
                author = "이영희",
                title = "유기 동물 보호소 후원",
                content = "버려진 아이들에게 사료와 약을 보내 주세요.",
                accountInfo = "신한은행 987-654-321098",
                totalDonated = 320000L,
                certifications = emptyList(),
            ),
            StoryPost(
                id = UUID.randomUUID().toString(),
                author = "박철수",
                title = "소아암 환자 치료비 모금",
                content = "희망을 잃지 않도록 작은 손길이 필요합니다.",
                accountInfo = "우리은행 111-222-333444",
                totalDonated = 80000L,
                certifications = emptyList(),
            ),
        ).forEach { stories[it.id] = it }
    }

    fun listSorted(): List<StoryPost> =
        stories.values.sortedByDescending { it.totalDonated }

    fun add(request: CreateStoryRequest): StoryPost {
        val story = StoryPost(
            id = UUID.randomUUID().toString(),
            author = request.author,
            title = request.title,
            content = request.content,
            accountInfo = request.accountInfo,
            totalDonated = 0L,
            certifications = emptyList(),
        )
        stories[story.id] = story
        return story
    }

    fun certify(id: String, request: CertifyRequest): StoryPost? = lock.withLock {
        val existing = stories[id] ?: return null
        val certification = Certification(
            donorName = request.donorName,
            amount = request.amount,
            imageBase64 = request.imageBase64,
            timestamp = request.timestamp,
        )
        val updated = existing.copy(
            totalDonated = existing.totalDonated + request.amount,
            certifications = existing.certifications + certification,
        )
        stories[id] = updated
        updated
    }
}

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) {
        json()
    }
    install(CORS) {
        anyHost()
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Patch)
        allowMethod(HttpMethod.Delete)
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Accept)
        allowHeader(HttpHeaders.Authorization)
        allowHeaders { true }
        allowNonSimpleContentTypes = true
        allowCredentials = false
        maxAgeInSeconds = 3600
    }
    routing {
        get("/") {
            call.respondText(sayHello("Ktor"))
        }
        get("/api/stories") {
            call.respond(StoryRepository.listSorted())
        }
        post("/api/stories") {
            val request = call.receive<CreateStoryRequest>()
            val created = StoryRepository.add(request)
            call.respond(HttpStatusCode.Created, created)
        }
        post("/api/stories/{id}/certify") {
            val id = call.parameters["id"]
            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "id is required"))
                return@post
            }
            val request = call.receive<CertifyRequest>()
            val updated = StoryRepository.certify(id, request)
            if (updated == null) {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "story not found"))
            } else {
                call.respond(updated)
            }
        }
    }
}
