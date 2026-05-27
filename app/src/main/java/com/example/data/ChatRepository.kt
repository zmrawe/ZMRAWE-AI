package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class ChatRepository(private val chatDao: ChatDao) {

    val allSessions: Flow<List<ChatSessionEntity>> = chatDao.getAllSessions()

    fun getMessagesForSession(sessionId: Long): Flow<List<ChatMessageEntity>> {
        return chatDao.getMessagesForSession(sessionId)
    }

    suspend fun createNewSession(title: String): Long = withContext(Dispatchers.IO) {
        chatDao.insertSession(ChatSessionEntity(title = title))
    }

    suspend fun updateSessionTitle(id: Long, title: String) = withContext(Dispatchers.IO) {
        chatDao.updateSessionTitle(id, title)
    }

    suspend fun deleteSession(id: Long) = withContext(Dispatchers.IO) {
        chatDao.deleteSessionById(id)
    }

    suspend fun clearAllHistory() = withContext(Dispatchers.IO) {
        chatDao.deleteAllSessions()
    }

    suspend fun saveUserMessage(sessionId: Long, content: String): Long = withContext(Dispatchers.IO) {
        chatDao.insertMessage(
            ChatMessageEntity(
                sessionId = sessionId,
                role = "user",
                content = content
            )
        )
    }

    suspend fun saveModelMessage(sessionId: Long, content: String): Long = withContext(Dispatchers.IO) {
        chatDao.insertMessage(
            ChatMessageEntity(
                sessionId = sessionId,
                role = "model",
                content = content
            )
        )
    }

     /**
     * Sends a message to the chosen AI provider (Gemini or OpenAI) with the selected model.
     * Automatically saves both the user request and AI response into the database.
     */
    suspend fun getAiResponse(
        sessionId: Long,
        userPrompt: String,
        provider: String,
        model: String,
        appLanguage: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            // First, save the user message to the database
            saveUserMessage(sessionId, userPrompt)

            // Retrieve conversational history of this session from database
            val history = chatDao.getMessagesForSession(sessionId).first()

            val systemPromptStr = if (appLanguage == "ar") {
                "أنت مساعد ذكاء اصطناعي ذكي ومحترف ومبهر للغاية باللغة العربية تدعى 'ZMRAWE Ai'. " +
                "أنت مبرمج ومطور بواسطة ZMRAWE لتقديم أفضل تجربة محادثة ممكنة ذكية ومنظمة. " +
                "أجب دائماً باللغة العربية الفصحى بشكل ممتع وسهل ومفهوم مالم يطلب منك المبرمج أو المستخدم غير ذلك. " +
                "أنت تدعم حالياً كلاً من نماذج Gemini المتطورة ونماذج OpenAI GPT المبتكرة."
            } else {
                "You are 'ZMRAWE Ai', a highly intelligent, professional, and impressive AI assistant developed by ZMRAWE. " +
                "Respond to the user in the language of their preference: '$appLanguage'. " +
                "Always communicate in a clear, highly precise, helpful, and friendly conversational manner. " +
                "If the user prompts you in any other language, seamlessly match and reply in that language. " +
                "You support both advanced Gemini and OpenAI GPT models."
            }

            val resultText: String? = if (provider == SettingsManager.PROVIDER_GEMINI) {
                // --- Gemini REST Processing ---
                val turns = history.map { entity ->
                    ContentTurn(
                        role = entity.role,
                        parts = listOf(Part(text = entity.content))
                    )
                }

                // Retrieve key
                val apiKey = BuildConfig.GEMINI_API_KEY
                if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                    throw IllegalStateException("مفتاح API الخاص بـ Gemini غير مهيأ. يرجى تهيئته عبر لوحة Secrets.")
                }

                val request = GenerateContentRequest(
                    contents = turns,
                    systemInstruction = ContentTurn(
                        role = "user",
                        parts = listOf(Part(text = systemPromptStr))
                    ),
                    generationConfig = GenerationConfig(temperature = 0.7f)
                )

                // Call dynamic gemini endpoint
                val response = RetrofitClient.geminiService.generateContent(model, apiKey, request)
                response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            } else {
                // --- OpenAI GPT REST Processing ---
                val openAiMessages = ArrayList<OpenAiMessage>()
                // Append system instructions first
                openAiMessages.add(OpenAiMessage(role = "system", content = systemPromptStr))
                // Append historical conversation turns
                history.forEach { entity ->
                    val openAiRole = if (entity.role == "model") "assistant" else "user"
                    openAiMessages.add(OpenAiMessage(role = openAiRole, content = entity.content))
                }

                // Retrieve key
                val apiKey = BuildConfig.OPENAI_API_KEY
                if (apiKey.isEmpty() || apiKey == "MY_OPENAI_API_KEY") {
                    throw IllegalStateException("مفتاح API الخاص بـ OpenAI غير مهيأ. يرجى تهيئته عبر لوحة Secrets.")
                }

                val request = OpenAiRequest(
                    model = model,
                    messages = openAiMessages,
                    temperature = 0.7f
                )

                val bearerToken = "Bearer $apiKey"
                val response = RetrofitClient.openAiService.generateChatCompletion(bearerToken, request)
                
                if (response.error != null) {
                    throw Exception("OpenAI Error: ${response.error.message}")
                }
                response.choices?.firstOrNull()?.message?.content
            }

            if (resultText != null) {
                // Save AI response to database
                saveModelMessage(sessionId, resultText)

                // Auto update session title if it's the first message
                if (history.size <= 2) {
                    val summaryTitle = if (userPrompt.length > 30) {
                        userPrompt.take(27) + "..."
                    } else {
                        userPrompt
                    }
                    updateSessionTitle(sessionId, summaryTitle)
                }

                Result.success(resultText)
            } else {
                val errorMsg = if (appLanguage == "ar") {
                    "استلمنا استجابة فارغة من خادم الذكاء الاصطناعي."
                } else {
                    "Empty response received from the AI server."
                }
                Log.e("ChatRepository", errorMsg)
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Log.e("ChatRepository", "Error getting response: ${e.message}", e)
            Result.failure(e)
        }
    }
}
