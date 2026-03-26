package com.example.reademv.ui.coreservices.emvcard.ui.activity

import android.graphics.Rect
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.draw
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import com.newland.nsdk.core.api.common.utils.LogUtils
import com.newland.nsdk.core.api.internal.pinentry.PINPadButton
import java.util.HashMap

private const val TAG = "PinKeyBoard"

// Color constants matching original implementation
private val BackgroundColor = Color(0xFFF5F5F9)
private val GridLineColor = Color(0xFFE1E1E1)
private val FunctionTextColor = Color(0xFFFFFFFF)
private val NumberTextColor = Color(0xFF000000)
private val CancelBackgroundColor = Color(0xFFF24C4D)
private val BackspaceBackgroundColor = Color(0xFFF3E250)
private val EnterBackgroundColor = Color(0xFF70D145)

/**
 * Layout mode constants
 */
object PinKeySeq {
    /**
     * Number key and function key are not random.
     */
    const val NORMAL = 0

    /**
     * Numbers are random, but function keys are not random.
     */
    const val RANDOM_NUM = 1

    /**
     * Number key and function key are random.
     */
    const val RANDOM_ALL = 2
}

/**
 * PIN Keyboard composable for single display
 *
 * Note: Layout differs from SecondPinKeyBoard:
 * - CANCEL button is bottom-left
 * - BACKSPACE and ENTER are on the right side
 *
 * @param numbers Randomized number array (1-9, 0)
 * @param functionKeys Randomized function key codes [CANCEL, BACKSPACE, ENTER]
 * @param onInitialized Callback when keyboard is initialized with coordinates
 * @param modifier Modifier for the keyboard
 */
@Composable
fun PinKeyBoard(
    numbers: List<Int> = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 0),
    functionKeys: List<Byte> = listOf(0x1B, 0x0A, 0x0D),
    onInitialized: (ByteArray) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()

    var keyboardSize by remember { mutableStateOf<IntSize?>(null) }
    var keyboardOffset by remember { mutableStateOf<IntOffset>(IntOffset(0, 0)) }
    var contentSize by remember { mutableStateOf(15.sp) }

    // Calculate content size based on available space
    LaunchedEffect(keyboardSize) {
        keyboardSize?.let { size ->
            for (sizeValue in 15..100) {
                val textStyle = TextStyle(fontSize = sizeValue.sp)
                val textLayoutResult = textMeasurer.measure(
                    text = "CONFIRM",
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

                // Calculate coordinates and convert to byte array format
                keyboardSize?.let { size ->
                    val coordinates = getCoordinateBytes(
                        offset = keyboardOffset,
                        width = size.width,
                        height = size.height
                    )
                    onInitialized(coordinates)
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
                drawFunctionKeyLabels(width, height, functionKeys, contentSize, textMeasurer)
            }

            // Draw number buttons
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawNumberButtons(width, height, numbers, contentSize, textMeasurer)
            }
        }
    }
}

/**
 * Get coordinates in byte array format (matching original getCoordinate())
 */
