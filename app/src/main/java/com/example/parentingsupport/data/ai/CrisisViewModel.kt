package com.example.parentingsupport.ui.viewmodels

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.parentingsupport.data.ai.CrisisRepository
import kotlinx.coroutines.launch

class CrisisViewModel : ViewModel() {

    private val repository = CrisisRepository()

    val message = mutableStateOf("")
    val aiResponse = mutableStateOf("")
    val isLoading = mutableStateOf(false)
    val errorMessage = mutableStateOf<String?>(null)

    fun getHelpNow() {
        if (message.value.isBlank()) {
            errorMessage.value = "Please describe what is happening."
            return
        }

        isLoading.value = true
        errorMessage.value = null
        aiResponse.value = ""

        viewModelScope.launch {
            try {
                val result = repository.getHelp(message.value.trim())
                aiResponse.value = result
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Something went wrong."
            } finally {
                isLoading.value = false
            }
        }
    }

    fun setQuickTopic(text: String) {
        message.value = text
    }
}