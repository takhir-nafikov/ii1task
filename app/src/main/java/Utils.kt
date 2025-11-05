import com.example.ii1task.AiResponse
import kotlinx.serialization.json.Json


object Utils {
    fun parseContentToAiResponse(content: String): AiResponse? {
        try {
            // Убираем Markdown-разметку и лишние переводы строк
            val cleaned = content
                .replace("```json", "")
                .replace("```", "")
                .trim()

            // Пробуем десериализовать внутренний JSON
            return Json.decodeFromString<AiResponse>(cleaned)
        } catch (e: Exception) {
            println("Ошибка парсинга content: ${e.message}")
            return null
        }
    }
}