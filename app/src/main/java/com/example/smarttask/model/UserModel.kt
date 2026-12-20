package com.example.smarttask.model

/** The signed-in user as the rest of the app sees it (no Firebase types leak out of repo/). */
data class UserModel(
    val uid: String,
    val name: String,
    val email: String,
    val verified: Boolean
)

/** Result of an auth operation. */
data class AuthResult(
    val success: Boolean,
    val message: String = "",
    val verified: Boolean = false
)
