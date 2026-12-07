import androidx.compose.ui.window.ComposeUIViewController
import di.initKoin
import platform.UIKit.UIViewController

@Suppress("unused")
fun main(): UIViewController {
    initKoin()
    return ComposeUIViewController {
        ResourceEnvironmentFix {
            App()
        }
    }
}