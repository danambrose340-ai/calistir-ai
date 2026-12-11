package ai.adapter.whatsapp

import ai.calistir.core.model.Channel

val descriptor: AdapterDescriptor = AdapterDescriptor(Channel.WhatsApp)

data class AdapterDescriptor(val channel: Channel)
