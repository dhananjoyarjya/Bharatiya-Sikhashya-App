package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.platform.NotificationHelper
import com.example.ui.BharatiyaApp
import com.example.ui.BharatiyaViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: BharatiyaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.ensureChannel(this)
        viewModel.handleIncomingUri(intent?.data)
        setContent {
            BharatiyaApp(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleIncomingUri(intent.data)
    }
}
