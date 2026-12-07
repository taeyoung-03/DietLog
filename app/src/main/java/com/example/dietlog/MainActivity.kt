package com.example.dietlog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.dietlog.ui.navigation.DietNavGraph
import com.example.dietlog.ui.theme.DietlogTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DietlogTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DietNavGraph(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}
