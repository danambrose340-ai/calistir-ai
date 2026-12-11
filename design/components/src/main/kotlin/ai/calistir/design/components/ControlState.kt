package ai.calistir.design.components

/** Interaction state every control exposes. Callers drive it, never hidden. */
enum class ControlState { Idle, Press, Focus, Disabled }

internal fun ControlState.isEnabled(): Boolean = this != ControlState.Disabled
