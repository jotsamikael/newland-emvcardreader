package com.example.reademv.emvl3

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.newland.nsdk.core.api.common.ModuleType
import com.newland.nsdk.core.api.common.exception.NSDKException
import com.newland.nsdk.core.api.internal.NSDKModuleManager
import com.newland.nsdk.core.api.internal.devicemanager.DeviceInfo
import com.newland.nsdk.core.api.internal.devicemanager.DeviceManager
import com.newland.nsdk.core.api.internal.emvl2.type.publickey
import com.newland.nsdk.core.internal.NSDKModuleManagerImpl
import com.newland.sdk.emvl3.api.common.EmvL3Const
import com.newland.sdk.emvl3.api.common.ErrorCode
import com.newland.sdk.emvl3.api.common.listener.Candidate
import com.newland.sdk.emvl3.api.common.util.BytesUtils
import com.newland.sdk.emvl3.api.internal.EmvL3
import com.newland.sdk.emvl3.api.internal.listener.CompleteTransactionListener
import com.newland.sdk.emvl3.api.internal.listener.PerfromTransactionListener
import com.newland.sdk.emvl3.internal.transaction.EmvL3Impl
import com.nlutils.util.LoggerUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * EMV L3 Flow State Holder for Compose
 * Manages EMV transaction flow and provides state for UI
 */
