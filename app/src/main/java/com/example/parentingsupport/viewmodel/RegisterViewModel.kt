package com.example.parentingsupport.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

enum class ProfileType { PARENT, BABYSITTER }

data class RegisterUiState(
    val firstName: String = "",
    val lastName: String = "",
    val acceptTerms: Boolean = false,
    val acceptMarketing: Boolean = false,

    val phonePrefix: String = "+40",
    val phoneNumber: String = "",

    val profileType: ProfileType? = null,
    val email: String = "",
    val password: String = "",
)

class RegisterViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState

    // -------------------------
    // Name + checkboxes
    // -------------------------
    fun setFirstName(v: String) = _uiState.update { it.copy(firstName = v) }
    fun setLastName(v: String) = _uiState.update { it.copy(lastName = v) }
    fun setAcceptTerms(v: Boolean) = _uiState.update { it.copy(acceptTerms = v) }
    fun setAcceptMarketing(v: Boolean) = _uiState.update { it.copy(acceptMarketing = v) }
    fun setEmail(v: String) = _uiState.update { it.copy(email = v.trim()) }
    fun setPassword(v: String) = _uiState.update { it.copy(password = v) }
    // ✅ ai cerut "toate bifate"
    fun canGoFromNameStep(): Boolean {
        val s = _uiState.value
        return s.firstName.isNotBlank() &&
                s.lastName.isNotBlank() &&
                s.acceptTerms &&
                s.acceptMarketing
    }

    // -------------------------
    // Phone validation by prefix
    // -------------------------
    private fun expectedDigitsForPrefix(prefix: String): Int {
        return when (prefix.trim()) {
            "+40" -> 9   // România (ex: 7xxxxxxxx)
            "+373" -> 8  // Moldova (exemplu)
            "+36" -> 9   // Ungaria (exemplu)
            "+39" -> 10  // Italia (exemplu)
            else -> 9    // default (poți schimba)
        }
    }

    fun phoneExpectedDigits(): Int = expectedDigitsForPrefix(_uiState.value.phonePrefix)

    fun setPhonePrefix(v: String) {
        val expected = expectedDigitsForPrefix(v)
        _uiState.update {
            it.copy(
                phonePrefix = v,
                phoneNumber = it.phoneNumber.filter(Char::isDigit).take(expected)
            )
        }
    }

    fun setPhoneNumber(v: String) {
        val expected = expectedDigitsForPrefix(_uiState.value.phonePrefix)
        val digits = v.filter { it.isDigit() }.take(expected) // ✅ taie automat la maxim
        _uiState.update { it.copy(phoneNumber = digits) }
    }

    // Mesaj modern pentru UI
    fun phoneError(): String? {
        val digits = _uiState.value.phoneNumber.filter { it.isDigit() }
        if (digits.isBlank()) return null

        val expected = expectedDigitsForPrefix(_uiState.value.phonePrefix)
        return when {
            digits.length < expected -> "Numărul este prea scurt (trebuie $expected cifre)."
            digits.length > expected -> "Numărul este prea lung (trebuie $expected cifre)."
            else -> null
        }
    }

    fun isPhoneValid(): Boolean {
        val expected = phoneExpectedDigits()
        val digits = _uiState.value.phoneNumber.filter { it.isDigit() }
        return digits.length == expected && phoneError() == null
    }

    fun canGoFromPhoneStep(): Boolean = isPhoneValid()

    // -------------------------
    // Profile
    // -------------------------
    fun setProfileType(v: ProfileType) = _uiState.update { it.copy(profileType = v) }
    fun canFinish(): Boolean = _uiState.value.profileType != null
}