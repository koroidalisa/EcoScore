package com.example.ecoscoremobile.network

import com.example.ecoscoremobile.data.AirQualityResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {

    @GET("v1/air-quality")
    suspend fun getAirQuality(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,

        @Query("hourly") hourly: String = "pm10,pm2_5,nitrogen_dioxide,ozone",
        @Query("timezone") timezone: String = "auto"
    ): AirQualityResponse
}