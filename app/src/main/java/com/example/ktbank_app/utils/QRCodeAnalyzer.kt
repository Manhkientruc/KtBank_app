package com.example.ktbank_app.utils

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

class QRCodeAnalyzer(
    private val onQRCodeDetected: (String) -> Unit
) : ImageAnalysis.Analyzer {

    private val scanner = BarcodeScanning.getClient()

    override fun analyze(imageProxy: ImageProxy) {

        val mediaImage = imageProxy.image ?: run {
            imageProxy.close()
            return
        }

        val image =
            InputImage.fromMediaImage(
                mediaImage,
                imageProxy.imageInfo.rotationDegrees
            )

        scanner.process(image)
            .addOnSuccessListener { barcodes ->

                for (barcode in barcodes) {

                    if (barcode.format == Barcode.FORMAT_QR_CODE) {

                        barcode.rawValue?.let {

                            onQRCodeDetected(it)

                        }

                    }

                }

            }
            .addOnCompleteListener {

                imageProxy.close()

            }
    }
}