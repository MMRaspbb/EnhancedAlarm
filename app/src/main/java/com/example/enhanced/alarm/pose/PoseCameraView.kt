package com.example.enhanced.alarm.pose

import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

@Composable
fun PoseCameraView(
    modifier: Modifier = Modifier,
    useFrontCamera: Boolean = true,
    onPose: (PoseResult?) -> Unit = {},
) {
    val context = LocalContext.current
    val detector = remember { PoseDetector(context) }
    DisposableEffect(detector) { onDispose { detector.close() } }

    val analyzer = remember(detector) {
        ImageAnalysis.Analyzer { image -> image.use { detector.detect(it) } }
    }
    val pose by detector.result.collectAsState()
    LaunchedEffect(pose) { onPose(pose) }

    Box(modifier) {
        CameraPreview(
            modifier = Modifier.matchParentSize(),
            cameraSelector = if (useFrontCamera) CameraSelector.DEFAULT_FRONT_CAMERA
            else CameraSelector.DEFAULT_BACK_CAMERA,
            analyzer = analyzer,
        )
        PoseOverlay(
            pose = pose,
            mirrored = useFrontCamera,
            modifier = Modifier.matchParentSize(),
        )
    }
}
