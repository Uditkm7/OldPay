package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

data class QrMatrix(
    val size: Int,
    val bits: BooleanArray
) {
    fun get(x: Int, y: Int): Boolean = bits[y * size + x]
}

fun encodeQrMatrix(content: String, targetSize: Int = 256): QrMatrix? {
    if (content.isBlank()) return null
    return runCatching {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to 1
        )
        val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 0, 0, hints)
        val width = bitMatrix.width
        val height = bitMatrix.height
        val size = minOf(width, height)
        val bits = BooleanArray(size * size)
        for (y in 0 until size) {
            for (x in 0 until size) {
                bits[y * size + x] = bitMatrix[x, y]
            }
        }
        QrMatrix(size, bits)
    }.getOrNull()
}

@Composable
fun UpiQrCodeView(
    upiUri: String,
    modifier: Modifier = Modifier,
    qrSize: Dp = 216.dp,
    moduleColor: Color = Color(0xFF0F172A)
) {
    val matrix = remember(upiUri) { encodeQrMatrix(upiUri) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(14.dp)
    ) {
        if (matrix != null) {
            Canvas(modifier = Modifier.size(qrSize)) {
                val cellSize = size.width / matrix.size.toFloat()
                for (y in 0 until matrix.size) {
                    for (x in 0 until matrix.size) {
                        if (matrix.get(x, y)) {
                            drawRect(
                                color = moduleColor,
                                topLeft = Offset(x * cellSize, y * cellSize),
                                size = Size(cellSize + 0.5f, cellSize + 0.5f)
                            )
                        }
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .size(qrSize)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    }
}
