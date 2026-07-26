package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.KcalAppLayout
import com.example.viewmodel.KcalViewModel

class MainActivity : ComponentActivity() {
  private val viewModel: KcalViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      KcalAppLayout(viewModel = viewModel)
    }
  }
}
