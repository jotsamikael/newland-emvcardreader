package com.example.reademv.ui.coreservices.emvcard.ui.pin
import android.app.Presentation
import android.content.Context
import android.os.Bundle
import android.view.Display
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext

/**
 * Presentation wrapper for secondary display
 * Note: Presentation API requires View-based UI, so we wrap Compose content
 */
class SecondDisplayPresentation(
    context: Context,
    display: Display,
    private val content: @Composable () -> Unit
) : Presentation(context, display) {

    private var composeView: ComposeView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        composeView = ComposeView(context).apply {
            setContent {
                this@SecondDisplayPresentation.content()
            }
        }

        setContentView(composeView as android.view.View)
    }

    override fun onStop() {
        super.onStop()
        composeView = null
    }
}

/**
 * Composable that renders content on secondary display
 *
 * @param display The secondary display to render on
 * @param content The composable content to display
 */
@Composable
fun SecondDisplayPresentation(
    display: Display,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current

    DisposableEffect(display) {
        val presentation = SecondDisplayPresentation(context, display, content)
        presentation.show()

        onDispose {
            presentation.dismiss()
        }
    }
}