package com.example.enhanced.alarm.exercise

import com.example.enhanced.alarm.pose.PoseIndex
import com.example.enhanced.alarm.pose.PoseLandmark
import com.example.enhanced.alarm.pose.PoseResult
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2

enum class PushupPhase {
    /** Czekamy, aż użytkownik wyprostuje ręce (pozycja startowa). */
    WAITING,
    UP,
    DOWN,
}

data class PushupState(
    val reps: Int = 0,
    val phase: PushupPhase = PushupPhase.WAITING,
    /** Wygładzony kąt łokcia w stopniach; null, gdy ręka jest niewidoczna. */
    val elbowAngle: Float? = null,
)

/**
 * Liczy pompki na podstawie kąta w łokciu (bark-łokieć-nadgarstek).
 * Czysta logika Kotlina, bez zależności od Androida, więc da się ją testować jednostkowo.
 *
 * Powtórzenie = prosta ręka (>= [upAngle]) -> zgięta (<= [downAngle]) -> prosta.
 * Dwa różne progi (histereza) chronią przed liczeniem szumu.
 */
class PushupCounter(
    private val downAngle: Float = 100f,
    private val upAngle: Float = 150f,
    private val minVisibility: Float = 0.5f,
    /** 0..1; im większe, tym szybciej reaguje, ale mniej wygładza. */
    private val smoothing: Float = 0.5f,
) {
    var state = PushupState()
        private set

    private var smoothedAngle: Float? = null

    fun reset() {
        state = PushupState()
        smoothedAngle = null
    }

    fun update(pose: PoseResult?): PushupState {
        val raw = pose?.let(::elbowAngle)
        if (raw == null) {
            // Brak pewnego pomiaru: nie zmieniamy fazy ani licznika.
            state = state.copy(elbowAngle = null)
            return state
        }

        val prev = smoothedAngle
        val angle = if (prev == null) raw else prev + smoothing * (raw - prev)
        smoothedAngle = angle

        var phase = state.phase
        var reps = state.reps
        when (phase) {
            PushupPhase.WAITING -> if (angle >= upAngle) phase = PushupPhase.UP
            PushupPhase.UP -> if (angle <= downAngle) phase = PushupPhase.DOWN
            PushupPhase.DOWN -> if (angle >= upAngle) {
                phase = PushupPhase.UP
                reps++
            }
        }
        state = PushupState(reps, phase, angle)
        return state
    }

    /** Kąt łokcia tej ręki, którą kamera widzi lepiej (przy pompkach zwykle stoimy bokiem). */
    private fun elbowAngle(pose: PoseResult): Float? {
        val lm = pose.landmarks
        if (lm.size <= PoseIndex.RIGHT_ANKLE) return null

        val left = Arm(lm[PoseIndex.LEFT_SHOULDER], lm[PoseIndex.LEFT_ELBOW], lm[PoseIndex.LEFT_WRIST])
        val right = Arm(lm[PoseIndex.RIGHT_SHOULDER], lm[PoseIndex.RIGHT_ELBOW], lm[PoseIndex.RIGHT_WRIST])
        val best = if (left.visibility >= right.visibility) left else right
        if (best.visibility < minVisibility) return null

        return angleDegrees(best.shoulder, best.elbow, best.wrist, pose.frameWidth, pose.frameHeight)
    }

    private class Arm(val shoulder: PoseLandmark, val elbow: PoseLandmark, val wrist: PoseLandmark) {
        val visibility = minOf(shoulder.visibility, elbow.visibility, wrist.visibility)
    }
}

/**
 * Kąt w punkcie [b] między odcinkami b->a i b->c, w stopniach (0..180).
 * Współrzędne są przeliczane na piksele, żeby kąt nie zależał od proporcji klatki.
 */
internal fun angleDegrees(
    a: PoseLandmark,
    b: PoseLandmark,
    c: PoseLandmark,
    width: Int,
    height: Int,
): Float {
    val w = width.toFloat()
    val h = height.toFloat()
    val a1 = atan2((a.y - b.y) * h, (a.x - b.x) * w)
    val a2 = atan2((c.y - b.y) * h, (c.x - b.x) * w)
    var deg = abs(a1 - a2) * 180f / PI.toFloat()
    if (deg > 180f) deg = 360f - deg
    return deg
}
