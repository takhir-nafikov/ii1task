package com.example.ii1task

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.engine.cio.endpoint
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class Server {
    val key = BuildConfig.API_KEY
    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(
                Json {
                    prettyPrint = true
                    ignoreUnknownKeys = true   // игнорировать лишние поля в ответе
                    encodeDefaults = true      // сериализовать значения по умолчанию
                    explicitNulls = false      // не писать null поля
                }
            )
        }
        install(HttpTimeout) {
            // не ограничивать длительность запроса (полезно для stream=true)
            requestTimeoutMillis = 100_000L
            // дать время на TCP/TLS рукопожатие
            connectTimeoutMillis = 30_000
        }
        install(Logging) {
            logger = Logger.Companion.SIMPLE      // или кастомный логгер (см. ниже)
            level  = LogLevel.ALL       // NONE | INFO | HEADERS | BODY | ALL
            // Скрыть токены и т.п.
            sanitizeHeader { it.equals("Authorization", ignoreCase = true) }
        }
        engine {
            // запас на уровень движка
            requestTimeout = 0 // 0 = бесконечно для CIO
            endpoint {
                connectTimeout = 30_000
                keepAliveTime = 30_000
                maxConnectionsPerRoute = 100
                pipelineMaxSize = 20
            }
        }
    }

    suspend fun setRequest(text: String): ChatResponse {
        val request = prepareRequest()
        val newReq = request.copy(messages = request.messages.toMutableList().apply { add(Message("user", text)) })
        val res: ChatResponse = client.post {
            url("https://api.z.ai/api/coding/paas/v4/chat/completions")
            header(HttpHeaders.Authorization, "Bearer $key")
            contentType(ContentType.Application.Json)
            setBody(newReq)
        }.body()
        return res
    }

    private fun prepareRequest(): ChatRequest {
        return ChatRequest(
            model = "glm-4.6",
            messages = listOf(
                Message(
                    role = "system",
                    content = """Ты специалист в обучении, изучаешь новые способы эффективной учебы.
                        |Твои ответы лаконичныи и не содержат лишнего описания. Ты обосновывыешь свои ответы ссылками на иследования.
                        |Ответ приходит в формате JSON со следующией структурой: 
                        |{
                        |   "text": "*здесь твой ответ*",
                        |   "urls": [*здесь массив ссылок на публикации или иследованния*]
                        |}
                        |
                        |Массив ссылок может состоять из одного элемента. Если же твой ответ не может подтвердить себя какими либо ссылками, то ответ должен быть
                        |следующим: 
                        |{
                        |   "text": "достоверной информации нет",
                        |   "urls": []
                        |}
                    """.trimMargin()
                )
            ),
            thinking = Thinking("disabled"),
            maxTokens = 2048,
            temperature = 1.0
        )
    }
}