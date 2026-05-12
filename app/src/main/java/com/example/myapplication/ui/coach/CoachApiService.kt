package com.example.myapplication.ui.coach

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface CoachApiService {
    @POST("chat")
    fun sendChat(@Body request: ChatRequest): Call<ChatResponse>
}