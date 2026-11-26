package com.mrh.unisign.app

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

@SuppressLint("UseKtx")
@Composable
fun SignaturePad(
    modifier: Modifier = Modifier,
    clearRequest: Boolean,
    onClearFinished: () -> Unit,
    onReadySignature: (Bitmap) -> Unit,
) {

    var paths = remember { mutableStateListOf<List<Offset>>() }
    var currentPath by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val strokeSize = 5.dp

    LaunchedEffect(clearRequest) {
        if (clearRequest) {
            paths.clear()
            currentPath = emptyList()
            onClearFinished()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(color = Color.White)
            .border(color = Color.Gray, width = 2.dp, shape = RoundedCornerShape(16.dp))
            .onSizeChanged { canvasSize = it }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        currentPath = listOf(offset)
                    },
                    onDrag = { change, _ ->
                        currentPath = currentPath + change.position
                    },
                    onDragEnd = {
                        paths.add(currentPath)
                        currentPath = emptyList()

                        val bitmap = Bitmap.createBitmap(
                            canvasSize.width,
                            canvasSize.height,
                            Bitmap.Config.ARGB_8888
                        )
                        val canvas = android.graphics.Canvas(bitmap)
                        canvas.drawColor(android.graphics.Color.WHITE)
                        val paint = Paint().apply {
                            color = android.graphics.Color.BLACK
                            style = Paint.Style.STROKE
                            isAntiAlias = true
                            strokeWidth = strokeSize.toPx()
                            strokeCap = Paint.Cap.ROUND
                        }

                        for (path in paths) {
                            if (path.isNotEmpty()) {
                                val androidPath = android.graphics.Path()
                                androidPath.moveTo(path.first().x, path.first().y)
                                for (i in 1 until path.size) {
                                    val p1 = path[i - 1]
                                    val p2 = path[i]
                                    val midX = (p1.x + p2.x) / 2
                                    val midY = (p1.y + p2.y) / 2
                                    androidPath.quadTo(p1.x, p1.y, midX, midY)
                                }
                                canvas.drawPath(androidPath, paint)
                            }
                        }
                        onReadySignature(bitmap)
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            for (path in paths)
                drawPathFromOffsets(path, strokeSize)

            drawPathFromOffsets(currentPath, strokeSize)
        }
    }

}

fun DrawScope.drawPathFromOffsets(offsets: List<Offset>, strokeSize: Dp) {
    if (offsets.isNotEmpty()) {
        val path = Path().apply {
            moveTo(offsets.first().x, offsets.first().y)
            for (i in 1 until offsets.size) {
                val p1 = offsets[i - 1]
                val p2 = offsets[i]
                val midX = (p1.x + p2.x) / 2
                val midY = (p1.y + p2.y) / 2
                quadraticTo(p1.x, p1.y, midX, midY)
            }
        }
        drawPath(
            path = path,
            color = Color.Black,
            style = Stroke(width = strokeSize.toPx(), cap = StrokeCap.Round)
        )
    }
}