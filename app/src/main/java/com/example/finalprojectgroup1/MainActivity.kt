package com.example.finalprojectgroup1

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.finalprojectgroup1.navigation.AppNavigation
import com.example.finalprojectgroup1.theme.DexBuilderTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DexBuilderTheme {
                AppNavigation()
            }
        }
    }
}
