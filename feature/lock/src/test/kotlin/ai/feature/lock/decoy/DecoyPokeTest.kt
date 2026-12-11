package ai.feature.lock.decoy

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

/** Five minutes of poking, compressed: 600 random keys never crash or blank. */
@OptIn(ExperimentalCoroutinesApi::class)
class DecoyPokeTest {

    @BeforeTest
    fun main() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `random pokes keep a plausible calculator`() {
        val model = DecoyViewModel()
        val random = java.util.Random(7)
        val keys = DecoyKey.entries
        repeat(600) {
            model.onKey(keys[random.nextInt(keys.size)])
            val state = model.state.value
            assertFalse(state.display.isBlank())
            assertTrue(state.entry.length <= 16)
        }
        assertTrue(model.state.value.display.isNotBlank())
    }
}
