package cl.lunablanca.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreeningPolicyTest {
    @Test
    fun disabled_allowsCallNormally() {
        val decision = ScreeningPolicy.decide(false, ScreeningMode.BLOCK)

        assertFalse(decision.disallow)
        assertFalse(decision.reject)
        assertFalse(decision.silence)
        assertFalse(decision.skipNotification)
    }

    @Test
    fun blockMode_rejectsWithoutMissedCallNotification() {
        val decision = ScreeningPolicy.decide(true, ScreeningMode.BLOCK)

        assertTrue(decision.disallow)
        assertTrue(decision.reject)
        assertFalse(decision.silence)
        assertTrue(decision.skipNotification)
    }

    @Test
    fun silenceMode_keepsCallButSilencesRingtone() {
        val decision = ScreeningPolicy.decide(true, ScreeningMode.SILENCE)

        assertFalse(decision.disallow)
        assertFalse(decision.reject)
        assertTrue(decision.silence)
    }
}
