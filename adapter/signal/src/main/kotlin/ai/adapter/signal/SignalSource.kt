package ai.adapter.signal

import ai.calistir.core.model.Channel
import ai.calistir.core.model.SendOutcome
import ai.calistir.core.model.WatchdogAdapter

/**
 * Signal adapter. The transport is injected: the bridge (Baileys, webhook,
 * signal-cli, Bot API) lives outside and only calls [beat] and [guardedDeliver].
 */
class SignalSource(
    private val transport: suspend (String, String) -> SendOutcome = { _, _ -> SendOutcome.Failed("bridge absent", true) },
    clock: () -> Long = System::currentTimeMillis,
) : WatchdogAdapter(Channel.Signal, clock = clock, send = transport)
