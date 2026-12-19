package ddwu.com.mobile.enco

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ddwu.com.mobile.enco.data.repository.MusicRepository
import ddwu.com.mobile.enco.ui.addrecord.AddRecordScreen
import ddwu.com.mobile.enco.ui.addrecord.AddRecordViewModel
import ddwu.com.mobile.enco.ui.theme.EncoTheme

class AddRecordActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT
            )
        )
        val enco = application as EncoApplication
        val recordViewModelFactory = viewModelFactory {
            initializer {
                AddRecordViewModel(
                    enco.recordRepository,
                    MusicRepository(),
                    enco.placeRepository,
                    enco.photoRepository
                )
            }
        }
        setContent {
            EncoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AddRecordScreen(
                        viewModel = viewModel(factory = recordViewModelFactory),
                        onClose = ::finish,
                        modifier = Modifier
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    )
                }
            }
        }
    }
}