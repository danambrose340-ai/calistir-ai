package ai.adapter.sms

import ai.calistir.core.model.Channel

val descriptor: AdapterDescriptor = AdapterDescriptor(Channel.Sms)

data class AdapterDescriptor(val channel: Channel)
