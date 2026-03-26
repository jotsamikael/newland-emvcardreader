package com.example.reademv.ui.coreservices.emvcard.ui.activity

import android.newland.os.NlBuild
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.newland.nsdk.core.api.common.ModuleType
import com.newland.nsdk.core.api.common.exception.NSDKException
import com.newland.nsdk.core.api.common.keymanager.KeyType
import com.newland.nsdk.core.api.common.keymanager.KeyUsage
import com.newland.nsdk.core.api.common.keymanager.SymmetricKey
import com.newland.nsdk.core.api.common.pinentry.PINBlockMode
import com.newland.nsdk.core.api.common.utils.ISOUtils
import com.newland.nsdk.core.api.common.utils.LogUtils
import com.newland.nsdk.core.api.internal.pinentry.PINEntry
import com.newland.nsdk.core.api.internal.pinentry.PINEntryListener
import com.newland.nsdk.core.api.internal.pinentry.PINEntryParameters
import com.newland.nsdk.core.api.internal.pinentry.RSAKey
import com.newland.nsdk.core.internal.NSDKModuleManagerImpl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val TAG = "PinEntryScreen"
private const val HW_CONFIG_20TO22_PHYSICAL_BOARD = "02"

/**
 * PIN Entry Screen composable (replaces KeyBoardNumberActivity)
 *
 * @param pinType PIN type: 0 = Online (DES), 1 = Offline (RSA)
 * @param pan Primary Account Number (card number)
 * @param modulus RSA modulus for offline PIN (if pinType == 1)
 * @param exponent RSA exponent for offline PIN (if pinType == 1)
 * @param onPinComplete Callback when PIN entry completes successfully
 * @param onPinCancel Callback when user cancels
 * @param onPinError Callback when error occurs
 * @param onPinTimeout Callback when timeout occurs
 */
