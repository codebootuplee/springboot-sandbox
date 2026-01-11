package org.codebootuplee.springboot.sandbox

import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.filter.Filter
import ch.qos.logback.core.spi.FilterReply
import org.slf4j.LoggerFactory
import tools.jackson.module.kotlin.jacksonObjectMapper
import tools.jackson.module.kotlin.readValue

class JsonFieldValidationFilter : Filter<ILoggingEvent>() {

    private val log = LoggerFactory.getLogger(JsonFieldValidationFilter::class.java)
    private val objectMapper = jacksonObjectMapper()

    private val requiredFields = listOf(
        "@timestamp",
        "@version",
        "message",
        "logger_name",
        "thread_name",
        "level",
        "level_value",
        "traceId",
        "spanId",
        "signature",
        "entry_point_type"
    )

    override fun decide(event: ILoggingEvent): FilterReply {
        val message = event.formattedMessage

        val jsonMap: Map<String, Any> = try {
            objectMapper.readValue(message)
        } catch (ex: Exception) {
            log.warn(
                "Log message is not valid JSON. logger={}, message={}",
                event.loggerName,
                message,
                ex
            )
            return FilterReply.NEUTRAL
        }

        val missingFields = requiredFields.filter { !jsonMap.containsKey(it) }
        if (missingFields.isNotEmpty()) {
            log.warn(
                "Log JSON is missing required fields: {}. logger={}, message={}",
                missingFields.joinToString(", "),
                event.loggerName,
                message
            )
        }

        return FilterReply.NEUTRAL
    }
}
