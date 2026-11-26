package my.donation

import kotlinx.serialization.Serializable

@Serializable
data class StoryPost(
    val id: String,
    val author: String,
    val title: String,
    val content: String,
    val accountInfo: String,
    val totalDonated: Long,
    val certifications: List<Certification>,
)

@Serializable
data class Certification(
    val donorName: String,
    val amount: Long,
    val imageBase64: String,
    val timestamp: String,
)

@Serializable
data class CreateStoryRequest(
    val author: String,
    val title: String,
    val content: String,
    val accountInfo: String,
)

@Serializable
data class CertifyRequest(
    val donorName: String,
    val amount: Long,
    val imageBase64: String,
    val timestamp: String,
)
