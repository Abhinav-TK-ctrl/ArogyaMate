package com.example.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import android.speech.RecognizerIntent
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Healing
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.FirstAidData
import com.example.data.FirstAidItem
import com.example.data.ScanRecord
import com.example.ui.theme.ArogyaScanTheme
import com.example.ui.theme.BorderGray
import com.example.ui.theme.CharcoalText
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.LightBackground
import com.example.ui.theme.NeutralDark
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SecondaryTeal
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArogyaApp(viewModel: ScanViewModel) {
    val context = LocalContext.current
    
    // Core state flows
    val selectedImage by viewModel.selectedImage.collectAsStateWithLifecycle()
    val symptoms by viewModel.symptoms.collectAsStateWithLifecycle()
    val isAnalyzing by viewModel.isAnalyzing.collectAsStateWithLifecycle()
    val analysisResult by viewModel.analysisResult.collectAsStateWithLifecycle()
    val severity by viewModel.severity.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val isEmergencyDetected by viewModel.isEmergencyDetected.collectAsStateWithLifecycle()
    val imageQualityWarning by viewModel.imageQualityWarning.collectAsStateWithLifecycle()
    val confidenceScore by viewModel.confidenceScore.collectAsStateWithLifecycle()
    
    // Offline States
    val isOfflineModeActive by viewModel.isOfflineModeActive.collectAsStateWithLifecycle()
    val offlineQueue by viewModel.offlineQueue.collectAsStateWithLifecycle()
    
    // Follow-Up States
    val isFollowUpActive by viewModel.isFollowUpActive.collectAsStateWithLifecycle()
    val followUpQuestions by viewModel.followUpQuestions.collectAsStateWithLifecycle()
    val followUpAnswers by viewModel.followUpAnswers.collectAsStateWithLifecycle()

    val allScans by viewModel.allScans.collectAsStateWithLifecycle()

    // Navigation Tabs: 0 -> Home, 1 -> Assistant Scan, 2 -> First Aid & Offline, 3 -> Logs
    var selectedScreenTab by remember { mutableStateOf(0) }

    // Active historic scan viewer state
    var selectedHistoricRecord by remember { mutableStateOf<ScanRecord?>(null) }
    var showDeleteConfirmDialog by remember { mutableStateOf<ScanRecord?>(null) }

    // Speech-to-Text Setup
    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val results = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spokenText = results?.firstOrNull() ?: ""
            if (spokenText.isNotEmpty()) {
                viewModel.setSymptoms(spokenText)
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.initFilesDir(context)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    ArogyaMateBrandedLogo(
                        emblemSize = 38.dp,
                        titleColor = Color.White,
                        subtitleColor = Color.White.copy(alpha = 0.85f),
                        titleFontSize = 18.sp,
                        subtitleFontSize = 10.sp
                    )
                },
                actions = {
                    // Offline Simulator Toggle Switch
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            text = if (isOfflineModeActive) "Offline Mode" else "Online",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                        Switch(
                            checked = isOfflineModeActive,
                            onCheckedChange = { viewModel.toggleOfflineMode() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = WarningAmber,
                                checkedTrackColor = Color.White.copy(alpha = 0.4f),
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = Color.White.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.testTag("offline_toggle_switch")
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryGreen
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp,
                modifier = Modifier.height(72.dp)
            ) {
                val navItems = listOf(
                    Triple(0, "Home", Icons.Default.Home to Icons.Outlined.Home),
                    Triple(1, "Scan / Consult", Icons.Filled.MedicalServices to Icons.Filled.MedicalServices),
                    Triple(2, "First Aid Support", Icons.Default.Book to Icons.Outlined.Book),
                    Triple(3, "History Logs", Icons.Default.History to Icons.Outlined.History)
                )

                navItems.forEach { (index, title, iconPair) ->
                    val isSelected = selectedScreenTab == index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { 
                            selectedScreenTab = index 
                            // If user clicked scan, clear previous state detail views to avoid UI blocks
                            if (index == 1) {
                                selectedHistoricRecord = null
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) iconPair.first else iconPair.second,
                                contentDescription = title,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = {
                            Text(
                                text = title,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryGreen,
                            selectedTextColor = PrimaryGreen,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray,
                            indicatorColor = PrimaryGreen.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier.testTag("nav_tab_$index")
                    )
                }
            }
        },
        containerColor = LightBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Error banner if any error is found
            AnimatedVisibility(
                visible = errorMessage != null,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically(),
                modifier = Modifier.align(Alignment.TopCenter).zIndex(10f)
            ) {
                errorMessage?.let { msg ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = EmergencyRed),
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.clearInputs() }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Error icon",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = msg,
                                color = Color.White,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Dismiss",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Screen Dispatcher
            when {
                selectedHistoricRecord != null -> {
                    // Open Historic detail full screen overlay
                    PremiumReportDetailScreen(
                        record = selectedHistoricRecord!!,
                        onBack = { selectedHistoricRecord = null },
                        onDelete = {
                            showDeleteConfirmDialog = selectedHistoricRecord
                        }
                    )
                }
                analysisResult != null -> {
                    // Active live assessment results screen
                    LiveReportResultScreen(
                        resultText = analysisResult!!,
                        severity = severity ?: "GREEN",
                        confidence = confidenceScore,
                        isEmergency = isEmergencyDetected,
                        selectedImage = selectedImage,
                        onScanAgain = { viewModel.clearInputs() },
                        onSaveReport = {
                            Toast.makeText(context, "Assessment auto-saved to secure local database.", Toast.LENGTH_LONG).show()
                            selectedScreenTab = 3 // Move to history tab to view saved record
                            viewModel.clearInputs()
                        }
                    )
                }
                else -> {
                    when (selectedScreenTab) {
                        0 -> HomeScreen(
                            onNavigateToScan = { selectedScreenTab = 1 },
                            onNavigateToFirstAid = { selectedScreenTab = 2 },
                            allScans = allScans,
                            onViewRecord = { selectedHistoricRecord = it }
                        )
                        1 -> ScannerAssessmentScreen(
                            viewModel = viewModel,
                            selectedImage = selectedImage,
                            symptoms = symptoms,
                            isAnalyzing = isAnalyzing,
                            imageQualityWarning = imageQualityWarning,
                            isEmergencyDetected = isEmergencyDetected,
                            isFollowUpActive = isFollowUpActive,
                            followUpQuestions = followUpQuestions,
                            followUpAnswers = followUpAnswers,
                            confidenceScore = confidenceScore,
                            speechRecognizerLauncher = speechRecognizerLauncher
                        )
                        2 -> FirstAidSupportScreen(
                            viewModel = viewModel,
                            isOfflineModeActive = isOfflineModeActive,
                            offlineQueue = offlineQueue,
                            onNavigateToScan = { selectedScreenTab = 1 }
                        )
                        3 -> HistoryLogsScreen(
                            allScans = allScans,
                            onViewRecord = { selectedHistoricRecord = it },
                            onDeleteRequest = { showDeleteConfirmDialog = it },
                            onClearAll = { viewModel.clearHistory() }
                        )
                    }
                }
            }
        }
    }

    // Confirm Delete Dialog
    if (showDeleteConfirmDialog != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = null },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteScan(showDeleteConfirmDialog!!)
                        showDeleteConfirmDialog = null
                        selectedHistoricRecord = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed)
                ) {
                    Text("Delete Forever")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteConfirmDialog = null }) {
                    Text("Cancel")
                }
            },
            title = { Text("Delete Health Assessment?") },
            text = { Text("This will permanently remove this diagnostic record, including any saved images. This action cannot be undone.") }
        )
    }
}

