package com.example.reademv.ui.coreservices.emvcard.ui.pin

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.reademv.R
import com.newland.nsdk.core.api.common.utils.LogUtils
import com.newland.nsdk.core.api.internal.pinentry.PINPadButton
import java.util.HashMap

private const val TAG = "SecondPinKeyBoard"

// Color constants matching original implementation
private val BackgroundColor = Color(0xFFF5F5F9)
private val GridLineColor = Color(0xFFE1E1E1)
private val FunctionTextColor = Color(0xFFFFFFFF)
private val NumberTextColor = Color(0xFF000000)
private val CancelBackgroundColor = Color(0xFFF24C4D)
private val BackspaceBackgroundColor = Color(0xFFF3E250)
private val EnterBackgroundColor = Color(0xFF70D145)

/**
 * Function key types
 */
private enum class FunctionKeyType(val code: Byte) {
    CANCEL(0x1B),
    BACKSPACE(0x0A),
    ENTER(0x0D)
}

/**
 * PIN Keyboard composable for secondary display
 *
 * @param numbers Randomized number array (0-9)
 * @param functionKeys Randomized function key codes
 * @param onInitialized Callback when keyboard is initialized with coordinates
 * @param modifier Modifier for the keyboard
 */
@Composable
fun SecondPinKeyBoard(
    numbers: List<Int> = listOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9),
    functionKeys: List<Byte> = listOf(0x1B, 0x0A, 0x0D),
    onInitialized: (Map<PINPadButton, IntArray>) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()

    var keyboardSize by remember { mutableStateOf<IntSize?>(null) }
    var keyboardOffset by remember { mutableStateOf<IntOffset>(IntOffset.Zero) }
    var contentSize by remember { mutableStateOf(15.sp) }

    // Calculate content size based on available space
    LaunchedEffect(keyboardSize) {
        keyboardSize?.let { size ->
            for (sizeValue in 15..100) {
                val textStyle = TextStyle(fontSize = sizeValue.sp)
                val textLayoutResult = textMeasurer.measure(
                    text = context.getString(R.string.keyboard_confirm),
                    style = textStyle
                )
                val textHeight = textLayoutResult.size.height
                val textWidth = textLayoutResult.size.width

                if (textHeight > size.height / 8 || textWidth > size.width / 8) {
                    contentSize = (sizeValue - 1).sp
                    break
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .onGloballyPositioned { coordinates ->
                keyboardSize = coordinates.size
                val position = coordinates.positionInWindow()
                keyboardOffset = IntOffset(position.x.toInt(), position.y.toInt())

                // Calculate button coordinates and notify parent
                keyboardSize?.let { size ->
                    val buttonMap = calculateButtonCoordinates(
                        offset = keyboardOffset,
                        width = size.width,
                        height = size.height
                    )
                    onInitialized(buttonMap)
                }
            }
    ) {
        keyboardSize?.let { size ->
            val width = size.width.toFloat()
            val height = size.height.toFloat()

            // Draw grid lines
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawGridLines(width, height)
            }

            // Draw function key backgrounds
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawFunctionKeyBackgrounds(width, height, functionKeys)
            }

            // Draw function key labels
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawFunctionKeyLabels(width, height, functionKeys, contentSize, textMeasurer, context)
            }

            // Draw number buttons
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawNumberButtons(width, height, numbers, contentSize, textMeasurer)
            }
        }
    }
}

/**
 * Calculate button coordinates for SDK
 */
