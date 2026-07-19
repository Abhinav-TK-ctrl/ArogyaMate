package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.util.Base64
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.api.SupabaseClient
import com.example.data.ScanRecord
import com.example.data.ScanRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

data class OfflineQueueItem(
    val id: String,
    val timestamp: Long = System.currentTimeMillis(),
    val symptoms: String,
    val imagePath: String?,
    val followUpAnswers: Map<String, String>
)

class ScanViewModel(private val repository: ScanRepository) : ViewModel() {

    private val _selectedImage = MutableStateFlow<Bitmap?>(null)
    val selectedImage: StateFlow<Bitmap?> = _selectedImage.asStateFlow()

    private val _symptoms = MutableStateFlow("")
    val symptoms: StateFlow<String> = _symptoms.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _analysisResult = MutableStateFlow<String?>(null)
    val analysisResult: StateFlow<String?> = _analysisResult.asStateFlow()

    private val _severity = MutableStateFlow<String?>(null) // "GREEN" | "YELLOW" | "RED"
    val severity: StateFlow<String?> = _severity.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isEmergencyDetected = MutableStateFlow(false)
    val isEmergencyDetected: StateFlow<Boolean> = _isEmergencyDetected.asStateFlow()

    // Interactive Follow-Up Questions System
    private val _isFollowUpActive = MutableStateFlow(false)
    val isFollowUpActive: StateFlow<Boolean> = _isFollowUpActive.asStateFlow()

    private val _followUpQuestions = MutableStateFlow<List<String>>(emptyList())
    val followUpQuestions: StateFlow<List<String>> = _followUpQuestions.asStateFlow()

    private val _followUpAnswers = MutableStateFlow<Map<String, String>>(emptyMap())
    val followUpAnswers: StateFlow<Map<String, String>> = _followUpAnswers.asStateFlow()

    // Offline Mode & Queue Simulation
    private val _isOfflineModeActive = MutableStateFlow(false)
    val isOfflineModeActive: StateFlow<Boolean> = _isOfflineModeActive.asStateFlow()

    private val _offlineQueue = MutableStateFlow<List<OfflineQueueItem>>(emptyList())
    val offlineQueue: StateFlow<List<OfflineQueueItem>> = _offlineQueue.asStateFlow()

    // Image Quality Flags
    private val _imageQualityWarning = MutableStateFlow<String?>(null)
    val imageQualityWarning: StateFlow<String?> = _imageQualityWarning.asStateFlow()

    private val _confidenceScore = MutableStateFlow(0)
    val confidenceScore: StateFlow<Int> = _confidenceScore.asStateFlow()

    val allScans: StateFlow<List<ScanRecord>> = repository.allScans
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun setSelectedImage(bitmap: Bitmap?) {
        _selectedImage.value = bitmap
        if (bitmap != null) {
            analyzeImageQuality(bitmap)
        } else {
            _imageQualityWarning.value = null
        }
        recalculateConfidence()
    }