// ==========================================
// SCREEN 1: HOME SCREEN
// ==========================================
@Composable
fun HomeScreen(
    onNavigateToScan: () -> Unit,
    onNavigateToFirstAid: () -> Unit,
    allScans: List<ScanRecord>,
    onViewRecord: (ScanRecord) -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Daily health tips array
    val healthTips = listOf(
        "To make home Oral Rehydration Solution (ORS), mix 6 flat teaspoons of sugar and 1/2 flat teaspoon of salt into 1 Liter of clean drinking water.",
        "Always wash minor cuts and wounds with clean, running water for 5 minutes instead of harsh chemicals to avoid cell damage.",
        "Boil water for at least 1 minute and let it cool naturally to kill diarrhea-causing bacteria before drinking.",
        "Store medicine packages in a dark, dry container off the ground to prevent moisture degradation in humid conditions.",
        "When treating burns, place the burn under cold running water for 15 minutes. Never apply butter, grease, toothpaste or oils."
    )
    val randomTip = remember { healthTips.random() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Premium greeting card
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ArogyaMateBrandedLogo(
                emblemSize = 52.dp,
                titleColor = NeutralDark,
                subtitleColor = Color.Gray,
                titleFontSize = 24.sp,
                subtitleFontSize = 12.sp,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(PrimaryGreen.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Alerts",
                    tint = PrimaryGreen,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Hero Emergency Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF2F2)),
            border = BorderStroke(1.dp, EmergencyRed.copy(alpha = 0.3f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"))
                    context.startActivity(intent)
                }
                .testTag("emergency_trigger_card")
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(EmergencyRed),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalHospital,
                        contentDescription = "Hospital Red",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1.0f)) {
                    Text(
                        text = "MEDICAL EMERGENCY?",
                        fontWeight = FontWeight.Bold,
                        color = EmergencyRed,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Experiencing chest pain, breathing struggles, or severe bleeding? Tap here to call Emergency (112) immediately.",
                        fontSize = 12.sp,
                        color = Color.DarkGray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Large Primary Action Button
        Button(
            onClick = onNavigateToScan,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .testTag("begin_assessment_hero_btn")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MedicalServices,
                    contentDescription = "Scan",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "New Symptom / Photo Assessment",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Quick Actions Grid
        Text(
            text = "Quick Actions",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = NeutralDark,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // First aid card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderGray),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNavigateToFirstAid() }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Icon(
                        imageVector = Icons.Default.Healing,
                        contentDescription = "First Aid",
                        tint = SecondaryTeal,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "First Aid Library",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = NeutralDark
                    )
                    Text(
                        text = "Offline guide for snake bites, heat, choking & burns.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        lineHeight = 15.sp
                    )
                }
            }

            // Pharmacy OCR shortcut
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderGray),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNavigateToScan() }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Icon(
                        imageVector = Icons.Default.LocalPharmacy,
                        contentDescription = "Meds",
                        tint = SuccessGreen,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Prescription Scan",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = NeutralDark
                    )
                    Text(
                        text = "Extract medicine names, dosages, instructions & expiry.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Daily Health Tip Banner
        Card(
            colors = CardDefaults.cardColors(containerColor = PrimaryGreen.copy(alpha = 0.08f)),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Tip",
                        tint = PrimaryGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "DAILY HEALTH TIP",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = PrimaryGreen,
                        letterSpacing = 1.sp
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = randomTip,
                    fontSize = 12.sp,
                    color = Color.DarkGray,
                    lineHeight = 17.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Recent Scans Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent Assessments",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = NeutralDark
            )
            if (allScans.isNotEmpty()) {
                Text(
                    text = "${allScans.size} Total",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (allScans.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderGray),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = "Empty History",
                            tint = Color.LightGray,
                            modifier = Modifier.size(42.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No Assessments Logged Yet",
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = "Tap New Scan above to get started.",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                allScans.take(3).forEach { record ->
                    ScanListItemRow(record = record, onClick = { onViewRecord(record) })
                }
            }
        }
    }
}

