package com.sleepledger.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Locks the safety & transparency copy (Phase 0 — D-026 / D-032). If the disclaimer or the
 * CBT-I signpost silently changes or loses a key phrase, these fail. The app must never stop
 * being non-diagnostic, never stop signposting first-line care, and never adopt scoreboard
 * language.
 */
class SafetyContentTest {

    // Scoreboard lexicon — banned app-wide (G1/G7), not just the Safety strings.
    private val bannedWords = listOf(
        "score", "streak", "grade", "leaderboard", "badge", "achievement", "percentile", "ranking",
    )

    @Test
    fun disclaimerIsNonDiagnostic() {
        assertTrue(Safety.DISCLAIMER.contains("not a medical device"))
        assertTrue(Safety.DISCLAIMER.contains("estimates"))
        assertTrue(Safety.DISCLAIMER.contains("not a diagnosis"))
    }

    @Test
    fun shortDisclaimerIsHonest() {
        assertTrue(Safety.DISCLAIMER_SHORT.contains("not a medical device"))
    }

    @Test
    fun cbtiSignpostNamesFirstLineCare() {
        assertTrue(Safety.CBTI_SIGNPOST.contains("CBT-I"))
        assertTrue(Safety.CBTI_SIGNPOST.contains("first-line"))
        assertTrue(Safety.CBTI_SIGNPOST.contains("clinician"))
    }

    @Test
    fun allCopyHasNoScoreboardLanguage() {
        // Widened (Phase 0.5b): scan every user-facing string the app ships, not just the 3 Safety
        // strings. Enforces G1/G7 app-wide. (UI-literal extraction is a Phase 1+2 follow-up.)
        val texts = buildList {
            add(Safety.DISCLAIMER)
            add(Safety.DISCLAIMER_SHORT)
            add(Safety.CBTI_SIGNPOST)
            for (t in Science.all) {
                add(t.title); add(t.short); add(t.body); add(t.source)
            }
            for (n in Honesty.notes) {
                add(n.term); add(n.body)
            }
        }
        for (text in texts) {
            val lower = text.lowercase()
            for (word in bannedWords) {
                assertFalse("copy must not contain '$word'", lower.contains(word))
            }
        }
    }

    @Test
    fun cbtiTopicExistsAndIsListed() {
        val topic = Science.byId("cbti")
        assertNotNull(topic)
        assertEquals(topic, Science.all.firstOrNull { it.id == "cbti" })
    }

    @Test
    fun everyTopicIsFullyPopulated() {
        for (t in Science.all) {
            assertTrue("${t.id}: title", t.title.isNotBlank())
            assertTrue("${t.id}: short", t.short.isNotBlank())
            assertTrue("${t.id}: body", t.body.isNotBlank())
            assertTrue("${t.id}: source", t.source.isNotBlank())
        }
    }
}