    fun setSelectedImageFromUri(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                context.contentResolver.openInputStream(uri).use { inputStream ->
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    _selectedImage.value = bitmap
                    analyzeImageQuality(bitmap)
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load image: ${e.localizedMessage}"
            }
            recalculateConfidence()
        }
    }

    fun setSymptoms(text: String) {
        _symptoms.value = text
        _isEmergencyDetected.value = checkForEmergencySymptoms(text)
        recalculateConfidence()
    }

    fun toggleOfflineMode() {
        _isOfflineModeActive.value = !_isOfflineModeActive.value
        if (!_isOfflineModeActive.value && _offlineQueue.value.isNotEmpty()) {
            // Re-established connection, offer to sync!
        }
    }

    fun updateFollowUpAnswer(question: String, answer: String) {
        val current = _followUpAnswers.value.toMutableMap()
        current[question] = answer
        _followUpAnswers.value = current
        recalculateConfidence()
    }

    fun clearInputs() {
        _selectedImage.value = null
        _symptoms.value = ""
        _analysisResult.value = null
        _severity.value = null
        _errorMessage.value = null
        _isEmergencyDetected.value = false
        _isFollowUpActive.value = false
        _followUpQuestions.value = emptyList()
        _followUpAnswers.value = emptyMap()
        _imageQualityWarning.value = null
        _confidenceScore.value = 0
    }

    private fun checkForEmergencySymptoms(text: String): Boolean {
        val query = text.lowercase()
        return query.contains("chest pain") ||
               query.contains("shortness of breath") ||
               query.contains("difficulty breathing") ||
               query.contains("breathing difficulty") ||
               query.contains("chest tightness") ||
               query.contains("heavy bleeding") ||
               query.contains("stroke") ||
               query.contains("face drooping") ||
               query.contains("arm weakness") ||
               query.contains("speech difficulty") ||
               query.contains("allergic reaction") ||
               query.contains("anaphylaxis") ||
               query.contains("poisoning")
    }

    private fun analyzeImageQuality(bitmap: Bitmap) {
        viewModelScope.launch(Dispatchers.Default) {
            try {
                val width = bitmap.width
                val height = bitmap.height
                var totalBrightness = 0L
                var sampledPixels = 0

                // Sample a 30x30 grid of pixels to assess brightness & contrast
                val stepX = (width / 30).coerceAtLeast(1)
                val stepY = (height / 30).coerceAtLeast(1)

                var maxB = 0
                var minB = 255

                for (x in 0 until width step stepX) {
                    for (y in 0 until height step stepY) {
                        if (x < width && y < height) {
                            val pixel = bitmap.getPixel(x, y)
                            val r = AndroidColor.red(pixel)
                            val g = AndroidColor.green(pixel)
                            val b = AndroidColor.blue(pixel)

                            // Standard luminance formula
                            val luma = (0.299 * r + 0.587 * g + 0.114 * b).toInt()
                            totalBrightness += luma
                            sampledPixels++

                            if (luma > maxB) maxB = luma
                            if (luma < minB) minB = luma
                        }
                    }
                }

                if (sampledPixels > 0) {
                    val averageBrightness = totalBrightness / sampledPixels
                    val contrast = maxB - minB

                    when {
                        averageBrightness < 45 -> {
                            _imageQualityWarning.value = "⚠️ Photo is too dark. Please scan again in a well-lit environment for accurate analysis."
                        }
                        contrast < 40 -> {
                            _imageQualityWarning.value = "⚠️ Blurry or low contrast image detected. Ensure the camera is focused clearly on the item."
                        }
                        else -> {
                            _imageQualityWarning.value = null
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("QualityAnalyzer", "Failed to analyze image quality", e)
            }
        }
    }

    private fun recalculateConfidence() {
        var score = 30 // Base baseline confidence score for typing symptoms
        if (_symptoms.value.trim().length > 15) score += 15
        if (_selectedImage.value != null) {
            score += 30
            if (_imageQualityWarning.value == null) score += 10
        }
        if (_followUpAnswers.value.isNotEmpty()) {
            score += 15
        }
        _confidenceScore.value = score.coerceAtMost(99)
    }

    // Handles the first click to proceed to follow-up questions
    fun initiateAssessment() {
        val symptomText = _symptoms.value.trim()
        val hasImage = _selectedImage.value != null

        if (symptomText.isEmpty() && !hasImage) {
            _errorMessage.value = "Please enter some symptoms or scan an image to begin."
            return
        }

        _errorMessage.value = null

        // Generate context-aware follow-up questions
        val questions = mutableListOf<String>()
        val textLower = symptomText.lowercase()

        when {
            textLower.contains("fever") || textLower.contains("temperature") || textLower.contains("hot") -> {
                questions.add("How many days has the fever lasted?")
                questions.add("What is the highest temperature recorded, and are there chills/shivering?")
                questions.add("Do you have other symptoms like coughing, body aches, or sore throat?")
            }
            textLower.contains("wound") || textLower.contains("cut") || textLower.contains("burn") || textLower.contains("bite") || hasImage -> {
                questions.add("Is there visible pus, active bleeding, or foul smell from the area?")
                questions.add("Does the skin around the area feel abnormally hot, swollen, or red?")
                questions.add("Does the patient have chronic conditions like diabetes or high blood pressure?")
            }
            textLower.contains("stomach") || textLower.contains("pain") || textLower.contains("vomit") || textLower.contains("diarrhea") -> {
                questions.add("How long has the pain or discomfort been occurring?")
                questions.add("Rate the pain from 1 (mild) to 10 (unbearable). Is it constant or coming in waves?")
                questions.add("Are you experiencing watery stools, blood in stool, or persistent vomiting?")
            }
            else -> {
                questions.add("How many days have you been experiencing these symptoms?")
                questions.add("Rate your pain/discomfort from 1 (mild) to 10 (severe).")
                questions.add("Are you currently taking any daily medications or treatments?")
            }
        }

        _followUpQuestions.value = questions
        _isFollowUpActive.value = true
        recalculateConfidence()
    }

    fun analyzeScan(context: Context) {
        val symptomText = _symptoms.value.trim()
        val currentImage = _selectedImage.value

        _isAnalyzing.value = true
        _errorMessage.value = null
        _analysisResult.value = null
        _severity.value = null

        val clientSideEmergency = checkForEmergencySymptoms(symptomText)
        _isEmergencyDetected.value = clientSideEmergency

        // Check if offline mode is active
        if (_isOfflineModeActive.value) {
            simulateOfflineAnalysis(context, symptomText, currentImage)
            return
        }

        viewModelScope.launch {
            try {
                // Step 1: Upload image to Supabase Storage if present
                var uploadedImageUrl: String? = null
                if (currentImage != null) {
                    val scaled = withContext(Dispatchers.IO) {
                        scaleBitmap(currentImage)
                    }
                    uploadedImageUrl = withContext(Dispatchers.IO) {
                        SupabaseClient.uploadImage(context, scaled)
                    }
                    if (uploadedImageUrl == null) {
                        Log.w("ScanViewModel", "Image upload to Supabase failed, proceeding with symptoms text only")
                    }
                }

                // Step 2: Call Supabase Edge Function
                val response = withContext(Dispatchers.IO) {
                    SupabaseClient.analyzeWithEdgeFunction(
                        context = context,
                        imageUrl = uploadedImageUrl,
                        symptoms = symptomText,
                        followUpAnswers = _followUpAnswers.value,
                        isEmergency = clientSideEmergency
                    )
                }

                if (response != null) {
                    val resultText = response.analysisResult
                    val resolvedSeverity = response.severity

                    _analysisResult.value = resultText
                    _severity.value = resolvedSeverity

                    // Save local image copy if it exists to make it durable in local history
                    var savedImagePath: String? = null
                    if (currentImage != null) {
                        savedImagePath = withContext(Dispatchers.IO) {
                            saveBitmapToInternalStorage(context, currentImage)
                        }
                    }

                    // Step 3: Save to local Room DB history
                    withContext(Dispatchers.IO) {
                        repository.insertScan(
                            ScanRecord(
                                symptoms = symptomText.ifEmpty { "Scanned Image Analysis" },
                                severity = resolvedSeverity,
                                analysisResult = resultText,
                                imagePath = savedImagePath
                            )
                        )
                    }

                    // Step 4: Save to Supabase SQL database (scans table)
                    withContext(Dispatchers.IO) {
                        SupabaseClient.insertScanRecord(
                            context = context,
                            symptoms = symptomText,
                            imageUrl = uploadedImageUrl,
                            analysisResult = resultText,
                            severity = resolvedSeverity,
                            confidenceScore = _confidenceScore.value
                        )
                    }
                } else {
                    _errorMessage.value = "Unable to process the request through Edge Function. Please check your network and try again."
                }

            } catch (e: Exception) {
                Log.e("ScanViewModel", "Analysis error with Supabase integration", e)
                _errorMessage.value = e.localizedMessage ?: "An error occurred during analysis."
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    private fun simulateOfflineAnalysis(context: Context, symptoms: String, bitmap: Bitmap?) {
        viewModelScope.launch {
            // Wait 1.5s to feel like a real diagnosis
            kotlinx.coroutines.delay(1500)

            val isEmergency = checkForEmergencySymptoms(symptoms)
            val severityLabel = if (isEmergency) "RED" else "YELLOW"

            val simulatedResultText = """
                ⚠️ DISCLAIMER: This is an AI assessment for informational purposes. It is NOT a medical diagnosis. If you feel severe pain, dizziness, difficulty breathing, chest pain, stroke symptoms, or heavy bleeding, seek immediate medical care.
                
                **Offline Mode Active**: Your request was processed using offline emergency rule evaluation.
                
                **Visual Summary**:
                - Offline Image Captured: ${if (bitmap != null) "Yes (Quality Saved)" else "No image provided"}
                
                **Analysis**:
                - Standard local database scan. Real-time Gemini visual processing is paused due to lack of network.
                - User Symptoms evaluated: "$symptoms"
                
                **Severity & Confidence**:
                - Severity: ${if (isEmergency) "[RED - Emergency]" else "[YELLOW - Visit Clinic]"}
                - Confidence: 80% (Evaluating local emergency indicators)
                
                **Reasoning**:
                - ${if (isEmergency) "Symptom patterns indicate high-risk emergency markers (e.g. pain or breathing issues) that require immediate physical medical supervision." else "General offline assessment indicates symptoms or wound captures that require a local clinical evaluation to prevent complications."}
                
                **Recommendation**:
                - For general wounds: Clean with clean running water, cover with a clean sterile cloth.
                - For hydration: Administer 1 cup of Oral Rehydration Salts (ORS) solution every hour.
                - Review the Offline First Aid library tab for specific emergency instructions.
                
                **Red Flags**:
                - Worsening pain, high fever (>103°F), sudden difficulty speaking, cold sweats, or persistent vomiting.
                
                **Next Steps**:
                - 1. Keep the patient calm.
                - 2. Take the saved report to your nearest pharmacist or local rural clinic.
                - 3. This assessment is locally queued and will automatically sync with Gemini once you go back online.
            """.trimIndent()

            _analysisResult.value = simulatedResultText
            _severity.value = severityLabel

            // Add to offline sync queue
            var savedImagePath: String? = null
            if (bitmap != null) {
                savedImagePath = withContext(Dispatchers.IO) {
                    saveBitmapToInternalStorage(context, bitmap)
                }
            }

            val queueItem = OfflineQueueItem(
                id = System.currentTimeMillis().toString(),
                symptoms = symptoms.ifEmpty { "Offline Scanned Image" },
                imagePath = savedImagePath,
                followUpAnswers = _followUpAnswers.value
            )
            _offlineQueue.value = _offlineQueue.value + queueItem

            // Save to Room DB history as well so it's instantly readable offline
            withContext(Dispatchers.IO) {
                repository.insertScan(
                    ScanRecord(
                        symptoms = "[Offline Draft] " + symptoms.ifEmpty { "Scanned Image" },
                        severity = severityLabel,
                        analysisResult = simulatedResultText,
                        imagePath = savedImagePath
                    )
                )
            }

            _isAnalyzing.value = false
        }
    }

    fun syncOfflineQueue(context: Context) {
        val queue = _offlineQueue.value
        if (queue.isEmpty()) return

        _isAnalyzing.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                for (item in queue) {
                    val bitmap = item.imagePath?.let { BitmapFactory.decodeFile(it) }
                    val isEmergency = checkForEmergencySymptoms(item.symptoms)

                    var uploadedImageUrl: String? = null
                    if (bitmap != null) {
                        val scaled = withContext(Dispatchers.IO) { scaleBitmap(bitmap) }
                        uploadedImageUrl = withContext(Dispatchers.IO) {
                            SupabaseClient.uploadImage(context, scaled)
                        }
                    }

                    // Invoke Supabase Edge Function
                    val response = withContext(Dispatchers.IO) {
                        SupabaseClient.analyzeWithEdgeFunction(
                            context = context,
                            imageUrl = uploadedImageUrl,
                            symptoms = item.symptoms,
                            followUpAnswers = item.followUpAnswers,
                            isEmergency = isEmergency
                        )
                    }

                    if (response != null) {
                        val resultText = response.analysisResult
                        val resolvedSeverity = response.severity

                        // Insert actual analyzed scan to local DB
                        withContext(Dispatchers.IO) {
                            repository.insertScan(
                                ScanRecord(
                                    symptoms = "[Synced] " + item.symptoms,
                                    severity = resolvedSeverity,
                                    analysisResult = resultText,
                                    imagePath = item.imagePath
                                )
                            )
                        }

                        // Save to Supabase scans table
                        withContext(Dispatchers.IO) {
                            SupabaseClient.insertScanRecord(
                                context = context,
                                symptoms = item.symptoms,
                                imageUrl = uploadedImageUrl,
                                analysisResult = resultText,
                                severity = resolvedSeverity,
                                confidenceScore = 80
                            )
                        }
                    }
                }

                _offlineQueue.value = emptyList()
                _errorMessage.value = "Successfully synced all queued offline scans to Supabase!"

            } catch (e: Exception) {
                _errorMessage.value = "Sync failed: ${e.localizedMessage}. Please verify internet and credentials."
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    fun deleteScan(record: ScanRecord) {
        viewModelScope.launch(Dispatchers.IO) {
            record.imagePath?.let { path ->
                val file = File(path)
                if (file.exists()) {
                    file.delete()
                }
            }
            repository.deleteScanById(record.id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            contextFilesDirFiles()?.forEach { file ->
                if (file.name.startsWith("scan_") && file.name.endsWith(".jpg")) {
                    file.delete()
                }
            }
            repository.clearAll()
        }
    }

    private var _contextFilesDir: File? = null
    fun initFilesDir(context: Context) {
        _contextFilesDir = context.filesDir
    }

    private fun contextFilesDirFiles(): Array<File>? {
        return _contextFilesDir?.listFiles()
    }

    private fun scaleBitmap(bitmap: Bitmap, maxDimension: Int = 1024): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDimension && height <= maxDimension) return bitmap

        val aspectRatio = width.toFloat() / height.toFloat()
        val (newWidth, newHeight) = if (width > height) {
            maxDimension to (maxDimension / aspectRatio).toInt()
        } else {
            (maxDimension * aspectRatio).toInt() to maxDimension
        }
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }

    private fun saveBitmapToInternalStorage(context: Context, bitmap: Bitmap): String {
        val filename = "scan_${System.currentTimeMillis()}.jpg"
        val file = File(context.filesDir, filename)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
        }
        return file.absolutePath
    }
}

class ScanViewModelFactory(private val repository: ScanRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ScanViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ScanViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
