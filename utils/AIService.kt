package com.example.ecoscoremobile.utils

import com.google.ai.client.generativeai.GenerativeModel
import android.util.Log
object AIService {

    private const val API_K = "Please enter YOUR(!!) key."

    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = API_K
    )

    suspend fun getAdvice(
        air: Float, noise: Float, traffic: Float,
        water: Float, waste: Float, isNight: Boolean
    ): String {
        val timeOfDay = if (isNight) "night" else "day"
        val prompt = """
            You are an environmental health assistant. 
            Current stats (0-100 score, higher is better):
            - Air Quality: $air
            - Noise Level: $noise
            - Traffic: $traffic
            - Water Quality: $water
            - Waste Mgmt: $waste
            Time: $timeOfDay.
            Say 2 small sentences how this can affect your health(brain, heart attack and so on) based on the worst factor.
            
            Give one short, specific ecology recommendation (max 15 words) based on the worst factor. 
            Be helpful and scientific.
        """.trimIndent()

        return try {
            val response = generativeModel.generateContent(prompt)
            response.text ?: "Check your environment carefully."
        } catch (e: Exception) {

            Log.e("EcoScoreAI", "Error calling AI: ${e.message}", e)

            "Standard advice: Stay safe and monitor levels."
        }
    }
}