package ai.adapter.telegram

import ai.calistir.core.model.Channel

val descriptor: AdapterDescriptor = AdapterDescriptor(Channel.Telegram)

data class AdapterDescriptor(val channel: Channel)
