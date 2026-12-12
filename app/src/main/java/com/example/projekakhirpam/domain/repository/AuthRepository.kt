package com.example.projekakhirpam.domain.repository

import com.example.projekakhirpam.domain.model.User

interface AuthRepository {
    suspend fun login(email: String, pass: String): Result<User>
    suspend fun signUp(email: String, pass: String): Result<User>
    suspend fun getCurrentUser(): User?
    suspend fun uploadProfileImage(bytes: ByteArray, fileExtension: String): Result<String>
    suspend fun logout(): Result<Unit>
}
