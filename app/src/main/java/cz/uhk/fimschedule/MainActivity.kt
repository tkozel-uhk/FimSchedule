package cz.uhk.fimschedule

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cz.uhk.fimschedule.data.ScheduleViewModel
import cz.uhk.fimschedule.ui.ScheduleScreen
import cz.uhk.fimschedule.ui.theme.FimScheduleTheme
import org.koin.androidx.compose.koinViewModel

/**
 * Hlavní a jediná aktivita aplikace (Single Activity Architecture).
 * Rozšiřuje ComponentActivity, což je moderní základ pro Compose.
 */
class MainActivity : ComponentActivity() {
    /**
     * Voláno při spuštění aktivity operačním systémem.
     * Zde konfigurujeme základní okno aplikace a obsah.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // enableEdgeToEdge roztáhne UI i pod systémové lišty (Status Bar / Navigation Bar).
        enableEdgeToEdge()
        // setContent nahrazuje setContentView(R.layout.xml) a přepíná na Compose.
        setContent {
            // Aplikujeme téma definované v ui/theme/Theme.kt
            FimScheduleTheme {
                // Inicializace ViewModelu pomocí Koin.
                // Koin se postará o vytvoření ViewModelu a vstříknutí potřebných závislostí.
                val viewModel: ScheduleViewModel = koinViewModel()
                // Hlavní obrazovka aplikace
                ScheduleScreen(viewModel)
            }
        }
    }
}
