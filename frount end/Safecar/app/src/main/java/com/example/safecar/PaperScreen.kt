package com.example.safecar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.safecar.R

@Composable
fun PaperworkChecklistScreen(
    carName: String,
    initialCheckedCount: Int = 0,
    onSaveProgress: (Int) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val totalChecks = 42 
    var checkedCount by remember { mutableIntStateOf(initialCheckedCount) }
    val progress = checkedCount.toFloat() / totalChecks
    val isFinished = checkedCount == totalChecks
    var showCelebration by remember { mutableStateOf(false) }
    var isSaved by remember { mutableStateOf(false) }

    LaunchedEffect(isFinished) {
        if (isFinished) {
            showCelebration = true
        }
    }

    if (showCelebration) {
        PaperworkCelebrationDialog(
            title = stringResource(R.string.paperwork_celeb_title),
            message = stringResource(R.string.paperwork_celeb_msg, carName),
            onDismiss = { showCelebration = false }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
        ) {
            /* ---------- HEADER WITH BACK ---------- */
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = carName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = stringResource(R.string.paperwork),
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            /* ---------- TOTAL PROGRESS ---------- */
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.verification_progress),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                    fontSize = 16.sp
                )
                if (isFinished) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Finished",
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp),
                color = if (isFinished) Color(0xFF10B981) else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.completed_percent_label, (progress * 100).toInt(), checkedCount, totalChecks),
                color = if (isFinished) Color(0xFF10B981) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                fontWeight = if (isFinished) FontWeight.Bold else FontWeight.Medium,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            /* ---------- CONTENT ---------- */
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                PaperSectionCard(
                    title = stringResource(R.string.paper_category_rc),
                    items = listOf(
                        "Owner name matches seller", "Registration & chassis match", "Engine number verified",
                        "Vehicle class correct", "Fuel type correct", "Manufacturing year",
                        "RC validity active", "No duplicate or altered RC"
                    ),
                    onChecked = { checkedCount += it }
                )

                Spacer(modifier = Modifier.height(12.dp))
                PaperSectionCard(
                    title = stringResource(R.string.paper_category_insurance),
                    items = listOf(
                        "Insurance is valid", "Policy type verified", "Policy expiry checked",
                        "Engine & chassis match RC", "NCB status verified", "No fake policy"
                    ),
                    onChecked = { checkedCount += it }
                )

                Spacer(modifier = Modifier.height(12.dp))
                PaperSectionCard(
                    title = stringResource(R.string.paper_category_puc),
                    items = listOf("PUC certificate valid", "Emission values within limits", "Registration matches"),
                    onChecked = { checkedCount += it }
                )

                Spacer(modifier = Modifier.height(12.dp))
                PaperSectionCard(
                    title = stringResource(R.string.paper_category_service),
                    items = listOf(
                        "Authorized records", "Regular intervals", "Major repairs disclosed",
                        "Odometer consistency", "No rollback signs"
                    ),
                    onChecked = { checkedCount += it }
                )

                Spacer(modifier = Modifier.height(12.dp))
                PaperSectionCard(
                    title = stringResource(R.string.paper_category_tax),
                    items = listOf("Lifetime tax paid", "State tax validity", "Interstate refund status"),
                    onChecked = { checkedCount += it }
                )

                Spacer(modifier = Modifier.height(12.dp))
                PaperSectionCard(
                    title = stringResource(R.string.paper_category_loan),
                    items = listOf("HP removed from RC", "Bank NOC available", "Form 35 submitted", "No active loan"),
                    onChecked = { checkedCount += it }
                )

                Spacer(modifier = Modifier.height(12.dp))
                PaperSectionCard(
                    title = stringResource(R.string.paper_category_ownership),
                    items = listOf("Form 29 available", "Form 30 available", "Seller signature", "Buyer address proof"),
                    onChecked = { checkedCount += it }
                )

                Spacer(modifier = Modifier.height(12.dp))
                PaperSectionCard(
                    title = stringResource(R.string.paper_category_accident),
                    items = listOf("Insurance claim history", "Structural damage disclosed", "No total loss record"),
                    onChecked = { checkedCount += it }
                )

                Spacer(modifier = Modifier.height(12.dp))
                PaperSectionCard(
                    title = stringResource(R.string.paper_category_police),
                    items = listOf("Vehicle not stolen", "No police cases", "Not blacklisted (VAHAN)"),
                    onChecked = { checkedCount += it }
                )

                Spacer(modifier = Modifier.height(12.dp))
                PaperSectionCard(
                    title = "🔑 Keys & Manuals",
                    items = listOf("Spare key available", "Owner manual", "Service booklet"),
                    onChecked = { checkedCount += it }
                )

                Spacer(modifier = Modifier.height(32.dp))

                // 💾 SAVE BUTTON
                Button(
                    onClick = { 
                        isSaved = true
                        onSaveProgress(checkedCount)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .padding(bottom = 8.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSaved) Color(0xFF10B981) else MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    enabled = !isSaved
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isSaved) Icons.Default.Check else Icons.Default.Save,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isSaved) stringResource(R.string.saved_label) else stringResource(R.string.save_progress),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun PaperSectionCard(
    title: String,
    items: List<String>,
    onChecked: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
            items.forEach { label ->
                PaperChecklistItem(label, onChecked)
            }
        }
    }
}

@Composable
fun PaperChecklistItem(
    label: String,
    onChecked: (Int) -> Unit
) {
    var checked by remember { mutableStateOf(false) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 6.dp)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = {
                checked = it
                onChecked(if (it) 1 else -1)
            },
            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp)
    }
}

@Composable
fun PaperworkCelebrationDialog(title: String, message: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(stringResource(R.string.awesome_label), color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.SemiBold)
            }
        },
        icon = {
            Icon(
                imageVector = Icons.Default.Stars,
                contentDescription = null,
                tint = Color(0xFFF59E0B),
                modifier = Modifier.size(72.dp)
            )
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Text(
                text = message,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun PaperworkChecklistPreview() {
    MaterialTheme {
        PaperworkChecklistScreen("Toyota Glanza")
    }
}
