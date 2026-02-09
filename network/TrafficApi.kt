package com.example.ecoscoremobile.network

import com.example.ecoscoremobile.data.TrafficResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface TrafficApi {

    @GET("traffic/services/4/flowSegmentData/absolute/10/json")
    suspend fun getTrafficFlow(
        @Query("point") point: String,
        @Query("key") apiKey: String
    ): TrafficResponse
}