class Emvl3FlowState(
    private val context: Context,
    private val coroutineScope: CoroutineScope
) {
    private val emvL3Module: EmvL3 by lazy { EmvL3Impl() }

    // UI State
    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage: StateFlow<String?> = _uiMessage.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Dialog State
    private val _showSelectionDialog = MutableStateFlow<SelectionDialogState?>(null)
    val showSelectionDialog: StateFlow<SelectionDialogState?> = _showSelectionDialog.asStateFlow()

    private val _showConfirmDialog = MutableStateFlow<ConfirmDialogState?>(null)
    val showConfirmDialog: StateFlow<ConfirmDialogState?> = _showConfirmDialog.asStateFlow()

    // Transaction State
    private val _transactionState = MutableStateFlow<TransactionState>(TransactionState.Idle)
    val transactionState: StateFlow<TransactionState> = _transactionState.asStateFlow()

    // Callbacks
    var onPinRequest: ((Int, String, publickey?) -> Unit)? = null
    var onTransactionComplete: ((TransactionResult) -> Unit)? = null

    /**
     * Selection Dialog State
     */
    data class SelectionDialogState(
        val title: String,
        val items: List<String>,
        val onSelected: (Int) -> Unit,
        val onCancelled: () -> Unit
    )

    /**
     * Confirm Dialog State
     */
    data class ConfirmDialogState(
        val title: String,
        val message: String,
        val onConfirmed: () -> Unit,
        val onCancelled: () -> Unit
    )

    /**
     * Transaction State
     */
    sealed class TransactionState {
        object Idle : TransactionState()
        object Processing : TransactionState()
        data class Approved(val isOnline: Boolean) : TransactionState()
        data class Declined(val isOnline: Boolean) : TransactionState()
        data class Error(val errorCode: Int, val message: String) : TransactionState()
        object Cancelled : TransactionState()
    }

    /**
     * Transaction Result
     */
    data class TransactionResult(
        val result: Int,
        val errorCode: Int,
        val kernelData: ByteArray? = null,
        val isOnline: Boolean = false
    )

    /**
     * Initialize EMV L3 module
     * Note: Must run on main thread to match Java implementation behavior
     */
    suspend fun initialize(): Result<Unit> = withContext(Dispatchers.Main) {
        try {
            Log.d(TAG, "Initialise() called on thread: ${Thread.currentThread().name}")

            // Set EMV L3 debug mode BEFORE initialization (as per Newland's recommendation)
            emvL3Module.setDebugMode(3)
            Log.i(TAG, "EMV L3 debug mode set to 3")

            // Configure the EMV L3 module
            val config = ByteArray(10)
            // Disable domestic options
            emvL3Module.configUnSet(config, EmvL3Const.CONFIG.L3_CFG_SUPPORT_SM)
            emvL3Module.configUnSet(config, EmvL3Const.CONFIG.L3_CFG_SUPPORT_EC)

            val retval = emvL3Module.init(
                context.filesDir.absolutePath + File.separator + "emv" + File.separator,
                config
            )
            Log.i(TAG, "m_EmvL3Module.init() returned $retval")
            if (retval < 0) {
                Log.e(TAG, "WARNING: m_EmvL3Module.init() returned negative value: $retval (initialization may have failed)")
            } else {
                Log.i(TAG, "m_EmvL3Module.init() succeeded (returned $retval)")
            }
            // Note: setDebugMode(3) was moved above, before init()

            // Set config for RF APDU support
            emvL3Module.setConfig(EmvL3Const.CONFIG.L3_CFG_SUPPORT_GET_RFAPDU, 0x01)
            val cfgval = emvL3Module.getConfig(EmvL3Const.CONFIG.L3_CFG_SUPPORT_GET_RFAPDU)
            if (!cfgval) {
                Log.d(TAG, "m_EmvL3Module.setConfig - getConfig() false")
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize EMV L3", e)
            Result.failure(e)
        }
    }

    /**
     * Response to EMV event
     */
    fun responseEvent(eventResult: Int, data: ByteArray?) {
        emvL3Module.responseEvent(eventResult, data)
    }

    /**
     * Start transaction
     */
    fun start() {
        Log.d(TAG, "Perform Transaction")
        
        _transactionState.value = TransactionState.Processing
        
        val moduleManager = NSDKModuleManagerImpl.getInstance()
        val deviceManager = moduleManager.getModule(ModuleType.DEVICE_MANAGER) as DeviceManager
        val deviceInfo = deviceManager.deviceInfo
        
        val isSupportICCard = deviceInfo.isSupportICCard
        val isSupportMagCard = deviceInfo.isSupportMagCard
        val isSupportQuickPass = deviceInfo.isSupportQuickPass
        
        var cardInterface = 0
        if (isSupportICCard) {
            cardInterface = cardInterface or EmvL3Const.CardInterface.CONTACT
        }
        if (isSupportMagCard) {
            cardInterface = cardInterface or EmvL3Const.CardInterface.MAGSTRIPE
        }
        if (isSupportQuickPass) {
            cardInterface = cardInterface or EmvL3Const.CardInterface.CONTACTLESS
        }
        
        val finalCardInterface = cardInterface
        Thread {
            try {
                // Build transaction data
                val txnData = EmvL3ConfigurationState.hexStringToByteArray(
                    "9F02060000000002009C01009A032110049F21031201015F2A0208261F812903C080001F813903FF0000"
                )
                LoggerUtils.d("m_PerfromTransactionListener=$m_PerfromTransactionListener")
                Log.i(TAG, "=== About to call performTransaction() ===")
                Log.i(TAG, "  cardInterface: $finalCardInterface")
                Log.i(TAG, "  timeout: 60 seconds")
                Log.i(TAG, "  txnData length: ${txnData.size} bytes")
                Log.i(TAG, "  listener: $m_PerfromTransactionListener")
                emvL3Module.performTransaction(finalCardInterface, 60, txnData, m_PerfromTransactionListener)
                Log.i(TAG, "performTransaction() call returned (transaction continues asynchronously)")
                Log.i(TAG, "Expected callbacks: uiEvent(), getPIN(), transResult(), etc.")
            } catch (e: Exception) {
                Log.d(TAG, "Perform Transaction exist")
                e.printStackTrace()
            }
        }.start()
    }

    /**
     * Terminate transaction
     */
    suspend fun terminate(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Terminate() called")
            emvL3Module.terminateTransaction()
            _transactionState.value = TransactionState.Idle
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get kernel data
     */
    private fun getKernelData(failure: Boolean) {
        Log.d(TAG, "GetKernelData() called")

        val tagList = arrayListOf<Int>().apply {
            add(EmvTag.TAG_9F37_TM_UNPNUM)
            add(EmvTag.TAG_9F36_IC_ATC)
            add(EmvTag.TAG_95_TM_TVR)
            add(EmvTag.TAG_9A_TM_TRANSDATE)
            add(EmvTag.TAG_9C_TM_TRANSTYPE)
            add(EmvTag.TAG_9F02_TM_AUTHAMNTN)
            add(EmvTag.TAG_9F03_TM_OTHERAMNTN)
            add(EmvTag.TAG_5F2A_TM_CURCODE)
            add(EmvTag.TAG_82_IC_AIP)
            add(EmvTag.TAG_9F1A_TM_CNTRYCODE)
            add(EmvTag.TAG_9F33_TM_CAP)
            add(EmvTag.TAG_9F34_TM_CVMRESULT)
            add(EmvTag.TAG_9F35_TM_TERMTYPE)
            add(EmvTag.TAG_9F1E_TM_IFDSN)
            add(EmvTag.TAG_84_IC_DFNAME)
            add(EmvTag.TAG_9F09_TM_APPVERNO)
            add(EmvTag.TAG_9F41_TM_TRSEQCNTR)

            if (!failure) {
                add(EmvTag.TAG_9F27_IC_CID)
                add(EmvTag.TAG_9F26_IC_AC)
                add(EmvTag.TAG_9F10_IC_ISSAPPDATA)
            }
        }

        val tagListData = if (!failure) {
            emvL3Module.getListData(tagList, true)
        } else {
            ByteArray(256)
        }

        Log.d(TAG, EmvL3ConfigurationState.byteArrayToHexString(tagListData))
    }

    /**
     * Go online for authorization
     */
    private fun goOnline() {
        Log.d(TAG, "GoOnline() called")

        // Add host response data (tags 8A, 91, scripts 71 & 72)
        val hostData = EmvL3ConfigurationState.hexStringToByteArray("8A023030")
        emvL3Module.completeTransaction(true, hostData, m_CompleteTransactionListener)
    }

    /**
     * Process UI event
     */
    private fun processUIEvent(uiEvent: Int, uiEventData: ByteArray?) {
        Log.d(TAG, "ProcessUIEvent() called with event: $uiEvent, data: ${uiEventData?.contentToString()}")

        when (uiEvent) {
            EmvL3Const.UIEvent.UI_PRESENT_CARD -> {
                val cardEvent = uiEventData?.get(0)?.toInt()?.and(0xFF)
                Log.d(TAG, "UI_PRESENT_CARD event, cardEvent: $cardEvent, UI_KEYIN: ${EmvL3Const.UICard.UI_KEYIN}")
                when (cardEvent) {
                    EmvL3Const.UICard.UI_PRESENTCARD_AGAIN -> {
                        showMessage("PRESENT CARD AGAIN")
                    }
                    EmvL3Const.UICard.UI_FALLBACK_CT -> {
                        showMessage("CONTACT FALLBACK")
                    }
                    EmvL3Const.UICard.UI_FALLBACK_CLSS -> {
                        showMessage("CONTACTLESS FALLBACK")
                    }
                    EmvL3Const.UICard.UI_USE_CHIP -> {
                        showMessage("PLS USE CHIP")
                    }
                    EmvL3Const.UICard.UI_KEYIN -> {
                        // Key-in card, don't show message
                        Log.d(TAG, "UI_KEYIN detected, skipping message")
                    }
                    else -> {
                        // Default case: show card presentation message
                        Log.d(TAG, "Showing default card presentation message")
                        showMessage("TAP/INSERT/SWIP")
                    }
                }
            }
            EmvL3Const.UIEvent.UI_SEE_PHONE -> {
                showMessage("PLS SEE PHONE FOR INSTRUCTION")
            }
            EmvL3Const.UIEvent.UI_CHIP_ERR_RETRY -> {
                showMessage("CHIP ERR ,PLS RETRY")
            }
            EmvL3Const.UIEvent.UI_PROCESSING -> {
                Log.i(TAG, "UI_PROCESSING event received - showing Processing message")
                showMessage("Processing...")
                Log.i(TAG, "UI_PROCESSING handled, waiting for next callback (getPIN, transResult, etc.)")
            }
            EmvL3Const.UIEvent.UI_PIN_STATUS -> {
                Log.d(TAG, "UI_PIN_STATUS event received")
                showMessage("PIN STATUS")
            }
        }
    }

    /**
     * Select candidate
     */
    private fun selectCandidate(candidates: ArrayList<Candidate>) {
        Log.d(TAG, "selectCandidate: ${candidates.size}")

        val items = candidates.map { candidate ->
            var name: String
            var n = 1
            var issuerCodeTableIndex = candidate.issuerCodeTableIndex

            if (issuerCodeTableIndex > 8) {
                n -= 1
                issuerCodeTableIndex = (issuerCodeTableIndex - 8).toByte()
                candidate.setIssuerCodeTableIndex(issuerCodeTableIndex)
            }

            name = when {
                candidate.preferName[0] != 0x00.toByte() -> String(candidate.preferName)
                candidate.label[0] != 0x00.toByte() -> String(candidate.label)
                else -> BytesUtils.bytesToHex(candidate.aid)
            }

            name
        }

        showSelectionDialog("Select Candidates", items)
    }

    /**
     * Show message
     */
    private fun showMessage(message: String) {
        Log.d(TAG, "showMessage called with: $message")
        _uiMessage.value = message
        Log.d(TAG, "uiMessage state updated to: ${_uiMessage.value}")
    }

    /**
     * Show toast
     */
    private fun showToast(message: String) {
        _toastMessage.value = message
    }

    /**
     * Show selection dialog
     */
    private fun showSelectionDialog(title: String, items: List<String>) {
        _showSelectionDialog.value = SelectionDialogState(
            title = title,
            items = items,
            onSelected = { index ->
                _showSelectionDialog.value = null
                emvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, byteArrayOf(index.toByte()))
            },
            onCancelled = {
                _showSelectionDialog.value = null
                emvL3Module.responseEvent(ErrorCode.L3_ERR_CANCEL, byteArrayOf(0))
            }
        )
    }

    /**
     * Show confirm dialog
     */
    private fun showConfirmDialog(title: String, message: String) {
        _showConfirmDialog.value = ConfirmDialogState(
            title = title,
            message = message,
            onConfirmed = {
                _showConfirmDialog.value = null
                emvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null)
            },
            onCancelled = {
                _showConfirmDialog.value = null
                emvL3Module.responseEvent(ErrorCode.L3_ERR_CANCEL, null)
            }
        )
    }

    /**
     * End transaction
     */
    private fun endTransaction() {
        showMessage("transaction end")
        // After calling this interface, all transaction data will be cleared.
        // Please make sure that you have already got all transaction data you need
        coroutineScope.launch {
            emvL3Module.terminateTransaction()
        }
    }

    // Perform Transaction Listener
    private val m_PerfromTransactionListener = object : PerfromTransactionListener {
        override fun uiEvent(i: Int, bytes: ByteArray?) {
            Log.i(TAG, "=== uiEvent callback START ===")
            Log.i(TAG, "uiEvent callback invoked on thread: ${Thread.currentThread().name}")
            Log.i(TAG, "Event code: $i")
            Log.i(TAG, "Event data: ${bytes?.contentToString()}")
            
            // Log known event codes for debugging
            when (i) {
                EmvL3Const.UIEvent.UI_PRESENT_CARD -> Log.i(TAG, "Event is UI_PRESENT_CARD")
                EmvL3Const.UIEvent.UI_SEE_PHONE -> Log.i(TAG, "Event is UI_SEE_PHONE")
                EmvL3Const.UIEvent.UI_CHIP_ERR_RETRY -> Log.i(TAG, "Event is UI_CHIP_ERR_RETRY")
                EmvL3Const.UIEvent.UI_PROCESSING -> {
                    Log.i(TAG, "Event is UI_PROCESSING - This is a critical event!")
                    Log.i(TAG, "After responding to UI_PROCESSING, SDK should call getPIN() or transResult()")
                }
                EmvL3Const.UIEvent.UI_PIN_STATUS -> Log.i(TAG, "Event is UI_PIN_STATUS")
                else -> Log.i(TAG, "Event is UNKNOWN: $i")
            }
            
            try {
                processUIEvent(i, bytes)
                // Note: responseEvent must be called synchronously from this callback
                Log.i(TAG, "About to call responseEvent(ErrorCode.L3_ERR_SUCC, null)")
                emvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null)
                Log.i(TAG, "responseEvent() called successfully")
                
                if (i == EmvL3Const.UIEvent.UI_PROCESSING) {
                    Log.i(TAG, "UI_PROCESSING response sent. Next expected callbacks:")
                    Log.i(TAG, "  1. getPIN() - if card requires PIN")
                    Log.i(TAG, "  2. transResult() - if transaction completes")
                    Log.i(TAG, "  3. Another uiEvent() - if more UI interaction needed")
                }
            } catch (e: Exception) {
                Log.e(TAG, "ERROR in uiEvent callback!", e)
                throw e
            }
            Log.i(TAG, "=== uiEvent callback END ===")
        }

        override fun transResult(result: Int, errcode: Int) {
            Log.i(TAG, "=== PerfromTransactionListener::transResult() CALLED ===")
            Log.i(TAG, "  result: $result")
            Log.i(TAG, "  Expected values: L3_TXN_APPROVED=${EmvL3Const.TransResult.L3_TXN_APPROVED}, L3_TXN_DECLINE=${EmvL3Const.TransResult.L3_TXN_DECLINE}, L3_TXN_ONLINE=${EmvL3Const.TransResult.L3_TXN_ONLINE}")
            Log.i(TAG, "  errcode: $errcode")
            Log.i(TAG, "  error message: ${emvL3Module.errorMessage(errcode)}")
            Log.i(TAG, "  Thread: ${Thread.currentThread().name}")

            when (result) {
                EmvL3Const.TransResult.L3_TXN_APPROVED -> {
                    getKernelData(false)
                    showToast("approve offline")
                    _transactionState.value = TransactionState.Approved(isOnline = false)
                    endTransaction()
                    onTransactionComplete?.invoke(
                        TransactionResult(result, errcode, null, false)
                    )
                }
                EmvL3Const.TransResult.L3_TXN_DECLINE -> {
                    showToast("declined offline")
                    getKernelData(false)
                    _transactionState.value = TransactionState.Declined(isOnline = false)
                    endTransaction()
                    onTransactionComplete?.invoke(
                        TransactionResult(result, errcode, null, false)
                    )
                }
                EmvL3Const.TransResult.L3_TXN_ONLINE -> {
                    getKernelData(false)
                    goOnline()
                }
                else -> {
                    when {
                        result == EmvL3Const.TransResult.L3_TXN_TRY_ANOTHER -> {
                            showMessage("Try Another Interface")
                        }
                        errcode == ErrorCode.L3_ERR_TIMEOUT -> {
                            showMessage("User Timeout")
                        }
                        errcode == ErrorCode.L3_ERR_CANCEL || errcode == ErrorCode.EMV_ERR_CANCEL -> {
                            showMessage("Transaction Cancelled")
                            _transactionState.value = TransactionState.Cancelled
                        }
                        else -> {
                            showMessage("Transaction Aborted")
                        }
                    }
                    getKernelData(true)
                    showToast("transaction terminate")
                    _transactionState.value = TransactionState.Error(errcode, emvL3Module.errorMessage(errcode))
                    endTransaction()
                    onTransactionComplete?.invoke(
                        TransactionResult(result, errcode, null, false)
                    )
                }
            }
        }

        override fun getApduData(i: Int, bytes: ByteArray?, i1: Int, bytes1: ByteArray?, i2: Int) {
            Log.d(TAG, "PerfromTransactionListener::getApduData(): $i, $i1, $i2")
            emvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null)
        }

        override fun getPIN(pinType: Int, pinTryCnt: Int, pinPK: publickey?) {
            Log.i(TAG, "=== PerfromTransactionListener::getPIN() CALLED ===")
            Log.i(TAG, "  pinType: $pinType (PIN_ONLINE_PLAINTEXT=${EmvL3Const.PINType.PIN_OFFLINE}, PIN_OFFLINE_ENCIPHERED=${EmvL3Const.PINType.PIN_OFFLINE_ENCIPHERED})")
            Log.i(TAG, "  pinTryCnt: $pinTryCnt")
            Log.i(TAG, "  pinPK: ${if (pinPK != null) "provided" else "null"}")
            Log.i(TAG, "  Thread: ${Thread.currentThread().name}")
            
            val pan = emvL3Module.getData(EmvL3Const.L3_DATA.PAN)
            Log.i(TAG, "  PAN retrieved: ${String(pan)}")

            if (pinType == EmvL3Const.PINType.PIN_OFFLINE_ENCIPHERED && pinPK == null) {
                Log.e(TAG, "ERROR: PIN_OFFLINE_ENCIPHERED requested but pinPK is null")
                showMessage("OfflinePin Without publickey")
                emvL3Module.responseEvent(ErrorCode.L3_ERR_CANCEL, null)
                return
            }

            Log.i(TAG, "  Invoking onPinRequest callback (onPinRequest is ${if (onPinRequest != null) "set" else "NULL"})")
            Log.i(TAG, "  onPinRequest callback reference (before main thread): $onPinRequest")
            if (onPinRequest == null) {
                Log.e(TAG, "ERROR: onPinRequest callback is NULL! PIN entry will not be triggered.")
                Log.e(TAG, "This will cause the transaction to hang waiting for PIN response.")
            } else {
                // Post to main thread using coroutine scope to ensure UI state updates work correctly
                // getPIN() is called from background thread, but UI state updates must be on main thread
                coroutineScope.launch(Dispatchers.Main) {
                    Log.i(TAG, "  Executing onPinRequest callback on main thread")
                    Log.i(TAG, "  onPinRequest callback reference: $onPinRequest")
                    if (onPinRequest == null) {
                        Log.e(TAG, "  ERROR: onPinRequest is NULL on main thread!")
                    } else {
                        try {
                            Log.i(TAG, "  About to invoke onPinRequest callback")
                            onPinRequest?.invoke(pinType, String(pan), pinPK)
                            Log.i(TAG, "  onPinRequest callback executed successfully")
                        } catch (e: Exception) {
                            Log.e(TAG, "  ERROR executing onPinRequest callback!", e)
                            e.printStackTrace()
                        }
                    }
                }
            }
            Log.i(TAG, "=== getPIN() callback completed ===")
        }

        override fun selectCandidateList(arrayList: ArrayList<Candidate>) {
            Log.d(TAG, "PerfromTransactionListener::selectCandidateList")
            selectCandidate(arrayList)
        }

        override fun selectAccount() {
            Log.d(TAG, "PerfromTransactionListener::selectAccount()")
            val items = listOf("Default", "Savings", "Cheque/debit", "Credit")
            showSelectionDialog("Select Account", items)
        }

        override fun selectLanguage(languageNo: ByteArray?) {
            Log.d(TAG, "PerfromTransactionListener::selectLanguage()")
            if (languageNo == null) {
                emvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null)
                return
            }

            val items = listOf("Chinese", "English")
            showSelectionDialog("Select Language", items)
        }

        override fun checkCredentials(type: Byte, number: ByteArray?) {
            LoggerUtils.e("checkCredentials:")
            val credentials = when (type) {
                0.toByte() -> "ID CARD: ${BytesUtils.bytesToBinaryString(number)}"
                1.toByte() -> "OFFICER: ${BytesUtils.bytesToBinaryString(number)}"
                2.toByte() -> "PASSPORT: ${BytesUtils.bytesToBinaryString(number)}"
                3.toByte() -> "ENTRY CARD: ${BytesUtils.bytesToBinaryString(number)}"
                4.toByte() -> "TEMP IDCARD: ${BytesUtils.bytesToBinaryString(number)}"
                else -> "OTHER: ${BytesUtils.bytesToBinaryString(number)}"
            }
            showConfirmDialog("CheckCredenTials", credentials)
        }

        override fun dek_det(i: Int, bytes: ByteArray?) {
            Log.d(TAG, "PerfromTransactionListener::dek_det()")
            emvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null)
        }

        override fun onFinalSelect(i: Int, bytes: ByteArray?) {
            Log.d(TAG, "PerfromTransactionListener::onFinalSelect()")
            emvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null)
        }

        override fun getManualData() {
            Log.d(TAG, "PerfromTransactionListener::getManualData()")
            emvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null)
        }

        override fun confirmPAN(s: String) {
            Log.i(TAG, "=== PerfromTransactionListener::confirmPAN() CALLED ===")
            Log.i(TAG, "  PAN: $s")
            Log.i(TAG, "  Showing PAN confirmation dialog")
            Log.i(TAG, "  After user confirms, transaction will proceed to PIN entry")
            showConfirmDialog("CardNumberConFirm", s)
        }

        override fun selectTrack(trackFormat: ByteArray?, trackStatus: ByteArray?) {
            LoggerUtils.d("Track Format: ${BytesUtils.bytesToHex(trackFormat)}")
            LoggerUtils.d("Track Status: ${BytesUtils.bytesToHex(trackStatus)}")
            emvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null)
        }

        override fun checkExceptionList(pan: String?, panSn: Int) {
            emvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null)
        }
    }

    // Complete Transaction Listener
    private val m_CompleteTransactionListener = object : CompleteTransactionListener {
        override fun voiceReferrals() {
            Log.d(TAG, "CompleteTransactionListener::voiceReferrals()")
            emvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null)
        }

        override fun getApduData(i: Int, bytes: ByteArray?, i1: Int, bytes1: ByteArray?, i2: Int) {
            Log.d(TAG, "CompleteTransactionListener::getApduData(): $i, $i1, $i2")
            emvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null)
        }

        override fun transResult(result: Int, errcode: Int) {
            Log.d(TAG, "CompleteTransactionListener::transResult(): $result, $errcode")
            Log.d(TAG, emvL3Module.errorMessage(errcode))

            when (result) {
                EmvL3Const.TransResult.L3_TXN_APPROVED -> {
                    getKernelData(false)
                    showToast("approve online")
                    _transactionState.value = TransactionState.Approved(isOnline = true)
                    endTransaction()
                    onTransactionComplete?.invoke(
                        TransactionResult(result, errcode, null, true)
                    )
                }
                EmvL3Const.TransResult.L3_TXN_DECLINE -> {
                    getKernelData(false)
                    showToast("decline online")
                    _transactionState.value = TransactionState.Declined(isOnline = true)
                    endTransaction()
                    onTransactionComplete?.invoke(
                        TransactionResult(result, errcode, null, true)
                    )
                }
                else -> {
                    getKernelData(true)
                    when {
                        result == EmvL3Const.TransResult.L3_TXN_TRY_ANOTHER -> {
                            showMessage("Try Another Interface")
                        }
                        errcode == ErrorCode.L3_ERR_TIMEOUT -> {
                            showMessage("User Timeout")
                        }
                        errcode == ErrorCode.L3_ERR_CANCEL || errcode == ErrorCode.EMV_ERR_CANCEL -> {
                            showMessage("Transaction Cancelled")
                            _transactionState.value = TransactionState.Cancelled
                        }
                        else -> {
                            showMessage("Transaction Aborted")
                        }
                    }
                    showToast("Transaction terminate")
                    _transactionState.value = TransactionState.Error(errcode, emvL3Module.errorMessage(errcode))
                    endTransaction()
                    onTransactionComplete?.invoke(
                        TransactionResult(result, errcode, null, true)
                    )
                }
            }
        }

        override fun uiEvent(i: Int, bytes: ByteArray?) {
            Log.d(TAG, "CompleteTransactionListener::uiEvent(): $i")
            processUIEvent(i, bytes)
            emvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null)
        }
    }

    companion object {
        private const val TAG = "Emvl3Flow"
    }
}