@Composable
fun PinEntryScreen(
    pinType: Int = 0,
    pan: String,
    modulus: String? = null,
    exponent: String? = null,
    onPinComplete: (ByteArray, ByteArray?) -> Unit,
    onPinCancel: () -> Unit = {},
    onPinError: (Int, String) -> Unit = { _, _ -> },
    onPinTimeout: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var pinLength by remember { mutableStateOf(0) }
    var pinDisplay by remember { mutableStateOf("") }
    var isInitialized by remember { mutableStateOf(false) }
    var keyboardInitialized by remember { mutableStateOf(false) } // Track if keyboard coordinates are initialized
    var keyboardInitAttempted by remember { mutableStateOf(false) } // Track if we've attempted initialization
    var randomizedNumbers by remember { mutableStateOf<List<Int>>(listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 0)) }
    var randomizedFunctionKeys by remember { mutableStateOf<List<Byte>>(listOf(0x1B, 0x0A, 0x0D)) }

    val pinEntry = remember {
        NSDKModuleManagerImpl.getInstance().getModule(ModuleType.PIN_ENTRY) as PINEntry
    }

    val hasPhysicalBoard = remember {
        hasPhysicalBoard()
    }

    // PIN Entry Listener
    // Note: SDK callbacks may run on background thread, so state updates must be on Main thread
    val pinEntryListener = remember(scope) {
        object : PINEntryListener {
            override fun onFinish(pinLen: Int, pinBlock: ByteArray?, ksn: ByteArray?) {
                LogUtils.d(TAG, "onFinish: pinLen=$pinLen")
                LogUtils.d(TAG, "onFinish: pinblock=${pinBlock?.let { ISOUtils.hexString(it) } ?: "null"}")
                LogUtils.d(TAG, "onFinish: ksn=${ksn?.let { ISOUtils.hexString(it) } ?: "null"}")

                scope.launch(Dispatchers.Main) {
                    pinLength = 0
                    pinDisplay = ""
                }

                if (pinBlock != null) {
                    onPinComplete(pinBlock, ksn)
                } else {
                    onPinError(-501, "PIN block is null")
                }
            }

            override fun onTimeout() {
                LogUtils.d(TAG, "onTimeout")
                scope.launch(Dispatchers.Main) {
                    pinLength = 0
                    pinDisplay = ""
                }
                onPinTimeout()
            }

            override fun onKeyPress() {
                LogUtils.d(TAG, "onKeyPress")
                scope.launch(Dispatchers.Main) {
                    pinLength++
                    // Show PIN as asterisks without spaces: "****"
                    pinDisplay = "*".repeat(pinLength)
                    LogUtils.d(TAG, "PIN display updated: length=$pinLength, display='$pinDisplay'")
                }
            }

            override fun onCancel() {
                LogUtils.d(TAG, "onCancel")
                scope.launch(Dispatchers.Main) {
                    pinLength = 0
                    pinDisplay = ""
                }
                onPinCancel()
            }

            override fun onClear() {
                LogUtils.d(TAG, "onClear")
                scope.launch(Dispatchers.Main) {
                    pinLength = 0
                    pinDisplay = ""
                }
            }

            override fun onBackspace() {
                LogUtils.d(TAG, "onBackspace")
                scope.launch(Dispatchers.Main) {
                    pinLength = maxOf(0, pinLength - 1)
                    // Show PIN as asterisks without spaces: "****"
                    pinDisplay = "*".repeat(pinLength)
                    LogUtils.d(TAG, "PIN display updated after backspace: length=$pinLength, display='$pinDisplay'")
                }
            }

            override fun onError(errorCode: Int, message: String?) {
                LogUtils.d(TAG, "onError: errorCode=$errorCode, message=$message")
                scope.launch(Dispatchers.Main) {
                    pinLength = 0
                    pinDisplay = ""
                }
                onPinError(errorCode, message ?: "Unknown error")
            }
        }
    }

    // Start PIN entry - wait for keyboard initialization if needed
    // In Java version, PIN entry only starts after keyboard coordinates are ready (via OnPreDrawListener)
    // For physical board, we can start immediately. For software keyboard, wait for initialization.
    LaunchedEffect(keyboardInitialized, hasPhysicalBoard) {
        // For physical board: start PIN entry immediately (keyboardInitialized check not needed)
        // For software keyboard: wait for keyboard coordinates to be initialized first
        val canStartPIN = hasPhysicalBoard || keyboardInitialized
        
        if (!canStartPIN) {
            LogUtils.d(TAG, "Waiting for keyboard initialization before starting PIN entry (hasPhysicalBoard=$hasPhysicalBoard, keyboardInitialized=$keyboardInitialized)")
            return@LaunchedEffect
        }

        LogUtils.d(TAG, "Starting PIN entry: hasPhysicalBoard=$hasPhysicalBoard, keyboardInitialized=$keyboardInitialized, canStart=$canStartPIN")
        
        // Longer delay to ensure screen/hardware is fully ready (Java version waits for onPreDraw)
        // This matches the Java behavior where PIN entry starts after the view is laid out
        // For software keyboards, hardware needs more time to initialize after initKeyLayout
        val delayMs = if (hasPhysicalBoard) 50 else 200
        delay(delayMs.toLong())
        
        LogUtils.d(TAG, "Delay completed (${delayMs}ms), proceeding with PIN entry initialization")
        
        // Prepare PIN entry parameters
        val desKey = SymmetricKey().apply {
            setKeyID(2)
            setKeyType(KeyType.DES)
            setKeyUsage(KeyUsage.PIN)
        }

        val params = PINEntryParameters().apply {
            setPINBlockMode(PINBlockMode.ISO9564_0)
            setMinPINLen(4)
            setMaxPINLen(8)
            setPINLengthRange(byteArrayOf(0x00, 0x04, 0x05, 0x06, 0x08))
        }

        // PIN type mapping:
        // 0 or 1 = Online PIN (PIN_ONLINE_PLAINTEXT)
        // 2 = Offline PIN (PIN_OFFLINE_ENCIPHERED)
        LogUtils.d(TAG, "PIN entry parameters ready: pinType=$pinType, hasModulus=${modulus != null}, hasExponent=${exponent != null}")
        
        // Retry logic for hardware initialization failures
        var retryCount = 0
        val maxRetries = 3
        var success = false
        
        while (retryCount < maxRetries && !success) {
            try {
                if (retryCount > 0) {
                    val backoffDelay = 100 * retryCount
                    LogUtils.d(TAG, "Retrying PIN entry initialization (attempt ${retryCount + 1}/$maxRetries) after ${backoffDelay}ms delay...")
                    delay(backoffDelay.toLong())
                }
                
                when {
                    pinType == 0 || pinType == 1 -> {
                        // Online PIN entry (PIN_ONLINE_PLAINTEXT)
                        LogUtils.d(TAG, "Starting ONLINE PIN entry (attempt ${retryCount + 1}/$maxRetries)")
                        pinEntry.startOnlinePINEntry(desKey, pan, 60, params, pinEntryListener)
                        success = true
                        LogUtils.d(TAG, "ONLINE PIN entry started successfully")
                    }
                    pinType == 2 -> {
                        // Offline PIN entry (PIN_OFFLINE_ENCIPHERED - RSA)
                        LogUtils.d(TAG, "Starting OFFLINE PIN entry (attempt ${retryCount + 1}/$maxRetries)")
                        if (modulus == null || exponent == null) {
                            LogUtils.e(TAG, "RSA modulus/exponent not provided for offline PIN")
                            onPinError(-501, "RSA modulus/exponent not provided")
                            return@LaunchedEffect
                        }

                        val rsaKey = RSAKey().apply {
                            setModulus(ISOUtils.hex2byte(modulus))
                            setExponent(ISOUtils.hex2byte(exponent))
                        }

                        pinEntry.startOfflinePINEntry(rsaKey, 60, null, pinEntryListener)
                        success = true
                        LogUtils.d(TAG, "OFFLINE PIN entry started successfully")
                    }
                    else -> {
                        LogUtils.e(TAG, "Unknown PIN type: $pinType, defaulting to online PIN")
                        pinEntry.startOnlinePINEntry(desKey, pan, 60, params, pinEntryListener)
                        success = true
                    }
                }
            } catch (e: NSDKException) {
                retryCount++
                LogUtils.w(TAG, "Failed to start PIN entry (attempt $retryCount/$maxRetries): code=${e.code}, message=${e.message}")
                
                // Only retry on hardware initialization errors (-1121, -1, etc.)
                if (e.code == -1121 || e.code == -1) {
                    if (retryCount >= maxRetries) {
                        LogUtils.e(TAG, "Max retries reached. Hardware initialization failed.")
                        onPinError(e.code, "Failed to start PIN entry after $maxRetries attempts: ${e.message}")
                    }
                    // Continue to retry
                } else {
                    // Other errors - don't retry
                    LogUtils.e(TAG, "Non-retryable error: ${e.code}")
                    onPinError(e.code, e.message ?: "Failed to start PIN entry")
                    return@LaunchedEffect
                }
            } catch (e: Exception) {
                LogUtils.e(TAG, "Unexpected error starting PIN entry: ${e.message}")
                onPinError(-501, "Unexpected error: ${e.message}")
                return@LaunchedEffect
            }
        }
    }

    // Cleanup on dispose
    DisposableEffect(Unit) {
        onDispose {
            // SDK handles cleanup internally
        }
    }

    // UI
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        // Header section - fixed height for PIN display
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Please Enter PIN",
                fontSize = 20.sp,
                color = Color(0xFF333333),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // PIN display - TextField showing PIN as asterisks
            OutlinedTextField(
                value = pinDisplay,
                onValueChange = {}, // Read-only, controlled by SDK callbacks
                readOnly = true,
                enabled = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                placeholder = {
                    Text(
                        text = "____",
                        fontSize = 24.sp,
                        color = Color(0xFFCCCCCC)
                    )
                },
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333),
                    letterSpacing = 12.sp,
                    textAlign = TextAlign.Center
                ),
                singleLine = true
            )
        }

        // Keyboard section - takes remaining space
        if (!hasPhysicalBoard) {
            PinKeyBoard(
                numbers = randomizedNumbers,
                functionKeys = randomizedFunctionKeys,
                modifier = Modifier.weight(1f),
                onInitialized = { coordinates ->
                    // Prevent multiple initialization attempts
                    if (keyboardInitAttempted) {
                        LogUtils.d(TAG, "Keyboard initialization already attempted, skipping")
                        return@PinKeyBoard
                    }
                    keyboardInitAttempted = true
                    
                    // Use a separate coroutine scope that won't be cancelled when composable is removed
                    scope.launch {
                        try {
                            LogUtils.d(TAG, "=== Keyboard onInitialized callback triggered ===")
                            LogUtils.d(TAG, "Coordinates received: size=${coordinates.size} bytes")
                            
                            // Validate coordinates size (15 keys * 8 bytes = 120 bytes)
                            if (coordinates.size < 120) {
                                LogUtils.e(TAG, "Invalid coordinates: size=${coordinates.size}, expected at least 120 bytes")
                                // CRITICAL: Don't mark as initialized if coordinates are invalid
                                // This will prevent PIN entry from starting with bad state
                                onPinError(-501, "Invalid keyboard coordinates (size=${coordinates.size})")
                                return@launch
                            }
                            
                            // Small delay to ensure view is fully ready (matches Java onPreDraw behavior)
                            delay(100)
                            
                            // Convert coordinates to SDK format
                            val keySeq = ISOUtils.hex2byte("3132331b3435360a3738392e301c0d")
                            val numBtn = ByteArray(80)
                            val funBtn = ByteArray(36)

                            LogUtils.d(TAG, "Setting key coordinates...")
                            setKeyCoordinate(
                                initCoordinate = coordinates,
                                keySeq = keySeq,
                                numBtn = numBtn,
                                funBtn = funBtn,
                                layoutMode = PinKeySeq.RANDOM_NUM
                            )
                            LogUtils.d(TAG, "Key coordinates set successfully")
                            LogUtils.d(TAG, "  numBtn filled: ${numBtn.any { it != 0.toByte() }}")
                            LogUtils.d(TAG, "  funBtn filled: ${funBtn.any { it != 0.toByte() }}")

                            // Initialize SDK with coordinates - CRITICAL for software keyboards
                            // This MUST succeed before PIN entry can start
                            LogUtils.d(TAG, "Calling pinEntry.initKeyLayout(numBtn=${numBtn.size}, funBtn=${funBtn.size}, random=true)...")
                            val outSeq = pinEntry.initKeyLayout(numBtn, funBtn, true)
                            
                            if (outSeq == null || outSeq.isEmpty()) {
                                LogUtils.e(TAG, "initKeyLayout returned null or empty outSeq - hardware initialization failed")
                                // CRITICAL: Don't mark as initialized if initKeyLayout failed
                                // Starting PIN entry without successful initKeyLayout will cause -1121 error
                                onPinError(-501, "Keyboard layout initialization failed (empty result)")
                                return@launch
                            }
                            
                            LogUtils.d(TAG, "initKeyLayout() succeeded, outSeq size=${outSeq.size}")
                            
                            // Process result and update UI
                            val targetKeySeq = if (PinKeySeq.RANDOM_NUM == PinKeySeq.RANDOM_NUM) {
                                getKeySeq(outSeq)
                            } else {
                                keySeq
                            }

                            val (numbers, functionKeys) = processPinKeyBoardInitResult(targetKeySeq)
                            
                            // Update state on main thread to trigger recomposition
                            scope.launch(Dispatchers.Main) {
                                LogUtils.d(TAG, "Updating randomized numbers: $numbers")
                                LogUtils.d(TAG, "Updating function keys: ${functionKeys.map { "0x${it.toUByte().toString(16).uppercase()}" }}")
                                randomizedNumbers = numbers
                                randomizedFunctionKeys = functionKeys
                                isInitialized = true
                            }
                            
                            // CRITICAL: Only mark as initialized AFTER initKeyLayout actually succeeded
                            // This ensures PIN entry won't start until hardware is ready
                            keyboardInitialized = true
                            LogUtils.d(TAG, "Keyboard initialized successfully, PIN entry will start now")
                        } catch (e: NSDKException) {
                            LogUtils.e(TAG, "Failed to initialize keyboard (NSDKException): code=${e.code}, message=${e.message}")
                            // CRITICAL: Don't mark as initialized if initKeyLayout failed
                            // Starting PIN entry without successful initKeyLayout will cause -1121 error
                            // The hardware is not ready, so PIN entry will fail
                            onPinError(e.code, "Keyboard layout initialization failed: ${e.message}")
                            // DO NOT set keyboardInitialized = true here
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            LogUtils.d(TAG, "Keyboard initialization cancelled (composable removed)")
                            // Don't log as error - this is expected when composable is removed
                            throw e // Re-throw cancellation to properly handle it
                        } catch (e: Exception) {
                            LogUtils.e(TAG, "Failed to initialize keyboard (Exception): type=${e::class.simpleName}, message=${e.message}")
                            // CRITICAL: Don't mark as initialized if initialization failed
                            // Hardware is not ready
                            onPinError(-501, "Keyboard initialization failed: ${e.message}")
                            // DO NOT set keyboardInitialized = true here
                        }
                    }
                }
            )
        } else {
            // For physical board, mark keyboard as initialized immediately
            // Java version: sets visibility to GONE and starts PIN entry directly (no keyboard init needed)
            LaunchedEffect(Unit) {
                LogUtils.d(TAG, "Physical board detected, skipping software keyboard initialization")
                keyboardInitialized = true
            }
        }
    }
}

