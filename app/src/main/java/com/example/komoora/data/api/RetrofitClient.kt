package com.example.komoora.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL =
        "https://brieteubfpydnzyhmnth.supabase.co/rest/v1/"

    const val API_KEY =
        "sb_publishable_KEyJa-jddicZYNL0HL1AUA_N1gK9Aa6"

    val authService: SupabaseAuthService by lazy {
        Retrofit.Builder()
            .baseUrl("https://brieteubfpydnzyhmnth.supabase.co/auth/v1/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SupabaseAuthService::class.java)
    }

    val service: KomooraApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(KomooraApiService::class.java)
    }
}
