package com.roamrr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.roamrr.designsystem.RoamrrTheme
import com.roamrr.navigation.RoamrrApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val environment = (application as RoamrrApplication).container.environment
        setContent {
            RoamrrTheme {
                RoamrrApp(environment = environment)
            }
        }
    }
}
