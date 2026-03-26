package com.example.reademv.ui.coreservices.sale.qrpayment.scanQRCode

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.example.reademv.R
import com.example.reademv.ui.components.VspacerComponent
import com.example.reademv.ui.components.generalComponents.GifImage
import com.example.reademv.ui.components.generalComponents.RectagularButton
import com.example.reademv.ui.theme.primaryLight
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions


/**
 * @author JOTSA MIKAEL
 * This screen contains camera preview to scan qrcode
 */
@Composable
fun ScanQRCodeScreen(viewModel: ScanQRCodeViewModel, navController: NavController) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // ActivityResultLauncher for barcode scanning
    val QrCodeLauncher = rememberLauncherForActivityResult(contract = ScanContract()) { result ->
        if (result.contents == null) {
            Toast.makeText(context, "Cancelled", Toast.LENGTH_LONG).show()
        } else {
            viewModel.updateTextResult(result.contents)
        }
    }

    // ActivityResultLauncher for permission request
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showCamera(QrCodeLauncher)
        } else {
            Toast.makeText(context, "Camera permission required", Toast.LENGTH_LONG).show()
        }
    }

    // UI
    Column(modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally,
        ) {
        VspacerComponent(32)

        if (viewModel.textResult.value == "") {
            //show scan qr code gif
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.background(primaryLight, RoundedCornerShape(10.dp))
            ) {
                GifImage(modifier = Modifier
                    .size(300.dp) // Set the size of the image

                    .clip(RectangleShape), // Clip the image to a circle
                R.drawable.beginscanqroptimized)
            }

        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.background(primaryLight, RoundedCornerShape(10.dp)).padding(24.dp)
            ) {
                Text(
                    text = viewModel.textResult.value,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp)
                )
            }


        }

        VspacerComponent(32)

        RectagularButton(150,50,"Start Scan",primaryLight,
            Icons.Rounded.QrCodeScanner
        ) {
                checkCameraPermission(context, requestPermissionLauncher, QrCodeLauncher)
        }
    }
}

private fun checkCameraPermission(
    context: Context,
    requestPermissionLauncher: ActivityResultLauncher<String>,
    qrCodeLauncher: ActivityResultLauncher<ScanOptions>
) {
    when {
        ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED -> {
            showCamera(qrCodeLauncher)
        }

        ActivityCompat.shouldShowRequestPermissionRationale(
            context as Activity,
            android.Manifest.permission.CAMERA
        ) -> {
            Toast.makeText(context, "Camera permission required", Toast.LENGTH_LONG).show()
        }

        else -> {
            requestPermissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }
}

private fun showCamera(qrCodeLauncher: ActivityResultLauncher<ScanOptions>) {
    val options = ScanOptions().apply {
        setDesiredBarcodeFormats(ScanOptions.QR_CODE)
        setPrompt("Scan a QR code")
        setCameraId(0) // 0 for back camera, 1 for front camera
        setBeepEnabled(false)
        setOrientationLocked(true) // Lock the orientation to portrait mode

    }
    qrCodeLauncher.launch(options)
}