package ru.tsvetkova.contacts

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ru.tsvetkova.contacts.ui.ContactsApp
import ru.tsvetkova.contacts.ui.theme.ContactsLabTheme

/**
 * Единственная Activity приложения. Compose-приложения обычно живут
 * в одной Activity — навигация и экраны — внутри @Composable-функций.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Включает edge-to-edge. Системные отступы потом учитываются через
        // Scaffold(innerPadding) — см. ContactsApp(). Так интерфейс не
        // «наползает» под статус-бар и навигационную полосу.
        enableEdgeToEdge()
        setContent {
            ContactsLabTheme {
                ContactsApp()
            }
        }
    }
}
