package app.roamling.domain

import app.roamling.data.Patch

/**
 * The home ground: who comes to the places walked again and again. Each of the [Group.HOME] species waits for a patch to
 * be walked on so many different days, so a village with a handful of streets meets someone new all year round.
 */
object Ground {
    /** Patches of the home district, each walked on [KEEPER_DAYS] days, that bring out the Hedgewarden. */
    const val KEEPER = 30
    const val KEEPER_DAYS = 10

    /** The one who comes to a patch walked on [days] different days: the nearest you haven't met. One newcomer a day. */
    fun comes(days: Int, met: Set<String>, metToday: Collection<String>): Species? {
        if (metToday.any { Catalog[it].group == Group.HOME }) return null
        return Catalog.of(Group.HOME).firstOrNull { it.id !in met && days >= it.wild!!.days }
    }

    /** Days on the best walked patch, and how many the next one still unmet waits for (null: all are here). */
    fun best(patches: List<Patch>): Int = patches.maxOfOrNull { it.days } ?: 0
    fun next(met: Set<String>): Species? = Catalog.of(Group.HOME).firstOrNull { it.id !in met }

    fun dear(home: Long?, patches: List<Patch>): Int =
        if (home == null) 0 else patches.count { it.days >= KEEPER_DAYS && Story.sectorOfPatch(it.key) == home }
}

/** Where cones come from besides tasks and finds (#52). Every pay is an Entry with its own ref, so none is paid twice. */
object Cones {
    /** Days in a row with a walk of at least [STREAK_M]: a cone for each, up to seven. */
    const val STREAK_M = 500.0
    const val STREAK_MAX = 7
    /** A long walk: at 3, 5 and 10 km. */
    val LONG = listOf(3 to 4, 5 to 6, 10 to 12)
    /** A cone for every five new patches, and for every ten known ones walked again in a day. */
    const val PATCHES = 5
    const val ROUND = 10
    /** A district you haven't been to before: at its fifth patch. */
    const val DISTRICT = 10
    const val DISTRICT_AT = 5

    /** Days in a row ending at [today] with enough walked, [today] counted as done. */
    fun streak(today: Long, meters: Map<Long, Double>): Int {
        var n = 1; var d = today - 1
        while ((meters[d] ?: 0.0) >= STREAK_M) { n++; d-- }
        return n
    }
}
