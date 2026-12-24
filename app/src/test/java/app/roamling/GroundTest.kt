package app.roamling

import app.roamling.data.Patch
import app.roamling.data.Pet
import app.roamling.data.Settings
import app.roamling.data.Squad
import app.roamling.domain.Call
import app.roamling.domain.Catalog
import app.roamling.domain.Cones
import app.roamling.domain.Ground
import app.roamling.domain.Group
import app.roamling.domain.Growth
import app.roamling.domain.Now
import app.roamling.domain.Quest
import app.roamling.domain.QuestKind
import app.roamling.domain.SPECIES
import app.roamling.domain.Spirit
import app.roamling.domain.Story
import app.roamling.domain.Taste
import app.roamling.domain.Weather
import app.roamling.domain.Wild
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.random.Random

/** 1.8.0: the one-district game, the new conditions, cones for the way, night hours, squads. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GroundTest {
    private fun ms(y: Int, m: Int, d: Int, h: Int = 12, min: Int = 0) = LocalDateTime.of(y, m, d, h, min).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    private fun weather(code: Int = 2, temp: Double = 10.0, wind: Double = 2.0, clouds: Int = 50) = Weather(0, code, temp, wind, clouds, true, 0, 0)
    private fun now(at: Long, w: Weather? = weather(), taste: Taste? = null, lat: Double = 50.0, m: Double = 0.0, steps: Int = 0, dear: Int = 0, seasons: Int = 0): Now {
        val d = java.time.Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault()).toLocalDate()
        return Now(at, w, ms(d.year, d.monthValue, d.dayOfMonth, 7), ms(d.year, d.monthValue, d.dayOfMonth, 18), taste, lat, false, 0, 0.0, 0.0, m, steps, dear, seasons)
    }

    /** The home ground: a village walked every day meets all twelve in a hundred days, one a day at most, nearest first. */
    @Test fun aVillageMeetsTheHomeGround() {
        val home = Catalog.of(Group.HOME)
        assertEquals(listOf(3, 5, 7, 10, 14, 20, 25, 30, 40, 50, 75, 100), home.map { it.wild!!.days })
        val met = LinkedHashSet<String>(); val on = ArrayList<Int>()
        for (day in 1..100) Ground.comes(day, met, emptyList())?.let { met += it.id; on += day }
        assertEquals(home.map { it.id }, met.toList()); assertEquals(home.map { it.wild!!.days }, on)
        assertNull(Ground.comes(100, met, emptyList())); assertNull(Ground.next(met))
        // a place walked for long before the update calls them one a day, not in a crowd
        assertEquals("doorstep", Ground.comes(60, emptySet(), listOf("vane"))!!.id)
        assertNull(Ground.comes(60, setOf("doorstep"), listOf("doorstep")))
        assertNull(Ground.comes(2, emptySet(), emptyList()))
    }

    /** The whole way: a real walk over places walked on two days before brings the Doorstep's cloud, and walking up to it, the Doorstep. */
    @Test fun aWalkOverKnownPlacesBringsOne() = kotlinx.coroutines.runBlocking {
        val c = androidx.test.core.app.ApplicationProvider.getApplicationContext<RoamlingApp>().container
        kotlinx.coroutines.withTimeout(20_000) { c.walker.awaitReady() }
        val dao = c.dao; val la = 50.08; val lo = 14.42
        dao.insert(Pet(species = "rustle", name = "", stage = 1))
        val old = dao.insert(app.roamling.data.Walk(start = 1, end = 2))
        dao.insertWaypoints((0..80).map { app.roamling.data.Waypoint(old, it + 1L, la + it * .0001, lo) })
        for (i in 0..80) { val k = app.roamling.domain.Tastes.patchOf(la + i * .0001, lo); if (dao.patch(k) == null) dao.upsert(Patch(k, 1, 1, days = 2, lastDay = 1)) }
        c.walker.startWalk()
        val t = System.currentTimeMillis()
        suspend fun walk(from: Int, to: Int) {
            for (i in if (from < to) from..to else from downTo to) c.walker.submit(app.roamling.explore.Fix(la + i * .0001, lo, 5f, t + kotlin.math.abs(i - from) * 8_000L, simulated = true))
        }
        walk(0, 30)
        val cloud = kotlinx.coroutines.withTimeout(20_000) { var s = c.settings.now(); while (s.shadows.isEmpty()) { kotlinx.coroutines.delay(50); s = c.settings.now() }; s.shadows.first() }
        assertEquals("doorstep", cloud.species)
        c.walker.submit(app.roamling.explore.Fix(cloud.lat, cloud.lon, 5f, t + 300_000, simulated = true))
        kotlinx.coroutines.withTimeout(20_000) { while (dao.petList().none { it.species == "doorstep" }) kotlinx.coroutines.delay(50) }
    }

    @Test fun hedgewardenKnowsItsHome() {
        val k = app.roamling.domain.Tastes.patchIn(Story.sectorOf(50.08, 14.42)); val home = Story.sectorOfPatch(k)
        assertEquals(1, Ground.dear(home, listOf(Patch(k, 1, 1, days = 10), Patch(k + 1, 1, 1, days = 9)))); assertEquals(0, Ground.dear(null, listOf(Patch(k, 1, 1, days = 10))))
    }

    @Test fun newConditionsHold() {
        assertTrue(now(ms(2026, 1, 10), weather(73, -2.0)).holds(Wild.SNOW)); assertFalse(now(ms(2026, 1, 10)).holds(Wild.SNOW))
        assertTrue(now(ms(2026, 1, 10), weather(temp = -21.0)).holds(Wild.DEEP_FROST)); assertFalse(now(ms(2026, 1, 10), weather(temp = -15.0)).holds(Wild.DEEP_FROST))
        assertTrue(now(ms(2026, 5, 10), weather(63)).holds(Wild.ANY_RAIN)); assertFalse(now(ms(2026, 5, 10), weather(63)).holds(Wild.RAIN))
        assertTrue(now(ms(2026, 5, 10), weather(0, clouds = 5)).holds(Wild.CLEAR_DAY)); assertFalse(now(ms(2026, 5, 10, 23), weather(0, clouds = 5)).holds(Wild.CLEAR_DAY))
        assertTrue(now(ms(2026, 5, 10, 8)).holds(Wild.MORNING)); assertTrue(now(ms(2026, 5, 10, 13, 50)).holds(Wild.NOON)); assertFalse(now(ms(2026, 5, 10, 14)).holds(Wild.NOON))
        assertTrue(now(ms(2026, 1, 10, 18, 30), weather(temp = 0.0)).holds(Wild.COLD_DUSK)); assertFalse(now(ms(2026, 1, 10, 18, 30), weather(temp = 14.0)).holds(Wild.COLD_DUSK))
        assertTrue(now(ms(2026, 5, 10, 22), taste = Taste.WATER).holds(Wild.NIGHT_WATER)); assertFalse(now(ms(2026, 5, 10, 22)).holds(Wild.NIGHT_WATER))
        assertTrue(now(ms(2026, 3, 20)).holds(Wild.EQUINOX)); assertTrue(now(ms(2026, 9, 23)).holds(Wild.EQUINOX))
        assertTrue(now(ms(2026, 6, 21)).holds(Wild.SUMMER_SOLSTICE)); assertTrue(now(ms(2026, 12, 23)).holds(Wild.WINTER_SOLSTICE))
        // the south has them the other way round
        assertTrue(now(ms(2026, 12, 21), lat = -33.0).holds(Wild.SUMMER_SOLSTICE)); assertFalse(now(ms(2026, 12, 21), lat = -33.0).holds(Wild.WINTER_SOLSTICE))
        assertTrue(now(ms(2026, 5, 10), m = 5000.0).holds(Wild.FIVE_KM)); assertTrue(now(ms(2026, 5, 10), steps = 10_000).holds(Wild.TEN_THOUSAND))
        assertTrue(now(ms(2026, 5, 10), dear = 30).holds(Wild.HOME_KEEPER)); assertTrue(now(ms(2026, 5, 10), seasons = 4).holds(Wild.FOUR_SEASONS))
        assertFalse(now(ms(2026, 5, 10), null).holds(Wild.DEEP_FROST))
    }

    /** Dwellers already met in a district keep counting: the five are the same as before, a newcomer stands beside them. */
    @Test fun districtsKeepTheirDwellers() {
        for (sector in 1000L..1060L) for (sp in Spirit.entries) {
            val r = Story.residents(sector, sp)
            assertTrue(r.take(5).all { Catalog.old(it) }); assertTrue(r.drop(5).none { Catalog.old(it) }); assertTrue(r.size <= 6)
            assertEquals(r.size, r.distinct().size)
        }
        assertEquals(112, SPECIES.size); assertEquals(SPECIES.size, SPECIES.map { it.id }.toSet().size)
    }

    @Test fun nightIsNight() {
        assertTrue(QuestKind.nightly(ms(2026, 5, 10, 21, 30), ms(2026, 5, 10, 22, 40))) // set out before ten (#55)
        assertTrue(QuestKind.nightly(ms(2026, 5, 10, 23), ms(2026, 5, 11, 0, 30))); assertTrue(QuestKind.nightly(ms(2026, 5, 10, 5), ms(2026, 5, 10, 6)))
        assertFalse(QuestKind.nightly(ms(2026, 5, 10, 19), ms(2026, 5, 10, 21, 50))); assertFalse(QuestKind.nightly(ms(2026, 5, 10, 7, 5), ms(2026, 5, 10, 8)))
    }

    @Test fun aBrokenServerIsNoAnswer() {
        val t = app.roamling.domain.Tastes
        assertTrue(runCatching { t.answer("<html>runtime error</html>") }.isFailure)
        assertTrue(runCatching { t.answer("{\"elements\":[],\"remark\":\"runtime error: Query timed out\"}") }.isFailure)
        assertTrue(runCatching { t.answer("{\"elements\":[]}") }.isSuccess)
        assertEquals(listOf(15L, 30, 60, 120, 240, 300, 300), (0..6).map { t.pause(it) / 1000 })
    }

    @Test fun streakCounts() {
        assertEquals(1, Cones.streak(10, emptyMap()))
        assertEquals(4, Cones.streak(10, mapOf(9L to 900.0, 8L to 500.0, 7L to 5000.0, 6L to 100.0, 5L to 3000.0)))
    }

    @Test fun squadsAreKept() {
        val s = Settings(squads = listOf(Squad("Для воды", listOf(3, 1))), fogTint = "ink", marks = false)
        assertEquals(s, Settings.of(JSONObject(s.json().toString())))
        assertEquals(Settings(), Settings.of(JSONObject()).copy(stepGoal = 7000))
    }

    /** The moon (#54): thin when young, nearly whole near full, lit from the right while it grows. */
    @Test @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
    fun moonHasItsShape() {
        val pet = Pet(species = "moonhare", name = "", stage = 1); assertEquals(1, pet.stage)
        fun lit(phase: Double): Pair<Double, Double> {
            val b = android.graphics.Bitmap.createBitmap(100, 100, android.graphics.Bitmap.Config.ARGB_8888)
            val p = app.roamling.ui.home.moonShape(phase, 50f, androidx.compose.ui.geometry.Offset(50f, 50f))
            android.graphics.Canvas(b).drawPath((p as androidx.compose.ui.graphics.AndroidPath).internalPath, android.graphics.Paint().apply { color = -1 })
            var n = 0; var right = 0
            for (x in 0 until 100) for (y in 0 until 100) if (b.getPixel(x, y) != 0) { n++; if (x >= 50) right++ }
            return n / 7854.0 to right / n.coerceAtLeast(1).toDouble()
        }
        assertTrue(lit(.04).first < .05); assertEquals(.5, lit(.25).first, .03); assertTrue(lit(.43).first > .93); assertTrue(lit(.5).first > .97)
        assertTrue(lit(.25).second > .95); assertTrue(lit(.75).second < .05)
    }
}
