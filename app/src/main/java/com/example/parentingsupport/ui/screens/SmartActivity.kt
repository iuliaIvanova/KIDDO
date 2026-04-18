package com.example.parentingsupport.ui.screens

data class SmartActivity(
    val id: String,
    val title: String,
    val emoji: String,
    val category: String,
    val minAge: Int,
    val maxAge: Int,
    val tags: List<String>,
    val duration: String,
    val materials: List<String>,
    val goal: String,
    val baseDescription: String,
    val childHook: String
)