private fun calculateButtonCoordinates(
    offset: IntOffset,
    width: Int,
    height: Int
): Map<PINPadButton, IntArray> {
    val x0 = offset.x
    val x1 = offset.x + width / 4
    val x2 = offset.x + width / 2
    val x3 = offset.x + width * 3 / 4
    val x4 = offset.x + width

    val y0 = offset.y
    val y1 = offset.y + height / 4
    val y2 = offset.y + height / 2
    val y3 = offset.y + height * 3 / 4
    val y4 = offset.y + height

    LogUtils.d(TAG, "start X: $x0, start Y: $y0")
    LogUtils.d(TAG, "width: $width, height: $height")

    val buttonMap = HashMap<PINPadButton, IntArray>()

    // Number buttons (arranged in grid)
    buttonMap[PINPadButton.NUMBER_1] = intArrayOf(x0, y0, x1, y1)
    buttonMap[PINPadButton.NUMBER_2] = intArrayOf(x1, y0, x2, y1)
    buttonMap[PINPadButton.NUMBER_3] = intArrayOf(x2, y0, x3, y1)
    buttonMap[PINPadButton.NUMBER_4] = intArrayOf(x0, y1, x1, y2)
    buttonMap[PINPadButton.NUMBER_5] = intArrayOf(x1, y1, x2, y2)
    buttonMap[PINPadButton.NUMBER_6] = intArrayOf(x2, y1, x3, y2)
    buttonMap[PINPadButton.NUMBER_7] = intArrayOf(x0, y2, x1, y3)
    buttonMap[PINPadButton.NUMBER_8] = intArrayOf(x1, y2, x2, y3)
    buttonMap[PINPadButton.NUMBER_9] = intArrayOf(x2, y2, x3, y3)
    buttonMap[PINPadButton.NUMBER_0] = intArrayOf(x1, y3, x2, y4)

    // Function buttons
    buttonMap[PINPadButton.CANCEL] = intArrayOf(x3, y0, x4, y1)
    buttonMap[PINPadButton.BACKSPACE] = intArrayOf(x3, y1, x4, y2)
    buttonMap[PINPadButton.ENTER] = intArrayOf(x3, y2, x4, y4)

    return buttonMap
}

/**
 * Draw grid lines
 */
private fun DrawScope.drawGridLines(width: Float, height: Float) {
    val strokeWidth = 1f

    // Horizontal lines
    drawLine(
        color = GridLineColor,
        start = Offset(0f, height / 4),
        end = Offset(width * 3 / 4, height / 4),
        strokeWidth = strokeWidth
    )
    drawLine(
        color = GridLineColor,
        start = Offset(0f, height / 2),
        end = Offset(width * 3 / 4, height / 2),
        strokeWidth = strokeWidth
    )
    drawLine(
        color = GridLineColor,
        start = Offset(0f, height * 3 / 4),
        end = Offset(width * 3 / 4, height * 3 / 4),
        strokeWidth = strokeWidth
    )

    // Vertical lines
    drawLine(
        color = GridLineColor,
        start = Offset(width / 4, 0f),
        end = Offset(width / 4, height),
        strokeWidth = strokeWidth
    )
    drawLine(
        color = GridLineColor,
        start = Offset(width / 2, 0f),
        end = Offset(width / 2, height),
        strokeWidth = strokeWidth
    )
    drawLine(
        color = GridLineColor,
        start = Offset(width * 3 / 4, 0f),
        end = Offset(width * 3 / 4, height),
        strokeWidth = strokeWidth
    )
}

/**
 * Draw function key backgrounds with colors
 */
private fun DrawScope.drawFunctionKeyBackgrounds(
    width: Float,
    height: Float,
    functionKeys: List<Byte>
) {
    // Top function key (CANCEL/BACKSPACE/ENTER)
    val topKeyColor = when (functionKeys[0]) {
        0x1B.toByte() -> CancelBackgroundColor
        0x0A.toByte() -> BackspaceBackgroundColor
        0x0D.toByte() -> EnterBackgroundColor
        else -> CancelBackgroundColor
    }
    drawRect(
        color = topKeyColor,
        topLeft = Offset(width * 3 / 4 + 1, 0f),
        size = Size(width / 4 - 1, height / 4)
    )

    // Middle function key
    val middleKeyColor = when (functionKeys[1]) {
        0x1B.toByte() -> CancelBackgroundColor
        0x0A.toByte() -> BackspaceBackgroundColor
        0x0D.toByte() -> EnterBackgroundColor
        else -> BackspaceBackgroundColor
    }
    drawRect(
        color = middleKeyColor,
        topLeft = Offset(width * 3 / 4 + 1, height / 4 + 1),
        size = Size(width / 4 - 1, height / 4)
    )

    // Bottom function key (ENTER - spans 2 rows)
    val bottomKeyColor = when (functionKeys[2]) {
        0x1B.toByte() -> CancelBackgroundColor
        0x0A.toByte() -> BackspaceBackgroundColor
        0x0D.toByte() -> EnterBackgroundColor
        else -> EnterBackgroundColor
    }
    drawRect(
        color = bottomKeyColor,
        topLeft = Offset(width * 3 / 4 + 1, height / 2 + 1),
        size = Size(width / 4 - 1, height / 2)
    )
}

