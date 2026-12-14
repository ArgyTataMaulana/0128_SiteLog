package com.argy.sitelog.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.argy.sitelog.repositori.AuthResult
import com.argy.sitelog.repositori.RepositoryAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val specialization: String = "Umum/Logistik",
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val specializationError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false
)

class RegisterViewModel(
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, nameError = null, generalError = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, generalError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, generalError = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun onSpecializationChange(value: String) {
        _uiState.update { it.copy(specialization = value, specializationError = null, generalError = null) }
    }

    fun register(onSuccess: (String) -> Unit) {
        val current = _uiState.value
        val nameTrim = current.name.trim()
        val emailTrim = current.email.trim()

        var nameErr: String? = null
        var emailErr: String? = null
        var passErr: String? = null
        var specErr: String? = null

        if (nameTrim.isEmpty()) {
            nameErr = "Nama lengkap wajib diisi"
        }

        if (emailTrim.isEmpty()) {
            emailErr = "Email wajib diisi"
        } else if (!Patterns.EMAIL_ADDRESS.matcher(emailTrim).matches()) {
            emailErr = "Format email tidak valid"
        }

        if (current.password.isEmpty()) {
            passErr = "Kata sandi wajib diisi"
        } else if (current.password.length < 8) {
            passErr = "Kata sandi minimal 8 karakter"
        }

        if (current.specialization !in PILIHAN_SPESIALISASI) {
            specErr = "Pilih spesialisasi lapangan yang valid"
        }

        if (nameErr != null || emailErr != null || passErr != null || specErr != null) {
            _uiState.update {
                it.copy(
                    nameError = nameErr,
                    emailError = emailErr,
                    passwordError = passErr,
                    specializationError = specErr,
                    generalError = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    nameError = null,
                    emailError = null,
                    passwordError = null,
                    specializationError = null,
                    generalError = null
                )
            }
            when (val result = repositoryAuth.register(nameTrim, emailTrim, current.password, current.specialization)) {
                is AuthResult.Success -> {
                    _uiState.update { RegisterUiState() }
                    onSuccess("Registrasi akun Crew berhasil. Silakan masuk dengan akun Anda.")
                }
                is AuthResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            nameError = result.fieldErrors["name"],
                            emailError = result.fieldErrors["email"],
                            passwordError = result.fieldErrors["password"],
                            specializationError = result.fieldErrors["specialization"],
                            generalError = if (result.fieldErrors.isEmpty()) result.message else null
                        )
                    }
                }
            }
        }
    }

    companion object {
        val PILIHAN_SPESIALISASI = listOf(
            "Struktur Fisik",
            "K3 Safety",
            "Umum/Logistik"
        )
    }
}
