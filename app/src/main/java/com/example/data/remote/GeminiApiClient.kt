package com.example.data.remote

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @Json(name = "text") val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @Json(name = "parts") val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>? = null
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiApiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create())
        .build()

    val service: GeminiApiService = retrofit.create(GeminiApiService::class.java)

    suspend fun generateSlogan(prompt: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "CHOOSE PATIENCE.\nSABR & GRAVITY."
        }

        val formattedPrompt = """
            You are a lead copywriter and streetwear designer for luxeve.MJ, a premium custom t-shirt brand.
            Generate a very short, ultra-cool, bold, minimal, or streetwear-themed t-shirt slogan or text based on this theme: '$prompt'.
            Rules:
            1. Keep it extremely short (1 to 5 words max).
            2. The slogan should look amazing when printed on a minimal t-shirt.
            3. It could be in English, uppercase, elegant, or containing Urdu romanized expressions if requested.
            4. Output ONLY the t-shirt text, nothing else. No quotation marks, no explanations, no chat preamble.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = formattedPrompt)))
            ),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = "You output ONLY the t-shirt printed text. No markdown, no quotes.")))
        )

        return try {
            val response = service.generateContent(apiKey, request)
            val result = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text?.trim()
            if (!result.isNullOrEmpty()) {
                result.replace("\"", "") // Remove any quotes the model generated
            } else {
                "STREET WEAR REBEL"
            }
        } catch (e: Exception) {
            "Error: Could not generate text (check network or API Key)."
        }
    }
}
