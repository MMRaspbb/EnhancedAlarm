package com.example.enhanced.alarm.pose

data class PoseLandmark(val x: Float, val y: Float, val visibility: Float)

data class PoseResult(
    val landmarks: List<PoseLandmark>,
    val frameWidth: Int,
    val frameHeight: Int,
)

object PoseIndex {
    const val NOSE = 0
    const val LEFT_SHOULDER = 11
    const val RIGHT_SHOULDER = 12
    const val LEFT_ELBOW = 13
    const val RIGHT_ELBOW = 14
    const val LEFT_WRIST = 15
    const val RIGHT_WRIST = 16
    const val LEFT_HIP = 23
    const val RIGHT_HIP = 24
    const val LEFT_KNEE = 25
    const val RIGHT_KNEE = 26
    const val LEFT_ANKLE = 27
    const val RIGHT_ANKLE = 28

    val BONES: List<Pair<Int, Int>> = listOf(
        LEFT_SHOULDER to RIGHT_SHOULDER,
        LEFT_SHOULDER to LEFT_ELBOW, LEFT_ELBOW to LEFT_WRIST,
        RIGHT_SHOULDER to RIGHT_ELBOW, RIGHT_ELBOW to RIGHT_WRIST,
        LEFT_SHOULDER to LEFT_HIP, RIGHT_SHOULDER to RIGHT_HIP,
        LEFT_HIP to RIGHT_HIP,
        LEFT_HIP to LEFT_KNEE, LEFT_KNEE to LEFT_ANKLE,
        RIGHT_HIP to RIGHT_KNEE, RIGHT_KNEE to RIGHT_ANKLE,
        LEFT_WRIST to 17, LEFT_WRIST to 19, // dłoń
        RIGHT_WRIST to 18, RIGHT_WRIST to 20,
        LEFT_ANKLE to 29, LEFT_ANKLE to 31, 29 to 31, // stopa
        RIGHT_ANKLE to 30, RIGHT_ANKLE to 32, 30 to 32,
    )
}