/**
 * Draw function key labels
 */
private fun DrawScope.drawFunctionKeyLabels(
    width: Float,
    height: Float,
    functionKeys: List<Byte>,
    textSize: TextUnit,
    textMeasurer: TextMeasurer,
    context: Context
) {
    val textStyle = TextStyle(
        fontSize = textSize,
        color = FunctionTextColor
    )

    // Top function key label
    val topLabel = when (functionKeys[0]) {
        0x1B.toByte() -> context.getString(R.string.keyboard_cancel)
        0x0A.toByte() -> context.getString(R.string.keyboard_backspace)
        0x0D.toByte() -> context.getString(R.string.keyboard_confirm)
        else -> ""
    }
    drawCenteredText(
        text = topLabel,
        centerX = width * 7 / 8,
        centerY = height / 8,
        textStyle = textStyle,
        textMeasurer = textMeasurer
    )

    // Middle function key label
    val middleLabel = when (functionKeys[1]) {
        0x1B.toByte() -> context.getString(R.string.keyboard_cancel)
        0x0A.toByte() -> context.getString(R.string.keyboard_backspace)
        0x0D.toByte() -> context.getString(R.string.keyboard_confirm)
        else -> ""
    }
    drawCenteredText(
        text = middleLabel,
        centerX = width * 7 / 8,
        centerY = height * 3 / 8,
        textStyle = textStyle,
        textMeasurer = textMeasurer
    )

    // Bottom function key label
    val bottomLabel = when (functionKeys[2]) {
        0x1B.toByte() -> context.getString(R.string.keyboard_cancel)
        0x0A.toByte() -> context.getString(R.string.keyboard_backspace)
        0x0D.toByte() -> context.getString(R.string.keyboard_confirm)
        else -> ""
    }
    drawCenteredText(
        text = bottomLabel,
        centerX = width * 7 / 8,
        centerY = height * 3 / 4,
        textStyle = textStyle,
        textMeasurer = textMeasurer
    )
}

/**
 * Draw number buttons
 */
