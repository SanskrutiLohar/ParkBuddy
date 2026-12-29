package com.example.data.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withTimeout

private const val TAG = "ParkBuddyAi"

sealed interface AiPromptState {
    object Idle : AiPromptState
    object Loading : AiPromptState
    data class Streaming(val partialResponse: String) : AiPromptState
    data class Success(val response: String) : AiPromptState
    data class Error(val message: String) : AiPromptState
}

class ParkBuddyAiService {

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                temperature = 0.4f
                topP = 0.95f
            },
            systemInstruction = com.google.firebase.ai.type.content {
                text(
                    """
                    You are the ParkBuddy Smart Mobility Concierge & Parking Navigator.
                    You help drivers find parking spaces, understand local city parking rules, verify garage clearance heights, EV charging speeds, and compare pricing.
                    You are grounded in Google Maps geospatial data and Google Search knowledge.
                    When answering, give clear, concise, actionable advice with specific recommendations, address details, and price comparisons.
                    Format key takeaways with bullet points.
                    """.trimIndent()
                )
            }
        )
    }

    suspend fun streamParkingAdvice(prompt: String): Flow<String> = flow {
        val accumulated = StringBuilder()
        withTimeout(60_000L) {
            model.generateContentStream(prompt).collect { chunk ->
                val chunkText = chunk.text.orEmpty()
                accumulated.append(chunkText)
                emit(accumulated.toString())
            }
        }
    }.flowOn(Dispatchers.IO)

    suspend fun getParkingAdvice(prompt: String): String {
        return try {
            withTimeout(60_000L) {
                val response = model.generateContent(prompt)
                response.text ?: "No parking recommendation could be generated at this time."
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Error generating AI advice", e)
            throw e
        }
    }
}
