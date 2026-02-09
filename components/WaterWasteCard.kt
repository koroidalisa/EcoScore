package com.example.ecoscoremobile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ecoscoremobile.ui.theme.*
import com.example.ecoscoremobile.utils.EcoScoreCalculator

@Composable
fun WaterWasteSection(waterScore: Float, wasteScore: Float) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        val waterColor = EcoScoreCalculator.getColorForScore(waterScore)
        val waterStatus = if (waterScore > 70) "Clean" else if (waterScore > 40) "Ok" else "Dirty"

        InfoCard(
            title = "Water",
            value = "$waterStatus (${waterScore.toInt()})",
            icon = Icons.Default.WaterDrop,
            color = waterColor,
            modifier = Modifier.weight(1f)
        )


        val wasteColor = EcoScoreCalculator.getColorForScore(wasteScore)
        val wasteStatus = if (wasteScore > 70) "Clean" else if (wasteScore > 40) "Avg" else "Dirty"

        InfoCard(
            title = "Waste",
            value = "$wasteStatus (${wasteScore.toInt()})",
            icon = Icons.Default.Delete,
            color = wasteColor,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun InfoCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(100.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(CardBackground, CardBackgroundFaded)))
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(color.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
                }
            }

            Column {
                Text(title, color = TextSecondary, fontSize = 12.sp)
                Text(value, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}