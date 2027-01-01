package com.example.applytrack_0122.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.applytrack_0122.core.session.SessionSnapshot
import com.example.applytrack_0122.core.session.UserRole
import com.example.applytrack_0122.data.repository.AuthRepository
import com.example.applytrack_0122.data.repository.AuthResult
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val loginEmail: String = "",
    val isRememberedEmail: Boolean = false,
    val loginPassword: String = "",
    val loginEmailError: String? = null,
    val loginPasswordError: String? = null,
    val registerName: String = "",
    val registerEmail: String = "",
    val registerPhone: String = "",
    val registerPassword: String = "",
    val registerConfirmPassword: String = "",
    val registerNameError: String? = null,
    val registerEmailError: String? = null,
    val registerPasswordError: String? = null,
    val registerConfirmError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val currentSession: SessionSnapshot? = null
)

sealed interface AuthUiEvent {
    data object NavigateToStudentDashboard : AuthUiEvent
    data object NavigateToRecruiterDashboard : AuthUiEvent
    data class NavigateToLogin(val infoMessage: String? = null) : AuthUiEvent
}

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        run {
            val savedEmail = authRepository.getLastLoginEmail().orEmpty()
            AuthUiState(
                loginEmail = savedEmail,
                isRememberedEmail = savedEmail.isNotBlank(),
                currentSession = authRepository.getCurrentSession()
            )
        }
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _events = Channel<AuthUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onLoginEmailChanged(value: String) {
        _uiState.update {
            it.copy(
                loginEmail = value,
                isRememberedEmail = false,
                loginEmailError = null,
                errorMessage = null
            )
        }
    }

    fun onLoginPasswordChanged(value: String) {
        _uiState.update { it.copy(loginPassword = value, loginPasswordError = null, errorMessage = null) }
    }

    fun onRegisterNameChanged(value: String) {
        _uiState.update { it.copy(registerName = value, registerNameError = null, errorMessage = null) }
    }

    fun onRegisterEmailChanged(value: String) {
        _uiState.update { it.copy(registerEmail = value, registerEmailError = null, errorMessage = null) }
    }

    fun onRegisterPhoneChanged(value: String) {
        _uiState.update { it.copy(registerPhone = value, errorMessage = null) }
    }

    fun onRegisterPasswordChanged(value: String) {
        _uiState.update { it.copy(registerPassword = value, registerPasswordError = null, errorMessage = null) }
    }

    fun onRegisterConfirmPasswordChanged(value: String) {
        _uiState.update { it.copy(registerConfirmPassword = value, registerConfirmError = null, errorMessage = null) }
    }

    fun fillDemoStudent() {
        _uiState.update {
            it.copy(
                loginEmail = DEMO_STUDENT_EMAIL,
                isRememberedEmail = false,
                loginPassword = DEMO_DEFAULT_PASSWORD,
                loginEmailError = null,
                loginPasswordError = null,
                errorMessage = null
            )
        }
    }

    fun fillDemoRecruiter() {
        _uiState.update {
            it.copy(
                loginEmail = DEMO_RECRUITER_EMAIL,
                isRememberedEmail = false,
                loginPassword = DEMO_DEFAULT_PASSWORD,
                loginEmailError = null,
                loginPasswordError = null,
                errorMessage = null
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }

    fun submitLogin() {
        val state = _uiState.value
        val validation = AuthFormValidator.validateLogin(state.loginEmail, state.loginPassword)
        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    loginEmailError = validation.emailError,
                    loginPasswordError = validation.passwordError,
                    errorMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            when (val result = authRepository.login(state.loginEmail, state.loginPassword)) {
                is AuthResult.Success -> {
                    val session = result.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loginPassword = "",
                            currentSession = session,
                            errorMessage = null
                        )
                    }
                    when (session.role) {
                        UserRole.STUDENT -> _events.send(AuthUiEvent.NavigateToStudentDashboard)
                        UserRole.RECRUITER -> _events.send(AuthUiEvent.NavigateToRecruiterDashboard)
                    }
                }
                is AuthResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loginEmailError = result.fieldErrors["email"],
                            loginPasswordError = result.fieldErrors["password"],
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun submitRegister() {
        val state = _uiState.value
        val validation = AuthFormValidator.validateRegister(
            name = state.registerName,
            email = state.registerEmail,
            password = state.registerPassword,
            passwordConfirmation = state.registerConfirmPassword
        )
        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    registerNameError = validation.nameError,
                    registerEmailError = validation.emailError,
                    registerPasswordError = validation.passwordError,
                    registerConfirmError = validation.confirmError,
                    errorMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            when (
                val result = authRepository.register(
                    name = state.registerName,
                    email = state.registerEmail,
                    password = state.registerPassword,
                    passwordConfirmation = state.registerConfirmPassword,
                    phone = state.registerPhone
                )
            ) {
                is AuthResult.Success -> {
                    val registeredEmail = state.registerEmail.trim()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loginEmail = registeredEmail,
                            loginPassword = "",
                            registerName = "",
                            registerEmail = "",
                            registerPhone = "",
                            registerPassword = "",
                            registerConfirmPassword = "",
                            errorMessage = null,
                            infoMessage = result.data
                        )
                    }
                    _events.send(AuthUiEvent.NavigateToLogin(result.data))
                }
                is AuthResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            registerNameError = result.fieldErrors["name"],
                            registerEmailError = result.fieldErrors["email"],
                            registerPasswordError = result.fieldErrors["password"],
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.logout()
            val remembered = authRepository.getLastLoginEmail().orEmpty()
            val message = "Logout berhasil. Email terakhirmu tetap diingat untuk login berikutnya."
            _uiState.update {
                it.copy(
                    isLoading = false,
                    currentSession = null,
                    loginEmail = remembered,
                    isRememberedEmail = remembered.isNotBlank(),
                    loginPassword = "",
                    errorMessage = null,
                    infoMessage = message
                )
            }
            _events.send(AuthUiEvent.NavigateToLogin(message))
        }
    }

    fun onSessionExpired() {
        viewModelScope.launch {
            val message = "Sesi kamu telah berakhir. Silakan login kembali."
            _uiState.update {
                it.copy(
                    isLoading = false,
                    currentSession = null,
                    loginPassword = "",
                    errorMessage = message,
                    infoMessage = null
                )
            }
            _events.send(AuthUiEvent.NavigateToLogin(message))
        }
    }

    companion object {
        const val DEMO_STUDENT_EMAIL = "student@applytrack.test"
        const val DEMO_RECRUITER_EMAIL = "recruiter@applytrack.test"
        const val DEMO_DEFAULT_PASSWORD = "password123"

        fun factory(authRepository: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AuthViewModel(authRepository) as T
                }
            }
    }
}
