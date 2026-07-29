package com.amaral.gabriel.testeuol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.amaral.gabriel.testeuol.presentation.navigation.AppNavigation
import com.amaral.gabriel.testeuol.presentation.ui.theme.TesteUolTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TesteUolTheme(dynamicColor = false) {
                AppNavigation()
            }
        }
    }
}
