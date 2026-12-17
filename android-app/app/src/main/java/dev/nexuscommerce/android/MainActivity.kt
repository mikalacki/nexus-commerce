package dev.nexuscommerce.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.nexuscommerce.android.ui.screens.MainScreen
import dev.nexuscommerce.android.ui.theme.NexusCommerceTheme
import dev.nexuscommerce.android.ui.viewmodel.MainViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NexusCommerceTheme {
                MainScreen(viewModel = mainViewModel)
            }
        }
    }
}
