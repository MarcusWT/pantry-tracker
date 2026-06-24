package com.example.pantry.feature.additem

import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

class BarcodeAnalyzer(
    private val onBarcodeDetected: (String) -> Unit,
) : ImageAnalysis.Analyzer {

    private val options = BarcodeScannerOptions.Builder()
        .setBarcodeFormats(
            Barcode.FORMAT_EAN_13,
            Barcode.FORMAT_EAN_8,
            Barcode.FORMAT_UPC_A,
            Barcode.FORMAT_UPC_E,
            Barcode.FORMAT_CODE_128,
        )
        .build()

    private val scanner = BarcodeScanning.getClient(options)

    private var lastDetectedBarcode: String? = null
    private var lastDetectionTimeMillis: Long = 0L

    @ExperimentalGetImage
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

        scanner.process(image)
            .addOnSuccessListener { barcodes ->
                val rawValue = barcodes.firstOrNull()?.rawValue
                if (rawValue != null) {
                    val now = System.currentTimeMillis()
                    val isSameBarcode = rawValue == lastDetectedBarcode
                    val isWithinDebounce = (now - lastDetectionTimeMillis) < DEBOUNCE_MILLIS
                    if (!isSameBarcode || !isWithinDebounce) {
                        lastDetectedBarcode = rawValue
                        lastDetectionTimeMillis = now
                        onBarcodeDetected(rawValue)
                    }
                }
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }

    private companion object {
        const val DEBOUNCE_MILLIS = 2000L
    }
}
