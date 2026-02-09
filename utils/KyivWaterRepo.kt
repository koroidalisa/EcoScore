package com.example.ecoscoremobile.utils

import kotlin.math.*


data class WaterStation(
    val address: String,
    val lat: Double,
    val lon: Double,
    val ph: Double,
    val hardness: Double,
    val iron: Double,
    val nitrates: Double
)

object KyivWaterRepo {


    private val stations = listOf(
        WaterStation("вул. Овруцька, 25", 50.4720, 30.4780, 7.81, 4.4, 0.07, 0.6),
        WaterStation("вул. Ревуцького, 5-а", 50.4150, 30.6320, 7.86, 4.70, 0.09, 4.0),
        WaterStation("вул. Харченка, 47", 50.3850, 30.6900, 7.80, 4.3, 0.20, 0.5),
        WaterStation("вул. Радистів, 73-а", 50.4850, 30.6550, 7.81, 4.8, 0.08, 4.0),
        WaterStation("вул. Закревського, 15", 50.4950, 30.6050, 7.97, 4.7, 0.10, 4.7),
        WaterStation("вул. Богатирська, 3-в", 50.5050, 30.4900, 7.91, 4.8, 0.08, 4.3),
        WaterStation("вул. Героїв полку Азов, 6", 50.5000, 30.4950, 7.79, 4.5, 0.13, 1.7),
        WaterStation("вул. Лейпцизька, 1-а", 50.4350, 30.5450, 7.84, 4.8, 0.06, 4.0),
        WaterStation("вул. Залізничне шосе, 51", 50.4050, 30.5350, 7.96, 4.70, 0.06, 4.0),
        WaterStation("вул. Світлицького, 37", 50.5100, 30.4200, 7.85, 4.5, 0.08, 3.5),
        WaterStation("вул. Кирилівська, 99", 50.4850, 30.4750, 7.91, 4.80, 0.06, 4.5),
        WaterStation("вул. Мрії, 19-а", 50.4450, 30.3800, 7.70, 4.2, 0.05, 2.0),
        WaterStation("Кільцева дорога / Мельниченка", 50.4200, 30.3900, 7.73, 4.3, 0.09, 1.7),
        WaterStation("вул. Академіка Шалімова, 44/10", 50.4250, 30.4150, 7.90, 4.7, 0.09, 4.5),
        WaterStation("вул. Монтажників, 97", 50.4100, 30.4950, 7.54, 4.8, 0.08, 4.5),
        WaterStation("вул. Юлії Здановської, 10", 50.3900, 30.5000, 7.98, 4.7, 0.10, 4.5),
        WaterStation("просп. Г. Нарбута, 19", 50.4450, 30.6000, 7.91, 4.6, 0.10, 4.5),
        WaterStation("вул. Харківське шосе, 15", 50.4300, 30.6350, 7.89, 4.7, 0.08, 4.5)
    )


    fun getNearestStation(userLat: Double, userLon: Double): WaterStation {
        return stations.minByOrNull { station ->
            val latDiff = station.lat - userLat
            val lonDiff = station.lon - userLon
            latDiff * latDiff + lonDiff * lonDiff
        } ?: stations[0]
    }
}