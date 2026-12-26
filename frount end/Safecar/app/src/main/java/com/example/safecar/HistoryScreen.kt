package com.example.safecar

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import androidx.compose.ui.res.stringResource
import com.example.safecar.R
    
@Composable
fun HistoryScreen(
    carName: String = "Toyota Glanza",
    intCount: Int = 0,
    extCount: Int = 0,
    papCount: Int = 0,
    aiDamagePercent: Double = 0.0,
    aiDamages: List<String> = emptyList(),
    resultImageUrls: List<String> = emptyList(),
    inputImageUrls: List<String> = emptyList(),
    carNumber: String = "",
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val totalItems = 43 + 25 + 42
    val totalChecked = intCount + extCount + papCount
    val scorePercentage = if (totalItems > 0) (totalChecked * 100) / totalItems else 0

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {

            /* ---------- HEADER ---------- */
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.ai_history_report),
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "$carName ${if(carNumber.isNotEmpty()) "• $carNumber" else ""}",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                
                // Print/Export to PDF Button
                IconButton(onClick = {
                    exportAsPdf(
                        context = context,
                        carName = carName,
                        score = scorePercentage,
                        overallStatus = when {
                            scorePercentage >= 95 -> context.getString(R.string.excellent_condition)
                            scorePercentage >= 75 -> context.getString(R.string.good_condition)
                            scorePercentage >= 50 -> context.getString(R.string.needs_attention)
                            else -> context.getString(R.string.critical_condition)
                        },
                        intCount = intCount,
                        extCount = extCount,
                        papCount = papCount,
                        overallDamage = com.example.safecar.network.DamageResponse(
                            damagePercent = aiDamagePercent,
                            damages = aiDamages
                        ),
                        resultImageUrls = resultImageUrls,
                        inputImageUrls = inputImageUrls,
                        carNumber = carNumber
                    )
                }) {
                    Icon(
                        imageVector = Icons.Rounded.PictureAsPdf,
                        contentDescription = "Export to PDF",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
                IconButton(onClick = {
                    shareReport(
                        context = context,
                        carName = carName,
                        score = scorePercentage,
                        overallStatus = when {
                            scorePercentage >= 95 -> context.getString(R.string.excellent_condition)
                            scorePercentage >= 75 -> context.getString(R.string.good_condition)
                            scorePercentage >= 50 -> context.getString(R.string.needs_attention)
                            else -> context.getString(R.string.critical_condition)
                        },
                        intCount = intCount,
                        extCount = extCount,
                        papCount = papCount,
                        overallDamage = com.example.safecar.network.DamageResponse(
                            damagePercent = aiDamagePercent,
                            damages = aiDamages
                        ),
                        resultImageUrls = resultImageUrls,
                        inputImageUrls = inputImageUrls,
                        carNumber = carNumber
                    )
                }) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Share Report",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            /* ---------- SCORE CARD ---------- */
            val scoreBgColor = when {
                scorePercentage >= 70 -> Color(0xFFD1FAE5)
                scorePercentage >= 40 -> Color(0xFFFEF3C7)
                else -> MaterialTheme.colorScheme.errorContainer
            }
            val scoreTextColor = when {
                scorePercentage >= 70 -> Color(0xFF065F46)
                scorePercentage >= 40 -> Color(0xFF92400E)
                else -> MaterialTheme.colorScheme.onErrorContainer
            }

            Surface(
                modifier = Modifier.fillMaxWidth().height(130.dp),
                shape = RoundedCornerShape(28.dp),
                color = scoreBgColor,
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(R.string.overall_inspection_score),
                        color = scoreTextColor.copy(alpha = 0.8f),
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "$scorePercentage%",
                        color = scoreTextColor,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.displayMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = stringResource(R.string.detailed_analysis),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(16.dp))
            
            if (aiDamagePercent > 0.0 || aiDamages.isNotEmpty()) {
                OverallDamageCard(
                    com.example.safecar.network.DamageResponse(
                        damagePercent = aiDamagePercent,
                        damages = aiDamages
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            if (resultImageUrls.isNotEmpty() && inputImageUrls.size == resultImageUrls.size) {
                Text(
                    stringResource(R.string.ai_comparison_header),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                resultImageUrls.indices.forEach { i ->
                    HistoryImageCard(
                        index = i + 1,
                        inputUrl = inputImageUrls[i],
                        resultUrl = resultImageUrls[i]
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            /* ---------- INTERIOR ---------- */
            ResultCard(
                title = stringResource(R.string.interior_analysis),
                status = stringResource(R.string.items_inspected, intCount, 43),
                statusColor = if (intCount == 43) Color(0xFF10B981) else Color(0xFFF59E0B),
                points = listOf(
                    stringResource(R.string.cabin_electronics_msg),
                    stringResource(R.string.upholstery_seat_msg),
                    stringResource(R.string.tech_features_msg)
                )
            )

            /* ---------- EXTERIOR ---------- */
            ResultCard(
                title = stringResource(R.string.exterior_analysis),
                status = stringResource(R.string.items_inspected, extCount, 25),
                statusColor = if (extCount == 25) Color(0xFF10B981) else MaterialTheme.colorScheme.error,
                points = listOf(
                    stringResource(R.string.body_panel_paint_msg),
                    stringResource(R.string.glass_mirror_msg),
                    stringResource(R.string.lights_signaling_msg)
                )
            )

            /* ---------- PAPERWORK ---------- */
            ResultCard(
                title = stringResource(R.string.paperwork_verification),
                status = stringResource(R.string.verified_label, papCount, 42),
                statusColor = if (papCount == 42) Color(0xFF10B981) else Color(0xFFF59E0B),
                points = listOf(
                    stringResource(R.string.rc_ownership_msg),
                    stringResource(R.string.insurance_puc_msg),
                    stringResource(R.string.service_history_msg)
                )
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

/* ---------- RESULT CARD ---------- */
@Composable
fun ResultCard(
    title: String,
    status: String,
    statusColor: Color,
    points: List<String>
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {

            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = status,
                color = statusColor,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(12.dp))

            points.forEach {
                Row(modifier = Modifier.padding(bottom = 4.dp), verticalAlignment = Alignment.Top) {
                    Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), modifier = Modifier.padding(end = 6.dp))
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

/* ---------- PREVIEW ---------- */
@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun HistoryScreenPreview() {
    MaterialTheme {
        HistoryScreen("Toyota Glanza", 40, 20, 35)
    }
}

@Composable
fun HistoryImageCard(index: Int, inputUrl: String, resultUrl: String) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth().height(160.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Original Image
            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Image(
                    painter = rememberAsyncImagePainter(ImageRequest.Builder(context).data(inputUrl).crossfade(true).build()),
                    contentDescription = "Original photo $index",
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Surface(
                    modifier = Modifier.align(Alignment.TopStart).padding(4.dp),
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(stringResource(R.string.original_label), color = Color.White, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                }
            }
            
            // Result Image
            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Image(
                    painter = rememberAsyncImagePainter(ImageRequest.Builder(context).data(resultUrl).crossfade(true).build()),
                    contentDescription = "AI Marked photo $index",
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Surface(
                    modifier = Modifier.align(Alignment.TopStart).padding(4.dp),
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(stringResource(R.string.ai_marked_label), color = Color.White, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                }
            }
        }
    }
}
