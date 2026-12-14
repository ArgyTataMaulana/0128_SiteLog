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

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false
)

class LoginViewModel(
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, generalError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, generalError = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun clearGeneralError() {
        _uiState.update { it.copy(generalError = null) }
    }

    fun login(onSuccess: () -> Unit) {
        val current = _uiState.value
        val emailTrim = current.email.trim()

        var emailErr: String? = null
        var passErr: String? = null

        if (emailTrim.isEmpty()) {
            emailErr = "Email wajib diisi"
        } else if (!Patterns.EMAIL_ADDRESS.matcher(emailTrim).matches()) {
            emailErr = "Format email tidak valid"
        }

        if (current.password.isEmpty()) {
            passErr = "Kata sandi wajib diisi"
        }

        if (emailErr != null || passErr != null) {
            _uiState.update { it.copy(emailError = emailErr, passwordError = passErr, generalError = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, emailError = null, passwordError = null, generalError = null) }
            when (val result = repositoryAuth.login(emailTrim, current.password)) {
                is AuthResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, password = "") }
                    onSuccess()
                }
                is AuthResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            emailError = result.fieldErrors["email"],
                            passwordError = result.fieldErrors["password"],
                            generalError = if (result.fieldErrors.isEmpty()) result.message else null
                        )
                    }
                }
            }
        }
    }
}
