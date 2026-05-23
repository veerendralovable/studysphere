package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.ui.StudySphereViewModel
import com.example.ui.screens.StudySphereApp
import com.example.ui.theme.StudySphereTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize our production-grade StudySphereViewModel using the Android Application Context Provider
        val viewModel = ViewModelProvider(this)[StudySphereViewModel::class.java]

        setContent {
            StudySphereTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    StudySphereApp(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
