package com.example.parentingsupport.data.ai

import retrofit2.http.Body
import retrofit2.http.POST

interface StoryApi {

    @POST("generate-story")
    suspend fun generateStory(
        @Body request: StoryRequest
    ): StoryResponse

    @POST("generate-crisis-help")
    suspend fun generateCrisisHelp(
        @Body request: CrisisRequest
    ): CrisisResponse

    @POST("generate-ai-coach")
    suspend fun generateAiCoachAnswer(
        @Body request: AiCoachRequest
    ): AiCoachResponse
}
