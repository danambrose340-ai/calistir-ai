package ai.feature.lock.decoy

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class DecoyViewModelTest {

    private val vm = DecoyViewModel()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `leading zero is replaced`() {
        vm.onKey(DecoyKey.SEVEN)
        assertEquals("7", vm.state.value.entry)
    }

    @Test
    fun `double dot is ignored`() {
        vm.onKey(DecoyKey.ONE)
        vm.onKey(DecoyKey.DOT)
        vm.onKey(DecoyKey.DOT)
        assertEquals("1.", vm.state.value.entry)
    }

    @Test
    fun `operator replaces operator`() {
        vm.onKey(DecoyKey.SIX)
        vm.onKey(DecoyKey.ADD)
        vm.onKey(DecoyKey.MUL)
        assertEquals(listOf("6", "×"), vm.state.value.tokens)
    }

    @Test
    fun `equals records history and clears tokens`() {
        vm.onKey(DecoyKey.SIX)
        vm.onKey(DecoyKey.MUL)
        vm.onKey(DecoyKey.SEVEN)
        vm.onKey(DecoyKey.EQUALS)
        assertEquals("42", vm.state.value.entry)
        assertEquals("6 × 7 = 42", vm.state.value.history.first())
        assertEquals(emptyList(), vm.state.value.tokens)
    }

    @Test
    fun `division by zero sets an error`() {
        vm.onKey(DecoyKey.FIVE)
        vm.onKey(DecoyKey.DIV)
        vm.onKey(DecoyKey.ZERO)
        vm.onKey(DecoyKey.EQUALS)
        assertEquals("Cannot divide by zero", vm.state.value.error)
        assertEquals("0", vm.state.value.entry)
    }

    @Test
    fun `clear keeps memory and history`() {
        vm.onKey(DecoyKey.TWO)
        vm.onKey(DecoyKey.MEMORY_ADD)
        vm.onKey(DecoyKey.CLEAR)
        assertEquals("2", vm.state.value.memory)
        assertEquals(SEED_HISTORY, vm.state.value.history)
        assertEquals("0", vm.state.value.entry)
    }

    @Test
    fun `memory add and subtract accumulate`() {
        vm.onKey(DecoyKey.NINE)
        vm.onKey(DecoyKey.MEMORY_ADD)
        vm.onKey(DecoyKey.CLEAR)
        vm.onKey(DecoyKey.FOUR)
        vm.onKey(DecoyKey.MEMORY_SUB)
        assertEquals("5", vm.state.value.memory)
    }

    @Test
    fun `percent applies immediately`() {
        vm.onKey(DecoyKey.FIVE)
        vm.onKey(DecoyKey.ZERO)
        vm.onKey(DecoyKey.PERCENT)
        assertEquals("0.5", vm.state.value.entry)
    }

    @Test
    fun `sign toggles`() {
        vm.onKey(DecoyKey.THREE)
        vm.onKey(DecoyKey.SIGN)
        assertEquals("-3", vm.state.value.entry)
        vm.onKey(DecoyKey.SIGN)
        assertEquals("3", vm.state.value.entry)
    }

    @Test
    fun `unlock emits one effect`() = runTest {
        vm.onUnlock()
        assertEquals(DecoyEffect.Unlock, vm.effectFlow.first())
    }

    @Test
    fun `entry length is capped`() {
        repeat(20) { vm.onKey(DecoyKey.ONE) }
        assertEquals(12, vm.state.value.entry.length)
    }

    @Test
    fun `recall with no memory is a no-op`() {
        vm.onKey(DecoyKey.ZERO)
        vm.onKey(DecoyKey.MEMORY_RECALL)
        assertNull(vm.state.value.memory)
        assertEquals("0", vm.state.value.entry)
    }
}
