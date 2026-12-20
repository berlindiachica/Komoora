package com.example.komoora.data.api

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

data class AuthCredentials(val email: String, val password: String)
data class SignUpCredentials(val email: String, val password: String, val data: Map<String, String>)
data class AuthUser(
    val id: String? = null,
    val email: String? = null,
    val user_metadata: Map<String, String>? = null
)
data class AuthResponse(
    @SerializedName("access_token") val accessToken: String? = null,
    val user: AuthUser? = null,
    val msg: String? = null,
    val message: String? = null
)

interface SupabaseAuthService {
    @POST("signup")
    suspend fun signUp(
        @Header("apikey") apiKey: String,
        @Body credentials: SignUpCredentials,
        @Query("redirect_to") redirectTo: String
    ): AuthResponse

    @POST("token")
    suspend fun signIn(
        @Header("apikey") apiKey: String,
        @Query("grant_type") grantType: String = "password",
        @Body credentials: AuthCredentials
    ): AuthResponse
}
