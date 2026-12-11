package ai.calistir.design.components

import kotlin.test.Test
import kotlin.test.assertEquals

class SegmentedCountdownTest {

    @Test
    fun `seven segment masks match the digits`() {
        assertEquals(0b0111111, litSegments(0))
        assertEquals(0b0000110, litSegments(1))
        assertEquals(0b1001111, litSegments(3))
        assertEquals(0b1111111, litSegments(8))
        assertEquals(0b1101111, litSegments(9))
        assertEquals(0b1101111, litSegments(42)) // clamps to 9
    }

}
