package com.example.safecar

import com.example.safecar.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import android.content.Intent
import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import com.example.safecar.network.DamageResponse

@Composable
fun ReportScreen(
    carName: String,
    userEmail: String,
    intCount: Int = 0,
    extCount: Int = 0,
    papCount: Int = 0,
    scanResults: List<ImageScanResult> = emptyList(),
    overallDamage: DamageResponse? = null,
    carNumber: String = "",
    onBackClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onReportsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onSaveToHistory: () -> Unit = {},
    onHistoryItemClick: (InspectionHistory) -> Unit = {},
    historyList: List<InspectionHistory> = emptyList(),
    showSaveButton: Boolean = true,
    paddingValues: PaddingValues = PaddingValues(0.dp)
) {
    val context = LocalContext.current
    var isSaved by remember { mutableStateOf(false) }

    // --- Dynamic Score Calculation ---
    val totalMax = 43 + 25 + 42
    val totalInspected = intCount + extCount + papCount
    val vehicleScore = if (totalMax > 0) (totalInspected * 100) / totalMax else 0

    // --- Overall Status Determination ---
    val (overallStatus, overallColor) = when {
        vehicleScore >= 90 -> stringResource(R.string.excellent_condition) to Color(0xFF10B981) // Emerald 500
        vehicleScore >= 70 -> stringResource(R.string.good_condition) to Color(0xFF34D399) // Emerald 400
        vehicleScore >= 40 -> stringResource(R.string.needs_attention) to Color(0xFFF59E0B) // Amber 500
        else -> stringResource(R.string.critical_condition) to MaterialTheme.colorScheme.error
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { localPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = localPadding.calculateTopPadding(), bottom = paddingValues.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            /* ---------- HEADER WITH BACK ---------- */
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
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
                        text = "${carName ?: "Unknown"} ${if(!carNumber.isNullOrEmpty()) "• $carNumber" else ""}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.ai_diagnostic_report),
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                IconButton(onClick = {
                    exportAsPdf(context, carName, vehicleScore, overallStatus, intCount, extCount, papCount, overallDamage, scanResults.map { it.resultImageUrl }, scanResults.map { it.inputImageUrl }, carNumber)
                }) {
                    Icon(
                        imageVector = Icons.Rounded.PictureAsPdf,
                        contentDescription = "PDF Export",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
                IconButton(onClick = {
                    shareReport(context, carName, vehicleScore, overallStatus, intCount, extCount, papCount, overallDamage, scanResults.map { it.resultImageUrl }, scanResults.map { it.inputImageUrl }, carNumber)
                }) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Share",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.complete_analysis_subtitle), 
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(24.dp))

            HealthScoreCard(vehicleScore)
            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = stringResource(R.string.ai_scan_results),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (overallDamage != null) {
                OverallDamageCard(overallDamage)
                Spacer(modifier = Modifier.height(16.dp))
            } else {
                AiResultCard(
                    title = stringResource(R.string.overall_ai_scan),
                    status = overallStatus,
                    details = listOf(
                        stringResource(R.string.comprehensive_scan_msg),
                        stringResource(R.string.score_reflects_msg)
                    ),
                    statusColor = overallColor
                )
            }

            if (scanResults.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.ai_marked_images_header),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                scanResults.forEachIndexed { index, scanResult ->
                    MarkedImageCard(
                        index = index + 1,
                        scanResult = scanResult,
                        context = context
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Interior Result
            AiResultCard(
                title = stringResource(R.string.interior_analysis),
                status = stringResource(R.string.items_inspected, intCount, 43),
                details = if (intCount < 43) {
                    listOf(stringResource(R.string.warning_items_missed, 43 - intCount), stringResource(R.string.please_complete_checks))
                } else {
                    listOf(stringResource(R.string.all_points_verified), stringResource(R.string.dashboard_cabin_msg))
                },
                statusColor = if (intCount == 43) Color(0xFF10B981) else MaterialTheme.colorScheme.error
            )

            // Exterior Result
            AiResultCard(
                title = stringResource(R.string.exterior_analysis),
                status = stringResource(R.string.items_inspected, extCount, 25),
                details = if (extCount < 25) {
                    listOf(stringResource(R.string.warning_items_missed, 25 - extCount), stringResource(R.string.inspect_body_lights))
                } else {
                    listOf(stringResource(R.string.body_paint_verified), stringResource(R.string.structural_integrity_checked))
                },
                statusColor = if (extCount == 25) Color(0xFF10B981) else MaterialTheme.colorScheme.error
            )

            // Paperwork Verification
            AiResultCard(
                title = stringResource(R.string.paperwork_verification),
                status = stringResource(R.string.verified_label, papCount, 42),
                details = if (papCount < 42) {
                    listOf(stringResource(R.string.docs_pending_msg, 42 - papCount), stringResource(R.string.verify_rc_ins_puc))
                } else {
                    listOf(stringResource(R.string.all_docs_verified), stringResource(R.string.legal_service_records_clear))
                },
                statusColor = if (papCount == 42) Color(0xFF10B981) else MaterialTheme.colorScheme.error
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (showSaveButton) {
                // 💾 SAVE TO HISTORY BUTTON
                Button(
                    onClick = { 
                        if (!isSaved) {
                            isSaved = true
                            onSaveToHistory()
                            Toast.makeText(context, context.getString(R.string.msg_report_saved), Toast.LENGTH_LONG).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSaved) Color(0xFF10B981) else MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    enabled = !isSaved
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Check else Icons.Rounded.Save,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (isSaved) stringResource(R.string.saved_to_history) else stringResource(R.string.save_to_history),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            /* ---------- RECENT REPORTS LIST ---------- */
            Text(
                text = stringResource(R.string.my_reports_history),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (historyList.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.no_reports),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                historyList.forEach { historyItem ->
                    ReportHistoryItem(historyItem, onHistoryItemClick)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun ReportHistoryItem(item: InspectionHistory, onClick: (InspectionHistory) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick(item) },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${item.carName ?: "Unknown Car"} ${if(!(item.carNumber.isNullOrEmpty())) "(${item.carNumber})" else ""}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.date_label, item.date),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val statusText = if (item.overallScore > 70) stringResource(R.string.status_good) else if (item.overallScore > 40) stringResource(R.string.status_fair) else stringResource(R.string.status_critical)
                    val statusColor = if (item.overallScore > 70) Color(0xFF10B981) else if (item.overallScore > 40) Color(0xFFF59E0B) else MaterialTheme.colorScheme.error
                    
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = statusColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = statusText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            color = statusColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.score_label, item.overallScore),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun HealthScoreCard(score: Int) {
    val bgColor = when {
        score >= 70 -> Color(0xFFD1FAE5) // Emerald 100
        score >= 40 -> Color(0xFFFEF3C7) // Amber 100
        else -> MaterialTheme.colorScheme.errorContainer
    }
    
    val textColor = when {
        score >= 70 -> Color(0xFF065F46) // Emerald 800
        score >= 40 -> Color(0xFF92400E) // Amber 800
        else -> MaterialTheme.colorScheme.onErrorContainer
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp),
        shape = RoundedCornerShape(28.dp),
        color = bgColor,
        shadowElevation = 4.dp
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.overall_vehicle_health), 
                color = textColor.copy(alpha = 0.8f),
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$score%",
                color = textColor,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.displayMedium
            )
        }
    }
}

@Composable
fun AiResultCard(title: String, status: String, details: List<String>, statusColor: Color) {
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
            details.forEach { 
                Row(modifier = Modifier.padding(bottom = 4.dp), verticalAlignment = Alignment.Top) {
                    Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), modifier = Modifier.padding(end = 6.dp))
                    Text(text = it, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium) 
                }
            }
        }
    }
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun ReportScreenPreview() {
    MaterialTheme {
        ReportScreen("Toyota Glanza", "rdhanush2792004@gmail")
    }
}

fun shareReport(
    context: Context,
    carName: String,
    score: Int,
    overallStatus: String,
    intCount: Int,
    extCount: Int,
    papCount: Int,
    overallDamage: DamageResponse?,
    resultImageUrls: List<String> = emptyList(),
    inputImageUrls: List<String> = emptyList(),
    carNumber: String = ""
) {
    val aiDamageText = overallDamage?.let {
        "Damage: ${it.damagePercent}%\n" +
        "        Detected Issues: ${if (it.damages.isEmpty()) "None" else it.damages.joinToString(", ")}"
    } ?: "AI Scan not completed or unavailable."

    val imagesText = if (resultImageUrls.isNotEmpty()) {
        "\n\n🔹 Vehicle Photos:\n" + resultImageUrls.indices.joinToString("\n") { i ->
            "Photo ${i + 1}:\nOriginal: ${inputImageUrls.getOrNull(i) ?: "N/A"}\nAnnotated: ${resultImageUrls[i]}"
        }
    } else ""

    val reportText = """
        🚗 SafeCar AI Diagnostic Report 🚗
        Vehicle: $carName ${if(carNumber.isNotEmpty()) "($carNumber)" else ""}
        Overall Health Score: $score% ($overallStatus)
        
        🔹 AI Scan Summary:
        $aiDamageText$imagesText
        
        🔹 Checklist Summary:
        Interior: $intCount / 43 points
        Exterior: $extCount / 25 points
        Paperwork: $papCount / 42 verified
        
        Sent via SafeCar App
    """.trimIndent()
    
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Vehicle Diagnostic Report - $carName")
        putExtra(Intent.EXTRA_TEXT, reportText)
    }
    context.startActivity(Intent.createChooser(intent, "Share Report via"))
}

fun exportAsPdf(
    context: Context,
    carName: String,
    score: Int,
    overallStatus: String,
    intCount: Int,
    extCount: Int,
    papCount: Int,
    overallDamage: DamageResponse?,
    resultImageUrls: List<String> = emptyList(),
    inputImageUrls: List<String> = emptyList(),
    carNumber: String = ""
) {
    val aiDamageText = overallDamage?.let {
        "<b>Damage:</b> ${it.damagePercent}%<br>" +
        "<b>Detected Issues:</b> ${if (it.damages.isEmpty()) "None" else it.damages.joinToString(", ")}"
    } ?: "AI Scan not completed or unavailable."

    var imagesHtml = ""
    if (resultImageUrls.isNotEmpty() && inputImageUrls.size == resultImageUrls.size) {
        imagesHtml += "<div style='background-color: #f5f5f5; padding: 20px; border-radius: 10px; margin-top: 20px;'>"
        imagesHtml += "<h3 style='margin-top: 0; color: #1976D2;'>📸 Comparison Images</h3>"
        for (i in resultImageUrls.indices) {
            imagesHtml += """
                <div style="margin-bottom: 20px;">
                    <h4>Photo ${i + 1}</h4>
                    <table style="width: 100%; text-align: center;">
                        <tr>
                            <td style="width: 50%; padding-right: 10px;">
                                <p><b>Original</b></p>
                                <img src="${inputImageUrls[i]}" style="max-width: 100%; border-radius: 8px;" />
                            </td>
                            <td style="width: 50%; padding-left: 10px;">
                                <p><b>AI Annotated</b></p>
                                <img src="${resultImageUrls[i]}" style="max-width: 100%; border-radius: 8px;" />
                            </td>
                        </tr>
                    </table>
                </div>
            """.trimIndent()
        }
        imagesHtml += "</div>"
    }

    val htmlDocument = """
        <html>
        <head><title>SafeCar AI Report</title></head>
        <body style="font-family: Arial, sans-serif; padding: 40px; color: #333;">
            <h1 style="color: #1A56DB;">SafeCar AI Diagnostic Report</h1>
            <h2>Vehicle: $carName</h2>
            ${if(carNumber.isNotEmpty()) "<h3>License Plate: $carNumber</h3>" else ""}
            <hr>
            <h3>Overall Health Score: <span style="color: ${if(score>70) "green" else "red"}">$score% ($overallStatus)</span></h3>
            
            <div style="background-color: #f5f5f5; padding: 20px; border-radius: 10px; margin-top: 20px;">
                <h3 style="margin-top: 0; color: #1A56DB;">🤖 AI Scan Summary</h3>
                <p>$aiDamageText</p>
            </div>
            
            $imagesHtml
            
            <div style="background-color: #f5f5f5; padding: 20px; border-radius: 10px; margin-top: 20px;">
                <h3 style="margin-top: 0; color: #1A56DB;">📋 Checklist Summary</h3>
                <ul>
                    <li><b>Interior:</b> $intCount / 43 points</li>
                    <li><b>Exterior:</b> $extCount / 25 points</li>
                    <li><b>Paperwork:</b> $papCount / 42 verified</li>
                </ul>
            </div>
            <p style="text-align: center; margin-top: 50px; color: #999;">Generated via SafeCar App</p>
        </body>
        </html>
    """.trimIndent()

    val webView = WebView(context)
    val settings = webView.settings
    settings.javaScriptEnabled = true
    
    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView, url: String) {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
            val jobName = "SafeCar_Report_$carName"
            val printAdapter = view.createPrintDocumentAdapter(jobName)
            printManager.print(jobName, printAdapter, PrintAttributes.Builder().build())
        }
    }
    webView.loadDataWithBaseURL(null, htmlDocument, "text/HTML", "UTF-8", null)
}
