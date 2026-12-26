package com.example.safecar

import com.example.safecar.R
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ElectricCar
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.BorderStroke
import com.example.safecar.ui.components.shimmerEffect
import java.util.*

@Composable
fun HomeScreen(
    currentCar: String = "",
    userEmail: String = "",
    historyList: List<InspectionHistory> = emptyList(),
    onCarChanged: (String) -> Unit = {},
    onFullScanClick: (String) -> Unit = {},
    onInteriorClick: (String) -> Unit = {},
    onExteriorClick: (String) -> Unit = {},
    onPaperworkClick: (String) -> Unit = {},
    onHomeClick: () -> Unit = {},
    onReportsClick: (String) -> Unit = {},
    onProfileClick: () -> Unit = {},
    onHistoryClick: (InspectionHistory) -> Unit = {},
    paddingValues: PaddingValues = PaddingValues(0.dp)
) {
    val context = LocalContext.current
    var showCarMenu by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var isHistoryLoading by remember { mutableStateOf(true) }

    // Simulated loading for 1.2 seconds to show shimmer
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1200)
        isHistoryLoading = false
    }

    val carList = listOf(
        "Alto", "Swift", "Baleno", "Brezza", "Ertiga", "Grand Vitara", "Santro", "i20", "Creta", "Venue", "XUV700", "Thar", "Scorpio", "Innova", "Fortuner", "Glanza", "Sonet", "Seltos", "Harrier", "Safari", "Nexon", "Punch"
    )

    val filteredCars = carList.filter { it.contains(searchQuery, ignoreCase = true) }

    val greetingText = when(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)){
        in 0..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        else -> "Good Evening"
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* Chatbot */ },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Chat,
                    contentDescription = "Chatbot",
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { localPadding ->
        // Combine Scaffold paddings
        val totalPaddingTop = localPadding.calculateTopPadding()
        val totalPaddingBottom = paddingValues.calculateBottomPadding()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = totalPaddingTop, bottom = totalPaddingBottom)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            /* ---------- TOP HEADER ---------- */
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "$greetingText,",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                    Text(
                        text = userEmail.substringBefore("@").replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                
                IconButton(
                    onClick = { /* Notification Hub */ },
                    modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                ) {
                    Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            /* ---------- CAR PICKER CARD ---------- */
            Surface(
                modifier = Modifier.fillMaxWidth().clickable { showCarMenu = true },
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primary,
                tonalElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(Color.White.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ElectricCar,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (currentCar.isEmpty()) "Select Your Vehicle" else currentCar,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "AI-Driven Inspection Ready",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    Icon(Icons.Default.Search, contentDescription = null, tint = Color.White)
                }
            }

            if (showCarMenu) {
                Dialog(onDismissRequest = { showCarMenu = false }) {
                    Card(
                        modifier = Modifier.fillMaxWidth().fillMaxHeight(0.7f),
                        shape = RoundedCornerShape(32.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Vehicle Fleet", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                                IconButton(onClick = { showCarMenu = false }) { Icon(Icons.Default.Close, null) }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Search brand or model...") },
                                leadingIcon = { Icon(Icons.Default.Search, null) },
                                shape = RoundedCornerShape(16.dp),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                filteredCars.forEach { car ->
                                    Box(modifier = Modifier.fillMaxWidth().clickable { onCarChanged(car); showCarMenu = false; searchQuery = "" }.padding(vertical = 16.dp, horizontal = 8.dp)) {
                                        Text(car, style = MaterialTheme.typography.bodyLarge)
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.05f))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            /* ---------- QUICK SCAN MODES ---------- */
            Text(
                text = "Premium Diagnostics",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 4.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                modifier = Modifier.fillMaxWidth().height(180.dp).clickable { onFullScanClick(currentCar) },
                shape = RoundedCornerShape(32.dp),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier.background(Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF334155)))),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(modifier = Modifier.size(64.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.1f)) {
                            Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Star, null, tint = Color.Cyan, modifier = Modifier.size(32.dp)) }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(stringResource(R.string.full_scan), color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall)
                        Text(stringResource(R.string.ai_comprehensive), color = Color.Cyan, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ModeCardPro(R.drawable.interior1, "Interior", "AI Cabin Scan", Modifier.weight(1f), MaterialTheme.colorScheme.secondaryContainer) { onInteriorClick(currentCar) }
                ModeCardPro(R.drawable.exterior, "Exterior", "360° Vision", Modifier.weight(1f), MaterialTheme.colorScheme.tertiaryContainer) { onExteriorClick(currentCar) }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                modifier = Modifier.fillMaxWidth().height(100.dp).clickable { onPaperworkClick(currentCar) },
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Row(modifier = Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(modifier = Modifier.size(56.dp), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Box(contentAlignment = Alignment.Center) { SafeImage(R.drawable.paper, 32) }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Paperwork", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        Text("Doc Verification Engine", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            /* ---------- HISTORY SECTION ---------- */
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Inspection History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TextButton(onClick = { /* View All */ }) { Text("View All", color = MaterialTheme.colorScheme.primary) }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (isHistoryLoading) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Box(modifier = Modifier.weight(1f).height(120.dp).clip(RoundedCornerShape(24.dp)).shimmerEffect())
                    Box(modifier = Modifier.weight(1f).height(120.dp).clip(RoundedCornerShape(24.dp)).shimmerEffect())
                }
            } else if (historyList.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Search, null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No Inspections Yet", fontWeight = FontWeight.Bold)
                        Text("Start your first scan now", style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    historyList.take(6).chunked(2).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            rowItems.forEach { item ->
                                HistoryCardPro(carName = item.carName, date = item.date, score = item.overallScore, Modifier.weight(1f)) { onHistoryClick(item) }
                            }
                            if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun ModeCardPro(image: Int, title: String, subtitle: String, modifier: Modifier, color: Color, onClick: () -> Unit) {
    Surface(
        modifier = modifier.height(200.dp).clickable { onClick() },
        shape = RoundedCornerShape(32.dp),
        color = color,
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            SafeImage(image, 56)
            Spacer(modifier = Modifier.height(16.dp))
            Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(12.dp))
            Surface(modifier = Modifier.height(4.dp).width(32.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)) {}
        }
    }
}

@Composable
fun HistoryCardPro(carName: String, date: String, score: Int, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Surface(modifier = Modifier.size(40.dp), shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Star, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
                }
                Text("${score}%", fontWeight = FontWeight.Black, color = if(score > 80) Color(0xFF10B981) else MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(carName, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SafeImage(resId: Int, size: Int) {
    runCatching {
        Image(
            painter = painterResource(id = resId),
            contentDescription = null,
            modifier = Modifier.size(size.dp).clip(RoundedCornerShape((size/3).dp))
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}