// ==========================================
// SCREEN 2: SCANNER & ACTIVE CONSULT SCREEN
// ==========================================
@Composable
fun ScannerAssessmentScreen(
    viewModel: ScanViewModel,
    selectedImage: Bitmap?,
    symptoms: String,
    isAnalyzing: Boolean,
    imageQualityWarning: String?,
    isEmergencyDetected: Boolean,
    isFollowUpActive: Boolean,
    followUpQuestions: List<String>,
    followUpAnswers: Map<String, String>,
    confidenceScore: Int,
    speechRecognizerLauncher: androidx.activity.result.ActivityResultLauncher<Intent>
) {
    val context = LocalContext.current
    var showImageSourceDialog by remember { mutableStateOf(false) }

    // Launchers for Image capture/gallery selection
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.setSelectedImageFromUri(context, uri)
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            viewModel.setSelectedImage(bitmap)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            Text(
                text = "Guided Consultation",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark
            )
            Text(
                text = "AI-powered, localized screening with zero-jargon reports.",
                fontSize = 13.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        if (isAnalyzing) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderGray),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(80.dp)
                        ) {
                            CircularProgressIndicator(
                                color = PrimaryGreen,
                                strokeWidth = 3.dp,
                                modifier = Modifier.fillMaxSize()
                            )
                            ArogyaMateLogoEmblem(
                                size = 48.dp
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "ArogyaMate AI is Reasoning...",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = NeutralDark
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Combining visual features, symptom severity checks, and question parameters for a secure overview...",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else if (isFollowUpActive && followUpQuestions.isNotEmpty()) {
            // Interactive Follow-up Questions flow
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderGray),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryGreen)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "HEALTH WORKER FOLLOW-UP",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = PrimaryGreen,
                                letterSpacing = 1.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "To ensure a highly accurate medical assessment, please answer these additional questions if applicable:",
                            fontSize = 13.sp,
                            color = Color.DarkGray
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        followUpQuestions.forEachIndexed { idx, q ->
                            val currentAnswer = followUpAnswers[q] ?: ""
                            Text(
                                text = "${idx + 1}. $q",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = NeutralDark
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = currentAnswer,
                                onValueChange = { viewModel.updateFollowUpAnswer(q, it) },
                                placeholder = { Text("E.g. Yes, 2 days ago, mild pain", fontSize = 12.sp) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("follow_up_input_$idx"),
                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryGreen,
                                    unfocusedBorderColor = BorderGray
                                ),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.clearInputs() },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Gray)
                            ) {
                                Text("Restart")
                            }
                            Button(
                                onClick = { viewModel.analyzeScan(context) },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                modifier = Modifier.testTag("submit_answers_btn")
                            ) {
                                Text("Generate Health Report")
                            }
                        }
                    }
                }
            }
        } else {
            // General Scanner Inputs
            item {
                // Section 1: Capture or Upload
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderGray),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "IMAGE INPUT (Optional)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = PrimaryGreen,
                            letterSpacing = 1.sp,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Text(
                            text = "Scan prescription paper, medicine strip packages, or skin rashes.",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            modifier = Modifier.align(Alignment.Start).padding(bottom = 12.dp)
                        )

                        if (selectedImage == null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(LightBackground)
                                    .border(1.dp, BorderGray, RoundedCornerShape(10.dp))
                                    .clickable { showImageSourceDialog = true }
                                    .testTag("image_upload_trigger"),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Outlined.CameraAlt,
                                        contentDescription = "Capture icon",
                                        tint = PrimaryGreen,
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Tap to Capture or Upload Photo",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = PrimaryGreen
                                    )
                                }
                            }
                        } else {
                            // Image Preview & Quality Badge Check
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, BorderGray, RoundedCornerShape(10.dp))
                            ) {
                                Image(
                                    bitmap = selectedImage.asImageBitmap(),
                                    contentDescription = "Input capture",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                // Clear Image Button
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.6f))
                                        .clickable { viewModel.setSelectedImage(null) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Clear image",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            // Blurry/Low Quality Check banner
                            if (imageQualityWarning != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Warning,
                                            contentDescription = "Warning",
                                            tint = WarningAmber,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = imageQualityWarning,
                                            fontSize = 11.sp,
                                            color = Color.DarkGray,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "Retake",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryGreen,
                                            modifier = Modifier
                                                .clickable { showImageSourceDialog = true }
                                                .padding(horizontal = 4.dp)
                                        )
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.align(Alignment.Start)) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = "Success",
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Image Quality Verified: High Clarity",
                                        fontSize = 11.sp,
                                        color = SuccessGreen
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Section 2: Symptoms & Speech Input
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderGray),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DESCRIBE SYMPTOMS",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = PrimaryGreen,
                                letterSpacing = 1.sp
                            )
                            // Voice Button
                            IconButton(
                                onClick = {
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Describe symptoms, pain, fever or durations clearly...")
                                    }
                                    try {
                                        speechRecognizerLauncher.launch(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Voice input not supported on this device.", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryGreen.copy(alpha = 0.1f))
                                    .testTag("voice_mic_trigger")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Voice mic input",
                                    tint = PrimaryGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = symptoms,
                            onValueChange = { viewModel.setSymptoms(it) },
                            placeholder = {
                                Text(
                                    text = "E.g. Fever for 3 days with shivering, dry cough, and a red rash starting on my foot...",
                                    fontSize = 13.sp,
                                    color = Color.LightGray
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 100.dp)
                                .testTag("symptoms_text_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryGreen,
                                unfocusedBorderColor = BorderGray
                            ),
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp)
                        )

                        if (isEmergencyDetected) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF2F2)),
                                border = BorderStroke(1.dp, EmergencyRed.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Warning,
                                        contentDescription = "Emergency Warning",
                                        tint = EmergencyRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "⚠️ Emergency Red Flag Detected. App automatically overrides severity level to RED regardless of image analysis. Call 112 immediately if symptoms worsen.",
                                        fontSize = 11.sp,
                                        color = EmergencyRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Confidence assessment preview
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Assessment Input Quality",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "$confidenceScore%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { confidenceScore / 100f },
                    color = PrimaryGreen,
                    trackColor = BorderGray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { viewModel.initiateAssessment() },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("analyze_consult_btn")
                ) {
                    Text(
                        text = "Begin Consultation",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    // Capture Source Dialog
    if (showImageSourceDialog) {
        Dialog(onDismissRequest = { showImageSourceDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Select Photo Source",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = NeutralDark
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            showImageSourceDialog = false
                            takePictureLauncher.launch(null)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.CameraAlt, "Cam")
                            Spacer(Modifier.width(8.dp))
                            Text("Use Camera")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = {
                            showImageSourceDialog = false
                            galleryLauncher.launch("image/*")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Image, "Gallery")
                            Spacer(Modifier.width(8.dp))
                            Text("Open Device Gallery")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Cancel",
                        color = Color.Gray,
                        modifier = Modifier
                            .clickable { showImageSourceDialog = false }
                            .padding(8.dp)
                    )
                }
            }
        }
    }
}

