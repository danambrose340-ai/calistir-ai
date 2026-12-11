package ai.adapter.signal

import ai.calistir.core.model.Channel

val descriptor: AdapterDescriptor = AdapterDescriptor(Channel.Signal)

data class AdapterDescriptor(val channel: Channel)
