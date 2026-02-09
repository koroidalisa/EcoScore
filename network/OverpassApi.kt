package com.example.ecoscoremobile.network

import retrofit2.http.GET
import retrofit2.http.Query

data class OverpassResponse(
    val elements: List<OsmElement>
)

data class OsmElement(
    val lat: Double,
    val lon: Double,
    val tags: Map<String, String>?
)

interface OverpassService {
    @GET("api/interpreter")
    suspend fun getRecyclePoints(@Query("data") query: String): OverpassResponse

    @GET("api/interpreter")
    suspend fun getGreenSpaces(@Query("data") query: String): OverpassResponse
}