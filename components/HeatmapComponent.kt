package com.example.ecoscoremobile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ecoscoremobile.ui.theme.*
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@Composable
fun HeatmapComponent() {

    val kyivCenter = GeoPoint(50.4501, 30.5234)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(CardBackground)
            .border(1.dp, CardBorder, RoundedCornerShape(24.dp))
    ) {

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->

                Configuration.getInstance().load(context, context.getSharedPreferences("osm", 0))

                MapView(context).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(13.0)
                    controller.setCenter(kyivCenter)

                    val waterMarker = Marker(this)
                    waterMarker.position = GeoPoint(50.4601, 30.5134)
                    waterMarker.title = "Pump Room: Clean Water"

                    overlays.add(waterMarker)


                    val wasteMarker = Marker(this)
                    wasteMarker.position = GeoPoint(50.4401, 30.5334)
                    wasteMarker.title = "Reported Waste Issue"
                    overlays.add(wasteMarker)

                    val riskMarker = Marker(this)
                    riskMarker.position = kyivCenter
                    riskMarker.title = "High Traffic Zone"
                    overlays.add(riskMarker)
                }
            }
        )

        HeatmapLegend(Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
fun HeatmapLegend(modifier: Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.7f))
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        LegendItem("Water", AccentCyan)
        LegendItem("Waste", AccentOrange)
        LegendItem("High Risk", AccentRed)
    }
}

@Composable
fun LegendItem(text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, RoundedCornerShape(50))
        )
        Spacer(Modifier.width(4.dp))
        Text(text, color = Color.White, fontSize = 12.sp)
    }
}


