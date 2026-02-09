package com.example.ecoscoremobile.utils

import androidx.compose.ui.graphics.Color
import com.example.ecoscoremobile.ui.theme.*
import java.util.Calendar
import kotlin.math.roundToInt
import kotlin.random.Random

object EcoScoreCalculator {


    fun isNightMode(): Boolean {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        return hour >= 21 || hour < 7
    }


    fun calculateAirScore(pm25: Double): Float = (100 - pm25 * 2).coerceIn(0.0, 100.0).toFloat()
    fun calculateNoiseScore(db: Double): Float = (100 - (db - 40) * 2).coerceIn(0.0, 100.0).toFloat()
    fun calculateRealWaterScore(station: com.example.ecoscoremobile.utils.WaterStation): Float {
        var score = 100.0


        if (station.hardness > 7.0) {
            score -= (station.hardness - 7.0) * 10
        }


        if (station.iron > 0.2) {
            score -= (station.iron - 0.2) * 100
        } else if (station.iron > 0.1) {
            score -= 5
        }


        if (station.ph < 6.5 || station.ph > 8.5) {
            score -= 20
        }


        if (station.nitrates > 50) {
            score -= (station.nitrates - 50) * 2
        }

        return score.coerceIn(0.0, 100.0).toFloat()
    }




    fun calculateRealTrafficScore(currentSpeed: Int, freeFlow: Int): Float {
        if (freeFlow == 0) return 100f


        val ratio = currentSpeed.toFloat() / freeFlow.toFloat()

        return (ratio * 100).coerceIn(0.0f, 100.0f)
    }


    fun calculateGreeneryScoreFromDistance(distanceKm: Double): Float {

        if (distanceKm <= 0.2) return 100f

        val score = 100 - (distanceKm / 5.0 * 100)
        return score.coerceIn(0.0, 100.0).toFloat()
    }






    fun calculateLightScore(lux: Float, isFlashlightOn: Boolean, screenBrightness: Float): Float {
        var score = 100f


        if (lux > 10) {
            score -= (lux / 5)
        }


        if (isFlashlightOn) {
            score -= 30f
        }


        if (screenBrightness > 0.3f) {
            score -= (screenBrightness * 40f)
        }

        return score.coerceIn(0f, 100f)
    }


    fun calculateTotalESS(
        air: Float, noise: Float, traffic: Float,
        water: Float, waste: Float,
        sixthFactor: Float,
        isNight: Boolean
    ): Float {

        val kAir = if (isNight) 0.25f else 0.35f
        val kNoise = if (isNight) 0.35f else 0.25f
        val kTraffic = 0.10f
        val kWater = 0.10f
        val kWaste = 0.05f
        val kSixth = 0.15f

        return (air * kAir) + (noise * kNoise) + (traffic * kTraffic) +
                (water * kWater) + (waste * kWaste) + (sixthFactor * kSixth)
    }


    fun getColorForScore(score: Float): Color {
        return when {
            score >= 80 -> AccentEmerald
            score >= 60 -> Color(0xFF84CC16)
            score >= 45 -> AccentAmber
            score >= 30 -> AccentOrange
            else -> AccentRed
        }
    }

    fun getGradientForScore(score: Float): List<Color> {
        val color = getColorForScore(score)
        return listOf(color, color.copy(alpha = 0.6f))
    }


    fun generateAIRecommendation(
        air: Float, noise: Float, light: Float, isNight: Boolean
    ): Pair<String, String> {
        if (isNight) {
            return when {
                light < 50 -> "Light Pollution" to "Too bright for sleep! Dim your screen or turn off lights."
                noise < 60 -> "Night Noise" to "Noise levels are high. Use earplugs for better rest."
                air < 50 -> "Bedroom Air" to "Air quality is low. Ensure ventilation before sleep."
                else -> "Sleep Ready" to "Perfect conditions for a deep sleep. Good night!"
            }
        } else {

            val worstVal = minOf(air, noise)
            return when {
                worstVal == air && air < 50 -> "Air Alert" to "High pollution. Mask recommended."
                worstVal == noise && noise < 50 -> "High Noise" to "Loud area. Protect ears."
                else -> "Great Day" to "Enjoy the outdoors!"
            }
        }
    }
}