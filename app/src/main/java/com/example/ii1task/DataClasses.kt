package com.example.ii1task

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