package com.sleepledger.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Phase 3 (honesty UI): locks the confidence tags and nuance notes (D-021) and the corrected
 * circadian copy. If the honesty layer silently changes or regresses to the old (wrong) model
 * description, these fail.
 */
class HonestyContentTest {

    private val banned = listOf(
        "score", "streak", "grade", "leaderboard", "badge", "achievement", "ranking",
    )

    @Test fun nuanceNotesExistForContestedTerms() {
        for (key in listOf("energy_index", "peak_time", "sleep_need", "chronotype", "estimated_readout")) {
            assertNotNull("missing nuance note: $key", Honesty.note(key))
        }
    }

    @Test fun nuanceNotesAreFullyPopulatedAndHonest() {
        for (n in Honesty.notes) {
            assertTrue("${n.key}: term", n.term.isNotBlank())
            assertTrue("${n.key}: body", n.body.isNotBlank())
            val lower = n.body.lowercase()
            for (w in banned) {
                assertFalse("note ${n.key} must not contain '$w'", lower.contains(w))
            }
        }
    }

    @Test fun confidenceTagsMatchSciencePlan() {
        // SCIENCE_PLAN §5: timing high, alertness (index) medium, personal need low.
        assertEquals(Confidence.HIGH, Honesty.timingConfidence)
        assertEquals(Confidence.MEDIUM, Honesty.alertnessConfidence)
        assertEquals(Confidence.LOW, Honesty.needConfidence)
    }

    @Test fun circadianCopyMatchesTheShippedModel() {
        // D-037: C is a plain 24 h cosine peaking in the afternoon. The copy must not still claim a
        // late-morning peak or a modelled post-lunch dip.
        val circ = Science.byId("circadian")
        assertNotNull(circ)
        val body = circ!!.body.lowercase()
        assertFalse("circadian copy still claims a late-morning peak", body.contains("late morning"))
        assertFalse("circadian copy still claims a second wind", body.contains("second wind"))
    }
}
