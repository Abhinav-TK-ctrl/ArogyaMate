package com.example.api

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.io.ByteArrayOutputStream
import java.util.UUID
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class SupabaseAuthRequest(
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String
)

@JsonClass(generateAdapter = true)
data class SupabaseAuthResponse(
    @Json(name = "access_token") val accessToken: String,
    @Json(name = "refresh_token") val refreshToken: String,
    @Json(name = "user") val user: SupabaseUser?
)

@JsonClass(generateAdapter = true)
data class SupabaseUser(
    @Json(name = "id") val id: String,
    @Json(name = "email") val email: String?
)

@JsonClass(generateAdapter = true)
data class SupabaseScanInsert(
    @Json(name = "user_id") val userId: String,
    @Json(name = "symptoms") val symptoms: String,
    @Json(name = "image_url") val imageUrl: String?,
    @Json(name = "analysis_result") val analysisResult: String,
    @Json(name = "severity") val severity: String,
    @Json(name = "confidence_score") val confidenceScore: Int
)

@JsonClass(generateAdapter = true)
data class EdgeFunctionRequest(
    @Json(name = "image_url") val imageUrl: String?,
    @Json(name = "symptoms") val symptoms: String,
    @Json(name = "follow_up_answers") val followUpAnswers: Map<String, String>,
    @Json(name = "is_emergency") val isEmergency: Boolean
)

@JsonClass(generateAdapter = true)
data class EdgeFunctionResponse(
    @Json(name = "analysisResult") val analysisResult: String,
    @Json(name = "severity") val severity: String
)

interface SupabaseApiService {
    @POST("auth/v1/signup")
    suspend fun signUp(
        @Header("apikey") apiKey: String,
        @Body request: SupabaseAuthRequest
    ): SupabaseAuthResponse

    @POST("auth/v1/token")
    suspend fun signIn(
        @Query("grant_type") grantType: String,
        @Header("apikey") apiKey: String,
        @Body request: SupabaseAuthRequest
    ): SupabaseAuthResponse

    @POST("storage/v1/object/medical-images/{path}")
    suspend fun uploadImage(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Path("path") path: String,
        @Body body: okhttp3.RequestBody
    ): ResponseBody

    @POST("rest/v1/scans")
    suspend fun insertScan(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Body scan: SupabaseScanInsert
    ): ResponseBody

    @POST("functions/v1/analyze-image")
    suspend fun analyzeImage(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Body request: EdgeFunctionRequest
    ): EdgeFunctionResponse
}

object SupabaseClient {
    private const val TAG = "SupabaseClient"
    private const val PREFS_NAME = "supabase_prefs"
    private const val KEY_ACCESS_TOKEN = "access_token"
    private const val KEY_REFRESH_TOKEN = "refresh_token"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USER_EMAIL = "user_email"
    private const val KEY_USER_PASSWORD = "user_password"

    private val supabaseUrl: String by lazy {
        BuildConfig.SUPABASE_URL.let {
            if (it.endsWith("/")) it else "$it/"
        }
    }
    
    private val supabaseKey: String by lazy {
        BuildConfig.SUPABASE_KEY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val apiService: SupabaseApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(supabaseUrl)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
        retrofit.create(SupabaseApiService::class.java)
    }

    // Cached session variables
    private var cachedAccessToken: String? = null
    private var cachedUserId: String? = null

    /**
     * Perform background authentication (either signs in or signs up if new)
     */
    suspend fun authenticate(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        
        cachedAccessToken = prefs.getString(KEY_ACCESS_TOKEN, null)
        cachedUserId = prefs.getString(KEY_USER_ID, null)

        if (cachedAccessToken != null && cachedUserId != null) {
            Log.d(TAG, "Already authenticated with User ID: $cachedUserId")
            return true
        }

        var email = prefs.getString(KEY_USER_EMAIL, null)
        var password = prefs.getString(KEY_USER_PASSWORD, null)

        if (email == null || password == null) {
            // Generate credentials uniquely for this device
            val uuid = UUID.randomUUID().toString().substring(0, 8)
            email = "user_$uuid@arogyascan.temp"
            password = UUID.randomUUID().toString() + "Ab1!" // satisfies password strength
            prefs.edit()
                .putString(KEY_USER_EMAIL, email)
                .putString(KEY_USER_PASSWORD, password)
                .apply()
        }

        return try {
            Log.d(TAG, "Attempting to sign in user: $email")
            val response = apiService.signIn(
                grantType = "password",
                apiKey = supabaseKey,
                request = SupabaseAuthRequest(email, password)
            )
            saveSession(prefs, response)
            true
        } catch (signInEx: Exception) {
            Log.w(TAG, "Sign in failed, attempting registration: ${signInEx.localizedMessage}")
            try {
                val response = apiService.signUp(
                    apiKey = supabaseKey,
                    request = SupabaseAuthRequest(email, password)
                )
                saveSession(prefs, response)
                true
            } catch (signUpEx: Exception) {
                Log.e(TAG, "Supabase authentication failed completely", signUpEx)
                false
            }
        }
    }

