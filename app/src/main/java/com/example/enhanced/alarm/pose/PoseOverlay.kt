package com.example.enhanced.alarm.pose

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap

private const val MIN_VISIBILITY = 0.5f

@Composable
fun PoseOverlay(
    pose: PoseResult?,
    mirrored: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        if (pose == null || pose.frameWidth == 0 || pose.frameHeight == 0) return@Canvas

        val scale = minOf(size.width / pose.frameWidth, size.height / pose.frameHeight)
        val drawnW = pose.frameWidth * scale
        val drawnH = pose.frameHeight * scale
        val offsetX = (size.width - drawnW) / 2f
        val offsetY = (size.height - drawnH) / 2f

        fun point(i: Int): Offset? {
            val lm = pose.landmarks.getOrNull(i) ?: return null
            if (lm.visibility < MIN_VISIBILITY) return null
            val nx = if (mirrored) 1f - lm.x else lm.x
            return Offset(offsetX + nx * drawnW, offsetY + lm.y * drawnH)
        }

        for ((a, b) in PoseIndex.BONES) {
            val pa = point(a) ?: continue
            val pb = point(b) ?: continue
            drawLine(Color.Green, pa, pb, strokeWidth = 8f, cap = StrokeCap.Round)
        }
        for (i in 11 until pose.landmarks.size) { // bez twarzy
            point(i)?.let { drawCircle(Color.Red, radius = 10f, center = it) }
        }
    }
}
