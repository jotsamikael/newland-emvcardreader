package com.example.reademv.ui.coreservices.sale.qrpayment.scanQRCode

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ScanQRCodeViewModel @Inject constructor(): ViewModel() {
    var textResult = mutableStateOf("")

    fun updateTextResult(result: String) {
        textResult.value = result
    }
}