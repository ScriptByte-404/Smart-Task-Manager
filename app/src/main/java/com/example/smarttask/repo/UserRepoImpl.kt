package com.example.smarttask.repo

import com.example.smarttask.model.AuthResult
import com.example.smarttask.model.UserModel
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.UserProfileChangeRequest

class UserRepoImpl : UserRepo {
    private val auth = FirebaseAuth.getInstance()

    override fun currentUser(): UserModel? = auth.currentUser?.let {
        UserModel(
            uid = it.uid,
            name = it.displayName ?: "",
            email = it.email ?: "",
            verified = it.isEmailVerified
        )
    }

    override fun register(
        name: String, email: String, password: String,
        callback: (AuthResult) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { created ->
            if (!created.isSuccessful) {
                callback(AuthResult(false, friendly(created.exception)))
                return@addOnCompleteListener
            }
            val user = auth.currentUser
            if (user == null) {
                callback(AuthResult(false, "Something went wrong. Please try again."))
                return@addOnCompleteListener
            }
            val profile = UserProfileChangeRequest.Builder().setDisplayName(name).build()
            user.updateProfile(profile).addOnCompleteListener {
                user.sendEmailVerification().addOnCompleteListener { sent ->
                    if (sent.isSuccessful) {
                        callback(AuthResult(true, "Verification email sent."))
                    } else {
                        // Account exists; the verify screen offers a resend button.
                        callback(AuthResult(true, friendly(sent.exception)))
                    }
                }
            }
        }
    }

    override fun login(email: String, password: String, callback: (AuthResult) -> Unit) {
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { signedIn ->
            if (!signedIn.isSuccessful) {
                callback(AuthResult(false, friendly(signedIn.exception)))
                return@addOnCompleteListener
            }
            refreshVerification(callback)
        }
    }

    /** Reloads the user from the server; if verified, also refreshes the ID token so
     *  Firestore rules see email_verified = true right away. */
    override fun refreshVerification(callback: (AuthResult) -> Unit) {
        val user = auth.currentUser
        if (user == null) {
            callback(AuthResult(false, "You are signed out. Please log in again."))
            return
        }
        user.reload().addOnCompleteListener { reloaded ->
            if (!reloaded.isSuccessful) {
                callback(AuthResult(false, friendly(reloaded.exception)))
                return@addOnCompleteListener
            }
            if (user.isEmailVerified) {
                user.getIdToken(true).addOnCompleteListener {
                    callback(AuthResult(true, "", verified = true))
                }
            } else {
                callback(AuthResult(true, "", verified = false))
            }
        }
    }

    override fun sendVerificationEmail(callback: (AuthResult) -> Unit) {
        val user = auth.currentUser
        if (user == null) {
            callback(AuthResult(false, "You are signed out. Please log in again."))
            return
        }
        user.sendEmailVerification().addOnCompleteListener { t ->
            if (t.isSuccessful) callback(AuthResult(true))
            else callback(AuthResult(false, friendly(t.exception)))
        }
    }

    override fun sendPasswordReset(email: String, callback: (AuthResult) -> Unit) {
        auth.sendPasswordResetEmail(email).addOnCompleteListener { t ->
            if (t.isSuccessful) callback(AuthResult(true))
            else callback(AuthResult(false, friendly(t.exception)))
        }
    }

    override fun logout() = auth.signOut()

    private fun friendly(e: Exception?): String = when (e) {
        is FirebaseAuthInvalidCredentialsException -> "Incorrect email or password."
        is FirebaseAuthInvalidUserException -> "No account found with this email."
        is FirebaseAuthUserCollisionException -> "This email is already registered. Try logging in."
        is FirebaseAuthWeakPasswordException -> "Password is too weak. Use at least 6 characters."
        is FirebaseNetworkException -> "No internet connection. Check your network and try again."
        is FirebaseTooManyRequestsException -> "Too many attempts. Please wait a moment and try again."
        else -> e?.localizedMessage ?: "Something went wrong. Please try again."
    }
}
