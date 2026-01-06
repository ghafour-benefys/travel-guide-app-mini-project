package com.ghafour.marrakechguide.data.repository

import com.ghafour.marrakechguide.data.local.dao.UserDao
import com.ghafour.marrakechguide.data.model.User
import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest
import java.util.UUID

class AuthRepository(private val userDao: UserDao) {
    
    // Simple password hashing (in production, use bcrypt or similar)
    private fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(password.toByteArray())
        return hash.joinToString("") { "%02x".format(it) }
    }

    suspend fun signUp(
        name: String,
        email: String,
        password: String,
        country: String? = null,
        language: String = "en",
        interests: List<String> = emptyList()
    ): Result<User> {
        return try {
            // Check if user already exists
            val existingUser = userDao.getUserByEmail(email)
            if (existingUser != null) {
                return Result.failure(Exception("User with this email already exists"))
            }

            val user = User(
                id = UUID.randomUUID().toString(),
                name = name,
                email = email,
                passwordHash = hashPassword(password),
                country = country,
                preferredLanguage = language,
                interests = interests
            )
            userDao.insertUser(user)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            android.util.Log.d("AuthRepository", "Login attempt for email: $email")
            val user = userDao.getUserByEmail(email)
            android.util.Log.d("AuthRepository", "User found: ${user != null}")
            if (user == null) {
                android.util.Log.w("AuthRepository", "User not found for email: $email")
                return Result.failure(Exception("User not found. Please check your email or sign up."))
            }

            val hashedPassword = hashPassword(password)
            android.util.Log.d("AuthRepository", "Password hash matches: ${user.passwordHash == hashedPassword}")
            if (user.passwordHash != hashedPassword) {
                android.util.Log.w("AuthRepository", "Invalid password for user: $email")
                return Result.failure(Exception("Invalid password"))
            }

            android.util.Log.d("AuthRepository", "Login successful for user: ${user.email}")
            Result.success(user)
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "Login exception: ${e.message}", e)
            Result.failure(Exception("Login failed: ${e.message ?: "Unknown error"}"))
        }
    }

    suspend fun getUserById(userId: String): User? {
        return userDao.getUserById(userId)
    }
    
    suspend fun getUserByEmail(email: String): User? {
        return userDao.getUserByEmail(email)
    }

    fun getUserByIdFlow(userId: String): Flow<User?> {
        return userDao.getUserByIdFlow(userId)
    }

    suspend fun updateUser(user: User): Result<Unit> {
        return try {
            userDao.updateUser(user)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resetPassword(email: String): Result<Unit> {
        // In a real app, this would send an email with a reset link
        // For now, we'll just return success
        return try {
            val user = userDao.getUserByEmail(email)
            if (user == null) {
                return Result.failure(Exception("User not found"))
            }
            // TODO: Send password reset email
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

