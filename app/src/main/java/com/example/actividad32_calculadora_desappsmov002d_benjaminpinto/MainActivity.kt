package com.example.actividad32_calculadora_desappsmov002d_benjaminpinto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.actividad32_calculadora_desappsmov002d_benjaminpinto.ui.screens.CalculatorScreen
import com.example.actividad32_calculadora_desappsmov002d_benjaminpinto.ui.theme.Actividad32_Calculadora_DesAppsMov002D_BenjaminPintoTheme
import com.example.actividad32_calculadora_desappsmov002d_benjaminpinto.viewmodel.CalculatorViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm = CalculatorViewModel()
            Actividad32_Calculadora_DesAppsMov002D_BenjaminPintoTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    CalculatorScreen(vm)
                }
            }
        }
    }
}
