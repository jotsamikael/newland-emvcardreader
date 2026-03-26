package com.example.reademv.ui.coreservices.emvcard


import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.reademv.emvl3.EmvL3ConfigurationState
import com.example.reademv.emvl3.Emvl3FlowState
import com.newland.nsdk.core.api.common.ModuleType
import com.newland.nsdk.core.api.common.crypto.AlgorithmParameters
import com.newland.nsdk.core.api.common.crypto.KCVMode
import com.newland.nsdk.core.api.common.exception.NSDKException
import com.newland.nsdk.core.api.common.keymanager.CipherMode
import com.newland.nsdk.core.api.common.keymanager.DUKPTKey
import com.newland.nsdk.core.api.common.keymanager.KeyGenerateMethod
import com.newland.nsdk.core.api.common.keymanager.KeyInfoID
import com.newland.nsdk.core.api.common.keymanager.KeyType
import com.newland.nsdk.core.api.common.keymanager.KeyUsage
import com.newland.nsdk.core.api.common.keymanager.SymmetricKey
import com.newland.nsdk.core.api.common.utils.ISOUtils
import com.newland.nsdk.core.api.common.utils.LogLevel
import com.newland.nsdk.core.api.common.utils.NativeDebugLevel
import com.newland.nsdk.core.api.internal.devicemanager.DeviceManager
import com.newland.nsdk.core.api.internal.emvl2.type.publickey
import com.newland.nsdk.core.api.internal.keymanager.KeyManager
import com.newland.nsdk.core.internal.NSDKModuleManagerImpl
import com.newland.sdk.emvl3.api.common.EmvL3Const
import com.newland.sdk.emvl3.api.common.ErrorCode
import com.newland.sdk.emvl3.api.common.util.BytesUtils
import com.newland.sdk.emvl3.api.common.util.LoggerUtils
import com.newland.sdk.emvl3.internal.transaction.EmvL3Impl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EMVTestScreenViewModel(application: Application) : AndroidViewModel(application) {

    val emvL3FlowState: Emvl3FlowState
    private val emvL3Configuration: EmvL3ConfigurationState
    private val keyManager: KeyManager

    private val _operationMessages = MutableStateFlow<List<String>>(emptyList())
    val operationMessages: StateFlow<List<String>> = _operationMessages.asStateFlow()

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // PIN entry navigation
    private val _pinEntryRequest = MutableStateFlow<PinEntryRequest?>(null)
    val pinEntryRequest: StateFlow<PinEntryRequest?> = _pinEntryRequest.asStateFlow()

    data class PinEntryRequest(
        val pinType: Int,
        val pan: String,
        val pinPK: publickey?,
        val modulus: String? = null,
        val exponent: String? = null
    )

    init {
        // Initialize NSDK - Order matches Newland's recommendation
        try {
            val nsdkModuleManager = NSDKModuleManagerImpl.getInstance()
            nsdkModuleManager.init(application.applicationContext) // Use getApplicationContext() explicitly
            nsdkModuleManager.setDebugMode(LogLevel.DEBUG) // Set debug mode AFTER init
            nsdkModuleManager.setNativeDebugMode(NativeDebugLevel.ALL_ON)
        } catch (e: NSDKException) {
            Log.e(TAG, "Failed to initialize NSDK", e)
        }

        keyManager = NSDKModuleManagerImpl.getInstance()
            .getModule(ModuleType.KEY_MANAGER) as KeyManager

        emvL3FlowState = Emvl3FlowState(application, viewModelScope)
        emvL3Configuration = EmvL3ConfigurationState(application)

        // Observe UI messages from EMV flow state
        observeEmvFlowMessages()

        // Initialize EMV flow
        initializeEmvFlow()
    }

    private fun observeEmvFlowMessages() {
        viewModelScope.launch {
            emvL3FlowState.uiMessage.collect { message ->
                message?.let {
                    Log.d(TAG, "UI Message received: $it")
                    appendText(it)
                }
            }
        }

        viewModelScope.launch {
            emvL3FlowState.toastMessage.collect { message ->
                message?.let {
                    Log.d(TAG, "Toast Message received: $it")
                    appendText(it)
                }
            }
        }

        viewModelScope.launch {
            emvL3FlowState.transactionState.collect { state ->
                Log.d(TAG, "Transaction State changed: $state")
                when (state) {
                    is Emvl3FlowState.TransactionState.Processing -> {
                        appendText("Transaction processing...")
                    }
                    is Emvl3FlowState.TransactionState.Approved -> {
                        appendText("Transaction approved (${if (state.isOnline) "online" else "offline"})")
                    }
                    is Emvl3FlowState.TransactionState.Declined -> {
                        appendText("Transaction declined (${if (state.isOnline) "online" else "offline"})")
                    }
                    is                 Emvl3FlowState.TransactionState.Error -> {
                        val errorMsg = "Transaction error: ${state.message} (code: ${state.errorCode})"
                        Log.w(TAG, errorMsg)
                        appendText(errorMsg)
                        if (state.errorCode == -501) {
                            appendText("Error -501: Transaction step failure")
                            appendText("Check logcat with TAG 'Emvl3Flow' for device capability details")
                            appendText("Common causes: cardInterface=0, device not ready, or SDK initialization issue")
                        }
                    }
                    is Emvl3FlowState.TransactionState.Cancelled -> {
                        appendText("Transaction cancelled")
                    }
                    Emvl3FlowState.TransactionState.Idle -> {
                        // Don't log idle state
                    }
                }
            }
        }
    }

    private fun initializeEmvFlow() {
        viewModelScope.launch {
            try {
                Log.i(TAG, "=== Starting EMV Flow Initialization ===")
                // Initialize EMV L3 Flow
                Log.i(TAG, "Step 1: Initializing EMV L3 Flow...")
                emvL3FlowState.initialize()
                    .onSuccess {
                        Log.i(TAG, "Step 1: EMV L3 Flow initialized successfully")
                        // Load keys
                        Log.i(TAG, "Step 2: Loading keys...")
                        loadPlainMainKey("9797A76D40B33D37D004859213A28334", null, 1)
                        Log.i(TAG, "Step 2a: Main key loaded")
                        loadWorkKey(1, "624930E5B23F711F624930E5B23F711F", null, 1, 2)
                        Log.i(TAG, "Step 2b: Work key loaded")
                        Log.i(TAG, "Step 2: Keys loading completed")

                        // Load EMV configuration
                        Log.i(TAG, "Step 3: Loading EMV configuration...")
                        emvL3Configuration.loadL3EmvConfiguration()
                            .onSuccess {
                                Log.i(TAG, "Step 3: EMV configuration loaded successfully")
                                val version = EmvL3Impl().getVersion(EmvL3Const.MODULE.L3_MODULE_API)
                                Log.i(TAG, "EML3 Version: $version")
                                appendText("EML3 Version: $version")
                                appendText("EMV Configuration Load Successfully.")
                                _isInitialized.value = true
                                Log.i(TAG, "=== EMV Flow Initialization COMPLETED SUCCESSFULLY ===")
                            }
                            .onFailure { e ->
                                Log.e(TAG, "Step 3: EMV configuration loading FAILED", e)
                                appendText("Failed to load EMV configuration: ${e.message}")
                            }
                    }
                    .onFailure { e ->
                        Log.e(TAG, "Step 1: EMV L3 Flow initialization FAILED", e)
                        appendText("Failed to initialize EMV flow: ${e.message}")
                    }
            } catch (e: Exception) {
                Log.e(TAG, "=== EMV Flow Initialization ERROR ===", e)
                appendText("Initialization error: ${e.message}")
            }
        }
    }

    fun loadConfiguration() {
        viewModelScope.launch {
            _isLoading.value = true
            emvL3Configuration.loadL3EmvConfiguration()
                .onSuccess {
                    appendText("EMV Configuration Load Successfully.")
                }
                .onFailure { e ->
                    appendText("Failed to load configuration: ${e.message}")
                }
                .also {
                    _isLoading.value = false
                }
        }
    }

    fun startSale() {
        Log.i(TAG, "startSale function called")
        if (!_isInitialized.value) {
            Log.w(TAG, "EMV not initialized yet, cannot start sale")
            appendText("EMV not initialized. Please wait for initialization to complete.")
            return
        }
        
        viewModelScope.launch {
            _operationMessages.value = emptyList()
            try {
                // Ensure previous transaction has ended
                Log.i(TAG, "Terminating any existing transaction...")
                emvL3FlowState.responseEvent(EmvL3Const.ResponseEvent.CANCEL, null)
                emvL3FlowState.terminate().onSuccess {
                    Log.i(TAG, "Previous transaction terminated successfully")
                }.onFailure { e ->
                    Log.w(TAG, "Failed to terminate previous transaction: ${e.message}")
                }
                
                // Small delay to ensure termination completes
                kotlinx.coroutines.delay(100)

                // Start new transaction
                Log.i(TAG, "Starting new transaction...")
                Log.i(TAG, "About to call emvL3FlowState.start()...")
                emvL3FlowState.start()
                Log.i(TAG, "emvL3FlowState.start() returned (method is non-blocking)")
            } catch (e: NSDKException) {
                Log.e(TAG, "Failed to start sale: ${e.message}", e)
                appendText("Failed to start sale: ${e.message}")
            } catch (e: Exception) {
                Log.e(TAG, "Unexpected error starting sale: ${e.message}", e)
                appendText("Failed to start sale: ${e.message}")
            }
        }
    }

    fun cancelTransaction() {
        viewModelScope.launch {
            emvL3FlowState.responseEvent(EmvL3Const.ResponseEvent.CANCEL, null)
        }
    }

    fun handlePinEntryResult(
        pinBlock: ByteArray?,
        ksn: ByteArray?,
        errorCode: Int
    ) {
        viewModelScope.launch {
            when (errorCode) {
                0 -> {
                    // Success
                    emvL3FlowState.responseEvent(ErrorCode.L3_ERR_SUCC, pinBlock)
                }
                -502 -> {
                    // Cancel
                    emvL3FlowState.responseEvent(ErrorCode.L3_ERR_CANCEL, null)
                }
                -503 -> {
                    // Timeout
                    emvL3FlowState.responseEvent(ErrorCode.L3_ERR_TIMEOUT, null)
                }
                else -> {
                    // Error
                    emvL3FlowState.responseEvent(ErrorCode.L3_ERR_FAIL, null)
                }
            }
            _pinEntryRequest.value = null
        }
    }

    private fun loadPlainMainKey(mainKey: String, kcv: String?, keyIndex: Int) {
        viewModelScope.launch {
            try {
                LoggerUtils.d("loadCipherInnerMainKey")
                val desKey = SymmetricKey().apply {
                    setKeyID(keyIndex.toByte())
                    setKeyType(KeyType.DES)
                    setKeyUsage(KeyUsage.KEK)
                    setKeyLen(16)
                    setKeyData(BytesUtils.hexToBytes(mainKey))

                    if (kcv.isNullOrEmpty()) {
                        setKCVMode(KCVMode.NONE)
                    } else {
                        setKCVMode(KCVMode.ZERO)
                        setKCV(BytesUtils.hexToBytes(kcv))
                    }
                }

                val algorithmParameters = AlgorithmParameters().apply {
                    setCipherMode(CipherMode.ECB)
                }

                keyManager.generateKey(KeyGenerateMethod.CLEAR, algorithmParameters, null, desKey)
            } catch (e: NSDKException) {
                LoggerUtils.d("loadPlainMainKey failed: ${e.message}")
            }
        }
    }

    private fun loadWorkKey(
        workKeyType: Int,
        keyValue: String,
        kcv: String?,
        kekIndex: Int,
        workKeyIndex: Int
    ) {
        viewModelScope.launch {
            try {
                val sourceKey = SymmetricKey().apply {
                    setKeyID(kekIndex.toByte())
                    setKeyType(KeyType.DES)
                    setKeyUsage(KeyUsage.KEK)
                }

                val desKey = SymmetricKey().apply {
                    setKeyID(workKeyIndex.toByte())
                    setKeyType(KeyType.DES)
                    setKeyLen(BytesUtils.hexToBytes(keyValue).size)
                    setKeyData(BytesUtils.hexToBytes(keyValue))

                    when (workKeyType) {
                        1 -> setKeyUsage(KeyUsage.PIN)
                        2 -> setKeyUsage(KeyUsage.MAC)
                        3 -> setKeyUsage(KeyUsage.DATA)
                    }

                    if (kcv.isNullOrEmpty()) {
                        setKCVMode(KCVMode.NONE)
                    } else {
                        setKCVMode(KCVMode.ZERO)
                        setKCV(BytesUtils.hexToBytes(kcv))
                    }
                }

                val algorithmParameters = AlgorithmParameters().apply {
                    setCipherMode(CipherMode.ECB)
                }

                keyManager.generateKey(KeyGenerateMethod.CIPHER, algorithmParameters, sourceKey, desKey)
            } catch (e: NSDKException) {
                LoggerUtils.d("loadWorkKey failed: ${e.message}")
            }
        }
    }

    private fun getPinKCV(keyIndex: Int): ByteArray? {
        return try {
            val keyInfo = DUKPTKey().apply {
                setKeyID(keyIndex.toByte())
                setKeyType(KeyType.DES)
                setKeyUsage(KeyUsage.PIN)
            }
            keyManager.getKeyInfo(KeyInfoID.KCV, keyInfo)
        } catch (e: NSDKException) {
            null
        }
    }

    fun startEnterPin(pinType: Int, pan: String, pinPK: publickey?) {
        Log.i(TAG, "=== startEnterPin() CALLED ===")
        Log.i(TAG, "  pinType: $pinType")
        Log.i(TAG, "  pan: $pan")
        Log.i(TAG, "  pinPK: ${if (pinPK != null) "provided" else "null"}")
        Log.i(TAG, "  Current pinEntryRequest: ${_pinEntryRequest.value}")
        
        // Prevent duplicate PIN entry requests - if PIN entry is already in progress, ignore
        if (_pinEntryRequest.value != null) {
            Log.w(TAG, "WARNING: PIN entry already in progress, ignoring duplicate request")
            Log.w(TAG, "  Existing pinType: ${_pinEntryRequest.value!!.pinType}, New pinType: $pinType")
            return
        }
        
        appendText("Into Enter Pin")

        if (getPinKCV(2) == null) {
            Log.w(TAG, "WARNING: PIN key not found (getPinKCV(2) returned null), skipping PIN entry")
            appendText("Without Pin Key, Skip Enter Pin")
            emvL3FlowState.responseEvent(ErrorCode.L3_ERR_SUCC, byteArrayOf(0x90.toByte(), 0x00.toByte()))
            return
        }
        
        Log.i(TAG, "PIN key found, proceeding with PIN entry setup")

        try {
            val moduleManager = NSDKModuleManagerImpl.getInstance()
            val deviceManager = moduleManager.getModule(ModuleType.DEVICE_MANAGER) as DeviceManager
            val deviceInfo = deviceManager.deviceInfo
            val model = deviceInfo.deviceModel

            Log.d(TAG, "device model: $model")

            val modulus = if (pinType == EmvL3Const.PINType.PIN_OFFLINE_ENCIPHERED && pinPK != null) {
                ISOUtils.hexString(pinPK.pk_modulus)
            } else {
                null
            }

            val exponent = if (pinType == EmvL3Const.PINType.PIN_OFFLINE_ENCIPHERED && pinPK != null) {
                ISOUtils.hexString(pinPK.pk_exponent)
            } else {
                null
            }

            Log.i(TAG, "Setting pinEntryRequest state to trigger PIN entry screen")
            Log.i(TAG, "  modulus: ${modulus?.take(20)}...")
            Log.i(TAG, "  exponent: ${exponent?.take(20)}...")
            Log.i(TAG, "  Current pinEntryRequest value: ${_pinEntryRequest.value}")
            Log.i(TAG, "  Current thread: ${Thread.currentThread().name}")
            
            // Set PIN entry request immediately - we're already on main thread from the callback
            // Setting StateFlow value is thread-safe, so we can do it directly
            val pinRequest = PinEntryRequest(
                pinType = pinType,
                pan = pan,
                pinPK = pinPK,
                modulus = modulus,
                exponent = exponent
            )
            Log.i(TAG, "Created PinEntryRequest: $pinRequest")
            
            _pinEntryRequest.value = pinRequest
            Log.i(TAG, "pinEntryRequest state updated to: ${_pinEntryRequest.value}")
            Log.i(TAG, "PIN entry screen should appear now - waiting for user input")
            Log.i(TAG, "Verifying state was set: ${_pinEntryRequest.value != null}")
        } catch (e: NSDKException) {
            appendText("Failed to start PIN entry: ${e.message}")
        }
    }

    private fun appendText(message: String) {
        _operationMessages.value = _operationMessages.value + message
    }

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch {
            try {
                emvL3FlowState.terminate()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to terminate EMV flow", e)
            }
        }
    }

    companion object {
        private const val TAG = "EMVScreenViewModel"
    }
}