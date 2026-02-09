package com.example.ecoscoremobile.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NetworkModule {


    private val weatherRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://air-quality-api.open-meteo.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    val api: WeatherApi by lazy { weatherRetrofit.create(WeatherApi::class.java) }


    private val osmRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://overpass-api.de/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    val osmApi: OverpassService by lazy { osmRetrofit.create(OverpassService::class.java) }


    private val trafficRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.tomtom.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    val trafficApi: TrafficApi by lazy { trafficRetrofit.create(TrafficApi::class.java) }
}