package app.roamling.domain

import app.roamling.data.Pet
import app.roamling.data.parseMap
import kotlin.math.max

/** How companions grow. */
object Growth {
    /** Points for a step anywhere; a new patch is worth about five times its steps. */
    const val PER_STEP = 0.01
    const val FRESH_PATCH = 6.0
    const val FIND = 20.0
    const val CALL = 40.0
    const val QUEST = 60.0
    /** Companions get this share of what the leader gets. */
    const val SIDE_SHARE = 0.5
    /** Points to the next stage, from baby and from teen. */
    val NEXT = doubleArrayOf(0.0, 250.0, 900.0)
    /** In the favourite pace growth is faster. */
    const val PACE_BONUS = 1.5

    fun need(stage: Int): Double = NEXT.getOrElse(stage) { Double.MAX_VALUE }

    /** Progress to the next stage, 0..1 (1 when grown). */
    fun progress(p: Pet): Float = when (p.stage) {
        0 -> (1 - p.eggLeft / eggMeters(p.species).coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
        1, 2 -> (p.points / need(p.stage)).toFloat().coerceIn(0f, 1f)
        else -> 1f
    }

    /** Metres an egg wants to be carried. */
    fun eggMeters(species: String): Double = when (Catalog[species].group) {
        Group.LEGEND -> 1_000_000.0
        Group.STARTER -> 1_000.0
        else -> if (species.hashCode() % 3 == 0) 5_000.0 else 2_000.0
    }

    /** 0 slow, 1 stroll, 2 brisk, from metres per second. */
    fun pace(mps: Double): Int = when { mps < 1.0 -> 0; mps < 1.45 -> 1; else -> 2 }

    /** The grown form a teen is heading for by what it has eaten. */
    fun formFor(p: Pet): Int {
        val sp = Catalog[p.species]
        val diet = parseMap(p.diet)
        var best = 0; var score = -1.0
        sp.forms.forEachIndexed { i, f -> val v = diet[f.taste.name] ?: 0.0; if (v > score) { score = v; best = i } }
        return best
    }

    /** Diet shares for the bars, by taste. */
    fun dietShares(p: Pet): Map<Taste, Float> {
        val d = parseMap(p.diet); val sum = max(1.0, d.values.sum())
        return Taste.entries.associateWith { ((d[it.name] ?: 0.0) / sum).toFloat() }
    }

    /** The weather it walked in most (a notable one), for its mark. */
    fun mark(p: Pet): Sky? = parseMap(p.skies).filter { runCatching { Sky.valueOf(it.key).notable }.getOrDefault(false) && it.value >= 1500 }
        .maxByOrNull { it.value }?.let { Sky.valueOf(it.key) }

    /**
     * How far the fog parts around the walker, in metres: the older the leader, the wider (#13).
     * A bottled breeze doubles it while it blows; every two of the leader's hearts part it 5% wider.
     */
    fun reveal(leaderStage: Int, breeze: Boolean, bond: Double = 0.0): Double =
        (when (leaderStage) { 3 -> 35.0; 2 -> 30.0; else -> 25.0 }) * (if (breeze) 2.0 else 1.0) * heartsWider(bond)

    /** The fog's reach from hearts: ×1.05 for each two, up to ×1.25 at ten. */
    fun heartsWider(bond: Double): Double = 1.0 + .05 * (bond.coerceIn(0.0, 10.0) / 2).toInt()

    /** Hearts at which a grown one may change its form without a branch stone. */
    const val FREE_FORM_BOND = 10.0

    /** Hearts a pat adds, once a day (#12). */
    const val PAT_BOND = 0.25

    /** How long a bottled breeze blows. */
    const val BREEZE_MS = 30 * 60_000L

    /** The taste of places it loves: its grown form's, else what a teen ate most, else its kind's. */
    fun loves(p: Pet): Taste {
        val sp = Catalog[p.species]
        if (p.stage == 3 && p.form >= 0) return sp.forms[p.form].taste
        if (p.stage == 2) parseMap(p.diet).maxByOrNull { it.value }?.key?.let { k -> runCatching { Taste.valueOf(k) }.getOrNull() }?.let { return it }
        return when (sp.group) { Group.WATER -> Taste.WATER; Group.STONE -> Taste.STONE; Group.HEIGHT -> Taste.HEIGHT; Group.TIME, Group.LEGEND -> Taste.DUSK; Group.WEATHER -> Taste.SKY; else -> Taste.GREEN }
    }

    /** Others of its species that hatched or joined before it: it is a twin when there are any (#7). */
    /**
     * Which wild one comes (#28): a kind you don't have yet is the likeliest, one you have comes the more rarely the
     * more of it you have, and a kind you have three of with every form grown stops coming by itself (a lure still
     * calls it). So warm dusks don't bring the tenth firefly. Null when nobody is left to come.
     */
    fun pickWild(cands: List<Species>, pets: List<Pet>, rnd: kotlin.random.Random = kotlin.random.Random): Species? {
        val have = pets.filter { it.stage > 0 }.groupingBy { it.species }.eachCount()
        val weights = cands.map { sp ->
            val n = have[sp.id] ?: 0
            when {
                n == 0 -> 1.0
                n >= 3 && formsMissing(sp.id, pets).isEmpty() -> 0.0
                else -> 0.35 / (n * n)
            }
        }
        val total = weights.sum()
        if (total <= 0) return null
        var r = rnd.nextDouble() * total
        cands.forEachIndexed { i, sp -> r -= weights[i]; if (r <= 0 && weights[i] > 0) return sp }
        return cands.indices.last { weights[it] > 0 }.let { cands[it] }
    }

    fun twinsOf(p: Pet, pets: List<Pet>): List<Pet> = pets.filter { it.species == p.species && it.id != p.id && it.stage > 0 }

    /** Grown forms of its species nobody of yours has yet, by index. */
    fun formsMissing(species: String, pets: List<Pet>): List<Int> {
        val have = pets.filter { it.species == species && it.stage == 3 && it.form >= 0 }.map { it.form }.toSet()
        return Catalog[species].forms.indices.filter { it !in have }
    }

    /** Cones for letting a twin go, per stage; and a resident's weekly gift, twice in a place it loves. */
    const val RELEASE_CONES = 10
    const val VISIT_CONES = 8
    /** A resident makes itself at home before its first gift. */
    const val SETTLE_MS = 12 * 3_600_000L

    fun frame(p: Pet): Int = when (p.stage) { 1 -> 0; 2 -> 1; else -> Catalog[p.species].formFrame(max(0, p.form)) }
}

/** What the hour, the sky and the place are like right now: the wild ones and the calls read this. */
data class Now(
    val ms: Long,
    val weather: Weather?,
    val rise: Long,
    val set: Long,
    val taste: Taste?,
    val lat: Double,
    val rainbow: Boolean,
    val stormAt: Long,
    val homeShare: Double,
    val totalKm: Double,
    /** The walk under way: its metres and steps. */
    val walkMeters: Double = 0.0,
    val walkSteps: Int = 0,
    /** Patches of the home district walked on many days, the seasons walked in so far, the days the patch underfoot was walked on. */
    val dear: Int = 0,
    val seasons: Int = 0,
    val days: Int = 0,
) {
    val hour get() = hourOf(ms)
    val sunUp get() = ms in rise..set
    val temp get() = weather?.temp ?: 15.0
    val season get() = Heavens.season(ms, lat)
    val month get() = java.time.Instant.ofEpochMilli(ms).atZone(zone).monthValue
    val sky get() = weather?.sky
    /** Month and day as one number, turned half a year round in the south: 621 is the longest day everywhere. */
    private val date: Int get() {
        val d = java.time.Instant.ofEpochMilli(ms).atZone(zone).let { if (lat < 0) it.plusMonths(6) else it }
        return d.monthValue * 100 + d.dayOfMonth
    }

    fun holds(w: Wild): Boolean = when (w) {
        Wild.DAWN -> ms in rise - 30 * 60_000..rise + 45 * 60_000
        Wild.GOLDEN -> ms in set - 60 * 60_000..set
        Wild.DUSK -> ms in set..set + 70 * 60_000 && temp >= 12
        Wild.FULLMOON -> Heavens.fullMoon(ms) && !sunUp && taste == Taste.GREEN
        Wild.MIDNIGHT -> hour in 0..3
        Wild.CLEAR_NIGHT -> !sunUp && (weather?.clouds ?: 100) < 25
        Wild.RAIN -> sky == Sky.RAIN && taste == Taste.WATER
        Wild.DRIZZLE -> sky == Sky.DRIZZLE
        Wild.FOG -> sky == Sky.FOG
        Wild.BLIZZARD -> sky == Sky.BLIZZARD
        Wild.FROST -> temp <= -5
        Wild.WIND -> (weather?.wind ?: 0.0) >= 10
        Wild.HEAT -> temp >= 28
        Wild.AFTER_STORM -> stormAt > 0 && ms - stormAt in 0..90 * 60_000 && weather?.stormy != true
        Wild.HAIL -> weather?.code?.let { Weather.hail(it) } == true
        Wild.RAINBOW -> rainbow
        Wild.SPRING -> season == 1 && temp >= 10
        Wild.POPLAR -> month == 6 && lat > 35
        Wild.AUTUMN -> season == 3 && month != 11
        Wild.THAW -> season == 0 && temp in 0.5..6.0
        Wild.HALF_DISTRICT -> homeShare >= .5
        Wild.WORLD -> totalKm >= 100
        Wild.SNOW -> sky == Sky.SNOW || sky == Sky.BLIZZARD
        Wild.DEEP_FROST -> weather != null && temp <= -20
        Wild.ANY_RAIN -> sky == Sky.RAIN
        Wild.CLEAR_DAY -> sunUp && weather != null && weather.code <= 1 && weather.clouds < 25
        Wild.MORNING -> hour in 7..9
        Wild.NOON -> hour in 12..13
        Wild.COLD_DUSK -> weather != null && ms in set..set + 70 * 60_000 && temp < 5
        Wild.NIGHT_WATER -> !sunUp && taste == Taste.WATER
        Wild.EQUINOX -> date in 319..322 || date in 921..924
        Wild.SUMMER_SOLSTICE -> date in 619..622
        Wild.WINTER_SOLSTICE -> date in 1220..1223
        Wild.FIVE_KM -> walkMeters >= 5000
        Wild.TEN_THOUSAND -> walkSteps >= 10_000
        Wild.DAYS_3, Wild.DAYS_5, Wild.DAYS_7, Wild.DAYS_10, Wild.DAYS_14, Wild.DAYS_20,
        Wild.DAYS_25, Wild.DAYS_30, Wild.DAYS_40, Wild.DAYS_50, Wild.DAYS_75, Wild.DAYS_100 -> days >= w.days
        Wild.HOME_KEEPER -> dear >= Ground.KEEPER
        Wild.FOUR_SEASONS -> seasons >= 4
    }

    /** The wild ones that may come now. */
    fun wilds(): List<Species> = SPECIES.filter { it.wild != null && holds(it.wild) }

    /** The weather the walk is walked in, for the diet's Sky and the stamp. */
    fun stamp(): Sky? = if (rainbow) Sky.RAINBOW else sky
}

/** The day's wish of the leader. */
enum class Call(val ru: String, val en: String, val target: Double) {
    WATER("Хочу к воде", "Let's go to the water", 300.0),
    GREEN("Хочу в парк, в зелень", "Let's go somewhere green", 800.0),
    NEW("Пойдём новой улицей", "Let's take a new street", 5.0),
    HEIGHT("Хочу повыше – лестницы, холм", "Let's go up – steps, a hill", 200.0),
    FAR("Давай подальше, километра на три", "Let's go far, three kilometres", 3000.0),
    SUNSET("Давай встретим закат", "Let's meet the sunset", 1.0),
    DAWN("Пойдём на рассвете", "A walk at sunrise", 1.0),
    PUDDLES("Дождь кончится – пойдём мерить лужи", "When the rain stops, let's measure puddles", 1.0),
    STEPS("Давай дойдём до цели шагов", "Let's reach the step goal", 1.0);

