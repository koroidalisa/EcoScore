
package com.example.ecoscoremobile.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector


data class RiskFactor(
    val name: String,
    val value: Float,
    val icon: ImageVector,
    val color: Color,
    val gradient: List<Color>
)

data class EcoAction(
    val id: String,
    val title: String,
    val description: String,
    val impact: Int,
    val participants: Int,
    val category: String,
    val icon: ImageVector,
    val colors: List<Color>
)