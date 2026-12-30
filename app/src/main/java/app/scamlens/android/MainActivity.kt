package app.scamlens.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import app.scamlens.android.data.cache.EncryptedFileCaseCacheRepository
import app.scamlens.android.ui.shell.ScamLensApp
import app.scamlens.android.ui.theme.ScamLensTheme
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val cacheDir = File(filesDir, EncryptedFileCaseCacheRepository.DEFAULT_DIR_NAME)
        val cacheRepository = EncryptedFileCaseCacheRepository(cacheDir = cacheDir)
        setContent {
            ScamLensTheme {
                ScamLensApp(caseCacheRepository = cacheRepository)
            }
        }
    }
}