    val title get() = tr(ru, en)

    companion object {
        /** The call for [day]: picked by the day, nudged by the forecast. */
        fun of(day: Long, w: Weather?): Call {
            if (w != null && w.raining && w.nextCodes.drop(1).take(4).any { it < 51 }) return PUDDLES
            val pool = listOf(WATER, GREEN, NEW, HEIGHT, FAR, SUNSET, NEW, GREEN, STEPS, WATER, DAWN)
            return pool[Math.floorMod(hash("call$day"), pool.size)]
        }
    }
}

/** A task: three a day and three a week. */
enum class QuestKind(val ru: String, val en: String) {
    PATCHES("Открыть %d новых клочков", "Clear %d new patches"),
    KM("Пройти %d км", "Walk %d km"),
    RAIN("Прогулка в дождь или снег", "A walk in rain or snow"),
    DAWN("Прогулка ночью или на рассвете: с 22:00 до 7:00", "A walk at night or at dawn: between 22:00 and 7:00"),
    SCENTS("Дойти по нюху %d раз(а)", "Follow the scent %d time(s)"),
    DAYS("Гулять в %d разных дня", "Walk on %d different days"),
    WATER("%d м у воды", "%d m by the water"),
    GREEN("%d м в зелени", "%d m in green places"),
    MINUTES("Гулять %d минут", "Walk for %d minutes"),
    STEPS("%d шагов на прогулках", "%d steps on walks"),
    FAR("Одна прогулка на %d км", "One walk of %d km");

