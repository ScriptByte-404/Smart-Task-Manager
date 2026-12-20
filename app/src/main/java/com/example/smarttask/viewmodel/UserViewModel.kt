package com.example.smarttask.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.smarttask.model.UserModel
import com.example.smarttask.repo.UserRepo
import com.example.smarttask.repo.UserRepoImpl

/** State + validation for login, register, verify-email and forgot-password screens. */
class UserViewModel : ViewModel() {
    private val repo: UserRepo = UserRepoImpl()

    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var info by mutableStateOf<String?>(null)
        private set

    fun clearMessages() {
        error = null
        info = null
    }

    fun currentUser(): UserModel? = repo.currentUser()

    private fun validEmail(email: String) = Patterns.EMAIL_ADDRESS.matcher(email).matches()

    fun login(email: String, password: String, onSuccess: (verified: Boolean) -> Unit) {
        clearMessages()
        if (!validEmail(email.trim())) { error = "Enter a valid email address."; return }
        if (password.isEmpty()) { error = "Enter your password."; return }
        loading = true
        repo.login(email.trim(), password) { res ->
            loading = false
            if (res.success) onSuccess(res.verified) else error = res.message
        }
    }

    fun register(
        name: String, email: String, password: String, confirm: String,
        onSuccess: () -> Unit
    ) {
        clearMessages()
        if (name.isBlank()) { error = "Enter your full name."; return }
        if (!validEmail(email.trim())) { error = "Enter a valid email address."; return }
        if (password.length < 6) { error = "Password must be at least 6 characters."; return }
        if (password != confirm) { error = "Passwords do not match."; return }
        loading = true
        repo.register(name.trim(), email.trim(), password) { res ->
            loading = false
            if (res.success) onSuccess() else error = res.message
        }
    }

    fun resetPassword(email: String) {
        clearMessages()
        if (!validEmail(email.trim())) { error = "Enter a valid email address."; return }
        loading = true
        repo.sendPasswordReset(email.trim()) { res ->
            loading = false
            if (res.success) info = "Reset link sent to ${email.trim()}. Check your inbox and spam folder."
            else error = res.message
        }
    }

    fun resendVerification(onSent: () -> Unit) {
        clearMessages()
        loading = true
        repo.sendVerificationEmail { res ->
            loading = false
            if (res.success) {
                info = "Verification email sent. Check your inbox and spam folder."
                onSent()
            } else {
                error = res.message
            }
        }
    }

    fun checkVerified(onVerified: () -> Unit) {
        clearMessages()
        loading = true
        repo.refreshVerification { res ->
            loading = false
            when {
                !res.success -> error = res.message
                res.verified -> onVerified()
                else -> error = "Your email isn't verified yet. Tap the link in the email, then try again."
            }
        }
    }

    fun logout() {
        repo.logout()
        clearMessages()
    }
}
