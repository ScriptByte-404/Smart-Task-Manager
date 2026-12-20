package com.example.smarttask.repo

import com.example.smarttask.model.AuthResult
import com.example.smarttask.model.UserModel

interface UserRepo {
    fun currentUser(): UserModel?
    fun register(name: String, email: String, password: String, callback: (AuthResult) -> Unit)
    fun login(email: String, password: String, callback: (AuthResult) -> Unit)
    fun sendVerificationEmail(callback: (AuthResult) -> Unit)
    fun refreshVerification(callback: (AuthResult) -> Unit)
    fun sendPasswordReset(email: String, callback: (AuthResult) -> Unit)
    fun logout()
}