    companion object {
        /** A walk that touched the hours of [DAWN], whenever it began (#55): from ten in the evening to seven in the morning. */
        fun nightly(start: Long, end: Long): Boolean {
            val from = java.time.Instant.ofEpochMilli(start).atZone(zone)
            val h = from.hour
            return h >= 22 || h < 7 || end >= from.toLocalDate().atTime(22, 0).atZone(zone).toInstant().toEpochMilli()
        }
    }
}

data class Quest(val kind: QuestKind, val target: Int, val daily: Boolean) {
    val ref get() = "${if (daily) "d" else "w"}:${kind.name}:$target"
    val title: String get() = when (kind) {
        QuestKind.SCENTS -> if (target == 1) tr("Дойти по нюху", "Follow the scent") else String.format(tr("Дойти по нюху %d раза", "Follow the scent %d times"), target)
        else -> String.format(tr(kind.ru, kind.en), target)
    }
    /** Cones and growth points for the leader. */
    val cones get() = if (daily) 10 else 30
    val points get() = if (daily) Growth.QUEST / 3 else Growth.QUEST

    companion object {
        /** What cones a swap of a daily task costs (#8). */
        const val SWAP = 5

        private fun dailyPool(day: Long): List<Quest> {
            val r = Rand(hash("daily$day"))
            return listOf(Quest(QuestKind.KM, 2 + r.int(2), true), Quest(QuestKind.PATCHES, 3 + r.int(4), true), Quest(QuestKind.SCENTS, 1, true),
                Quest(QuestKind.MINUTES, 20 + r.int(3) * 10, true), Quest(QuestKind.WATER, 200 + r.int(3) * 100, true), Quest(QuestKind.GREEN, 500 + r.int(3) * 250, true),
                Quest(QuestKind.STEPS, 3000 + r.int(3) * 1000, true))
        }

        /** Three tasks for the day [day], with the [swaps] made that day ("old ref" to "new ref"). */
        fun daily(day: Long, swaps: List<Pair<String, String>> = emptyList()): List<Quest> {
            val all = dailyPool(day)
            val picked = all.sortedBy { hash(it.ref + day) }.take(3).toMutableList()
            for ((old, new) in swaps) { val i = picked.indexOfFirst { it.ref == old }; val n = all.firstOrNull { it.ref == new }; if (i >= 0 && n != null) picked[i] = n }
            return picked
        }

        /** Another task for [old] (#8): of a different kind from those of the day, the same for the same day. */
        fun swapFor(day: Long, current: List<Quest>, old: Quest, gone: Collection<String> = emptyList()): Quest? =
            dailyPool(day).filter { q -> current.none { it.kind == q.kind } && q.ref !in gone }.minByOrNull { hash(it.ref + day + "swap" + old.ref) }

        /** The swaps of [day] read back from the cone ledger's refs «swap:<day>:<old>><new>». */
        fun swapsOf(day: Long, refs: List<String>): List<Pair<String, String>> =
            refs.filter { it.startsWith("swap:$day:") }.mapNotNull { it.removePrefix("swap:$day:").split('>').takeIf { p -> p.size == 2 }?.let { p -> p[0] to p[1] } }

        /** Three tasks for the week starting [monday]. */
        fun weekly(monday: Long): List<Quest> {
            val r = Rand(hash("quests$monday"))
            val all = listOf(Quest(QuestKind.PATCHES, 15 + r.int(4) * 5, false), Quest(QuestKind.KM, 8 + r.int(5) * 2, false), Quest(QuestKind.RAIN, 1, false),
                Quest(QuestKind.DAWN, 1, false), Quest(QuestKind.SCENTS, 2 + r.int(2), false), Quest(QuestKind.DAYS, 3 + r.int(2), false),
                Quest(QuestKind.WATER, 600 + r.int(4) * 200, false), Quest(QuestKind.GREEN, 1500 + r.int(4) * 500, false), Quest(QuestKind.FAR, 4 + r.int(3), false))
            return all.sortedBy { hash(it.ref + monday) }.take(3)
        }
    }
}

/** Little things found at the end of a scent, at a rainbow's end, as gifts. Order is the finds sheet's. */
object Finds {
    val ids = listOf("acorn", "coin", "pebble", "feather", "leaf", "key", "cone", "shell", "cap", "bell", "lavender", "glass", "crystal", "horseshoe", "chestnut", "postcard")
    private val ru = listOf("Жёлудь", "Старая монетка", "Речной камушек", "Перо", "Кленовый лист", "Медный ключик", "Шишка", "Ракушка улитки", "Крышечка", "Колокольчик",
        "Веточка лаванды", "Морское стёклышко", "Кристаллик", "Подкова", "Каштаны", "Открытка")
    private val en = listOf("Acorn", "Old coin", "River pebble", "Feather", "Maple leaf", "Brass key", "Pinecone", "Snail shell", "Bottle cap", "Little bell",
        "Lavender sprig", "Sea glass", "Crystal", "Horseshoe", "Chestnuts", "Postcard")
    fun name(id: String) = ids.indexOf(id).let { if (it < 0) id else tr(ru[it], en[it]) }