/**
 * Set key coordinates (matching original setKeyCoordinate method)
 */
private fun setKeyCoordinate(
    initCoordinate: ByteArray,
    keySeq: ByteArray,
    numBtn: ByteArray,
    funBtn: ByteArray,
    layoutMode: Int
) {
    var n2 = 0
    var offset = 0
    var funOffset = 0
    var numBtnOffset = 0
    val fiveKey = byteArrayOf(0x1b, 0x0a, 0x0d, 0x2e, 0x1c)

    if (layoutMode == PinKeySeq.RANDOM_NUM) {
        for (i in 0 until 15) {
            val x1 = endianSwab16(initCoordinate.sliceArray(offset until offset + 2))
            offset += 2
            val y1 = endianSwab16(initCoordinate.sliceArray(offset until offset + 2))
            offset += 2
            val x2 = endianSwab16(initCoordinate.sliceArray(offset until offset + 2))
            offset += 2
            val y2 = endianSwab16(initCoordinate.sliceArray(offset until offset + 2))
            offset += 2

            when {
                i == 11 || i == 13 -> {
                    // Skip null placeholders
                }
                i == 3 || i == 7 || i == 14 -> {
                    // Function keys - match Java reference exactly
                    // Java writes 4 bytes: 1 byte key code + 3 padding bytes
                    val temp = ByteArray(4)
                    System.arraycopy(fiveKey, funOffset / 12, temp, 0, 1)
                    System.arraycopy(temp, 0, funBtn, funOffset, 4)
                    funOffset += 4
                    System.arraycopy(x1, 0, funBtn, funOffset, 2)
                    funOffset += 2
                    System.arraycopy(y1, 0, funBtn, funOffset, 2)
                    funOffset += 2
                    System.arraycopy(x2, 0, funBtn, funOffset, 2)
                    funOffset += 2
                    System.arraycopy(y2, 0, funBtn, funOffset, 2)
                    funOffset += 2
                }
                else -> {
                    // Number buttons
                    System.arraycopy(x1, 0, numBtn, numBtnOffset, 2)
                    numBtnOffset += 2
                    System.arraycopy(y1, 0, numBtn, numBtnOffset, 2)
                    numBtnOffset += 2
                    System.arraycopy(x2, 0, numBtn, numBtnOffset, 2)
                    numBtnOffset += 2
                    System.arraycopy(y2, 0, numBtn, numBtnOffset, 2)
                    numBtnOffset += 2
                }
            }
        }
    }
}

/**
 * Endian swap for 16-bit values
 */
private fun endianSwab16(data: ByteArray): ByteArray {
    return if (data.size >= 2) {
        byteArrayOf(data[1], data[0])
    } else {
        data
    }
}

/**
 * Get key sequence from SDK output
 */
private fun getKeySeq(outSeq: ByteArray): ByteArray {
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

/**
 * Check if device has physical keyboard
 */
private fun hasPhysicalBoard(): Boolean {
    return try {
        val config = NlBuild.VERSION.NL_HARDWARE_CONFIG
        config != null && config.length >= 22 &&
                HW_CONFIG_20TO22_PHYSICAL_BOARD == config.substring(20, 22)
    } catch (e: Exception) {
        false
    }
}