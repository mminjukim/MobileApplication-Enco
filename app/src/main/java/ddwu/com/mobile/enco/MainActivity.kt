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
import ddwu.com.mobile.enco.ui.navigation.EncoNavHost
import ddwu.com.mobile.enco.ui.theme.EncoTheme

class MainActivity : ComponentActivity() {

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
        setContent {
            EncoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    EncoNavHost(
                        recordRepository = enco.recordRepository,
                        placeRepository = enco.placeRepository,
                        photoRepository = enco.photoRepository,
                        modifier = Modifier
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    )
                }
            }
        }
    }
}