    private fun saveSession(prefs: android.content.SharedPreferences, response: SupabaseAuthResponse) {
        cachedAccessToken = response.accessToken
        cachedUserId = response.user?.id ?: UUID.randomUUID().toString() // fallback if null

        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, cachedAccessToken)
            .putString(KEY_REFRESH_TOKEN, response.refreshToken)
            .putString(KEY_USER_ID, cachedUserId)
            .apply()
        
        Log.i(TAG, "Successfully authenticated user ID: $cachedUserId")
    }

    fun getUserId(): String {
        return cachedUserId ?: "00000000-0000-0000-0000-000000000000"
    }

    fun getAccessToken(): String? {
        return cachedAccessToken
    }

    /**
     * Upload an image directly to Supabase Storage bucket 'medical-images'
     */
    suspend fun uploadImage(context: Context, bitmap: Bitmap): String? {
        // Authenticate if session is not active
        if (cachedAccessToken == null) {
            val ok = authenticate(context)
            if (!ok) return null
        }

        val token = cachedAccessToken ?: return null
        val filename = "${getUserId()}/${System.currentTimeMillis()}.jpg"

        return try {
            // Convert bitmap to byte array
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
            val bytes = outputStream.toByteArray()

            val requestBody = bytes.toRequestBody("image/jpeg".toMediaTypeOrNull())
            
            Log.d(TAG, "Uploading image to Supabase Storage: $filename")
            apiService.uploadImage(
                apiKey = supabaseKey,
                authorization = "Bearer $token",
                path = filename,
                body = requestBody
            )

            // Construct the public URL of the uploaded image
            val publicUrl = "${supabaseUrl}storage/v1/object/public/medical-images/$filename"
            Log.i(TAG, "Image uploaded successfully. Public URL: $publicUrl")
            publicUrl
        } catch (e: Exception) {
            Log.e(TAG, "Failed to upload image to Supabase Storage", e)
            null
        }
    }

    /**
     * Insert a scan record in PostgREST 'scans' table
     */
    suspend fun insertScanRecord(
        context: Context,
        symptoms: String,
        imageUrl: String?,
        analysisResult: String,
        severity: String,
        confidenceScore: Int
    ): Boolean {
        if (cachedAccessToken == null) {
            val ok = authenticate(context)
            if (!ok) return false
        }

        val token = cachedAccessToken ?: return false
        val userId = getUserId()

        return try {
            val record = SupabaseScanInsert(
                userId = userId,
                symptoms = symptoms.ifEmpty { "Scanned Image Analysis" },
                imageUrl = imageUrl,
                analysisResult = analysisResult,
                severity = severity,
                confidenceScore = confidenceScore
            )

            Log.d(TAG, "Inserting scan record into Supabase: $record")
            apiService.insertScan(
                apiKey = supabaseKey,
                authorization = "Bearer $token",
                scan = record
            )
            Log.i(TAG, "Scan record saved to Supabase successfully")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to insert scan record into Supabase", e)
            false
        }
    }

    /**
     * Delegate analysis request to the Supabase Edge Function 'analyze-image'
     */
    suspend fun analyzeWithEdgeFunction(
        context: Context,
        imageUrl: String?,
        symptoms: String,
        followUpAnswers: Map<String, String>,
        isEmergency: Boolean
    ): EdgeFunctionResponse? {
        if (cachedAccessToken == null) {
            val ok = authenticate(context)
            if (!ok) return null
        }

        val token = cachedAccessToken ?: return null

        return try {
            val request = EdgeFunctionRequest(
                imageUrl = imageUrl,
                symptoms = symptoms,
                followUpAnswers = followUpAnswers,
                isEmergency = isEmergency
            )

            Log.d(TAG, "Invoking Supabase Edge Function: analyze-image")
            val response = apiService.analyzeImage(
                apiKey = supabaseKey,
                authorization = "Bearer $token",
                request = request
            )
            Log.i(TAG, "Edge Function invocation succeeded!")
            response
        } catch (e: Exception) {
            Log.e(TAG, "Edge Function invocation failed", e)
            null
        }
    }
}
