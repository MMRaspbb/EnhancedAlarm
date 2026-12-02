package com.example.enhanced.alarm.pose

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.SystemClock
import android.util.Log
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PoseDetector(context: Context) : AutoCloseable {

    private val _result = MutableStateFlow<PoseResult?>(null)
    val result: StateFlow<PoseResult?> = _result

    @Volatile private var frameWidth = 0
    @Volatile private var frameHeight = 0

    private val landmarker: PoseLandmarker

    init {
        val options = PoseLandmarker.PoseLandmarkerOptions.builder()
            .setBaseOptions(
                BaseOptions.builder().setModelAssetPath(MODEL_ASSET).build()
            )
            .setRunningMode(RunningMode.LIVE_STREAM)
            .setNumPoses(1)
            .setResultListener { res, _ ->
                val pose = res.landmarks().firstOrNull()
                _result.value = pose?.let { lms ->
                    PoseResult(
                        landmarks = lms.map {
                            PoseLandmark(it.x(), it.y(), it.visibility().orElse(0f))
                        },
                        frameWidth = frameWidth,
                        frameHeight = frameHeight,
                    )
                }
            }
            .setErrorListener { Log.e(TAG, "MediaPipe error", it) }
            .build()
        landmarker = PoseLandmarker.createFromOptions(context, options)
    }

    fun detect(image: ImageProxy) {
        val rotation = image.imageInfo.rotationDegrees
        val raw = image.toBitmap()
        val upright = if (rotation == 0) raw else Bitmap.createBitmap(
            raw, 0, 0, raw.width, raw.height,
            Matrix().apply { postRotate(rotation.toFloat()) }, true,
        )
        frameWidth = upright.width
        frameHeight = upright.height

        landmarker.detectAsync(BitmapImageBuilder(upright).build(), SystemClock.uptimeMillis())
    }

    override fun close() {
        landmarker.close()
    }

    private companion object {
        const val TAG = "PoseDetector"
        const val MODEL_ASSET = "pose_landmarker_lite.task"
    }
}
