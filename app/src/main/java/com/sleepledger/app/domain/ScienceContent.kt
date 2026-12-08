package com.sleepledger.app.domain

/**
 * Plain-language explanations of the public sleep science this app is built on.
 *
 * Clean-room note: everything here describes *published, general* sleep science
 * (the two-process model, sleep-debt concepts, DLMO timing, duration guidance).
 * It is not copied from, and does not reproduce, any commercial product's text.
 */
data class ScienceTopic(
    val id: String,
    val title: String,
    val short: String,   // one-liner used by inline "Why?" snippets
    val body: String,    // full explanation shown on the Learn screen
    val source: String,  // attribution / where the idea comes from
)

object Science {

    val sleepDebt = ScienceTopic(
        id = "sleep_debt",
        title = "Sleep debt",
        short = "The running total of sleep you have missed versus what you need.",
        body = "Sleep debt is the gap between the sleep your body needs and the sleep it " +
            "actually gets, added up night after night. A single short night is not a big " +
            "deal; a steady pattern of them is. Higher debt tends to show up as lower mood, " +
            "weaker focus and slower reactions. It is a guide, not a medical measurement.",
        source = "General sleep-debt concept.",
    )

    val sleepNeed = ScienceTopic(
        id = "sleep_need",
        title = "Your sleep need",
        short = "Your personal nightly target, estimated from your own history.",
        body = "Most adults need roughly 7 to 9 hours, but the exact number is personal. " +
            "We estimate yours from your longest recent nights, on the idea that when people " +
            "are free to sleep they drift toward their true need. You can always set it " +
            "manually in Settings if you know your number.",
        source = "Duration guidance: National Sleep Foundation / AASM. Estimation method: this app.",
    )

    val twoProcess = ScienceTopic(
        id = "two_process",
        title = "Why you feel alert or sleepy",
        short = "Sleep pressure plus your body clock together set your alertness.",
        body = "Alertness is shaped by two systems working together. The first is a " +
            "homeostatic drive: sleep pressure that builds the longer you are awake and " +
            "clears while you sleep. The second is your circadian rhythm, a roughly 24-hour " +
            "internal clock. Their combined push and pull is why you can feel alert " +
            "mid-morning yet drowsy mid-afternoon, even with the same amount of sleep.",
        source = "Two-process model of sleep regulation (Borbely, 1982).",
    )

    val circadian = ScienceTopic(
        id = "circadian",
        title = "Your body clock",
        short = "A ~24-hour internal clock with predictable peaks and dips.",
        body = "Your circadian rhythm runs on about a 24-hour cycle. For most people there " +
            "is an alertness peak in the late morning, a dip in the early afternoon, a " +
            "second wind in the early evening, and the lowest point in the pre-dawn hours. " +
            "Knowing your pattern helps you schedule demanding work for your peaks.",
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

    val energyPotential = ScienceTopic(
        id = "energy_potential",
        title = "Energy potential",
        short = "A 0 to 100 read on your alertness capacity right now.",
        body = "Energy potential combines three things: your body clock, how long you have " +
            "been awake, and your sleep debt. It is a rough estimate of how much alertness " +
            "you have available at a given moment, not a promise of how you feel. Use it to " +
            "spot your likely peaks and dips.",
        source = "Derived from the two-process model. This app's own transparent formula.",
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
        title = "Paying back sleep debt",
        short = "Debt is repaid over several good nights, not in one.",
        body = "You cannot erase sleep debt in a single lie-in. Recovery sleep is deeper and " +
            "more restorative, and it takes a run of good nights to work off a large debt. " +
            "Aim to keep debt low day to day rather than trying to catch up all at once.",
        source = "Sleep-recovery research.",
    )

    val recency = ScienceTopic(
        id = "recency",
        title = "Why recent nights count more",
        short = "Newer nights are weighted more heavily in your debt.",
        body = "Your debt looks back over about two weeks, but recent nights count more than " +
            "old ones. That keeps the number responsive to how you have actually been " +
            "sleeping lately, instead of being dragged down by a rough patch weeks ago.",
        source = "Recency-weighted rolling window. This app's own design choice.",
    )

    val all: List<ScienceTopic> = listOf(
        sleepDebt, energyPotential, sleepNeed, twoProcess, circadian,
        melatonin, caffeine, recovery, recency,
    )

    fun byId(id: String): ScienceTopic? = all.firstOrNull { it.id == id }
}
