package com.example.ecoscoremobile.data

import com.google.gson.annotations.SerializedName


data class AirQualityResponse(
    @SerializedName("hourly") val hourly: HourlyAirData
)


data class HourlyAirData(
    @SerializedName("time") val time: List<String>,
    @SerializedName("pm10") val pm10: List<Double>?,
    @SerializedName("pm2_5") val pm2_5: List<Double>?,
    @SerializedName("nitrogen_dioxide") val no2: List<Double>?,
    @SerializedName("ozone") val o3: List<Double>?
)