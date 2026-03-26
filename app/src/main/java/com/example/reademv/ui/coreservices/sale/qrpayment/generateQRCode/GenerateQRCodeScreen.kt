package com.example.reademv.ui.coreservices.sale.qrpayment.generateQRCode

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.reademv.ui.components.VspacerComponent
import com.example.reademv.ui.components.generalComponents.PageHeading
import com.example.reademv.ui.theme.primaryLight
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

@Composable
fun GenerateQRCodeScreen(viewModel: GenerateQRCodeViewModel, navController: NavController) {

    fun getQrCodeBitmap(qrcodeContent: String): ImageBitmap {
        val size = 512
        val hints = hashMapOf<EncodeHintType, Int>().also {
            it[EncodeHintType.MARGIN] = 1
        }// Make the QR Code buffer border narrower
        val bits = QRCodeWriter().encode(qrcodeContent, BarcodeFormat.QR_CODE, size, size, hints)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565).also {
            for (x in 0 until size) {
                for (y in 0 until size) {
                    it.setPixel(
                        x,
                        y,
                        if (bits[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                    )
                }
            }
        }
        return bitmap.asImageBitmap()
    }

    Column(
        modifier = Modifier
            .padding(32.dp)
            .fillMaxWidth()
            .fillMaxHeight(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        VspacerComponent(32)
        PageHeading("Scan the below QR Code")
        VspacerComponent(32)

        val merchantId = "MERCH1001"
        val merchantName = "JOTSA MIKAEL"
        val currencyCode = "840"
        val amount: String? = null // Null for static QR, include for dynamic QR


        val qrCodeData = buildString {
            append("00:02:01|") // EMVCo version
            append("01:$merchantId|") // Merchant ID
            append("02:$merchantName|") // Merchant Name
            append("03:$currencyCode|") // Currency Code
            amount?.let { append("04:$it|") } // Amount (dynamic QR)
        }
        Image(bitmap = getQrCodeBitmap(qrCodeData), contentDescription = "payment data", modifier = Modifier.border(2.dp,
            primaryLight, shape = RoundedCornerShape(10.dp)
        ))

    }
}