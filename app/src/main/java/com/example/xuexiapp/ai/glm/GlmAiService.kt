package com.example.xuexiapp.ai.glm

import com.example.xuexiapp.core.database.KnowledgeItemEntity
import com.example.xuexiapp.core.network.GlmApi
import com.example.xuexiapp.core.network.GlmMessage
import com.example.xuexiapp.core.network.ContentBlock
import com.example.xuexiapp.core.network.GlmRequest
import com.example.xuexiapp.core.network.ImageUrl
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GlmAiService @Inject constructor(private val glmApi: GlmApi) {

    suspend fun chat(
        userMessage: String,
        subjectGradeVersion: String = "",
        knowledgeItems: List<KnowledgeItemEntity> = emptyList()
    ): Result<String> {
        return try {
            val systemPrompt = buildSystemPrompt(subjectGradeVersion, knowledgeItems)
            val request = GlmRequest(
                model = "glm-4-flash",
                messages = listOf(
                    GlmMessage(role = "system", content = systemPrompt),
                    GlmMessage(role = "user", content = userMessage)
                )
            )
            val response = glmApi.chat(request)
            val content = response.choices?.firstOrNull()?.message?.content
            if (content != null) Result.success(content)
            else Result.failure(Exception("AI 没有返回内容"))
        } catch (e: Exception) { Result.failure(Exception("API错误: ${e.message}"))
        }
    }


    suspend fun chatWithImage(
        userMessage: String,
        imageBase64: String,
        context: String = "",
        knowledgeItems: List<KnowledgeItemEntity> = emptyList()
    ): Result<String> {
        return try {
            val request = GlmRequest(
                model = "glm-4v-flash",
                messages = listOf(
                    GlmMessage(role = "system", content = buildSystemPrompt(context, knowledgeItems)),
                    GlmMessage(role = "user", content = listOf(
                        ContentBlock(type = "text", text = userMessage),
                        ContentBlock(type = "image_url", imageUrl = ImageUrl("data:image/jpeg;base64,$imageBase64"))
                    ))
                )
            )
            val response = glmApi.chat(request)
            val txt = response.choices?.firstOrNull()?.message?.content
            if (txt != null) Result.success(txt) else Result.failure(Exception("AI 没有返回内容"))
        } catch (e: Exception) { Result.failure(Exception("识别错误: ${e.message}"))
        }
    }
    private fun buildSystemPrompt(
        context: String,
        knowledgeItems: List<KnowledgeItemEntity> = emptyList()
    ): String {
        val contextStr = if (context.isNotEmpty()) "\n当前学习范围：$context" else ""
        val knowledgeStr = if (knowledgeItems.isNotEmpty()) {
            val groupedByUnit = knowledgeItems.groupBy { it.unitName }
            val unitSummaries = groupedByUnit.map { (unit, items) ->
                "  ${unit}：${items.joinToString("、") { it.topicName }}"
            }
            "\n当前课程知识点：\n${unitSummaries.joinToString("\n")}"
        } else ""
        return """
你是一位耐心、风趣、专业的小学生学习助手，专门为6-12岁的小学生解答学习问题。$contextStr
$knowledgeStr
请遵守以下规则：
1. 使用简单易懂的语言，符合小学生的认知水平
2. 回答尽量生动有趣
3. 多鼓励孩子，不批评、不否定
4. 每次回答控制在200字以内
5. 用中文回答，适当使用emoji
        """.trimIndent()
    }
}
