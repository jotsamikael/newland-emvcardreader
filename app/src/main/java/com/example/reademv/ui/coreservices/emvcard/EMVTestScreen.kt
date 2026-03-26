package com.example.reademv.ui.coreservices.emvcard

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.reademv.emvl3.Emvl3FlowState
import com.example.reademv.ui.coreservices.emvcard.ui.activity.PinEntryScreen
import com.example.reademv.ui.coreservices.emvcard.ui.ConfirmDialog
import com.example.reademv.ui.coreservices.emvcard.ui.SelectionDialog
import com.newland.nsdk.core.api.common.ErrorCode
import com.newland.nsdk.core.api.internal.emvl2.type.publickey

/**
 * Main Screen - Equivalent to MainActivity
 * Entry point for EMV transactions
 */
@Composable
fun EMVTestScreen(
    viewModel: EMVTestScreenViewModel = viewModel(),
    navController: NavController,
    onExit: () -> Unit = {}
) {
    val context = LocalContext.current
    val operationMessages by viewModel.operationMessages.collectAsState()
    val isInitialized by viewModel.isInitialized.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val pinEntryRequest by viewModel.pinEntryRequest.collectAsState()
    
    // Log when pinEntryRequest changes
    LaunchedEffect(pinEntryRequest) {
        Log.i("EMVTestScreen", "pinEntryRequest state changed: $pinEntryRequest")
        if (pinEntryRequest != null) {
            Log.i("EMVTestScreen", "PIN entry request detected! pinType=${pinEntryRequest!!.pinType}")
        }
    }

    // Use the ViewModel's EMV flow state instance
    val emvFlowState = viewModel.emvL3FlowState
    
    // Collect dialog states
    val showConfirmDialog by emvFlowState.showConfirmDialog.collectAsState()
    val showSelectionDialog by emvFlowState.showSelectionDialog.collectAsState()

    // Set up PIN entry callback - ensure it's always set
    // Use remember to track if callback was set, and LaunchedEffect to set it
    val callbackSet = remember { mutableStateOf(false) }
    
    LaunchedEffect(viewModel) {
        Log.i("EMVTestScreen", "=== LaunchedEffect: Setting up onPinRequest callback ===")
        Log.i("EMVTestScreen", "emvFlowState instance: $emvFlowState")
        Log.i("EMVTestScreen", "viewModel instance: $viewModel")
        
        emvFlowState.onPinRequest = { pinType, pan, pinPK ->
            Log.i("EMVTestScreen", "=== onPinRequest callback INVOKED ===")
            Log.i("EMVTestScreen", "  pinType: $pinType")
            Log.i("EMVTestScreen", "  pan: $pan")
            Log.i("EMVTestScreen", "  pinPK: ${if (pinPK != null) "provided" else "null"}")
            Log.i("EMVTestScreen", "  Calling viewModel.startEnterPin()...")
            try {
                viewModel.startEnterPin(pinType, pan, pinPK)
                Log.i("EMVTestScreen", "  viewModel.startEnterPin() returned")
            } catch (e: Exception) {
                Log.e("EMVTestScreen", "  ERROR in startEnterPin():", e)
            }
        }
        
        callbackSet.value = true
        Log.i("EMVTestScreen", "onPinRequest callback set successfully")
        Log.i("EMVTestScreen", "Current onPinRequest value: ${emvFlowState.onPinRequest}")
    }
    
    // Also set it in a side effect to ensure it's always current
    SideEffect {
        if (!callbackSet.value) {
            Log.w("EMVTestScreen", "Callback not set yet, setting in SideEffect")
            emvFlowState.onPinRequest = { pinType, pan, pinPK ->
                Log.i("EMVTestScreen", "SideEffect callback invoked")
                viewModel.startEnterPin(pinType, pan, pinPK)
            }
        }
    }

    // IMPORTANT: Check PIN entry FIRST - it has highest priority
    // This ensures PIN screen shows even if dialog state hasn't cleared yet
    if (pinEntryRequest != null) {
        Log.i("EMVTestScreen", "=== Showing PinEntryScreen ===")
        Log.i("EMVTestScreen", "PIN entry request detected (pinType=${pinEntryRequest!!.pinType}), showing PinEntryScreen")
        Log.i("EMVTestScreen", "  showConfirmDialog: $showConfirmDialog")
        Log.i("EMVTestScreen", "  showSelectionDialog: $showSelectionDialog")
        Log.i("EMVTestScreen", "  pan: ${pinEntryRequest!!.pan}")
        Log.i("EMVTestScreen", "  modulus: ${pinEntryRequest!!.modulus}")
        Log.i("EMVTestScreen", "  exponent: ${pinEntryRequest!!.exponent}")
        
        PinEntryScreen(
            pinType = pinEntryRequest!!.pinType,
            pan = pinEntryRequest!!.pan,
            modulus = pinEntryRequest!!.modulus,
            exponent = pinEntryRequest!!.exponent,
            onPinComplete = { pinBlock, ksn ->
                Log.i("EMVTestScreen", "onPinComplete called")
                viewModel.handlePinEntryResult(pinBlock, ksn, 0)
            },
            onPinCancel = {
                Log.i("EMVTestScreen", "onPinCancel called")
                viewModel.handlePinEntryResult(null, null, -502)
            },
            onPinError = { errorCode, message ->
                Log.e("EMVTestScreen", "onPinError called: $errorCode - $message")
                viewModel.handlePinEntryResult(null, null, errorCode)
            },
            onPinTimeout = {
                Log.w("EMVTestScreen", "onPinTimeout called")
                viewModel.handlePinEntryResult(null, null, -503)
            }
        )
        return // CRITICAL: Must return here to prevent showing other UI
    }
    
    // Handle selection dialog (after PIN entry check)
    if (showSelectionDialog != null) {
        SelectionDialog(
            state = showSelectionDialog,
            onDismiss = { showSelectionDialog?.onCancelled?.invoke() }
        )
        return
    }
    
    // Handle confirm dialog (PAN confirmation - after PIN entry check)
    if (showConfirmDialog != null) {
        Log.d("EMVTestScreen", "Showing PAN confirmation dialog")
        ConfirmDialog(
            state = showConfirmDialog,
            onDismiss = { showConfirmDialog?.onCancelled?.invoke() }
        )
        return
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp)
        ) {
            // Exit Button
            Button(
                onClick = {
                    viewModel.cancelTransaction()
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Exit")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Sale Button
            Button(
                onClick = {
                    viewModel.startSale()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = isInitialized && !isLoading
            ) {
                Text("Sale")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Load Configuration Button
            Button(
                onClick = {
                    viewModel.loadConfiguration()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Load Configuration")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Operation Messages
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    operationMessages.forEach { message ->
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}