private fun DrawScope.drawNumberButtons(
    width: Float,
    height: Float,
    numbers: List<Int>,
    textSize: TextUnit,
    textMeasurer: TextMeasurer
) {
    val numberTextStyle = TextStyle(
        fontSize = textSize,
        color = NumberTextColor
    )

    // Row 1: 1, 2, 3
    drawCenteredText(
        text = numbers[1].toString(),
        centerX = width / 8,
        centerY = height / 8,
        textStyle = numberTextStyle,
        textMeasurer = textMeasurer
    )
    drawCenteredText(
        text = numbers[2].toString(),
        centerX = width * 3 / 8,
        centerY = height / 8,
        textStyle = numberTextStyle,
        textMeasurer = textMeasurer
    )
    drawCenteredText(
        text = numbers[3].toString(),
        centerX = width * 5 / 8,
        centerY = height / 8,
        textStyle = numberTextStyle,
        textMeasurer = textMeasurer
    )

    // Row 2: 4, 5, 6
    drawCenteredText(
        text = numbers[4].toString(),
        centerX = width / 8,
        centerY = height * 3 / 8,
        textStyle = numberTextStyle,
        textMeasurer = textMeasurer
    )
    drawCenteredText(
        text = numbers[5].toString(),
        centerX = width * 3 / 8,
        centerY = height * 3 / 8,
        textStyle = numberTextStyle,
        textMeasurer = textMeasurer
    )
    drawCenteredText(
        text = numbers[6].toString(),
        centerX = width * 5 / 8,
        centerY = height * 3 / 8,
        textStyle = numberTextStyle,
        textMeasurer = textMeasurer
    )

    // Row 3: 7, 8, 9
    drawCenteredText(
        text = numbers[7].toString(),
        centerX = width / 8,
        centerY = height * 5 / 8,
        textStyle = numberTextStyle,
        textMeasurer = textMeasurer
    )
    drawCenteredText(
        text = numbers[8].toString(),
        centerX = width * 3 / 8,
        centerY = height * 5 / 8,
        textStyle = numberTextStyle,
        textMeasurer = textMeasurer
    )
    drawCenteredText(
        text = numbers[9].toString(),
        centerX = width * 5 / 8,
        centerY = height * 5 / 8,
        textStyle = numberTextStyle,
        textMeasurer = textMeasurer
    )

    // Row 4: *, 0, #
    drawCenteredText(
        text = "*",
        centerX = width / 8,
        centerY = height * 7 / 8,
        textStyle = numberTextStyle,
        textMeasurer = textMeasurer
    )
    drawCenteredText(
        text = numbers[0].toString(),
        centerX = width * 3 / 8,
        centerY = height * 7 / 8,
        textStyle = numberTextStyle,
        textMeasurer = textMeasurer
    )
    drawCenteredText(
        text = "#",
        centerX = width * 5 / 8,
        centerY = height * 7 / 8,
        textStyle = numberTextStyle,
        textMeasurer = textMeasurer
    )
}

/**
 * Helper to draw centered text
 */
private fun DrawScope.drawCenteredText(
    text: String,
    centerX: Float,
    centerY: Float,
    textStyle: TextStyle,
    textMeasurer: TextMeasurer
) {
    val textLayoutResult = textMeasurer.measure(text = text, style = textStyle)
    val textSize = textLayoutResult.size
    val textOffset = Offset(
        x = centerX - textSize.width / 2,
        y = centerY - textSize.height / 2
    )
    drawText(textLayoutResult, topLeft = textOffset)
}

/**
 * Process SDK initialization result and return randomized numbers/function keys
 *
 * @param initResult The byte array returned from SDK initKeyLayout
 * @return Pair of (randomized numbers, randomized function keys)
 */
fun processPINPadInitResult(initResult: ByteArray): Pair<List<Int>, List<Byte>> {
    val keyCodes = getKeyCodes(initResult)

    // Extract number bytes (positions 0,1,2,4,5,6,8,9,10,12)
    val numsByte = byteArrayOf(
        keyCodes[0], keyCodes[1], keyCodes[2], keyCodes[4], keyCodes[5],
        keyCodes[6], keyCodes[8], keyCodes[9], keyCodes[10], keyCodes[12]
    )

    // Convert to integers (subtract 48 to convert from ASCII)
    val numbers = numsByte.map { (it - 48).toInt() }

    // Extract function keys (positions 3, 7, 14)
    val functionKeys = listOf(keyCodes[3], keyCodes[7], keyCodes[14])

    return Pair(numbers, functionKeys)
}

/**
 * Process key codes from SDK output
 */
private fun getKeyCodes(outSeq: ByteArray): ByteArray {
    val keySeq = ByteArray(15)
    val fiveKey = byteArrayOf(0x1b, 0x0a, 0x0d, 0x2e, 0x1c)
    var n2 = 0
    var n1 = 0

    for (i in 0 until 15) {
        when {
            i == 11 -> keySeq[i] = 0x2e
            i == 13 -> keySeq[i] = 0x1c
            i == 3 || i == 7 || i == 14 -> keySeq[i] = fiveKey[n1++]
            else -> keySeq[i] = outSeq[n2++]
        }
    }

    return keySeq
}