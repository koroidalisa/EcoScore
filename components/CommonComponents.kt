package com.example.ecoscoremobile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ecoscoremobile.ui.theme.*

sealed class EcoTab {
    object Dashboard : EcoTab()
    object Actions : EcoTab()
}


@Composable
fun AppHeader(onRefresh: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "EcoScore",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = AccentEmerald
            )
            Text(
                text = "Track your impact",
                fontSize = 14.sp,
                color = TextSecondary
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {

            IconButton(onClick = onRefresh) {
                Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = TextSecondary)
            }

            Spacer(modifier = Modifier.width(8.dp))


            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(AccentCyan.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text("U", color = AccentCyan, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun TabPills(activeTab: EcoTab, onTabSelected: (EcoTab) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).clip(RoundedCornerShape(16.dp)).background(CardBackground).padding(4.dp)
    ) {
        TabButton("Dashboard", activeTab is EcoTab.Dashboard, Modifier.weight(1f)) { onTabSelected(EcoTab.Dashboard) }
        TabButton("Actions", activeTab is EcoTab.Actions, Modifier.weight(1f)) { onTabSelected(EcoTab.Actions) }
    }
}

@Composable
fun TabButton(text: String, isActive: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(12.dp)).background(if (isActive) AccentEmerald.copy(alpha = 0.2f) else Color.Transparent).clickable(onClick = onClick).padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (isActive) AccentEmerald else TextSecondary, fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
fun SectionHeader(title: String, description: String, icon: ImageVector? = null) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column {
            Text(title, fontSize = 20.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Text(description, fontSize = 14.sp, color = TextFaded)
        }
    }
    Spacer(Modifier.height(16.dp))
}