private fun getCoordinateBytes(
    offset: IntOffset,
    width: Int,
    height: Int
): ByteArray {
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

    // Layout matches original PinKeyBoard.getCoordinate()
    // Format: [x1, y1, x2, y2] for each button
    val coordinateInt = intArrayOf(
        // Row 1: 1, 2, 3
        x0, y0, x1, y1,      // 1
        x1, y0, x2, y1,      // 2
        x2, y0, x3, y1,      // 3
        // Cancel (bottom-left)
        x0, y3, x1, y4,      // Cancel
        // Row 2: 4, 5, 6
        x0, y1, x1, y2,      // 4
        x1, y1, x2, y2,      // 5
        x2, y1, x3, y2,      // 6
        // Delete (top-right)
        x3, y0, x4, y2,      // Delete
        // Row 3: 7, 8, 9
        x0, y2, x1, y3,      // 7
        x1, y2, x2, y3,      // 8
        x2, y2, x3, y3,      // 9
        // null placeholder
        x0, y0, x0, y0,      // null
        // 0 (bottom center)
        x1, y3, x3, y4,      // 0
        // null placeholder
        x4, y4, x4, y4,      // null
        // Confirm (right side, spans 2 rows)
        x3, y2, x4, y4       // Confirm
    )

    // Convert to byte array (16-bit big-endian)
    val initCoordinate = ByteArray(coordinateInt.size * 2)
    for (i in coordinateInt.indices) {
        val j = i * 2
        initCoordinate[j] = ((coordinateInt[i] shr 8) and 0xFF).toByte()
        initCoordinate[j + 1] = (coordinateInt[i] and 0xFF).toByte()
    }

    return initCoordinate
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
        end = Offset(width / 2, height * 3 / 4),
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
 * Layout: CANCEL (bottom-left), BACKSPACE (top-right), ENTER (right side, spans 2 rows)
 */
private fun DrawScope.drawFunctionKeyBackgrounds(
    width: Float,
    height: Float,
    functionKeys: List<Byte>
) {
    // CANCEL button (bottom-left) - functionKeys[0]
    val cancelColor = when (functionKeys[0]) {
        0x1B.toByte() -> CancelBackgroundColor
        0x0A.toByte() -> BackspaceBackgroundColor
        0x0D.toByte() -> EnterBackgroundColor
        else -> CancelBackgroundColor
    }
    drawRect(
        color = cancelColor,
        topLeft = Offset(0f, height * 3 / 4 + 1),
        size = Size(width / 4 - 1, height / 4)
    )

    // BACKSPACE button (top-right) - functionKeys[1]
    val backspaceColor = when (functionKeys[1]) {
        0x1B.toByte() -> CancelBackgroundColor
        0x0A.toByte() -> BackspaceBackgroundColor
        0x0D.toByte() -> EnterBackgroundColor
        else -> BackspaceBackgroundColor
    }
    drawRect(
        color = backspaceColor,
        topLeft = Offset(width * 3 / 4 + 1, 0f),
        size = Size(width / 4 - 1, height / 2)
    )

    // ENTER button (right side, spans 2 rows) - functionKeys[2]
    val enterColor = when (functionKeys[2]) {
        0x1B.toByte() -> CancelBackgroundColor
        0x0A.toByte() -> BackspaceBackgroundColor
        0x0D.toByte() -> EnterBackgroundColor
        else -> EnterBackgroundColor
    }
    drawRect(
        color = enterColor,
        topLeft = Offset(width * 3 / 4 + 1, height / 2),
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
    textSize: androidx.compose.ui.unit.TextUnit,
    textMeasurer: androidx.compose.ui.text.TextMeasurer
) {
    val textStyle = TextStyle(
        fontSize = textSize,
        color = FunctionTextColor
    )

    // CANCEL button (bottom-left)
    val cancelLabel = when (functionKeys[0]) {
        0x1B.toByte() -> "CANCEL"
        0x0A.toByte() -> {
            // Draw backspace icon instead of text
            drawBackspaceIcon(width / 8, height * 7 / 8, height / 12)
            return@drawFunctionKeyLabels
        }
        0x0D.toByte() -> "CONFIRM"
        else -> ""
    }
    if (cancelLabel.isNotEmpty()) {
        drawCenteredText(
            text = cancelLabel,
            centerX = width / 8,
            centerY = height * 7 / 8,
            textStyle = textStyle,
            textMeasurer = textMeasurer
        )
    }

    // BACKSPACE button (top-right)
    val backspaceLabel = when (functionKeys[1]) {
        0x1B.toByte() -> "CANCEL"
        0x0A.toByte() -> {
            // Draw backspace icon
            drawBackspaceIcon(width * 7 / 8, height / 4, height / 12)
            return@drawFunctionKeyLabels
        }
        0x0D.toByte() -> "CONFIRM"
        else -> ""
    }
    if (backspaceLabel.isNotEmpty()) {
        drawCenteredText(
            text = backspaceLabel,
            centerX = width * 7 / 8,
            centerY = height / 4,
            textStyle = textStyle,
            textMeasurer = textMeasurer
        )
    }

    // ENTER button (right side, spans 2 rows)
    // Button is from (width * 3/4, height/2) to (width, height)
    // Text should be centered in this area
    val enterLabel = when (functionKeys[2]) {
        0x1B.toByte() -> "CANCEL"
        0x0A.toByte() -> {
            // Draw backspace icon
            drawBackspaceIcon(width * 7 / 8, height * 3 / 4, height / 12)
            return@drawFunctionKeyLabels
        }
        0x0D.toByte() -> "CONFIRM"
        else -> ""
    }
    if (enterLabel.isNotEmpty()) {
        // Use a larger, bolder text style for the CONFIRM button to ensure visibility
        // Make it larger since the button spans 2 rows - use 1.5x the normal text size
        val confirmTextSize = textSize * 1.5f
        val confirmTextStyle = TextStyle(
            fontSize = confirmTextSize,
            color = FunctionTextColor,
            fontWeight = FontWeight.Bold
        )
        // Center text in the ENTER button area (right half, bottom half)
        // Button center: X = (3/4 width + width) / 2 = 7/8 width, Y = (height/2 + height) / 2 = 3/4 height
        drawCenteredText(
            text = enterLabel,
            centerX = width * 7 / 8,  // Center of right quarter
            centerY = height * 3 / 4,  // Center of bottom half
            textStyle = confirmTextStyle,
            textMeasurer = textMeasurer
        )
    }
}

/**
 * Draw backspace icon
 */
private fun DrawScope.drawBackspaceIcon(
    centerX: Float,
    centerY: Float,
    sizeHeight: Float
) {
    val left = centerX - sizeHeight
    val top = centerY - sizeHeight / 2

    val path = Path().apply {
        moveTo(left, top + sizeHeight / 2)
        lineTo(left + sizeHeight / 2, top)
        lineTo(left + 2 * sizeHeight, top)
        lineTo(left + 2 * sizeHeight, top + sizeHeight)
        lineTo(left + sizeHeight / 2, top + sizeHeight)
        close()

        val gap = 8f
        moveTo(left + 2 * sizeHeight / 8 * 3 + 5, top + gap)
        lineTo(left + 2 * sizeHeight / 8 * 7 - 5, top + sizeHeight - gap)
        moveTo(left + 2 * sizeHeight / 8 * 7 - 5, top + gap)
        lineTo(left + 2 * sizeHeight / 8 * 3 + 5, top + sizeHeight - gap)
    }

    drawPath(
        path = path,
        color = FunctionTextColor,
        style = Stroke(width = 4f)
    )
}

/**
 * Draw number buttons
 */
private fun DrawScope.drawNumberButtons(
    width: Float,
    height: Float,
    numbers: List<Int>,
    textSize: androidx.compose.ui.unit.TextUnit,
    textMeasurer: androidx.compose.ui.text.TextMeasurer
) {
    val numberTextStyle = TextStyle(
        fontSize = textSize,
        color = NumberTextColor
    )

    // Row 1: 1, 2, 3
    drawCenteredText(
        text = numbers[0].toString(),
        centerX = width / 8,
        centerY = height / 8,
        textStyle = numberTextStyle,
        textMeasurer = textMeasurer
    )
    drawCenteredText(
        text = numbers[1].toString(),
        centerX = width * 3 / 8,
        centerY = height / 8,
        textStyle = numberTextStyle,
        textMeasurer = textMeasurer
    )
    drawCenteredText(
        text = numbers[2].toString(),
        centerX = width * 5 / 8,
        centerY = height / 8,
        textStyle = numberTextStyle,
        textMeasurer = textMeasurer
    )

    // Row 2: 4, 5, 6
    drawCenteredText(
        text = numbers[3].toString(),
        centerX = width / 8,
        centerY = height * 3 / 8,
        textStyle = numberTextStyle,
        textMeasurer = textMeasurer
    )
    drawCenteredText(
        text = numbers[4].toString(),
        centerX = width * 3 / 8,
        centerY = height * 3 / 8,
        textStyle = numberTextStyle,
        textMeasurer = textMeasurer
    )
    drawCenteredText(
        text = numbers[5].toString(),
        centerX = width * 5 / 8,
        centerY = height * 3 / 8,
        textStyle = numberTextStyle,
        textMeasurer = textMeasurer
    )

    // Row 3: 7, 8, 9
    drawCenteredText(
        text = numbers[6].toString(),
        centerX = width / 8,
        centerY = height * 5 / 8,
        textStyle = numberTextStyle,
        textMeasurer = textMeasurer
    )
    drawCenteredText(
        text = numbers[7].toString(),
        centerX = width * 3 / 8,
        centerY = height * 5 / 8,
        textStyle = numberTextStyle,
        textMeasurer = textMeasurer
    )
    drawCenteredText(
        text = numbers[8].toString(),
        centerX = width * 5 / 8,
        centerY = height * 5 / 8,
        textStyle = numberTextStyle,
        textMeasurer = textMeasurer
    )

    // Row 4: 0 (centered)
    drawCenteredText(
        text = numbers[9].toString(),
        centerX = width / 2,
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
    textMeasurer: androidx.compose.ui.text.TextMeasurer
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
 */
fun processPinKeyBoardInitResult(initResult: ByteArray): Pair<List<Int>, List<Byte>> {
    // initResult is already the processed keySeq (15 bytes) from getKeySeq()
    // Don't call getKeyCodes again - it's already processed!
    val keyCodes = initResult
    
    // Log all keyCodes for debugging
    LogUtils.d(TAG, "All keyCodes: ${keyCodes.mapIndexed { i, b -> "[$i]=0x${(b.toInt() and 0xFF).toString(16).uppercase()}" }.joinToString(", ")}")

    // Extract number bytes (positions 0,1,2,4,5,6,8,9,10,12)
    // Note: positions 3, 7, 11, 13, 14 are function keys or placeholders
    val numsByte = byteArrayOf(
        keyCodes[0], keyCodes[1], keyCodes[2], keyCodes[4], keyCodes[5],
        keyCodes[6], keyCodes[8], keyCodes[9], keyCodes[10], keyCodes[12]
    )
    
    // Log the extracted bytes
    LogUtils.d(TAG, "Extracted numsByte: ${numsByte.mapIndexed { i, b -> "[$i]=0x${(b.toInt() and 0xFF).toString(16).uppercase()}(${b.toInt()})" }.joinToString(", ")}")

    // Convert to integers (subtract 48 to convert from ASCII)
    // Match Java implementation exactly: nums[i] = numsbyte[i] - 48
    // In Java, byte is promoted to int before subtraction, so signed bytes work correctly
    // For example: byte 0x31 ('1') -> int 49 -> 49 - 48 = 1
    // But if byte is negative (signed): byte 0xEB (-21) -> int -21 -> -21 - 48 = -69 (wrong!)
    // So we need to handle unsigned bytes correctly
    val numbers = numsByte.mapIndexed { index, byte ->
        // Log the raw byte value for debugging
        val signedValue = byte.toInt()
        val unsignedValue = (byte.toInt() and 0xFF)
        
        // Try the Java way first (direct subtraction)
        val javaWay = byte - 48
        
        // If that gives a negative result, the byte was signed and we need unsigned
        val number = if (javaWay < 0 || javaWay > 9) {
            // Byte was probably signed, use unsigned conversion
            val result = unsignedValue - 48
            if (result < 0 || result > 9) {
                LogUtils.w(TAG, "Byte[$index]: signed=$signedValue (0x${unsignedValue.toString(16).uppercase()}), javaWay=$javaWay, unsignedResult=$result - NOT in 0-9 range!")
                // Last resort: maybe byte IS the number (not ASCII)
                if (unsignedValue in 0..9) unsignedValue else 0
            } else {
                result
            }
        } else {
            javaWay
        }
        LogUtils.d(TAG, "Byte[$index]: signed=$signedValue, unsigned=0x${unsignedValue.toString(16).uppercase()}, finalNumber=$number")
        number
    }
    LogUtils.d(TAG, "Final processed numbers: $numbers")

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