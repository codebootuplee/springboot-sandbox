package org.codebootuplee.springboot.sandbox

import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RestController

@RestController
class HelloController {

    private val log = LoggerFactory.getLogger(HelloController::class.java)

    @GetMapping("/hello")
    fun hello(
        @RequestHeader(value = "traceparent", required = false) traceparent: String?
    ): String {
        log.info("Handling hello request")
        if (traceparent != null) {
            log.info("Received traceparent header: $traceparent")
        } else {
            log.warn("No traceparent header received")
        }
        return "hello"
    }
}
