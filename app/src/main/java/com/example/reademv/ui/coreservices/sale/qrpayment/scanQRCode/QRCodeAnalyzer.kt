package com.example.reademv.ui.coreservices.sale.qrpayment.scanQRCode

import android.graphics.ImageFormat
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import java.nio.ByteBuffer

/**
 * @author JOTSA MIKAEL
 * This class consistently analyzes the camera image and scans for qrcode
 */
class QRCodeAnalyzer(
    private val onQrCodeScanned: (String) -> Unit //callback called when qr code is scanned
) : ImageAnalysis.Analyzer {
    //specify which kind of format we support
    private val supportedImageFormats = listOf(
        ImageFormat.YUV_420_888,
        ImageFormat.YUV_422_888,
        ImageFormat.YUV_444_888,
    )

    override fun analyze(image: ImageProxy) {

        //check format is supported
        if (image.format in supportedImageFormats) {
            val bytes = image.planes.first().buffer.toByteArray()
            //define a planarluminance source
            val source = PlanarYUVLuminanceSource(
                bytes,
                image.width,
                image.height,
                0,
                0,
                image.width,
                image.height,
                false

            )
            //create bitmap containing info about our qrcode
            val binaryBitmap =  BinaryBitmap(HybridBinarizer(source))

            //decode binaryBitmap
            try {
                val result = MultiFormatReader().apply {
                    setHints(
                        mapOf(
                            DecodeHintType.POSSIBLE_FORMATS to arrayOf(
                                BarcodeFormat.QR_CODE
                            )
                        )
                    )
                }.decode(binaryBitmap)
                onQrCodeScanned(result.text)

            }catch (e:Exception){
                //thrown whenever there is no qr code on camera
                //e.printStackTrace()
            }
            finally {
                image.close()
            }
        }
    }


    //function that converts a ByteBuffer to
    private fun ByteBuffer.toByteArray(): ByteArray {
        rewind() //make sure we start at the beginning of bytearray
        return ByteArray(remaining()).also {
            get(it)
        }
    }
}