package com.sleepledger.app.domain

/**
 * Plain-language explanations of the public sleep science this app is built on.
 *
 * Clean-room note: everything here describes *published, general* sleep science
 * (the three-process model of alertness, homeostatic alertness, DLMO timing, duration guidance).
 * It is not copied from, and does not reproduce, any commercial product's text.
 */
data class ScienceTopic(
    val id: String,
    val title: String,
    val short: String,   // one-liner used by inline "Why?" snippets
    val body: String,    // full explanation shown on the Learn screen
    val source: String,  // attribution / where the idea comes from
)

/**
 * The app's safety & transparency copy, **single-sourced** so the UI and the tests can never
 * drift apart. Per D-026 Sleep Ledger is non-diagnostic and signposts first-line care (CBT-I);
 * per D-024 it never presents a score. Keep this wording plain, honest, and non-alarming.
 */
object Safety {
    /** Full disclaimer. Shown in Settings → About and on the Learn screen. */
    const val DISCLAIMER: String =
        "Sleep Ledger is an educational guide to your own sleep patterns. It is not a medical " +
            "device, and its numbers are estimates — not measurements and not a diagnosis. " +
            "They are not a substitute for advice from a clinician."

    /** Short, always-visible line (Today screen footer). */
    const val DISCLAIMER_SHORT: String =
        "Estimates only — not a medical device or a diagnosis."

    /** Shown wherever a persistent sleep problem might surface. Names first-line care. */
    const val CBTI_SIGNPOST: String =
        "If sleep problems persist and are affecting your days, the first-line treatment is " +
            "CBT-I (cognitive behavioural therapy for insomnia). Ask a doctor or clinician about " +
            "it. Sleep Ledger can support those habits, but it does not treat insomnia."
}

object Science {

    val homeostasis = ScienceTopic(
        id = "homeostasis",
        title = "Homeostatic alertness",
        short = "The homeostatic side of your sleep system: alertness eases the longer you are awake, and repairs with sleep.",
        body = "Homeostatic alertness is the part of your sleep system that follows how long you " +
            "have been awake: it is topped up by sleep and eases across the day, repairing each " +
            "night. Scientists often describe the same system as \"sleep pressure\" that builds " +
            "while you are awake; Sleep Ledger follows the alertness side of it. Along with your " +
            "body clock it shapes how alert you feel. The app estimates where you are in that " +
            "cycle from your logged nights, to show a pattern — not a verdict or a number to fix.",
        source = "Homeostatic sleep regulation (Borbély, 1982); three-process model (Åkerstedt).",
    )

    val energyIndex = ScienceTopic(
        id = "energy_index",
        title = "Energy index",
        short = "A relative reading of your alertness right now — shown as a band, not a single number.",
        body = "Energy index combines two things: your body clock, and where you are in your " +
            "sleep-wake cycle (homeostatic alertness). It is a rough, relative estimate of your " +
            "alertness at a moment — not a promise of how you feel. Sleep Ledger shows it as a " +
            "band (Lower, Steady or Higher), and you can drag across the curve to read any hour.",
        source = "Derived from the three-process model of alertness. This app's own transparent formula.",
    )

    val sleepNeed = ScienceTopic(
        id = "sleep_need",
        title = "How much sleep you need",
        short = "Roughly how much sleep suits you — shown as a range, not a fixed target.",
        body = "Most adults do well with about 7 to 9 hours, but the exact amount is personal " +
            "and shifts with your life. We estimate yours from your recent nights and show it as " +
            "a range rather than a single target. You can set it yourself in Settings if you " +
            "already know roughly what you need.",
        source = "Duration guidance: National Sleep Foundation / AASM. Estimation method: this app.",
    )

    val threeProcess = ScienceTopic(
        id = "three_process",
        title = "Why you feel alert or sleepy",
        short = "Your homeostatic alertness and your body clock shape how alert you feel through the day.",
        body = "Alertness is shaped by three processes. The first is a homeostatic drive: " +
            "alertness is topped up by sleep and tends to ease the longer you are awake. The " +
            "second is your circadian rhythm, a roughly 24-hour internal clock. The third is " +
            "sleep inertia, the brief grogginess around waking. Sleep Ledger's energy index uses " +
            "the first two; the post-waking fog is real but short-lived and is not modelled. " +
            "Their combined push and pull is why alertness climbs to an afternoon peak and " +
            "then eases, even after the same amount of sleep.",
        source = "Three-process model of alertness (Åkerstedt & Folkard); two-process basis (Borbély, 1982).",
    )

    val circadian = ScienceTopic(
        id = "circadian",
        title = "Your body clock",
        short = "A ~24-hour internal clock with a predictable daily peak and low.",
        body = "Your circadian rhythm runs on about a 24-hour cycle. For most people there " +
            "is an afternoon peak in alertness, then a gentle slide to the pre-dawn low. " +
            "The early-afternoon dip many people notice is real, but this app keeps only the " +
            "main 24-hour rhythm and does not model it separately. Knowing your pattern helps " +
            "you schedule demanding work for your peaks.",
        source = "Circadian alertness research.",
    )

