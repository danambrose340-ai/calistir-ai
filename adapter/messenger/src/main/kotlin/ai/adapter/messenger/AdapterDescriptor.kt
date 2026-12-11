package ai.adapter.messenger

import ai.calistir.core.model.Channel

val descriptor: AdapterDescriptor = AdapterDescriptor(Channel.Messenger)

data class AdapterDescriptor(val channel: Channel)
