package com.example.applytrack_0122.ui.auth

object AuthFormValidator {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    data class LoginValidationResult(
        val emailError: String? = null,
        val passwordError: String? = null
    ) {
        val isValid: Boolean get() = emailError == null && passwordError == null
    }

    data class RegisterValidationResult(
        val nameError: String? = null,
        val emailError: String? = null,
        val passwordError: String? = null,
        val confirmError: String? = null
    ) {
        val isValid: Boolean
            get() = nameError == null && emailError == null && passwordError == null && confirmError == null
    }

    fun validateLogin(email: String, password: String): LoginValidationResult {
        val trimmedEmail = email.trim()
        val emailError = when {
            trimmedEmail.isBlank() -> "Email wajib diisi."
            !EMAIL_REGEX.matches(trimmedEmail) -> "Format email tidak valid."
            else -> null
        }
        val passwordError = when {
            password.isBlank() -> "Kata sandi wajib diisi."
            else -> null
        }
        return LoginValidationResult(emailError = emailError, passwordError = passwordError)
    }

    fun validateRegister(
        name: String,
        email: String,
        password: String,
        passwordConfirmation: String
    ): RegisterValidationResult {
        val trimmedName = name.trim()
        val trimmedEmail = email.trim()

        val nameError = when {
            trimmedName.isBlank() -> "Nama lengkap wajib diisi."
            trimmedName.length < 3 -> "Nama lengkap minimal 3 karakter."
            else -> null
        }
        val emailError = when {
            trimmedEmail.isBlank() -> "Email wajib diisi."
            !EMAIL_REGEX.matches(trimmedEmail) -> "Format email tidak valid."
            else -> null
        }
        val passwordError = when {
            password.isBlank() -> "Kata sandi wajib diisi."
            password.length < 8 -> "Kata sandi minimal 8 karakter."
            else -> null
        }
        val confirmError = when {
            passwordConfirmation.isBlank() -> "Konfirmasi kata sandi wajib diisi."
            passwordConfirmation != password -> "Konfirmasi kata sandi tidak cocok."
            else -> null
        }

        return RegisterValidationResult(
            nameError = nameError,
            emailError = emailError,
            passwordError = passwordError,
            confirmError = confirmError
        )
    }
}
