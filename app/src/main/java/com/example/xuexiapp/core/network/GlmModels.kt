package com.example.xuexiapp.core.network

import com.google.gson.annotations.SerializedName

data class GlmRequest(
    val model: String = "glm-4-flash",
    val messages: List<GlmMessage>,
    val stream: Boolean = false,
    val temperature: Double = 0.7,
    @SerializedName("max_tokens") val maxTokens: Int = 2048
)

data class GlmMessage(val role: String, val content: Any)

data class ContentBlock(
    val type: String,
    val text: String? = null,
    @SerializedName("image_url") val imageUrl: ImageUrl? = null
)

data class ImageUrl(val url: String)

data class GlmResponse(val choices: List<GlmChoice>? = null)
data class GlmChoice(val message: GlmRespMessage? = null)
data class GlmRespMessage(val role: String? = null, val content: String? = null)
