package com.example.enhanced.alarm.exercise

import com.example.enhanced.alarm.pose.PoseIndex
import com.example.enhanced.alarm.pose.PoseLandmark
import com.example.enhanced.alarm.pose.PoseResult
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PushupCounterTest {

    /** Poza, w której lewa ręka ma w łokciu zadany kąt (kamera widzi tylko lewą stronę). */
    private fun poseWithElbowAngle(deg: Float, visible: Boolean = true): PoseResult {
        val vis = if (visible) 1f else 0f
        val lms = MutableList(33) { PoseLandmark(0.5f, 0.5f, 0f) }
        val shoulder = PoseLandmark(0.5f, 0.3f, vis)
        val elbow = PoseLandmark(0.5f, 0.5f, vis)
        // Nadgarstek leży pod kątem deg względem odcinka łokieć->bark.
        val rad = deg * PI.toFloat() / 180f
        val wrist = PoseLandmark(0.5f + 0.2f * sin(rad), 0.5f - 0.2f * cos(rad), vis)
        lms[PoseIndex.LEFT_SHOULDER] = shoulder
        lms[PoseIndex.LEFT_ELBOW] = elbow
        lms[PoseIndex.LEFT_WRIST] = wrist
        return PoseResult(lms, 100, 100)
    }

    private fun PushupCounter.feed(vararg angles: Float) = angles.forEach { update(poseWithElbowAngle(it)) }

    @Test
    fun angleIsComputedCorrectly() {
        val pose = poseWithElbowAngle(90f)
        val lm = pose.landmarks
        val angle = angleDegrees(
            lm[PoseIndex.LEFT_SHOULDER], lm[PoseIndex.LEFT_ELBOW], lm[PoseIndex.LEFT_WRIST], 100, 100,
        )
        assertEquals(90f, angle, 0.5f)
    }

    @Test
    fun countsFullRepetition() {
        val c = PushupCounter(smoothing = 1f)
        c.feed(170f, 130f, 80f, 130f, 170f)
        assertEquals(1, c.state.reps)
        assertEquals(PushupPhase.UP, c.state.phase)
    }

    @Test
    fun countsMultipleRepetitions() {
        val c = PushupCounter(smoothing = 1f)
        c.feed(170f, 80f, 170f, 80f, 170f, 80f, 170f)
        assertEquals(3, c.state.reps)
    }

    @Test
    fun halfRepetitionIsNotCounted() {
        val c = PushupCounter(smoothing = 1f)
        c.feed(170f, 120f, 170f, 120f, 170f) // nie zeszliśmy poniżej progu
        assertEquals(0, c.state.reps)
    }

    @Test
    fun jitterAroundThresholdIsNotCountedTwice() {
        val c = PushupCounter(smoothing = 1f)
        c.feed(170f, 90f, 99f, 101f, 98f, 120f, 148f, 152f, 148f, 153f)
        assertEquals(1, c.state.reps)
    }

    @Test
    fun doesNotCountBeforeStartingPosition() {
        val c = PushupCounter(smoothing = 1f)
        c.feed(80f, 120f, 80f) // zaczynamy zgięci, nigdy nie wyprostowani
        assertEquals(0, c.state.reps)
        assertEquals(PushupPhase.WAITING, c.state.phase)
    }

    @Test
    fun lostPoseKeepsCountAndPhase() {
        val c = PushupCounter(smoothing = 1f)
        c.feed(170f, 80f)
        c.update(null)
        assertNull(c.state.elbowAngle)
        assertEquals(PushupPhase.DOWN, c.state.phase)
        c.feed(170f)
        assertEquals(1, c.state.reps)
    }

    @Test
    fun invisibleArmIsIgnored() {
        val c = PushupCounter(smoothing = 1f)
        c.update(poseWithElbowAngle(170f, visible = false))
        assertNull(c.state.elbowAngle)
    }
}
