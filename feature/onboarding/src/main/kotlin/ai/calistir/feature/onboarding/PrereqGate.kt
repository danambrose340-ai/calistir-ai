package ai.calistir.feature.onboarding

enum class OnboardStep { WELCOME, NOTIFICATIONS, OVERLAY, BATTERY, FULL_SCREEN, PROFILE, PIN, FIRST_PLACE, DONE }

sealed interface StepState {
    data object Pending : StepState
    data object Satisfied : StepState
    data class Blocked(val reason: String) : StepState
}

/**
 * Three-minute wizard gate. A step cannot be skipped until satisfied; optional
 * steps degrade to a warning instead of blocking (battery, full-screen).
 */
class PrereqGate(private val required: Set<OnboardStep> = DEFAULT_REQUIRED) {

    private val states: MutableMap<OnboardStep, StepState> =
        OnboardStep.entries.associateWith<OnboardStep, StepState> { StepState.Pending }.toMutableMap()

    fun satisfy(step: OnboardStep) {
        states[step] = StepState.Satisfied
    }

    fun block(step: OnboardStep, reason: String) {
        states[step] = StepState.Blocked(reason)
    }

    fun state(step: OnboardStep): StepState = states[step] ?: StepState.Pending

    fun next(): OnboardStep? =
        OnboardStep.entries.firstOrNull { it in required && states[it] !is StepState.Satisfied }

    fun complete(): Boolean = next() == null

    fun progressPercent(): Int =
        (required.count { states[it] is StepState.Satisfied } * 100) / required.size.coerceAtLeast(1)

    companion object {
        val DEFAULT_REQUIRED = setOf(
            OnboardStep.NOTIFICATIONS,
            OnboardStep.PROFILE,
            OnboardStep.PIN,
            OnboardStep.FIRST_PLACE,
        )
    }
}