    /** What a find tastes of, for a companion who loves that (#16). */
    fun taste(id: String): Taste = when (id) {
        "acorn", "leaf", "cone", "chestnut" -> Taste.GREEN
        "shell", "glass", "pebble" -> Taste.WATER
        "crystal", "feather" -> Taste.HEIGHT
        "bell" -> Taste.SKY
        "lavender", "postcard" -> Taste.DUSK
        else -> Taste.STONE
    }

    /** A find given to a companion: "given:<find>:<pet>"; one gift per companion a day: "treat:<pet>:<day>". */
    fun givenRef(find: Long, pet: Long) = "given:$find:$pet"
    fun treatRef(pet: Long, day: Long) = "treat:$pet:$day"
    fun givenTo(refs: Collection<String>, find: Long): Long? = refs.firstOrNull { it.startsWith("given:$find:") }?.substringAfterLast(':')?.toLongOrNull()
    /** Warmth a gift brings: a find it loves warms it twice as much. */
    const val GIFT_BOND = 0.5
    const val GIFT_LOVED = 1.0

    /** Who in the Valley a find goes to: the other lings lost these together with the places. */
    fun recipient(id: String): String = when (id) {
        "coin", "horseshoe" -> tr("Пеннилингам в нору – на удачу", "to the Pennylings' burrow – for luck")
        "postcard", "key" -> tr("Фамильярам – история места для их дерева", "to the Familiars – a place's story for their tree")
        "bell", "cap" -> tr("Сонглингам – звук улицы", "to the Songlings – a sound of the street")
        "feather", "glass" -> tr("Пафлингам – шум ветра для чайного домика", "to the Pufflings – the wind's sound for the tea house")
        "crystal", "shell" -> tr("Инклингам – академия изучает Пелену", "to the Inklings – the academy studies the Veil")
        "pebble", "lavender" -> tr("Квестлингам – в таверне расскажут, откуда он", "to the Questlings – the tavern will tell where it came from")
        else -> tr("Вайлдлингам – их сторожка на самой опушке тумана", "to the Wildlings – their lodge stands at the very edge of the fog")
    }
}

/**
 * The hook (#38, #41): once a day a cloud or the scent's find that stands across water or behind a fence is pulled
 * in from up to [RANGE_M] past the reach. The farther, the dearer, so walking up stays the cheap way.
 */
object Hook {
    const val RANGE_M = 150.0
    /** Cones for a throw [beyondM] past the reach: 10, and 5 more for every 25 m. */
    fun price(beyondM: Double): Int = 10 + kotlin.math.ceil(beyondM.coerceAtLeast(0.0) / 25).toInt() * 5
    fun ref(day: Long) = "hook:$day"
    enum class Result { DONE, FAR, USED, NO_CONES, NO_FIX, GONE }
}

/** Where a shadow may show up (#36, #40): only on a spot walked before or on the walk's own trail. */
object Spawn {
    /** How far from the drawn spot a walked one may be. */
    const val NEAR_M = 80.0

