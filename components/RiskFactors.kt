package com.example.ecoscoremobile.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ecoscoremobile.data.RiskFactor
import com.example.ecoscoremobile.ui.theme.*

@Composable
fun RiskFactorsGrid(factors: List<RiskFactor>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        factors.chunked(2).forEach { rowFactors ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                rowFactors.forEach { factor ->
                    Box(Modifier.weight(1f)) { RiskFactorCard(factor) }
                }
                if (rowFactors.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun RiskFactorCard(factor: RiskFactor) {
    val animatedProgress = remember { Animatable(0f) }

    LaunchedEffect(factor.value) {
        val target = (factor.value / 100f).coerceIn(0f, 1f)
        animatedProgress.animateTo(targetValue = target, animationSpec = tween(1000))
    }

    Box(
        modifier = Modifier
            .height(110.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(CardBackground, CardBackgroundFaded)))
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxHeight()
        ) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(factor.color.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(factor.icon, null, tint = factor.color, modifier = Modifier.size(20.dp))
                }
                Text("${factor.value.toInt()}", fontSize = 20.sp, color = factor.color, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            }

            Text(factor.name, fontSize = 13.sp, color = TextSecondary, lineHeight = 14.sp)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = 0.1f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animatedProgress.value)
                        .background(Brush.horizontalGradient(factor.gradient))
                )
            }
        }
    }
}