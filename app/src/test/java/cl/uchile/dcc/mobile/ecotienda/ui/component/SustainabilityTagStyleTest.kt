package cl.uchile.dcc.mobile.ecotienda.ui.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class SustainabilityTagStyleTest {
    @Test
    fun naturalAndPackagingTagsUseFilledStyleRegardlessOfApiOrder() {
        val natural = sustainabilityTagColors("  NATURAL ")
        val packaging = sustainabilityTagColors("Envase Reciclable")
        val recycled = sustainabilityTagColors("Reciclado")

        assertEquals(natural, packaging)
        assertNotEquals(natural, recycled)
    }

    @Test
    fun otherSustainabilityTagsUseOutlinedStyle() {
        val compostable = sustainabilityTagColors("Compostable")
        val organic = sustainabilityTagColors("Orgánico")
        val fairTrade = sustainabilityTagColors("Comercio Justo")

        assertEquals(compostable, organic)
        assertEquals(compostable, fairTrade)
    }
}