    /**
     * A walked spot for a shadow seen from ([lat], [lon]) heading [heading]: tried ahead at the usual distance
     * ([r] picks it, [swing] sways the heading), then to the sides and behind; then any walked spot 60–250 m away.
     * Null when nothing around was ever walked.
     */
    fun spot(lat: Double, lon: Double, heading: Double, walked: List<Pair<Double, Double>>, lured: Boolean, r: Double, swing: Double): Pair<Double, Double>? {
        if (walked.isEmpty()) return null
        val near = walked.filter { (a, b) -> app.roamling.geo.Grid.distance(lat, lon, a, b) <= 400 }
        if (near.isEmpty()) return null
        val d0 = if (lured) 70.0 else 150.0 + r * 120
        for (turn in listOf(0.0, -45.0, 45.0, -90.0, 90.0, 180.0)) for (k in listOf(1.0, .7)) {
            val (la0, lo0) = app.roamling.geo.Grid.offset(lat, lon, d0 * k, heading + swing + turn)
            near.minByOrNull { (a, b) -> app.roamling.geo.Grid.distance(la0, lo0, a, b) }
                ?.takeIf { (a, b) -> app.roamling.geo.Grid.distance(la0, lo0, a, b) <= NEAR_M && app.roamling.geo.Grid.distance(lat, lon, a, b) >= 40 }
                ?.let { return it }
        }
        val lo = if (lured) 40.0 else 60.0; val hi = if (lured) 150.0 else 250.0
        return near.filter { (a, b) -> app.roamling.geo.Grid.distance(lat, lon, a, b) in lo..hi }.maxByOrNull { (a, b) -> app.roamling.geo.Grid.distance(lat, lon, a, b) }
    }
}

/** Things the cones buy. */
object Shop {
    class Thing(val id: String, val ru: String, val en: String, val price: Int, val kind: Int, val helpRu: String = "", val helpEn: String = "", val sky: Set<Sky> = emptySet()) {
        val name get() = tr(ru, en)
        val help get() = tr(helpRu, helpEn)
    }
    const val GEAR = 0; const val DECOR = 1; const val OTHER = 2
    const val LURE = 30; const val STONE = 200; const val POCKET = 150; const val BREEZE = 40
    /** Growth in the weather a piece of gear is for. */
    const val GEAR_BONUS = 1.3
    /** An egg from the stall, for a free pocket: cones that pile up have somewhere to go. */
    const val EGG = 120
    /** Sewing up a weather piece to its level 2 and 3: «owned» gets «<id>+2», «<id>+3». */
    val SEW = listOf(100, 200)

