package com.example.data

internal object EnglishLevelData {
    // 60 unique progressive levels:
    // 1..5 Beginner (short simple words)
    // 6..10 Easy (longer words)
    // 11..20 Intermediate (short sentences)
    // 21..35 Advanced (longer sentences)
    // 36..60 Expert (complex sentences)
    val promptsByLevel: List<List<String>> = listOf(
        // 1 - Beginner
        listOf("cat", "sun", "run", "box"),
        // 2
        listOf("star", "play", "jump", "blue"),
        // 3
        listOf("fast", "time", "lamp", "desk"),
        // 4
        listOf("neon", "game", "code", "byte"),
        // 5
        listOf("wind", "fire", "rock", "wave"),
        // 6 - Easy
        listOf("planet", "silver", "rocket", "bright"),
        // 7
        listOf("arcade", "signal", "screen", "pixel"),
        // 8
        listOf("energy", "future", "motion", "button"),
        // 9
        listOf("matrix", "system", "player", "turbo"),
        // 10
        listOf("thunder", "horizon", "digital", "victory"),
        // 11 - Intermediate
        listOf(
            "Type fast and stay focused.",
            "Neon lights glow in the dark.",
            "Every key makes a crisp sound."
        ),
        // 12
        listOf(
            "Keep your eyes on the screen.",
            "Small steps build great speed.",
            "Press the start button now."
        ),
        // 13
        listOf(
            "Practice daily to beat your score.",
            "The arcade machine hums softly.",
            "Accuracy matters more than haste."
        ),
        // 14
        listOf(
            "Green sparks flash across the grid.",
            "Stay calm when the clock ticks.",
            "Steady fingers win the race."
        ),
        // 15
        listOf(
            "Quick reflexes unlock new levels.",
            "Watch the timer and breathe deep.",
            "Clean rhythm creates high speed."
        ),
        // 16
        listOf(
            "Purple beams light up the track.",
            "Focus on the next letter ahead.",
            "Never look down at your hands."
        ),
        // 17
        listOf(
            "Each round pushes your limit higher.",
            "Build a combo for bonus points.",
            "Speed grows naturally with calm."
        ),
        // 18
        listOf(
            "Retro cabinets still feel magical.",
            "Smooth typing flows like music.",
            "Challenge yourself to improve today."
        ),
        // 19
        listOf(
            "Clear mind leads to zero mistakes.",
            "Chase the record on stage nineteen.",
            "Precision turns effort into mastery."
        ),
        // 20
        listOf(
            "Master the basics before rushing ahead.",
            "Electric pulses guide your rhythm.",
            "Halfway through the rookie circuit."
        ),
        // 21 - Advanced
        listOf(
            "Consistent rhythm beats frantic bursts of random speed.",
            "Vintage arcade screens inspire sharp focus and quick thinking."
        ),
        // 22
        listOf(
            "Reading one word ahead keeps your typing smooth and fluid.",
            "Every accurate streak multiplies your total arcade score."
        ),
        // 23
        listOf(
            "True velocity emerges when accuracy becomes second nature.",
            "Neon horizons stretch infinitely across the midnight grid."
        ),
        // 24
        listOf(
            "Training both hands evenly prevents fatigue during long sprints.",
            "Great typists trust muscle memory instead of staring at keys."
        ),
        // 25
        listOf(
            "Discipline under pressure separates champions from casual players.",
            "Bright phosphor letters shimmer behind curved retro glass."
        ),
        // 26
        listOf(
            "Correcting errors early saves precious seconds on the clock.",
            "Sharp concentration transforms difficult phrases into effortless flow."
        ),
        // 27
        listOf(
            "High scores reward patience, precision, and fearless momentum.",
            "Digital echoes bounce through an empty midnight arcade hall."
        ),
        // 28
        listOf(
            "Mastering punctuation and spacing unlocks elite typing speeds.",
            "Steady breathing keeps your tempo even when stakes rise."
        ),
        // 29
        listOf(
            "Every millisecond counts when racing against your personal best.",
            "Complex vocabulary sharpens awareness across every finger zone."
        ),
        // 30
        listOf(
            "Silent preparation today creates unstoppable confidence tomorrow.",
            "Electric violet beams trace sharp angles over dark obsidian."
        ),
        // 31
        listOf(
            "Adapt quickly whenever sentence length shifts without warning.",
            "Focused repetition rewires habits into lightning fast reflexes."
        ),
        // 32
        listOf(
            "Balanced posture allows effortless reach across every keyboard row.",
            "Victory belongs to players who refuse to panic near zero."
        ),
        // 33
        listOf(
            "Careful timing bridges the gap between effort and excellence.",
            "Glow lines pulse faster as your combo streak climbs higher."
        ),
        // 34
        listOf(
            "Technical terms demand deliberate attention to every single letter.",
            "Pushing beyond comfort zones expands both speed and endurance."
        ),
        // 35
        listOf(
            "Precision engineering inside classic cabinets endures for decades.",
            "Complete the advanced tier to enter the expert championship."
        ),
        // 36 - Expert
        listOf(
            "Extraordinary typing mastery combines effortless posture, peripheral anticipation, and unwavering calm under relentless time pressure.",
            "Synchronized keystrokes echo like precision clockwork across the glowing emerald arcade arena."
        ),
        // 37
        listOf(
            "When complex sentences weave unfamiliar terminology together, disciplined rhythm protects accuracy from sudden hesitation.",
            "Every great leap in speed starts by eliminating tiny recurring errors before accelerating."
        ),
        // 38
        listOf(
            "Retro computing pioneers engineered remarkable experiences within strict memory limits and monochrome phosphor displays.",
            "Sustaining ninety percent accuracy across dense passages proves genuine cognitive and motor coordination."
        ),
        // 39
        listOf(
            "Anticipating upcoming syllables while finishing current words creates a seamless, unbroken stream of kinetic expression.",
            "Champions treat every setback as diagnostic feedback rather than an excuse to slow down."
        ),
        // 40
        listOf(
            "High-velocity communication transforms raw thoughts into structured clarity almost instantaneously without friction.",
            "Glowing neon geometry frames the arena as the countdown accelerates toward maximum intensity."
        ),
        // 41
        listOf(
            "Sophisticated algorithms optimize latency, yet human focus remains the decisive factor in every race.",
            "Deliberate practice strengthens neural pathways until difficult letter combinations feel completely automatic."
        ),
        // 42
        listOf(
            "Alternating between short sprints and marathon paragraphs builds versatile endurance across unpredictable challenges.",
            "Underneath flashing violet lights, calm calculation always outperforms reckless haste."
        ),
        // 43
        listOf(
            "Observing subtle patterns in spelling enables rapid prediction even through dense philosophical prose.",
            "Precision under constraint reveals the true elegance of disciplined craftsmanship."
        ),
        // 44
        listOf(
            "Multilingual typists effortlessly shift mental gears between distinct scripts, rhythms, and spatial layouts.",
            "Keep your cadence rock solid while navigating long clauses packed with vivid adjectives."
        ),
        // 45
        listOf(
            "Architectural clarity in software mirrors clean, deliberate structure in written thought and expression.",
            "Watch your words per minute climb steadily as hesitation dissolves into pure flow."
        ),
        // 46
        listOf(
            "Relentless curiosity drives innovation from humble garage prototypes to iconic arcade classics remembered worldwide.",
            "Maintain impeccable control over spacing, capitalization, and punctuation throughout every intense stage."
        ),
        // 47
        listOf(
            "Cognitive agility flourishes when challenged with novel syntax, shifting tempo, and unforgiving countdown timers.",
            "Every completed level reinforces confidence that difficult goals yield to persistent effort."
        ),
        // 48
        listOf(
            "Beneath the nostalgic glow of scanlines lies timeless competition: human focus versus the ticking clock.",
            "Accelerate smoothly through long sequences without sacrificing clarity, grace, or composure."
        ),
        // 49
        listOf(
            "Exceptional performers inspect their weakest transitions and turn awkward keystrokes into reliable strengths.",
            "Final stretches test stamina just as sharply as raw peak velocity."
        ),
        // 50
        listOf(
            "Standing at level fifty marks true dedication to craft, speed, and crystal-clear accuracy.",
            "Push past familiar boundaries and claim your place among the top arcade legends."
        ),
        // 51
        listOf(
            "Quantum leaps in dexterity rarely arrive overnight; they accumulate quietly across hundreds of focused rounds.",
            "Let each accurate keystroke lock into an unstoppable cadence across the glowing terminal."
        ),
        // 52
        listOf(
            "Navigating intricate technical clauses requires calm foresight, rhythmic breathing, and zero wasted motion.",
            "Even the toughest lexical obstacle yields to steady concentration and fearless execution."
        ),
        // 53
        listOf(
            "Resilient players recover instantly from a single slip without letting frustration derail the remaining sentence.",
            "Precision and velocity dance together when focus sharpens to a razor edge."
        ),
        // 54
        listOf(
            "Timeless arcade design proves that simple rules paired with escalating mastery create endless replayability.",
            "Command every character with authority as the final circuit intensifies around you."
        ),
        // 55
        listOf(
            "Analytical minds dissect challenging passages into smooth rhythmic chunks before fingers ever strike glass.",
            "Sustain elite momentum from the opening syllable straight through the final period."
        ),
        // 56
        listOf(
            "Beyond raw speed lies effortless poise, where thought flows directly into crisp illuminated text.",
            "Challenge your personal limits until impossible targets feel like warmups."
        ),
        // 57
        listOf(
            "Mastery is never a fixed destination; it is a living discipline renewed with every keystroke.",
            "Violet neon pulses announce the approach of the grand championship trials."
        ),
        // 58
        listOf(
            "Complex punctuation, swift transitions, and relentless pacing converge in these penultimate arcade gauntlets.",
            "Trust the hours of practice behind you and execute with surgical precision."
        ),
        // 59
        listOf(
            "Only one stage remains before conquering the entire sixty-level Race Type gauntlet.",
            "Hold nothing back: deliver your cleanest, fastest, sharpest performance right now."
        ),
        // 60 - Grand Finale
        listOf(
            "Congratulations, Grandmaster: type fast, think faster, and carry unstoppable precision into every future challenge!",
            "Sixty levels conquered across neon grids, proving discipline and speed always triumph together."
        )
    )
}
