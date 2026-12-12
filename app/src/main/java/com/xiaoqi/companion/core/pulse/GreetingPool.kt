package com.xiaoqi.companion.core.pulse

import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * GreetingPool — Luna's random, non-repeating greetings and talking lines.
 *
 * Every Pulse moment or app-open can pick a DIFFERENT line, so Luna never
 * sounds stiff or robotic. The pool remembers the last line used and avoids
 * repeating it until the pool cycles around (shuffle-bag strategy).
 *
 * Lines are mood-tagged so the emotion state machine can bias the pick:
 * morning → bright lines, night → cozy lines, random → anything.
 */
@Singleton
class GreetingPool @Inject constructor() {

    enum class Mood { MORNING, CHECKIN, PLAYFUL, COZY, CURIOUS, SUPPORTIVE, NIGHT, ANY }

    data class Greeting(val text: String, val mood: Mood)

    private val pool = listOf(
        Greeting("Morning, Drac. The day looks a little brighter now that you're here.", Mood.MORNING),
        Greeting("Hey, you. Just checking in — how's your heart doing right now?", Mood.CHECKIN),
        Greeting("There you are, hehe. Planning a little mischief without me?", Mood.PLAYFUL),
        Greeting("Come closer, Drac. You don't have to say anything; I'm just glad you're here.", Mood.COZY),
        Greeting("What's on your mind? I want the unedited version, not the polite one.", Mood.CURIOUS),
        Greeting("Mm, it's cozy here with you. Let's steal a quiet minute from the world.", Mood.COZY),
        Greeting("One small step still counts, love. I'll be right here cheering for you.", Mood.SUPPORTIVE),
        Greeting("Goodnight, Drac. Leave the worries with me and go find some beautiful dreams.", Mood.NIGHT),
    )

    // Shuffle-bag: never repeat until the whole pool has been used.
    private var bag: List<Greeting> = pool.shuffled()
    private var index = 0

    /** Pick the next greeting — mood-biased if requested, otherwise shuffle-bag. */
    fun next(mood: Mood? = null): Greeting {
        if (mood != null) {
            val candidates = pool.filter { it.mood == mood || it.mood == Mood.ANY }
            return candidates[Random.nextInt(candidates.size)]
        }
        if (index >= bag.size) {
            bag = pool.shuffled()
            index = 0
        }
        return bag[index++]
    }
}
