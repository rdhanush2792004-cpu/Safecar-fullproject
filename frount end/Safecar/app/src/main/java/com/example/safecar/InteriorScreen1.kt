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
fun InteriorChecklistScreen(
    carName: String,
    initialCheckedCount: Int = 0,
    onSaveProgress: (Int) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val totalItems = 43 
    var checkedCount by remember { mutableIntStateOf(initialCheckedCount) }
    val progress = checkedCount.toFloat() / totalItems
    val isFinished = checkedCount == totalItems
    var showCelebration by remember { mutableStateOf(false) }
    var isSaved by remember { mutableStateOf(false) }

    LaunchedEffect(isFinished) {
        if (isFinished) {
            showCelebration = true
        }
    }

    if (showCelebration) {
        InteriorCelebrationDialog(
            title = stringResource(R.string.interior_celeb_title),
            message = stringResource(R.string.interior_celeb_msg, carName),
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
                        text = stringResource(R.string.interior),
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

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
                text = stringResource(R.string.completed_percent_label, (progress * 100).toInt(), checkedCount, totalItems),
                color = if (isFinished) Color(0xFF10B981) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                fontWeight = if (isFinished) FontWeight.Bold else FontWeight.Medium,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                ChecklistCard(stringResource(R.string.seats_upholstery), listOf(
                    stringResource(R.string.seat_fabric_check), stringResource(R.string.driver_seat_wear),
                    stringResource(R.string.seat_foam_sag), stringResource(R.string.seat_adj_check), stringResource(R.string.seat_belts_check)
                ), onCheckedChange = { checkedCount += it })

                Spacer(modifier = Modifier.height(12.dp))
                ChecklistCard(stringResource(R.string.interior_category_dashboard), listOf(
                    stringResource(R.string.dashboard_cracks), stringResource(R.string.loose_panels), stringResource(R.string.dash_alignment), stringResource(R.string.sticky_buttons)
                ), onCheckedChange = { checkedCount += it })

                Spacer(modifier = Modifier.height(12.dp))
                ChecklistCard(stringResource(R.string.interior_category_ac), listOf(
                    stringResource(R.string.ac_cooling), stringResource(R.string.heater_working), stringResource(R.string.airflow_vents), stringResource(R.string.strange_smells), stringResource(R.string.ac_display_working)
                ), onCheckedChange = { checkedCount += it })

                Spacer(modifier = Modifier.height(12.dp))
                ChecklistCard(stringResource(R.string.interior_category_electronics), listOf(
                    stringResource(R.string.touchscreen_check), stringResource(R.string.speakers_clarity), stringResource(R.string.bluetooth_carplay), stringResource(R.string.reverse_camera), stringResource(R.string.steering_controls)
                ), onCheckedChange = { checkedCount += it })

                Spacer(modifier = Modifier.height(12.dp))
                ChecklistCard(stringResource(R.string.interior_category_cluster), listOf(
                    stringResource(R.string.warning_lights), stringResource(R.string.odometer_consistency), stringResource(R.string.speedometer_accuracy), stringResource(R.string.cluster_backlight)
                ), onCheckedChange = { checkedCount += it })

                Spacer(modifier = Modifier.height(12.dp))
                ChecklistCard(stringResource(R.string.interior_category_doors), listOf(
                    stringResource(R.string.power_windows), stringResource(R.string.central_locking), stringResource(R.string.door_handles), stringResource(R.string.closing_sound)
                ), onCheckedChange = { checkedCount += it })

                Spacer(modifier = Modifier.height(12.dp))
                ChecklistCard(stringResource(R.string.interior_category_cleanliness), listOf(
                    stringResource(R.string.moldy_smell), stringResource(R.string.water_damage), stringResource(R.string.mold_under_mats), stringResource(R.string.fuel_chem_smell)
                ), onCheckedChange = { checkedCount += it })

                Spacer(modifier = Modifier.height(12.dp))
                ChecklistCard(stringResource(R.string.interior_category_storage), listOf(
                    stringResource(R.string.glove_box_check), stringResource(R.string.cup_holders_check), stringResource(R.string.center_console_check), stringResource(R.string.boot_lining_check)
                ), onCheckedChange = { checkedCount += it })

                Spacer(modifier = Modifier.height(12.dp))
                ChecklistCard(stringResource(R.string.interior_category_safety), listOf(
                    stringResource(R.string.airbag_indicators), stringResource(R.string.child_lock_check), stringResource(R.string.isofix_mounts), stringResource(R.string.pretensioners_check)
                ), onCheckedChange = { checkedCount += it })

                Spacer(modifier = Modifier.height(12.dp))
                ChecklistCard(stringResource(R.string.interior_category_accessories), listOf(
                    stringResource(R.string.interior_lights), stringResource(R.string.usb_ports), stringResource(R.string.sunroof_controls), stringResource(R.string.power_mirrors)
                ), onCheckedChange = { checkedCount += it })

                Spacer(modifier = Modifier.height(32.dp))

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
fun InteriorCelebrationDialog(title: String, message: String, onDismiss: () -> Unit) {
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
fun ChecklistCard(
    title: String,
    items: List<String>,
    onCheckedChange: (Int) -> Unit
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
            items.forEach { item ->
                ChecklistItem(item, onCheckedChange)
            }
        }
    }
}

@Composable
fun ChecklistItem(
    label: String,
    onCheckedChange: (Int) -> Unit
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
                onCheckedChange(if (it) 1 else -1)
            },
            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp)
    }
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun InteriorChecklistScreenPreview() {
    MaterialTheme {
        InteriorChecklistScreen("Toyota Glanza")
    }
}