    val melatonin = ScienceTopic(
        id = "melatonin",
        title = "The melatonin window",
        short = "The couple of hours before your usual bedtime when sleep comes easiest.",
        body = "Melatonin is your body's night signal. It begins to rise about two hours " +
            "before you would normally fall asleep, a point researchers call DLMO (dim-light " +
            "melatonin onset). Falling asleep inside this window is usually easiest. We " +
            "estimate yours from your recent bedtimes.",
        source = "DLMO / melatonin timing research.",
    )

    val caffeine = ScienceTopic(
        id = "caffeine",
        title = "Caffeine cutoff",
        short = "Caffeine lingers for hours; we suggest a cutoff before bed.",
        body = "Caffeine has a half-life of roughly five to six hours, so a mid-afternoon " +
            "coffee is still partly active at bedtime. We suggest a cutoff about eight hours " +
            "before your recommended bedtime so it does not eat into your sleep.",
        source = "Caffeine pharmacokinetics (half-life ~5-6h).",
    )

    val recovery = ScienceTopic(
        id = "recovery",
        title = "Recovering after short sleep",
        short = "Recovery is not one-for-one — a single lie-in won't undo a run of short nights.",
        body = "You cannot fully erase the effect of short sleep in one long lie-in. Recovery " +
            "sleep tends to be deeper and more restorative, and it takes a run of good nights " +
            "for the pattern to settle. Aim for steady, adequate sleep day to day rather than " +
            "trying to catch up all at once.",
        source = "Sleep-recovery research (recovery is asymmetric).",
    )

    val cbti = ScienceTopic(
        id = "cbti",
        title = "When sleep problems persist",
        short = "For ongoing insomnia, CBT-I is the first-line treatment — talk to a clinician.",
        body = "Trouble sleeping now and then is normal. But when it lasts for weeks and starts " +
            "to affect your days, the first-line treatment is CBT-I — cognitive behavioural " +
            "therapy for insomnia. It is a structured, evidence-based programme, usually " +
            "delivered by a clinician, that helps you rebuild a healthy relationship with sleep. " +
            "This app is an educational guide, not a treatment; if sleep is a persistent " +
            "struggle, please talk to a doctor or clinician.",
        source = "CBT-I is first-line for chronic insomnia (AASM). See CITATIONS.md, group F.",
    )

    val all: List<ScienceTopic> = listOf(
        homeostasis, energyIndex, sleepNeed, threeProcess, circadian,
        melatonin, caffeine, recovery, cbti,
    )

    fun byId(id: String): ScienceTopic? = all.firstOrNull { it.id == id }
}

/**
 * How much to trust a given output — a coarse, three-level tag (SCIENCE_PLAN §5). It grades
 * *our use of the evidence*, never the user, and is shown beside the value it qualifies.
 */
enum class Confidence(val label: String) {
    HIGH("high"),
    MEDIUM("medium"),
    LOW("low"),
}

/**
 * A contested term carried with a short, plain-language definition **and** its limitation
 * (SCIENCE_PLAN §4). Rendered by the `NuanceNote` UI component; single-sourced here so the copy
 * and its test cannot drift.
 */
data class NuanceNote(val key: String, val term: String, val body: String)

/**
 * The honesty layer (Phase 3): confidence tags per output, and nuance notes for contested terms.
 * In `domain/` so it stays pure, testable, and in lockstep with the UI.
 */
object Honesty {

    // --- Confidence tags (SCIENCE_PLAN §5): timing high, alertness medium, personal need low. ---
    val timingConfidence: Confidence = Confidence.HIGH       // peak / circadian timing
    val alertnessConfidence: Confidence = Confidence.MEDIUM  // the energy index (clock + sleep-wake)
    val needConfidence: Confidence = Confidence.LOW          // personal sleep-need estimate

    // --- Nuance notes for terms that must carry a definition + limitation (SCIENCE_PLAN §4). ---
    val notes: List<NuanceNote> = listOf(
        NuanceNote(
            key = "energy_index",
            term = "energy index",
            body = "A relative reading of alertness, built from your body clock and your " +
                "sleep\u2013wake cycle. It is an estimate, not a measurement, and it moves through " +
                "the day — read the band rather than a single number.",
        ),
        NuanceNote(
            key = "peak_time",
            term = "peak",
            body = "The time your alertness tends to be highest. That is a population-typical " +
                "pattern, not a personal measurement, so it can shift by an hour or two. We show " +
                "an approximate window, not a fixed minute.",
        ),
        NuanceNote(
            key = "sleep_need",
            term = "sleep need",
            body = "Not a literal amount you owe. It is a rough range, estimated from your own " +
                "nights; it moves with your life and cannot be measured directly. Treat it as a " +
                "guide, not a target.",
        ),
        NuanceNote(
            key = "chronotype",
            term = "chronotype",
            body = "Your lark-or-owl tendency. This app can only shift the clock by a typical " +
                "population amount — a true chronotype needs a clinical marker or a " +
                "questionnaire, so treat the setting as a nudge, not a fact.",
        ),
        NuanceNote(
            key = "estimated_readout",
            term = "estimated",
            body = "This reading is a rough guess: there is no recent logged night to anchor " +
                "it — nothing logged yet, or a gap since your last one. Log a night to make " +
                "it precise.",
        ),
    )

    fun note(key: String): NuanceNote? = notes.firstOrNull { it.key == key }
}