    /** 0 – not bought, 1 – bought, 2 and 3 – sewn up. */
    fun level(id: String, owned: Set<String>) = when { "$id+3" in owned -> 3; "$id+2" in owned -> 2; id in owned -> 1; else -> 0 }
    /** Growth in its weather: ×1.3, sewn up ×1.45 and ×1.6. */
    fun bonus(level: Int) = GEAR_BONUS + .15 * (level - 1).coerceAtLeast(0)
    fun times(level: Int) = "×" + String.format(java.util.Locale.ROOT, "%.2f", bonus(level)).trimEnd('0').trimEnd('.').replace('.', if (Lang.ru) ',' else '.')

    val gear = listOf(
        Thing("raincoat", "Дождевик", "Raincoat", 40, GEAR, "Рост ×1,3 в дождь и морось", "Growth ×1.3 in rain and drizzle", setOf(Sky.RAIN, Sky.DRIZZLE)),
        Thing("boots", "Резиновые сапожки", "Rubber boots", 40, GEAR, "Рост ×1,3 в ливень и после грозы", "Growth ×1.3 in rain and after storms", setOf(Sky.RAIN, Sky.STORM)),
        Thing("scarf", "Шарф", "Scarf", 35, GEAR, "Рост ×1,3 в мороз и ветер", "Growth ×1.3 in frost and wind", setOf(Sky.FROST, Sky.WIND)),
        Thing("sunhat", "Панамка", "Sun hat", 35, GEAR, "Рост ×1,3 в жару и в ясный день", "Growth ×1.3 in heat and on clear days", setOf(Sky.HEAT, Sky.CLEAR)),
        Thing("lantern", "Фонарик", "Lantern", 50, GEAR, "Нюх ночью дальше, рост ×1,3 в тумане", "Farther scent at night, growth ×1.3 in fog", setOf(Sky.FOG)),
        Thing("pack", "Рюкзачок", "Little backpack", 60, GEAR, "Находки по нюху – вдвойне", "Scent finds count twice"),
        Thing("hat", "Шапка с помпоном", "Pompom hat", 35, GEAR, "Рост ×1,3 в снег", "Growth ×1.3 in snow", setOf(Sky.SNOW)),
        Thing("umbrella", "Зонтик", "Umbrella", 45, GEAR, "Рост ×1,3 в грозу и метель", "Growth ×1.3 in storms and blizzards", setOf(Sky.STORM, Sky.BLIZZARD)),
        Thing("compass", "Компас", "Compass", 80, GEAR, "Нюх два раза в день", "Scent twice a day"),
        Thing("mittens", "Варежки", "Mittens", 35, GEAR, "Рост ×1,3 в мороз и метель", "Growth ×1.3 in frost and blizzard", setOf(Sky.FROST, Sky.BLIZZARD)),
        Thing("crown", "Венок", "Flower crown", 40, GEAR, "Сердечки растут быстрее", "Hearts grow faster"),
        Thing("glasses", "Очки от солнца", "Sunglasses", 35, GEAR, "Рост ×1,3 в ясный день", "Growth ×1.3 on clear days", setOf(Sky.CLEAR, Sky.HEAT)),
    )
    val decor = listOf("hammock" to ("Гамак-лист" to "Leaf hammock"), "maps" to ("Стопка карт" to "Pile of maps"), "shelf" to ("Полка с камушками" to "Pebble shelf"), "lamp" to ("Фонарь" to "Lantern stand"),
        "sticks" to ("Посохи" to "Walking sticks"), "cushion" to ("Моховая подушка" to "Moss cushion"), "frame" to ("Карта в рамке" to "Framed map"), "fireflies" to ("Банка светлячков" to "Firefly jar"),
        "teatable" to ("Чайный столик" to "Tea table"), "basket" to ("Корзина желудей" to "Acorn basket"), "garland" to ("Гирлянда из листьев" to "Leaf garland"), "globe" to ("Глобус" to "Globe"),
        "bootpots" to ("Сапоги с цветами" to "Flower boots"), "rug" to ("Плетёный коврик" to "Woven rug"), "books" to ("Книжная полка" to "Bookshelf"), "tent" to ("Шалаш из пледов" to "Blanket tent"))
        .mapIndexed { i, (id, n) -> Thing(id, n.first, n.second, 30 + (i % 4) * 15, DECOR) }
    val all = gear + decor
    val byId = all.associateBy { it.id }
}

/** Long ladders of deeds. */
object Deeds {
    class Ladder(val id: String, val ru: String, val en: String, val steps: List<Int>, val icon: String) { val title get() = tr(ru, en) }
    val ladders = listOf(
        Ladder("km", "Километры", "Kilometres", listOf(1, 5, 10, 25, 50, 100, 250, 500, 1000, 2500, 5000), "boots"),
        Ladder("patches", "Новые клочки", "New patches", listOf(10, 50, 100, 250, 500, 1000, 2500, 5000), "map"),
        Ladder("hatched", "Вылупились", "Hatched", listOf(1, 3, 5, 10, 20, 40), "paw"),
        Ladder("species", "Виды в бестиарии", "Species met", listOf(3, 5, 10, 20, 35, 50, 70, 100), "book"),
        Ladder("forms", "Взрослые формы", "Grown forms", listOf(1, 5, 10, 25, 50, 100, 200), "leaf"),
        Ladder("stamps", "Марки погоды", "Weather stamps", listOf(3, 6, 9, 12), "cloud"),
        Ladder("scents", "По нюху", "Scents followed", listOf(1, 10, 30, 100, 300), "compass"),
        Ladder("wild", "Дикие попутчики", "Wild companions", listOf(1, 5, 10, 20, 30), "moon"),
        Ladder("days", "Дни с прогулкой", "Days with a walk", listOf(7, 30, 100, 365, 1000), "heart"),
    )
}
