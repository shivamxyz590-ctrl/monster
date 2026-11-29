package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.KindredApp
import com.example.ui.theme.KindredTheme
import com.example.ui.viewmodel.KindredViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KindredTheme {
                val kindredViewModel: KindredViewModel = viewModel(
                    factory = KindredViewModel.Factory(applicationContext)
                )
                KindredApp(viewModel = kindredViewModel)
            }
        }
    }
}
