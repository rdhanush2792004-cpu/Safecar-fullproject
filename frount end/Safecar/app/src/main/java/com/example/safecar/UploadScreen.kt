package com.example.safecar

import com.example.safecar.R
import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.safecar.network.DamageResponse
import com.example.safecar.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream

// Result per image
data class ImageScanResult(
    val originalImage: Any,       // Bitmap or Uri
    val damageResponse: DamageResponse,
    val resultImageUrl: String,   // Full URL to annotated image
    val inputImageUrl: String     // Full URL to original uploaded image
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadScreen(
    carName: String = "Toyota Glanza",
    onBackClick: () -> Unit = {},
    onScanClick: () -> Unit = {},
    onScanComplete: (DamageResponse, List<ImageScanResult>, String) -> Unit = { _, _, _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Dynamic image list — user adds as many as they want
    val capturedImages = remember { mutableStateListOf<Any>() }
    var showOptionDialog by remember { mutableStateOf(false) }

    // Scan states
    var isScanning by remember { mutableStateOf(false) }
    var scanProgress by remember { mutableIntStateOf(0) }
    val scanResults = remember { mutableStateListOf<ImageScanResult>() }
    var scanError by remember { mutableStateOf<String?>(null) }
    var overallDamage by remember { mutableStateOf<DamageResponse?>(null) }
    var carNumber by rememberSaveable { mutableStateOf("") }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            capturedImages.add(bitmap)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            capturedImages.add(uri)
        }
    }

    // Multi-image gallery picker
    val multiGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        capturedImages.addAll(uris)
    }

    if (showOptionDialog) {
        AlertDialog(
            onDismissRequest = { showOptionDialog = false },
            title = { Text(stringResource(R.string.add_photos_title), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
            text = { Text(stringResource(R.string.choose_add_photos_msg, carName), color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                TextButton(onClick = {
                    showOptionDialog = false
                    cameraLauncher.launch(null)
                }) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.camera), color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                Column {
                    TextButton(onClick = {
                        showOptionDialog = false
                        galleryLauncher.launch("image/*")
                    }) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.single_photo), color = MaterialTheme.colorScheme.primary)
                    }
                    TextButton(onClick = {
                        showOptionDialog = false
                        multiGalleryLauncher.launch("image/*")
                    }) {
                        Icon(Icons.Rounded.Collections, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.multiple_photos), color = MaterialTheme.colorScheme.primary)
                    }
                }
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(carName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.vehicle_inspection), fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.titleLarge)
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── Header ──
            Text(
                text = stringResource(R.string.upload_header_msg),
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.photos_added_status, capturedImages.size),
                color = MaterialTheme.colorScheme.primary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── Uploaded Images Grid ──
            if (capturedImages.isNotEmpty()) {
                val chunked = capturedImages.chunked(2)
                chunked.forEachIndexed { rowIdx, row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        row.forEachIndexed { colIdx, image ->
                            val imageIndex = rowIdx * 2 + colIdx
                            Box(modifier = Modifier.weight(1f)) {
                                ImageThumbnail(
                                    image = image,
                                    index = imageIndex,
                                    onRemove = {
                                        capturedImages.removeAt(imageIndex)
                                        // Clear results if images change
                                        scanResults.clear()
                                        overallDamage = null
                                    }
                                )
                            }
                        }
                        // Fill empty space if odd number
                        if (row.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // ── Add Photo Button ──
            if (scanResults.isEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .clickable { showOptionDialog = true },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.AddAPhoto, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(stringResource(R.string.add_photos_title), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Car Number Input ──
            if (scanResults.isEmpty()) {
                OutlinedTextField(
                    value = carNumber,
                    onValueChange = { newValue -> carNumber = newValue },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.car_number_label)) },
                    placeholder = { Text(stringResource(R.string.car_number_placeholder)) },
                    leadingIcon = { Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                    shape = RoundedCornerShape(20.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Transparent
                    )
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // ── SCAN NOW Button ──
            if (scanResults.isEmpty()) {
                Button(
                    onClick = {
                        isScanning = true
                        scanError = null
                        scanResults.clear()
                        scanProgress = 0

                        scope.launch {
                            val allDamages = mutableListOf<String>()
                            var maxDamagePercent = 0.0

                            for (i in capturedImages.indices) {
                                scanProgress = i + 1
                                val result = uploadImageForDetection(context, capturedImages[i])

                                if (result != null && result.error == null) {
                                    val baseUrl = RetrofitClient.getBaseUrl()
                                    scanResults.add(
                                        ImageScanResult(
                                            originalImage = capturedImages[i],
                                            damageResponse = result,
                                            resultImageUrl = "${baseUrl}uploads/${result.resultImage}",
                                            inputImageUrl = "${baseUrl}uploads/${result.inputImage}"
                                        )
                                    )
                                    allDamages.addAll(result.damages)
                                    if (result.damagePercent > maxDamagePercent) {
                                        maxDamagePercent = result.damagePercent
                                    }
                                } else {
                                    scanError = result?.error ?: "Failed to scan image ${i + 1}"
                                }
                            }

                            isScanning = false

                            if (scanResults.isNotEmpty()) {
                                val combined = DamageResponse(
                                    damagePercent = maxDamagePercent,
                                    damages = allDamages.distinct(),
                                    resultImage = scanResults.first().damageResponse.resultImage
                                )
                                overallDamage = combined
                                onScanComplete(combined, scanResults.toList(), carNumber) // Pass carNumber here
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    enabled = capturedImages.isNotEmpty() && !isScanning
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 3.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(stringResource(R.string.scanning_status, scanProgress, capturedImages.size), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Rounded.QrCodeScanner, contentDescription = null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(stringResource(R.string.scan_photos_button, capturedImages.size), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // ── Error ──
            if (scanError != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Error, null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(12.dp))
                        Text(scanError!!, color = MaterialTheme.colorScheme.onErrorContainer, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // ══════════════════════════════════════════
            // ── AI RESULTS: Marked Images + Damage ──
            // ══════════════════════════════════════════
            if (scanResults.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))

                // Overall damage summary
                if (overallDamage != null) {
                    OverallDamageCard(overallDamage!!)
                    Spacer(modifier = Modifier.height(24.dp))
                }

                Text(
                    stringResource(R.string.ai_marked_images_header),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Show each result with the annotated image
                scanResults.forEachIndexed { index, scanResult ->
                    MarkedImageCard(
                        index = index + 1,
                        scanResult = scanResult,
                        context = context
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Spacer(modifier = Modifier.height(24.dp))

                // ── VIEW FULL REPORT Button ──
                Button(
                    onClick = onScanClick,
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    )
                ) {
                    Icon(Icons.Default.Assessment, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(stringResource(R.string.view_full_report), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // ── SCAN AGAIN Button ──
                OutlinedButton(
                    onClick = {
                        scanResults.clear()
                        overallDamage = null
                        capturedImages.clear()
                        scanError = null
                    },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onBackground
                    )
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(stringResource(R.string.scan_again), fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// ── Overall Damage Summary Card ──
@Composable
fun OverallDamageCard(result: DamageResponse) {
    val damagePercent = result.damagePercent
    val damageColor = when {
        damagePercent == 0.0 -> Color(0xFF10B981) // Green
        damagePercent < 30 -> Color(0xFF10B981)
        damagePercent < 60 -> Color(0xFFF59E0B)   // Amber
        else -> MaterialTheme.colorScheme.error
    }
    val severityText = when {
        damagePercent == 0.0 -> stringResource(R.string.no_damage)
        damagePercent < 30 -> stringResource(R.string.minor_damage)
        damagePercent < 60 -> stringResource(R.string.moderate_damage)
        else -> stringResource(R.string.severe_damage)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(stringResource(R.string.ai_detection_summary), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(20.dp))

            // Damage percentage circle
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(damageColor.copy(alpha = 0.1f))
                    .border(5.dp, damageColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${damagePercent}%", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = damageColor)
                    Text(stringResource(R.string.exterior), fontSize = 12.sp, color = damageColor, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Surface(shape = RoundedCornerShape(20.dp), color = damageColor.copy(alpha = 0.15f)) {
                Text(severityText, modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp), color = damageColor, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            // Damage types
            if (result.damages.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(stringResource(R.string.detected_issues), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(10.dp))
                result.damages.forEach { damage ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)).padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(damage.replace("-", " ").replaceFirstChar { it.uppercase() }, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onErrorContainer, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

// ── Marked Image Card — shows the AI annotated result image ──
@Composable
fun MarkedImageCard(index: Int, scanResult: ImageScanResult, context: Context) {
    val dmg = scanResult.damageResponse
    val damageColor = when {
        dmg.damagePercent == 0.0 -> Color(0xFF10B981)
        dmg.damagePercent < 30 -> Color(0xFF10B981)
        dmg.damagePercent < 60 -> Color(0xFFF59E0B)
        else -> MaterialTheme.colorScheme.error
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.photo_index, index), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.weight(1f))
                Surface(shape = RoundedCornerShape(12.dp), color = damageColor.copy(alpha = 0.15f)) {
                    Text(
                        stringResource(R.string.damage_percent_label, dmg.damagePercent.toInt()),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        color = damageColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── COMPARISON IMAGES from server ──
            Row(
                modifier = Modifier.fillMaxWidth().height(180.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Original Image
                Card(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha=0.5f))
                ) {
                    Box {
                        Image(
                            painter = rememberAsyncImagePainter(
                                ImageRequest.Builder(context)
                                    .data(scanResult.inputImageUrl)
                                    .crossfade(true)
                                    .build()
                            ),
                            contentDescription = "Original photo $index",
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Surface(
                            modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                            color = Color.Black.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(stringResource(R.string.original_label), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp))
                        }
                    }
                }

                // AI Marked Image
                Card(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha=0.5f))
                ) {
                    Box {
                        Image(
                            painter = rememberAsyncImagePainter(
                                ImageRequest.Builder(context)
                                    .data(scanResult.resultImageUrl)
                                    .crossfade(true)
                                    .build()
                            ),
                            contentDescription = "AI marked damage for photo $index",
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Surface(
                            modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                            color = Color.Black.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(stringResource(R.string.ai_marked_label), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp))
                        }
                    }
                }
            }

            // Damages for this image
            if (dmg.damages.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                dmg.damages.forEach { damage ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            damage.replace("-", " ").replaceFirstChar { it.uppercase() },
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.no_damage), fontSize = 14.sp, color = Color(0xFF10B981), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// ── Image Thumbnail with remove button ──
@Composable
fun ImageThumbnail(image: Any, index: Int, onRemove: () -> Unit) {
    val context = LocalContext.current
    val bitmap = remember(image) {
        when (image) {
            is Bitmap -> image
            is Uri -> {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val source = ImageDecoder.createSource(context.contentResolver, image)
                        ImageDecoder.decodeBitmap(source)
                    } else {
                        @Suppress("DEPRECATION")
                        MediaStore.Images.Media.getBitmap(context.contentResolver, image)
                    }
                } catch (e: Exception) { null }
            }
            else -> null
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth().aspectRatio(1f),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Photo ${index + 1}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            // Remove button
            IconButton(
                onClick = onRemove,
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(28.dp)
                    .background(MaterialTheme.colorScheme.error, CircleShape)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Remove", tint = MaterialTheme.colorScheme.onError, modifier = Modifier.size(16.dp))
            }
            // Index badge
            Surface(
                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
                shape = RoundedCornerShape(8.dp),
                color = Color.Black.copy(alpha = 0.7f)
            ) {
                Text("${index + 1}", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ── Upload function ──
private suspend fun uploadImageForDetection(context: Context, image: Any): DamageResponse? {
    return withContext(Dispatchers.IO) {
        try {
            val bitmap = when (image) {
                is Bitmap -> image
                is Uri -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val source = ImageDecoder.createSource(context.contentResolver, image)
                        ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                        }
                    } else {
                        @Suppress("DEPRECATION")
                        MediaStore.Images.Media.getBitmap(context.contentResolver, image)
                    }
                }
                else -> return@withContext null
            }

            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)
            val imageBytes = stream.toByteArray()

            val requestBody = imageBytes.toRequestBody("image/jpeg".toMediaTypeOrNull())
            val imagePart = MultipartBody.Part.createFormData("image", "car_photo.jpg", requestBody)

            val response = RetrofitClient.instance.detectDamage(imagePart)
            if (response.isSuccessful) {
                response.body()
            } else {
                DamageResponse(error = "Server error: ${response.code()}")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            DamageResponse(error = "Connection failed: ${e.message}")
        }
    }
}

