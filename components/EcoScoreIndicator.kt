package com.example.ecoscoremobile.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ecoscoremobile.ui.theme.*

@Composable
fun EcoScoreIndicator(ecoScore: Float) {

    val animatedProgress = remember { Animatable(0f) }

    LaunchedEffect(ecoScore) {
        animatedProgress.animateTo(
            targetValue = ecoScore / 100f,
            animationSpec = tween(durationMillis = 1500)
        )
    }


    val progressColor = when {
        ecoScore >= 80 -> AccentEmerald
        ecoScore >= 50 -> AccentAmber
        else -> AccentRed
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(160.dp)
    ) {

        CircularProgressIndicator(
            progress = 1f,
            modifier = Modifier.fillMaxSize(),
            color = Color.White.copy(alpha = 0.1f),
            strokeWidth = 12.dp,
        )


        CircularProgressIndicator(
            progress = animatedProgress.value,
            modifier = Modifier.fillMaxSize(),
            color = progressColor,
            strokeWidth = 12.dp,
            strokeCap = StrokeCap.Round
        )


        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${ecoScore.toInt()}",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = progressColor
            )
            Text(
                text = "/ 100",
                fontSize = 14.sp,
                color = TextFaded
            )
        }
    }
}