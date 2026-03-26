package com.example.reademv.ui.coreservices.emvcard.ui.pin

import android.content.Context
import android.hardware.display.DisplayManager
import android.util.Log
import android.view.Display
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

private const val TAG = "SecondDisplayManager"

/**
 * Gets the secondary display if available
 */
fun getSecondDisplay(context: Context): Display? {
    val manager = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
    val displays = manager.displays
    return if (displays.size > 1) displays[1] else null
}

/**
 * Composable wrapper for managing secondary display content
 *
 * @param content The composable content to display on secondary screen
 * @param onDisplayAvailable Called when secondary display becomes available
 * @param onDisplayRemoved Called when secondary display is removed
 */
@Composable
fun SecondDisplayManager(
    content: @Composable () -> Unit,
    onDisplayAvailable: (Display) -> Unit = {},
    onDisplayRemoved: () -> Unit = {}
) {
    val context = LocalContext.current
    var display by remember { mutableStateOf<Display?>(null) }

    DisposableEffect(Unit) {
        val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager

        val listener = object : DisplayManager.DisplayListener {
            override fun onDisplayAdded(displayId: Int) {
                Log.d(TAG, "display added $displayId")
                val secondDisplay = getSecondDisplay(context)
                if (secondDisplay != null && secondDisplay.displayId == displayId) {
                    display = secondDisplay
                    onDisplayAvailable(secondDisplay)
                }
            }

            override fun onDisplayRemoved(displayId: Int) {
                Log.d(TAG, "display removed $displayId")
                if (display?.displayId == displayId) {
                    display = null
                    onDisplayRemoved()
                }
            }

            override fun onDisplayChanged(displayId: Int) {
                Log.d(TAG, "display changed $displayId")
            }
        }

        displayManager.registerDisplayListener(listener, null)

        // Check for existing secondary display
        display = getSecondDisplay(context)
        display?.let { onDisplayAvailable(it) }

        onDispose {
            displayManager.unregisterDisplayListener(listener)
        }
    }

    // Note: Actual secondary display rendering requires Presentation API
    // This composable manages the display lifecycle
    // For actual rendering, use SecondDisplayPresentation composable
}