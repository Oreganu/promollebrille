package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.ui.PegelApp
import com.example.ui.PegelViewModel
import com.example.ui.theme.PegelTheme

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: PegelViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val container = (application as PegelApplication).container
        viewModel = ViewModelProvider(
            this,
            PegelViewModel.Factory(container.repository, container.alertScheduler)
        )[PegelViewModel::class.java]

        setContent {
            PegelTheme {
                PegelApp(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::viewModel.isInitialized) {
            viewModel.refreshNow()
        }
    }
}
