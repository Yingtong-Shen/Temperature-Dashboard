package com.example.temperaturedashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

/**
 * MainActivity
 *
 * Function:
 * - Serves as the main entry point for the Temperature Dashboard app;
 * - Loads the Compose interface during onCreate();
 * - Calls TemperatureScreen() to display the main interface content.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TemperatureScreen()
        }
    }
}
