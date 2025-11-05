package com.example.ii1task

import Utils.parseContentToAiResponse
import kotlinx.serialization.Serializable

@Serializable
data class Message(val role: String, val content: String)

@Serializable
data class Thinking(val type: String)

@Serializable
data class ChatRequest(
    val model: String,
    val messages: List<Message>,
    val thinking: Thinking,
    val maxTokens: Int,
    val temperature: Double
)

@Serializable
data class ChatResponse(
    val id: String? = null,
    val choices: List<Choice>? = null
)
@Serializable
data class Choice(val index: Int, val message: Message?)

@Serializable
data class AiResponse(
    val text: String,
    val urls: List<String>
)

fun Message.asAiResponseOrNull(): AiResponse? =
    parseContentToAiResponse(this.content)

fun AiResponse.toFormattedText(): String {
    val sb = StringBuilder()

    // Добавляем основной текст
    sb.appendLine("Ответ:")
    sb.appendLine()
    sb.appendLine(text.trim())

    // Добавляем ссылки, если они есть
    if (!urls.isNullOrEmpty()) {
        sb.appendLine()
        sb.appendLine("Источники:")

        urls.forEachIndexed { index, url ->
            sb.appendLine("${index + 1}. $url")
        }
    }

    return sb.toString().trimEnd()
}