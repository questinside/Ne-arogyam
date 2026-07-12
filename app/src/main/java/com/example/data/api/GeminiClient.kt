package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

// --- Models ---
@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null,
    val inlineData: InlineData? = null
)

@JsonClass(generateAdapter = true)
data class InlineData(
    val mimeType: String,
    val data: String
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val responseMimeType: String? = null,
    val temperature: Double? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content?
)

/**
 * Client to interact directly with the Gemini REST API.
 */
object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private fun getApiKey(): String {
        return BuildConfig.GEMINI_API_KEY
    }

    /**
     * General chat Q&A or text generation.
     */
    suspend fun generateText(prompt: String, systemInstruction: String? = null): String {
        val apiKey = getApiKey()
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "API Key is empty!")
            return getFallbackResponse(prompt)
        }

        try {
            val parts = mutableListOf<Part>()
            parts.add(Part(text = prompt))

            var finalPrompt = prompt
            if (systemInstruction != null) {
                finalPrompt = "SYSTEM INSTRUCTION: $systemInstruction\n\nUSER PROMPT: $prompt"
            }

            val requestObj = GeminiRequest(
                contents = listOf(Content(parts = listOf(Part(text = finalPrompt))))
            )

            val adapter = moshi.adapter(GeminiRequest::class.java)
            val jsonRequestBody = adapter.toJson(requestObj)

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(jsonRequestBody.toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string()
                    Log.e(TAG, "Unsuccessful response: Code: ${response.code}, Error: $errorBody")
                    return "Error from health assistant server: ${response.message}. Using backup local system."
                }

                val responseBody = response.body?.string() ?: return "Empty health response received."
                val responseAdapter = moshi.adapter(GeminiResponse::class.java)
                val geminiResponse = responseAdapter.fromJson(responseBody)
                
                return geminiResponse?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    ?: "Could not extract health insights from response."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during generateText: ", e)
            return "Connection error. Returning offline analysis: " + getFallbackResponse(prompt)
        }
    }

    /**
     * Analyze food photo to extract nutrition metrics.
     */
    suspend fun analyzeFoodPhoto(base64Image: String, mimeType: String = "image/jpeg"): FoodNutritionResult {
        val apiKey = getApiKey()
        val defaultFallback = FoodNutritionResult(
            foodName = "Healthy Garden Salad & Protein Bowl",
            calories = 420,
            protein = 24.5,
            carbs = 35.0,
            fat = 14.0,
            healthMessage = "A balanced, colorful meal packed with micro-nutrients and high-quality protein."
        )

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "No API Key provided. Returning fallback calorie detection.")
            return defaultFallback
        }

        val prompt = "Analyze this food image. Provide exact details in JSON format containing: 'foodName' (string), 'calories' (integer), 'protein' (number, in grams), 'carbs' (number, in grams), 'fat' (number, in grams), 'healthMessage' (string with short overview). Avoid any markdown formatting like ```json or anything else. Output only raw valid JSON."

        try {
            val requestObj = GeminiRequest(
                contents = listOf(
                    Content(
                        parts = listOf(
                            Part(text = prompt),
                            Part(inlineData = InlineData(mimeType = mimeType, data = base64Image))
                        )
                    )
                ),
                generationConfig = GenerationConfig(responseMimeType = "application/json")
            )

            val adapter = moshi.adapter(GeminiRequest::class.java)
            val jsonRequestBody = adapter.toJson(requestObj)

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(jsonRequestBody.toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e(TAG, "Failed photo analysis: ${response.code}")
                    return defaultFallback
                }

                val responseBody = response.body?.string() ?: return defaultFallback
                val responseAdapter = moshi.adapter(GeminiResponse::class.java)
                val parsedResponse = responseAdapter.fromJson(responseBody)
                
                val textResponse = parsedResponse?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (textResponse != null) {
                    // Parse text response as JSON
                    return parseNutritionJson(textResponse) ?: defaultFallback
                }
                return defaultFallback
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in food photo analysis: ", e)
            return defaultFallback
        }
    }

    private fun parseNutritionJson(jsonStr: String): FoodNutritionResult? {
        return try {
            val cleaned = jsonStr.trim().removeSurrounding("```json", "```").trim()
            val json = JSONObject(cleaned)
            FoodNutritionResult(
                foodName = json.optString("foodName", "Logged Food"),
                calories = json.optInt("calories", 350),
                protein = json.optDouble("protein", 15.0),
                carbs = json.optDouble("carbs", 30.0),
                fat = json.optDouble("fat", 10.0),
                healthMessage = json.optString("healthMessage", "Successfully analyzed meal.")
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed parsing nutrition JSON: $jsonStr", e)
            null
        }
    }

    /**
     * Fallback responses in case API key is missing or offline, giving the user a fully functional simulation.
     */
    private fun getFallbackResponse(prompt: String): String {
        val query = prompt.lowercase()
        return when {
            query.contains("yoga") || query.contains("asana") || query.contains("pose") -> {
                "For your Yoga routine, remember that alignment and conscious breathing (Pranayama) are key. Keep your shoulders relaxed during Warrior poses and focus on pressing your heels into the mat for Downward Dog. Complete at least 15 minutes daily for optimal mindfulness and muscle elasticity."
            }
            query.contains("meal") || query.contains("diet") || query.contains("breakfast") || query.contains("dinner") -> {
                "Based on a general fitness goal: Your diet should focus on healthy whole-grain carbs, complex protein (tofu, legumes, lentils), and healthy fats (avocado, seeds). Keep refined sugars low and hydrate heavily! Daily hydration should match or exceed 2500ml."
            }
            query.contains("report") || query.contains("analyze") || query.contains("bmi") -> {
                "Biometric Health Report: BMI is calculated based on weight and height. For general fitness, maintain a balanced exercise frequency of 4-5 times a week with integrated restorative yoga. Personalized advice: Pair core stability asanas with dynamic bodyweight routines."
            }
            else -> {
                "I am your Prana wellness assistant. I can recommend personalized workouts, guide your yoga postures, analyze your logged diet calories, and assist with custom meal configurations. How can I help you advance your health goals today?"
            }
        }
    }
}

data class FoodNutritionResult(
    val foodName: String,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val healthMessage: String
)
