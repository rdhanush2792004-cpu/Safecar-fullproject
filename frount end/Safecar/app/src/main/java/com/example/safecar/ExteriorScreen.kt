package com.example.safecar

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
fun ExteriorChecklistScreen(
    carName: String,
    initialCheckedCount: Int = 0,
    onSaveProgress: (Int) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val totalItems = 25
    var checkedCount by remember { mutableIntStateOf(initialCheckedCount) }
    val progressValue = checkedCount.toFloat() / totalItems
    val isFinished = checkedCount == totalItems
    var showCelebration by remember { mutableStateOf(false) }
    var isSaved by remember { mutableStateOf(false) }

    // Trigger celebration when finished
    LaunchedEffect(isFinished) {
        if (isFinished) {
            showCelebration = true
        }
    }

    if (showCelebration) {
        ExteriorCelebrationDialog(
            title = stringResource(R.string.exterior_celeb_title),
            message = stringResource(R.string.exterior_celeb_msg, carName),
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
            /* ---------- HEADER ---------- */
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
                        text = stringResource(R.string.exterior),
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            /* ---------- PROGRESS ---------- */
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.inspection_progress),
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
                progress = { progressValue },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp),
                color = if (isFinished) Color(0xFF10B981) else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.completed_percent_label, (progressValue * 100).toInt(), checkedCount, totalItems),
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
                ExteriorSectionCard(
                    title = stringResource(R.string.exterior_category_body),
                    items = listOf(
                        "Uneven paint color",
                        "Scratches or dents",
                        "Paint overspray",
                        "Panel gaps misalignment",
                        "Body ripple marks"
                    ),
                    onChecked = { checkedCount += it }
                )

                Spacer(modifier = Modifier.height(12.dp))
                ExteriorSectionCard(
                    title = stringResource(R.string.exterior_category_glass),
                    items = listOf(
                        "Windshield cracks",
                        "Glass scratches",
                        "Fogging inside glass",
                        "Mirror condition",
                        "Power mirror working"
                    ),
                    onChecked = { checkedCount += it }
                )

                Spacer(modifier = Modifier.height(12.dp))
                ExteriorSectionCard(
                    title = stringResource(R.string.exterior_category_lights),
                    items = listOf(
                        "Headlights brightness",
                        "Fog lights",
                        "Brake lights",
                        "Indicators",
                        "Moisture inside lights"
                    ),
                    onChecked = { checkedCount += it }
                )

                Spacer(modifier = Modifier.height(12.dp))
                ExteriorSectionCard(
                    title = stringResource(R.string.exterior_category_tires),
                    items = listOf(
                        "Tyre tread depth",
                        "Uneven tyre wear",
                        "Sidewall cracks",
                        "Spare tyre",
                        "Wheel bends"
                    ),
                    onChecked = { checkedCount += it }
                )

                Spacer(modifier = Modifier.height(12.dp))
                ExteriorSectionCard(
                    title = stringResource(R.string.exterior_category_safety),
                    items = listOf(
                        "Horn working",
                        "Mud flaps",
                        "Number plate",
                        "Reflectors",
                        "Sensor alignment"
                    ),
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
fun ExteriorCelebrationDialog(title: String, message: String, onDismiss: () -> Unit) {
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

@Composable
fun ExteriorSectionCard(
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
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(12.dp))
            items.forEach { label ->
                ExteriorChecklistItem(label, onChecked)
            }
        }
    }
}

@Composable
fun ExteriorChecklistItem(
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
        Text(label, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp)
    }
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun ExteriorChecklistPreview() {
    MaterialTheme {
        ExteriorChecklistScreen("Toyota Glanza")
    }
}
