import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

/** The shared App in a window of the desktop */
fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "TreeMap for Compose Multiplatform",
        state = rememberWindowState(width = 1100.dp, height = 760.dp),
    ) {
        App()
    }
}
