package org.codebootuplee.springboot.sandbox

import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.AppenderBase
import java.util.concurrent.CopyOnWriteArrayList

class InMemoryLogAppender : AppenderBase<ILoggingEvent>() {

    val events = CopyOnWriteArrayList<ILoggingEvent>()

    override fun append(eventObject: ILoggingEvent) {
        events.add(eventObject)
    }
}
