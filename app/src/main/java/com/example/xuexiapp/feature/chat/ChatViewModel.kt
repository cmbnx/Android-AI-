package com.example.xuexiapp.feature.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.xuexiapp.core.database.KnowledgeItemEntity
import com.example.xuexiapp.feature.subject.Subject
import com.example.xuexiapp.feature.subject.TextbookVersion
import com.example.xuexiapp.ai.glm.GlmAiService
import com.example.xuexiapp.knowledge.KnowledgeRepository
import com.example.xuexiapp.knowledge.KnowledgeSeedData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatMessage(val id: String, val content: String, val isUser: Boolean)

data class SubjectSelectionState(
    val subject: Subject = Subject.MATH,
    val grade: Int? = null,
    val textbookVersion: TextbookVersion? = null,
    val unit: String? = null
) {
    val isComplete: Boolean get() = grade != null && textbookVersion != null
}

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val knowledgeRepository: KnowledgeRepository,
    private val glmAiService: GlmAiService
) : ViewModel() {

    private val _subjectState = MutableStateFlow(SubjectSelectionState())
    val subjectState: StateFlow<SubjectSelectionState> = _subjectState.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _knowledgeItems = MutableStateFlow<List<KnowledgeItemEntity>>(emptyList())
    val knowledgeItems: StateFlow<List<KnowledgeItemEntity>> = _knowledgeItems.asStateFlow()

    init {
        seedDatabaseIfEmpty()
        _messages.value = listOf(
            ChatMessage("welcome", "你好呀！👋 我是你的 AI 学习助手。\n\n请先选择年级和教材版本，就可以开始学习啦！", false)
        )
    }

    fun setSubject(subject: Subject) {
        _subjectState.value = _subjectState.value.copy(subject = subject)
    }

    fun setGrade(grade: Int) {
        _subjectState.value = _subjectState.value.copy(grade = grade, textbookVersion = null, unit = null)
    }

    fun setTextbookVersion(version: TextbookVersion) {
        _subjectState.value = _subjectState.value.copy(textbookVersion = version)
        loadKnowledge()
    }

    fun confirmSelection() {
        val s = _subjectState.value
        if (s.grade == null || s.textbookVersion == null) return
        val msg = ChatMessage(
            id = "sys-${System.currentTimeMillis()}",
            content = "已设置：${s.subject.displayName} · ${s.grade}年级 · ${s.textbookVersion.displayName}",
            isUser = false
        )
        _messages.value = _messages.value + msg
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        val s = _subjectState.value
        _messages.value = _messages.value + ChatMessage("u-${System.currentTimeMillis()}", text, true)

        val contextStr = if (s.isComplete) {
            "${s.subject.displayName} · ${s.grade}年级 · ${s.textbookVersion?.displayName}"
        } else ""

        val placeholderId = "ai-${System.currentTimeMillis()}"
        _messages.value = _messages.value + ChatMessage(placeholderId, "思考中...", false)

        viewModelScope.launch {
            val result = glmAiService.chat(text, contextStr, _knowledgeItems.value)
            val reply = result.getOrElse { e -> "抱歉，${e.message}" }
            val current = _messages.value.toMutableList()
            val idx = current.indexOfFirst { it.id == placeholderId }
            if (idx >= 0) {
                current[idx] = ChatMessage(placeholderId, reply, false)
                _messages.value = current
            }
        }
    }

    private fun loadKnowledge() {
        val s = _subjectState.value
        if (s.grade == null || s.textbookVersion == null) return
        viewModelScope.launch {
            knowledgeRepository.getKnowledge(s.subject.displayName, s.grade, s.textbookVersion.displayName)
                .collect { items -> _knowledgeItems.value = items }
        }
    }

    private fun seedDatabaseIfEmpty() {
        viewModelScope.launch {
            if (knowledgeRepository.isDatabaseEmpty()) {
                knowledgeRepository.insertSeedData(KnowledgeSeedData.sampleData)
            }
        }
    }

    fun analyzeImage(imageBase64: String, prompt: String = "请帮我识别这张图片上的文字和题目，然后解答。") {
        val s = _subjectState.value
        val pid = "ai-${System.currentTimeMillis()}"
        _messages.value = _messages.value + ChatMessage(pid, "正在识别图片...", false)

        val ctx = if (s.isComplete) { "${s.subject.displayName} ${s.grade}年级 ${s.textbookVersion?.displayName}" } else { "" }

        viewModelScope.launch {
            val result = glmAiService.chatWithImage(prompt, imageBase64, ctx, _knowledgeItems.value)
            val reply = result.getOrElse { e -> "抱歉，${e.message}" }
            val cur = _messages.value.toMutableList()
            val idx = cur.indexOfFirst { it.id == pid }
            if (idx >= 0) { cur[idx] = ChatMessage(pid, reply, false); _messages.value = cur }
        }
    }
}
