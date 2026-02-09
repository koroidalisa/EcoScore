package com.example.ecoscoremobile.data

import com.google.gson.annotations.SerializedName


data class TrafficResponse(
    @SerializedName("flowSegmentData") val flowData: FlowData
)

data class FlowData(
    @SerializedName("currentSpeed") val currentSpeed: Int,
    @SerializedName("freeFlowSpeed") val freeFlowSpeed: Int,
    @SerializedName("confidence") val confidence: Double
)