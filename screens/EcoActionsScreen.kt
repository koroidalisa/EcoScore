package com.example.ecoscoremobile.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ecoscoremobile.R
import com.example.ecoscoremobile.data.EcoActionNew
import com.example.ecoscoremobile.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcoActionsScreen() {
    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }
    var selectedAction by remember { mutableStateOf<EcoActionNew?>(null) }
    val registeredEvents = remember { mutableStateListOf<String>() }
    var showContactDialog by remember { mutableStateOf(false) }

    val actions = listOf(
        EcoActionNew(
            id = "1",
            title = "Марафон: Висадка Дерев",
            description = "Парк Перемоги • 9 лютого, 10:00",
            peopleNeeded = "200 волонтерів",
            score = 200,
            imageRes = R.drawable.image_forest
        ),
        EcoActionNew(
            id = "2",
            title = "Чистий парк Орлятко",
            description = "Орлятко • 15 січня, 09:30",
            peopleNeeded = "15 волонтерів",
            score = 100,
            imageRes = R.drawable.image_lake
        ),
        EcoActionNew(
            id = "3",
            title = "Сортувальна Станція",
            description = "Центр • 1 лютого, 12:00",
            peopleNeeded = "5 помічників",
            score = 150,
            imageRes = R.drawable.image_sort
        )
    )

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundPrimary)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Активні події",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentEmerald,
                    modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                )
            }

            items(actions) { action ->
                ActionCard(
                    action = action,
                    isRegistered = registeredEvents.contains(action.id),
                    onClick = {
                        selectedAction = action
                        showBottomSheet = true
                    }
                )
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }


        if (showBottomSheet && selectedAction != null) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState,
                containerColor = BackgroundPrimary
            ) {
                ActionDetailsContent(
                    action = selectedAction!!,
                    isRegistered = registeredEvents.contains(selectedAction!!.id),
                    onRegisterClick = {
                        if (!registeredEvents.contains(selectedAction!!.id)) {
                            registeredEvents.add(selectedAction!!.id)
                            showContactDialog = true
                        } else {
                            showContactDialog = true
                        }
                    },
                    onClose = { showBottomSheet = false }
                )
            }
        }


        if (showContactDialog) {
            AlertDialog(
                onDismissRequest = { showContactDialog = false },
                icon = { Icon(Icons.Default.Check, contentDescription = null, tint = AccentEmerald) },
                title = { Text("Ви успішно зареєстровані!", color = TextPrimary) },
                text = {
                    Column {
                        Text("Дякуємо за участь! Ось контакти координатора для зв'язку:", color = TextSecondary)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("👤 Володимир (Координатор)", fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("📞 +380 63 123 45 67", color = TextPrimary)
                        Text("✈️ tg: @eco_volodya_coord", color = TextPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Доєднайтесь у чат, щоб не пропустити деталі!", fontSize = 12.sp, color = TextSecondary)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showContactDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald)
                    ) {
                        Text("Зрозуміло", color = Color.White)
                    }
                },
                containerColor = BackgroundPrimary
            )
        }
    }
}

@Composable
fun ActionCard(action: EcoActionNew, isRegistered: Boolean, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),

        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),


        colors = CardDefaults.cardColors(containerColor = BackgroundPrimary),
        border = BorderStroke(width = 1.5.dp, color = AccentEmerald.copy(alpha = 0.6f)),

        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column {

            Box(modifier = Modifier.height(160.dp)) {
                Image(
                    painter = painterResource(id = action.imageRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                if (isRegistered) {
                    Surface(
                        color = AccentEmerald,
                        shape = RoundedCornerShape(bottomEnd = 16.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "Ви йдете!",
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }


            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = action.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(text = action.description.split("•")[0].trim(), fontSize = 14.sp, color = TextSecondary)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DateRange, null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(text = action.description.split("•").getOrElse(1) { "" }.trim(), fontSize = 14.sp, color = TextSecondary)
                }

                Spacer(modifier = Modifier.height(12.dp))


                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, null, tint = Color(0xFFE67E22), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = action.peopleNeeded,
                            color = Color(0xFFE67E22),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }


                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, AccentEmerald),
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text(
                            text = "+${action.score} балів",
                            color = AccentEmerald,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActionDetailsContent(
    action: EcoActionNew,
    isRegistered: Boolean,
    onRegisterClick: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Деталі події", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = TextPrimary)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Image(
            painter = painterResource(id = action.imageRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(16.dp))
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(action.title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = AccentEmerald)
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "Приєднуйтесь до нашої команди! Ми плануємо збір сміття у чудовому парку. Беріть з собою зручний одяг, гарний настрій та друзів. Інвентар (рукавички, мішки) ми надаємо.",
            fontSize = 16.sp,
            color = TextSecondary,
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onRegisterClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isRegistered) TextSecondary else AccentEmerald
            )
        ) {
            Text(
                text = if (isRegistered) "Ви вже зареєстровані (Контакти)" else "Зареєструватися",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}