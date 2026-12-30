package app.scamlens.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import app.scamlens.android.ui.shell.ScamLensApp
import app.scamlens.android.ui.theme.ScamLensTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ScamLensTheme {
                ScamLensApp()
            }
        }
    }
}
