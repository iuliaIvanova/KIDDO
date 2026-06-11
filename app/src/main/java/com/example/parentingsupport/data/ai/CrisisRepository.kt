package com.example.parentingsupport.data.ai

class CrisisRepository {

    suspend fun getHelp(situation: String): String {
        val response = StoryRetrofitInstance.api.generateCrisisHelp(
            CrisisRequest(situation = situation)
        )
        return response.response ?: response.answer.orEmpty()
    }
}
