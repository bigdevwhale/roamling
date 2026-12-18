package app.roamling

import app.roamling.domain.Hook
import app.roamling.domain.Spawn
import app.roamling.geo.Grid
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Clouds come only onto walked ground (#36, #40); the hook's price (#38). */
class SpawnTest {
    private val lat = 43.0; private val lon = 7.0

    /** A street walked north from here, a point every 10 m. */
    private val street = (0..40).map { Grid.offset(lat, lon, it * 10.0, 0.0) }

    @Test fun cloudLandsOnTheWalkedStreetNotAtSea() {
        // heading east, out to sea: nothing walked there, so it comes onto the street instead
        val s = Spawn.spot(lat, lon, 90.0, street, lured = false, r = .5, swing = 0.0)
        assertNotNull(s)
        assertTrue(street.contains(s))
        val d = Grid.distance(lat, lon, s!!.first, s.second)
        assertTrue("at $d m", d in 40.0..400.0)
    }

    @Test fun aheadOnTheStreetWhenItGoesThatWay() {
        val s = Spawn.spot(lat, lon, 0.0, street, lured = false, r = .5, swing = 0.0)!!
        assertTrue(Grid.distance(lat, lon, s.first, s.second) in 150.0..260.0)
    }

    @Test fun nothingWalkedNothingComes() {
        assertNull(Spawn.spot(lat, lon, 0.0, emptyList(), lured = false, r = .5, swing = 0.0))
        // walked, but kilometres away
        assertNull(Spawn.spot(lat, lon, 0.0, listOf(Grid.offset(lat, lon, 3000.0, 0.0)), lured = false, r = .5, swing = 0.0))
    }

    @Test fun hookPrice() {
        assertEquals(10, Hook.price(0.0))
        assertEquals(15, Hook.price(20.0))
        assertEquals(40, Hook.price(150.0))
    }
}
