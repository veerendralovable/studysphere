package com.example.services

import com.squareup.moshi.JsonClass
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiPart(val text: String)

@JsonClass(generateAdapter = true)
data class GeminiContent(val parts: List<GeminiPart>)

@JsonClass(generateAdapter = true)
data class GeminiRequest(val contents: List<GeminiContent>)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(val content: GeminiContent)

@JsonClass(generateAdapter = true)
data class GeminiResponse(val candidates: List<GeminiCandidate>?)

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiService {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val api: GeminiApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApi::class.java)
    }

    suspend fun generateMotivationalInsight(
        username: String,
        university: String,
        xp: Int,
        level: Int,
        streak: Int,
        activeRoom: String,
        currentGoal: String
    ): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "GEMINI_API_KEY") {
            return "🔥 Perfect your concentration! You have gained $xp XP and are on a $streak day streak. Study hard like a Stanford student in $activeRoom!"
        }

        val prompt = """
            You are "StudySphere AI Coach", a brilliant companion designed to inspire users in deep concentration.
            Current Student Stats:
            - Name: $username
            - University: $university
            - XP Score: $xp (Level $level)
            - Focus Streak: $streak days
            - Active Room: $activeRoom
            - Current Goal: $currentGoal

            Generate a concise, highly motivational productivity tip or deep-work insight targeted to this student.
            Keep it to 2 sentences maximum. Refrain from listing coordinates, files, or using dry developer jargon. Focus on encouragement and high-performance study techniques.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(
                        GeminiPart(text = prompt)
                    )
                )
            )
        )

        return try {
            val response = api.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text?.trim()
                ?: "🌟 Excellence is achieved through consistency. Keep focusing, $username!"
        } catch (e: Exception) {
            "⚡ Great efforts lead to victory. Keep up the high flow state!"
        }
    }
}
