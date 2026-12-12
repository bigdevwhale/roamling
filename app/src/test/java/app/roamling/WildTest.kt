package app.roamling

import app.roamling.data.Pet
import app.roamling.domain.Catalog
import app.roamling.domain.Growth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** #28: warm dusks don't keep bringing fireflies to someone who has plenty. */
class WildTest {
    private val firefly = Catalog["firefly"]
    private val other = Catalog.of(firefly.group).first { it.id != firefly.id }
    private fun pets(n: Int, forms: Boolean = false) = (1..n).map { i -> Pet(id = i.toLong(), species = "firefly", name = "f$i", stage = if (forms) 3 else 1, form = if (forms) (i - 1) % firefly.forms.size else -1) }

    @Test fun aKindYouDontHaveComesFarMoreOften() {
        val r = Random(1)
        val got = (1..2000).map { Growth.pickWild(listOf(firefly, other), pets(3), r)!!.id }
        assertTrue(got.count { it == other.id } > got.count { it == firefly.id } * 10)
    }

    @Test fun aKindWithThreeAndEveryFormStopsComing() {
        assertNull(Growth.pickWild(listOf(firefly), pets(3, forms = true)))
        assertEquals(firefly.id, Growth.pickWild(listOf(firefly), pets(2))?.id)
    }
}
