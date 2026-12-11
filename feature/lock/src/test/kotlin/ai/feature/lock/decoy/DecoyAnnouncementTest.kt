package ai.feature.lock.decoy

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

/** Announcement discipline: results and errors speak once, then go quiet. */
@OptIn(ExperimentalCoroutinesApi::class)
class DecoyAnnouncementTest {

    private val vm = DecoyViewModel()

    @BeforeTest
    fun main() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun sixTimesSeven() {
        vm.onKey(DecoyKey.SIX)
        vm.onKey(DecoyKey.MUL)
        vm.onKey(DecoyKey.SEVEN)
    }

    @Test
    fun `equals announces the result`() {
        sixTimesSeven()
        vm.onKey(DecoyKey.EQUALS)
        assertEquals("42", vm.state.value.announcement)
    }

    @Test
    fun `equals bumps the pulse once`() {
        sixTimesSeven()
        vm.onKey(DecoyKey.EQUALS)
        assertEquals(1, vm.state.value.equalsPulse)
    }

    @Test
    fun `an error announces itself`() {
        vm.onKey(DecoyKey.FIVE)
        vm.onKey(DecoyKey.DIV)
        vm.onKey(DecoyKey.ZERO)
        vm.onKey(DecoyKey.EQUALS)
        assertEquals("Cannot divide by zero", vm.state.value.announcement)
    }

    @Test
    fun `every other key clears the announcement`() {
        DecoyKey.entries.filter { it != DecoyKey.EQUALS }.forEach { key ->
            sixTimesSeven()
            vm.onKey(DecoyKey.EQUALS)
            vm.onKey(key)
            assertNull(vm.state.value.announcement, "announcement survived $key")
        }
    }

    @Test
    fun `the pulse survives later keys`() {
        sixTimesSeven()
        vm.onKey(DecoyKey.EQUALS)
        vm.onKey(DecoyKey.ONE)
        assertEquals(1, vm.state.value.equalsPulse)
    }

    @Test
    fun `a bare equals is silent and does not pulse`() {
        vm.onKey(DecoyKey.EQUALS)
        assertNull(vm.state.value.announcement)
        assertEquals(0, vm.state.value.equalsPulse)
    }
}
