package com.example.parentingsupport.data.ai

data class StoryRequest(
    val prompt: String,
    val childName: String = "",
    val age: String = ""
)