package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.ScanRepository
import com.example.ui.ArogyaApp
import com.example.ui.ScanViewModel
import com.example.ui.ScanViewModelFactory
import com.example.ui.theme.ArogyaScanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Room Database and Repository
        val database = AppDatabase.getDatabase(this)
        val repository = ScanRepository(database.scanDao())
        
        // Instantiate ScanViewModel with constructor injection Factory
        val factory = ScanViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, factory)[ScanViewModel::class.java]
        
        enableEdgeToEdge()
        setContent {
            ArogyaScanTheme {
                ArogyaApp(viewModel = viewModel)
            }
        }
    }
}