// ==========================================
// SCREEN 3: FIRST AID & OFFLINE SCREEN
// ==========================================
@Composable
fun FirstAidSupportScreen(
    viewModel: ScanViewModel,
    isOfflineModeActive: Boolean,
    offlineQueue: List<OfflineQueueItem>,
    onNavigateToScan: () -> Unit
) {
    val context = LocalContext.current
    var expandedItemIndex by remember { mutableStateOf<Int?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "First Aid & Offline Hub",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark,
                    modifier = Modifier.weight(1f)
                )
                if (isOfflineModeActive) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(WarningAmber.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Offline Active",
                            color = WarningAmber,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
            Text(
                text = "Instant, high-quality healthcare guidance tailored for rural areas.",
                fontSize = 13.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Offline queue status panel if pending syncs exist
        if (offlineQueue.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                    border = BorderStroke(1.dp, Color(0xFF93C5FD)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "PENDING OFFLINE ASSESSMENTS (${offlineQueue.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color(0xFF1D4ED8),
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "You compiled draft scans while offline. Toggle 'Offline Mode' off in the top right to sync with Gemini immediately.",
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )
                        if (!isOfflineModeActive) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { viewModel.syncOfflineQueue(context) },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Sync Queued Drafts now")
                            }
                        }
                    }
                }
            }
        }

        // Emergency Direct Actions Panel
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderGray),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "EMERGENCY EMERGENCY PROTOCOLS",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = EmergencyRed,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "ArogyaMate provides direct local hotlines offline. Click any button to call immediately.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"))
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Call Ambulance (112)", fontSize = 11.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:108"))
                                context.startActivity(intent)
                            },
                            border = BorderStroke(1.dp, EmergencyRed),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Health Response (108)", color = EmergencyRed, fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Rural Treatment Handbooks",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = NeutralDark,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // List of first aid guides
        items(FirstAidData.items.size) { idx ->
            val item = FirstAidData.items[idx]
            val isExpanded = expandedItemIndex == idx

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, if (isExpanded) PrimaryGreen.copy(alpha = 0.5f) else BorderGray),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clickable { expandedItemIndex = if (isExpanded) null else idx }
                    .testTag("first_aid_card_$idx")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1.0f)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(PrimaryGreen.copy(alpha = 0.1f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = item.category.uppercase(),
                                    color = PrimaryGreen,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = NeutralDark
                            )
                        }
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.Info else Icons.Default.Healing,
                            contentDescription = "Indicator icon",
                            tint = if (isExpanded) PrimaryGreen else Color.LightGray,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    if (isExpanded) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = item.description,
                            fontSize = 12.sp,
                            color = Color.DarkGray,
                            lineHeight = 17.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "IDENTIFYING SYMPTOMS:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            letterSpacing = 0.5.sp
                        )
                        item.symptoms.forEach { sympt ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Text("• ", color = Color.Gray, fontWeight = FontWeight.Bold)
                                Text(text = sympt, fontSize = 11.sp, color = Color.DarkGray)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "EMERGENCY TREATMENT STEPS:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = SuccessGreen,
                            letterSpacing = 0.5.sp
                        )
                        item.steps.forEachIndexed { sIdx, step ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier.padding(vertical = 3.dp)
                            ) {
                                Text(
                                    text = "${sIdx + 1}. ",
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Text(text = step, fontSize = 12.sp, color = NeutralDark, lineHeight = 17.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "CRITICAL WARNINGS:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmergencyRed,
                            letterSpacing = 0.5.sp
                        )
                        item.warnings.forEach { warn ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Text("⚠️ ", fontSize = 11.sp)
                                Text(text = warn, fontSize = 11.sp, color = EmergencyRed, fontWeight = FontWeight.Bold, lineHeight = 16.sp)
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// ==========================================
// SCREEN 4: HISTORY LOGS SCREEN
// ==========================================
@Composable
fun HistoryLogsScreen(
    allScans: List<ScanRecord>,
    onViewRecord: (ScanRecord) -> Unit,
    onDeleteRequest: (ScanRecord) -> Unit,
    onClearAll: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredScans = allScans.filter {
        it.symptoms.contains(searchQuery, ignoreCase = true) ||
        it.analysisResult.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Assessment History",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark
                )
                Text(
                    text = "Review, export or manage past diagnostic records locally.",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
            if (allScans.isNotEmpty()) {
                IconButton(
                    onClick = onClearAll,
                    modifier = Modifier.testTag("clear_history_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Clear all scans",
                        tint = EmergencyRed
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search by symptoms or treatments...", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, "Search", tint = Color.Gray) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_history_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryGreen,
                unfocusedBorderColor = BorderGray
            ),
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredScans.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = "No results",
                        tint = Color.LightGray,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (searchQuery.isEmpty()) "No Assessments Logged" else "No matching results found",
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "Any completed AI Consultations will appear here offline.",
                        fontSize = 11.sp,
                        color = Color.LightGray
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredScans) { record ->
                    ScanListItemRow(
                        record = record,
                        onClick = { onViewRecord(record) },
                        onDelete = { onDeleteRequest(record) }
                    )
                }
            }
        }
    }
}

// ==========================================
// COMPONENT: SACN LIST ITEM ROW
// ==========================================
@Composable
fun ScanListItemRow(
    record: ScanRecord,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val dateStr = try {
        val sdf = SimpleDateFormat("MMM dd, yyyy • h:mm a", Locale.getDefault())
        sdf.format(Date(record.timestamp))
    } catch (e: Exception) {
        "Recorded"
    }

    val severityColor = when (record.severity.uppercase()) {
        "RED" -> EmergencyRed
        "YELLOW" -> WarningAmber
        else -> SuccessGreen
    }

    val severityLabel = when (record.severity.uppercase()) {
        "RED" -> "Emergency"
        "YELLOW" -> "Visit Clinic"
        else -> "Home Care"
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderGray),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("scan_record_item_${record.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Severity Color Indicator strip
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(severityColor)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = severityLabel,
                        fontWeight = FontWeight.Bold,
                        color = severityColor,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = dateStr,
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = record.symptoms,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = NeutralDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete scan log",
                        tint = Color.LightGray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Detail arrow",
                    tint = Color.LightGray,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// ==========================================
// COMPONENT: PREMIUM REPORT RESULT VIEW
// ==========================================
@Composable
fun LiveReportResultScreen(
    resultText: String,
    severity: String,
    confidence: Int,
    isEmergency: Boolean,
    selectedImage: Bitmap?,
    onScanAgain: () -> Unit,
    onSaveReport: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val severityColor = when (severity.uppercase()) {
        "RED" -> EmergencyRed
        "YELLOW" -> WarningAmber
        else -> SuccessGreen
    }

    val severityLabel = when (severity.uppercase()) {
        "RED" -> "RED - EMERGENCY ALERT"
        "YELLOW" -> "YELLOW - VISIT CLINIC"
        else -> "GREEN - OUTPATIENT HOME CARE"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Upper back button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Clinical Consultation Report",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralDark
            )
            IconButton(
                onClick = onScanAgain,
                modifier = Modifier.testTag("close_report_btn")
            ) {
                Icon(Icons.Outlined.Close, "Close Report", tint = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Premium Severity Status Card
        Card(
            colors = CardDefaults.cardColors(containerColor = severityColor.copy(alpha = 0.08f)),
            border = BorderStroke(1.5.dp, severityColor),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(severityColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = severityLabel,
                        fontWeight = FontWeight.Black,
                        color = severityColor,
                        fontSize = 13.sp,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "AI Confidence Rating",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "$confidence%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = severityColor
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { confidence / 100f },
                    color = severityColor,
                    trackColor = BorderGray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )

                if (severity.uppercase() == "RED" || isEmergency) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = EmergencyRed),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "⚠️ SEVERE SYMPTOM WARNING: Immediate hospital checkup is strictly advised. Do not rely solely on digital home treatment plans.",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Document Export / Actions Panel
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BorderGray),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Save Button
                IconButtonWithLabel(
                    icon = Icons.Outlined.Download,
                    label = "Save Local",
                    onClick = {
                        val path = saveReportToFile(context, resultText)
                        Toast.makeText(context, "Report saved: $path", Toast.LENGTH_LONG).show()
                        onSaveReport()
                    },
                    testTag = "save_report_btn"
                )

                // Share Button
                IconButtonWithLabel(
                    icon = Icons.Outlined.Share,
                    label = "Share",
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "ArogyaMate AI Health Report")
                            putExtra(Intent.EXTRA_TEXT, resultText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Report via"))
                    },
                    testTag = "share_report_btn"
                )

                // Back Button
                IconButtonWithLabel(
                    icon = Icons.Outlined.CameraAlt,
                    label = "Consult Again",
                    onClick = onScanAgain,
                    testTag = "consult_again_btn"
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Raw output with gorgeous Markdown parsing Simulation
        Text(
            text = "AI Medical Breakdown",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = NeutralDark,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BorderGray),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Quick custom markdown interpreter rendering for gorgeous structured view
                val paragraphs = resultText.split("\n")
                paragraphs.forEach { line ->
                    val cleanLine = line.trim()
                    when {
                        cleanLine.startsWith("⚠️") || cleanLine.contains("DISCLAIMER") -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(EmergencyRed.copy(alpha = 0.08f))
                                    .border(1.dp, EmergencyRed.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = cleanLine,
                                    color = EmergencyRed,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 17.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                        }
                        cleanLine.startsWith("**") && cleanLine.endsWith("**") -> {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = cleanLine.replace("**", "").uppercase(),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = PrimaryGreen,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        cleanLine.startsWith("-") || cleanLine.startsWith("*") -> {
                            Row(
                                modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text("• ", fontWeight = FontWeight.Bold, color = PrimaryGreen)
                                Text(
                                    text = cleanLine.substring(1).trim(),
                                    fontSize = 13.sp,
                                    color = NeutralDark,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                        cleanLine.isNotEmpty() -> {
                            Text(
                                text = cleanLine,
                                fontSize = 13.sp,
                                color = NeutralDark,
                                lineHeight = 19.sp,
                                modifier = Modifier.padding(vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// ==========================================
// COMPONENT: PREMIUM HISTORIC DETAIL OVERLAY
// ==========================================
@Composable
fun PremiumReportDetailScreen(
    record: ScanRecord,
    onBack: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val severityColor = when (record.severity.uppercase()) {
        "RED" -> EmergencyRed
        "YELLOW" -> WarningAmber
        else -> SuccessGreen
    }

    val severityLabel = when (record.severity.uppercase()) {
        "RED" -> "RED - EMERGENCY PROTOCOL"
        "YELLOW" -> "YELLOW - LOCAL CLINIC ADVISE"
        else -> "GREEN - STANDBY HOME CARE"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Top Toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, BorderGray)
            ) {
                Text("← Back", color = Color.Gray, fontSize = 12.sp)
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_historic_btn")
            ) {
                Icon(Icons.Default.Delete, "Delete Scan", tint = EmergencyRed)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Saved Assessment Log",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = NeutralDark
        )
        Text(
            text = SimpleDateFormat("MMMM dd, yyyy 'at' hh:mm a", Locale.getDefault()).format(Date(record.timestamp)),
            fontSize = 12.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Image Attachment if present
        if (record.imagePath != null) {
            val file = File(record.imagePath)
            if (file.exists()) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderGray),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    AsyncImage(
                        model = file,
                        contentDescription = "Attached diagnosis photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Status Card
        Card(
            colors = CardDefaults.cardColors(containerColor = severityColor.copy(alpha = 0.08f)),
            border = BorderStroke(1.5.dp, severityColor),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(severityColor))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = severityLabel,
                        fontWeight = FontWeight.Bold,
                        color = severityColor,
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Symptom logs: \"${record.symptoms}\"",
                    fontSize = 12.sp,
                    color = Color.DarkGray,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Share actions
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BorderGray),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButtonWithLabel(
                    icon = Icons.Outlined.Share,
                    label = "Share Assessment",
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "ArogyaMate Historic Health Report")
                            putExtra(Intent.EXTRA_TEXT, record.analysisResult)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Report via"))
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Diagnostic breakdown
        Text(
            text = "AI Clinical Analysis",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = NeutralDark,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BorderGray),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                val paragraphs = record.analysisResult.split("\n")
                paragraphs.forEach { line ->
                    val cleanLine = line.trim()
                    when {
                        cleanLine.startsWith("⚠️") || cleanLine.contains("DISCLAIMER") -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(EmergencyRed.copy(alpha = 0.08f))
                                    .border(1.dp, EmergencyRed.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = cleanLine,
                                    color = EmergencyRed,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 17.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                        cleanLine.startsWith("**") && cleanLine.endsWith("**") -> {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = cleanLine.replace("**", "").uppercase(),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = PrimaryGreen,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        cleanLine.startsWith("-") || cleanLine.startsWith("*") -> {
                            Row(
                                modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text("• ", fontWeight = FontWeight.Bold, color = PrimaryGreen)
                                Text(
                                    text = cleanLine.substring(1).trim(),
                                    fontSize = 13.sp,
                                    color = NeutralDark,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                        cleanLine.isNotEmpty() -> {
                            Text(
                                text = cleanLine,
                                fontSize = 13.sp,
                                color = NeutralDark,
                                lineHeight = 19.sp,
                                modifier = Modifier.padding(vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// ==========================================
// SUB-COMPONENT: ICON BUTTON WITH LABEL
// ==========================================
@Composable
fun IconButtonWithLabel(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String = ""
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(8.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = PrimaryGreen,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = PrimaryGreen
        )
    }
}

// ==========================================
// FILE PERSISTENCE EXPORTER
// ==========================================
private fun saveReportToFile(context: Context, reportText: String): String {
    val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val filename = "ArogyaMate_Report_$timestamp.txt"
    val file = File(context.getExternalFilesDir(null), filename)
    FileOutputStream(file).use { out ->
        out.write(reportText.toByteArray())
    }
    return file.name
}
