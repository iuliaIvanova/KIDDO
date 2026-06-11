package com.example.parentingsupport.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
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
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class RegisterViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    fun setFirstName(v: String) = _uiState.update { it.copy(firstName = v) }
    fun setLastName(v: String) = _uiState.update { it.copy(lastName = v) }
    fun setAcceptTerms(v: Boolean) = _uiState.update { it.copy(acceptTerms = v) }
    fun setAcceptMarketing(v: Boolean) = _uiState.update { it.copy(acceptMarketing = v) }

    fun setEmail(v: String) = _uiState.update { it.copy(email = v.trim()) }
    fun setPassword(v: String) = _uiState.update { it.copy(password = v) }

    fun canGoFromNameStep(): Boolean {
        val s = _uiState.value
        return s.firstName.isNotBlank() &&
                s.lastName.isNotBlank() &&
                s.acceptTerms &&
                s.acceptMarketing
    }

    private fun expectedDigitsForPrefix(prefix: String): Int {
        return when (prefix.trim()) {
            "+40" -> 9
            "+373" -> 8
            "+36" -> 9
            "+39" -> 10
            else -> 9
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
        val digits = v.filter { it.isDigit() }.take(expected)
        _uiState.update { it.copy(phoneNumber = digits) }
    }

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

    fun setProfileType(v: ProfileType) = _uiState.update { it.copy(profileType = v) }

    fun canFinishEmailStep(): Boolean {
        val s = _uiState.value
        return s.email.isNotBlank() &&
                s.password.length >= 8
    }
    fun clearError() {
        _uiState.update {
            it.copy(errorMessage = null)
        }
    }

    fun registerUser(onSuccess: () -> Unit) {
        val s = _uiState.value

        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null
            )
        }

        auth.createUserWithEmailAndPassword(
            s.email.trim(),
            s.password
        ).addOnSuccessListener { result ->

            val uid = result.user?.uid

            if (uid == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "The acccount could not be created."
                    )
                }
                return@addOnSuccessListener
            }

            val userData = hashMapOf(
                "uid" to uid,
                "firstName" to s.firstName.trim(),
                "lastName" to s.lastName.trim(),
                "phonePrefix" to s.phonePrefix.trim(),
                "phoneNumber" to s.phoneNumber.trim(),
                "fullPhone" to "${s.phonePrefix}${s.phoneNumber}",
                "profileType" to (s.profileType?.name ?: ""),
                "email" to s.email.trim(),
                "acceptTerms" to s.acceptTerms,
                "acceptMarketing" to s.acceptMarketing
            )

            firestore.collection("users")
                .document(uid)
                .set(userData)
                .addOnSuccessListener {
                    _uiState.update { it.copy(isLoading = false) }
                    onSuccess()
                }
                .addOnFailureListener { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message ?: "Datele nu au putut fi salvate."
                        )
                    }
                }

        }.addOnFailureListener { e ->
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Contul nu a putut fi creat."
                )
            }
        }
    }
}

