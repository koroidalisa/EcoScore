package com.example.ecoscoremobile.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ecoscoremobile.components.*
import com.example.ecoscoremobile.data.RiskFactor
import com.example.ecoscoremobile.ui.theme.*
import com.example.ecoscoremobile.utils.EcoScoreCalculator
import org.osmdroid.util.GeoPoint

@Composable
fun DashboardScreen(
    ecoScore: Float,
    riskFactors: List<RiskFactor>,
    aiTitle: String,
    aiMessage: String,
    waterScore: Float,
    wasteScore: Float,

) {
    val scoreColor = EcoScoreCalculator.getColorForScore(ecoScore)
    val scoreGradient = EcoScoreCalculator.getGradientForScore(ecoScore)

    val statusText = when {
        ecoScore >= 80 -> "Excellent"
        ecoScore >= 60 -> "Good"
        ecoScore >= 40 -> "Moderate"
        else -> "Critical"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 80.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        EcoScoreCard(ecoScore, statusText, scoreColor, scoreGradient)

        Spacer(Modifier.height(24.dp))
        SectionHeader("AI Analysis", "Real-time factors", Icons.Default.Info)
        RiskFactorsGrid(factors = riskFactors)


        RecommendationCard(aiTitle, aiMessage, scoreColor)
    }
}

@Composable
fun EcoScoreCard(score: Float, status: String, color: Color, gradient: List<Color>) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.verticalGradient(listOf(CardBackground, CardBackgroundFaded)))
            .border(1.dp, CardBorder, RoundedCornerShape(24.dp))
            .padding(24.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text("Environmental Health Score", color = TextSecondary, fontSize = 14.sp)
            Spacer(Modifier.height(24.dp))
            EcoScoreIndicator(ecoScore = score)
            Spacer(Modifier.height(16.dp))
            Text(status, color = color, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}

@Composable
fun RecommendationCard(title: String, message: String, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(color.copy(alpha = 0.1f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Row {
            Icon(Icons.Default.Warning, null, tint = color)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, color = TextPrimary, fontWeight = FontWeight.Bold)
                Text(message, color = TextSecondary, fontSize = 14.sp)
            }
        }
    }
}