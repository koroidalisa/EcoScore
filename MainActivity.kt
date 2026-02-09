package com.example.ecoscoremobile

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ecoscoremobile.components.*
import com.example.ecoscoremobile.data.RiskFactor
import com.example.ecoscoremobile.network.NetworkModule
import com.example.ecoscoremobile.screens.*
import com.example.ecoscoremobile.ui.theme.*
import com.example.ecoscoremobile.utils.AudioMeter
import com.example.ecoscoremobile.utils.EcoScoreCalculator
import com.example.ecoscoremobile.utils.KyivWaterRepo
import com.example.ecoscoremobile.utils.LocationHelper
import com.example.ecoscoremobile.utils.LightSensorHelper
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import android.hardware.camera2.CameraManager
import android.content.Context
import org.osmdroid.util.GeoPoint
import kotlin.math.sqrt
import com.example.ecoscoremobile.utils.AIService


const val TOMTOM_KEY = "Please enter YOUR(!!) key."

class MainActivity : ComponentActivity() {
    private lateinit var audioMeter: AudioMeter
    private lateinit var lightSensor: LightSensorHelper

    private var isFlashlightOn by mutableStateOf(false)

    private fun registerTorchCallback() {
        val cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        cameraManager.registerTorchCallback(object : CameraManager.TorchCallback() {
            override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
                super.onTorchModeChanged(cameraId, enabled)
                isFlashlightOn = enabled
                Log.d("EcoScore", "Flashlight is now: $enabled")
            }
        }, null)
    }



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        audioMeter = AudioMeter(this)
        lightSensor = LightSensorHelper(this)
        registerTorchCallback()

        setContent {
            EcoScoreApp(audioMeter, lightSensor, isFlashlightOn)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::audioMeter.isInitialized) audioMeter.stop()
        if (::lightSensor.isInitialized) lightSensor.stop()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcoScoreApp(audioMeter: AudioMeter? = null, lightSensor: LightSensorHelper? = null, isFlashlightOn: Boolean = false) {
    EcoScoreAITheme {
        var activeTab by remember { mutableStateOf<EcoTab>(EcoTab.Dashboard) }

        var currentEcoScore by remember { mutableStateOf(0f) }
        var riskFactorsList by remember { mutableStateOf<List<RiskFactor>>(emptyList()) }
        var aiTitle by remember { mutableStateOf("Initializing...") }
        var aiMessage by remember { mutableStateOf("Checking sensors...") }

        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        val isPreview = LocalInspectionMode.current
        val locationHelper = remember { LocationHelper(context) }

        var nearestParkDistance = 5.0

        fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
            val R = 6371.0
            val dLat = Math.toRadians(lat2 - lat1)
            val dLon = Math.toRadians(lon2 - lon1)
            val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                    Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                    Math.sin(dLon / 2) * Math.sin(dLon / 2)
            val c = 2 * Math.atan2(sqrt(a), sqrt(1 - a))
            return R * c
        }

        fun startMonitoring() {
            if (isPreview) return

            scope.launch {
                try { audioMeter?.start() } catch (e: Exception) {}
                try { lightSensor?.start() } catch (e: Exception) {}
                var lastAiRequestTime = 0L
                val aiUpdateInterval = 5 * 60 * 1000L

                var pm25 = 15.0
                var lat = 50.45
                var lon = 30.52
                var wasteScore = 50f
                var recycleCount = 0




                val location = locationHelper.getCurrentLocation()

                if (location != null && location.latitude != 0.0 && location.longitude != 0.0) {
                    lat = location.latitude
                    lon = location.longitude
                } else {
                    Log.w("EcoScore", "GPS не готовий, використовуємо центр Києва")
                }

                try {
                    val airData = NetworkModule.api.getAirQuality(lat, lon)
                    pm25 = airData.hourly.pm2_5?.firstOrNull() ?: 15.0
                } catch (e: Exception) { Log.e("EcoScore", "Air API Error") }

                try {
                    val greeneryQuery = """
                        [out:json];
                        (
                          node["leisure"="park"](around:5000, $lat, $lon);
                          way["leisure"="park"](around:5000, $lat, $lon);
                          node["natural"="wood"](around:5000, $lat, $lon);
                        );
                        out center;
                    """.trimIndent()

                    val osmGreenResponse = NetworkModule.osmApi.getRecyclePoints(greeneryQuery)

                    val nearest = osmGreenResponse.elements.minByOrNull { element ->
                        calculateDistanceKm(lat, lon, element.lat, element.lon)
                    }

                    if (nearest != null) {
                        nearestParkDistance = calculateDistanceKm(lat, lon, nearest.lat, nearest.lon)
                        Log.d("EcoScore", "Знайдено парк: $nearestParkDistance км")
                    } else {
                        nearestParkDistance = 5.0
                    }

                    val query = """
                        [out:json];
                        node["amenity"="recycling"](around:2000, $lat, $lon);
                        out;
                    """.trimIndent()
                    val osmResponse = NetworkModule.osmApi.getRecyclePoints(query)
                    recycleCount = osmResponse.elements.size
                    wasteScore = when {
                        recycleCount == 0 -> 25f
                        recycleCount < 3 -> 50f
                        recycleCount < 8 -> 75f
                        else -> 100f
                    }

                } catch (e: Exception) {
                    Log.e("EcoScore", "OSM API Error: ${e.message}")
                }

                while (isActive) {
                    try {
                        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
                        val isNight = hour >= 23 || hour < 5

                            var realDb = audioMeter?.getDecibels() ?: 0.0
                            if (realDb < 10.0) realDb = 35.0 + Math.random() * 5


                        var trafficScore = 80f
                        try {
                            val trafficData = NetworkModule.trafficApi.getTrafficFlow("$lat,$lon", TOMTOM_KEY)
                            var currentSpeed = trafficData.flowData.currentSpeed
                            var freeFlow = trafficData.flowData.freeFlowSpeed
                            trafficScore = EcoScoreCalculator.calculateRealTrafficScore(currentSpeed, freeFlow)
                        } catch (e: Exception) {
                            Log.e("EcoScore", "TomTom Failed: ${e.message}")
                        }

                        val nearestWaterStation = KyivWaterRepo.getNearestStation(lat, lon)
                        val waterScore = EcoScoreCalculator.calculateRealWaterScore(nearestWaterStation)

                        val sixthFactorScore: Float
                        val sixthFactorName: String
                        val sixthFactorIcon: androidx.compose.ui.graphics.vector.ImageVector

                        if (isNight) {
                            val lux = lightSensor?.currentLux ?: 0f
                            val brightness = lightSensor?.getScreenBrightness() ?: 0.5f

                            val flash = isFlashlightOn

                            val rawLightScore = EcoScoreCalculator.calculateLightScore(lux, flash, brightness)

                            val flashText = if (flash) " + Flash" else ""

                            sixthFactorScore = rawLightScore
                            sixthFactorName = "Light ($lux lx$flashText)"
                            sixthFactorIcon = Icons.Default.Lightbulb

                        }
                        else {
                            sixthFactorScore = EcoScoreCalculator.calculateGreeneryScoreFromDistance(nearestParkDistance).toFloat()
                            sixthFactorName = "Greenery (${String.format("%.1f", nearestParkDistance)} km)"
                            sixthFactorIcon = Icons.Default.Forest
                        }

                        val airScore = EcoScoreCalculator.calculateAirScore(pm25)
                        val noiseScore = EcoScoreCalculator.calculateNoiseScore(realDb)

                        val totalScore = EcoScoreCalculator.calculateTotalESS(
                            airScore, noiseScore, trafficScore,
                            waterScore, wasteScore, sixthFactorScore,
                            isNight
                        )
                        currentEcoScore = totalScore

                        riskFactorsList = listOf(
                            RiskFactor("Air Quality ($pm25)", airScore, Icons.Default.Cloud,
                                EcoScoreCalculator.getColorForScore(airScore), EcoScoreCalculator.getGradientForScore(airScore)),
                            RiskFactor("Noise (${realDb.toInt()} dB)", noiseScore, Icons.Default.VolumeUp,
                                EcoScoreCalculator.getColorForScore(noiseScore), EcoScoreCalculator.getGradientForScore(noiseScore)),
                            RiskFactor("Traffic", trafficScore, Icons.Default.TimeToLeave,
                                EcoScoreCalculator.getColorForScore(trafficScore), EcoScoreCalculator.getGradientForScore(trafficScore)),
                            RiskFactor("Water (${nearestWaterStation.address.take(15)}...)", waterScore, Icons.Default.WaterDrop,
                                EcoScoreCalculator.getColorForScore(waterScore), EcoScoreCalculator.getGradientForScore(waterScore)),
                            RiskFactor("Waste ($recycleCount pts)", wasteScore, Icons.Default.Delete,
                                EcoScoreCalculator.getColorForScore(wasteScore), EcoScoreCalculator.getGradientForScore(wasteScore)),

                            RiskFactor(sixthFactorName, sixthFactorScore, sixthFactorIcon,
                                EcoScoreCalculator.getColorForScore(sixthFactorScore), EcoScoreCalculator.getGradientForScore(sixthFactorScore))
                        )
                        val currentTime = System.currentTimeMillis()

                        if (currentTime - lastAiRequestTime > aiUpdateInterval || lastAiRequestTime == 0L) {

                            aiTitle = "AI Thinking..."

                            try {
                                val advice = AIService.getAdvice(
                                    airScore, noiseScore, trafficScore,
                                    waterScore, wasteScore, isNight
                                )
                                aiMessage = advice
                                aiTitle = "AI Insight"

                                lastAiRequestTime = currentTime

                            } catch (e: Exception) {
                                aiMessage = "AI temporarily unavailable."
                            }
                        }

                        delay(2000)

                    } catch (e: Exception) {
                        delay(2000)
                    }
                }
            }
        }

        val permissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { _ -> startMonitoring() }

        LaunchedEffect(Unit) {
            if (!isPreview) {
                delay(500)
                val permissions = arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.RECORD_AUDIO,
                    Manifest.permission.CAMERA

                )
                if (permissions.all { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }) {
                    startMonitoring()
                } else {
                    permissionLauncher.launch(permissions)
                }
            }
        }

        Scaffold(
            modifier = Modifier.fillMaxSize().background(BackgroundPrimary),
            containerColor = BackgroundPrimary,
            topBar = {
                Column(modifier = Modifier.background(BackgroundPrimary)) {
                    AppHeader()
                    TabPills(activeTab, { activeTab = it })
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                when (activeTab) {
                    is EcoTab.Dashboard -> DashboardScreen(
                        ecoScore = currentEcoScore,
                        riskFactors = riskFactorsList,
                        aiTitle = aiTitle,
                        aiMessage = aiMessage,
                        waterScore = 0f,
                        wasteScore = 0f
                    )
                    is EcoTab.Actions -> EcoActionsScreen()
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    EcoScoreApp()
}