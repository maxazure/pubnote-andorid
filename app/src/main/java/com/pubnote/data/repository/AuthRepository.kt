package com.pubnote.data.repository

import com.pubnote.data.api.PubNoteApi
import com.pubnote.data.local.TokenManager
import com.pubnote.data.model.ChangePasswordRequest
import com.pubnote.data.model.User
import com.pubnote.util.Result
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val api: PubNoteApi,
    private val tokenManager: TokenManager
) {
    val isLoggedIn: Flow<Boolean> = tokenManager.accessToken.let { flow ->
        kotlinx.coroutines.flow.map(flow) { it != null }
    }

    val username: Flow<String?> = tokenManager.username

    suspend fun login(username: String, password: String): Result<Unit> {
        return try {
            val response = api.login(username, password)
            if (response.isSuccessful && response.body() != null) {
                val loginResponse = response.body()!!
                tokenManager.saveToken(loginResponse.accessToken, username)
                Result.Success(Unit)
            } else {
                val errorBody = response.errorBody()?.string() ?: "Login failed"
                Result.Error(Exception(errorBody))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun logout() {
        tokenManager.clearToken()
    }

    suspend fun getCurrentUser(): Result<User> {
        return try {
            val response = api.getCurrentUser()
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error(Exception("Failed to get user info"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun changePassword(oldPassword: String, newPassword: String): Result<Unit> {
        return try {
            val response = api.changePassword(ChangePasswordRequest(oldPassword, newPassword))
            if (response.isSuccessful) {
                Result.Success(Unit)
            } else {
                Result.Error(Exception("Failed to change password"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
